import { initializeApp, FirebaseApp, getApps } from 'firebase/app';
import {
  Auth,
  GoogleAuthProvider,
  User,
  getAuth,
  onAuthStateChanged,
  signInWithPopup,
  signOut
} from 'firebase/auth';
import { initializeAppCheck, ReCaptchaV3Provider } from 'firebase/app-check';
import {
  Firestore,
  collection,
  deleteDoc,
  doc,
  getDoc,
  getFirestore,
  onSnapshot,
  orderBy,
  query,
  serverTimestamp,
  setDoc,
  updateDoc,
  Timestamp
} from 'firebase/firestore';
import { GapStatus, LabMode, LabSessionDoc, MisconceptionGapDoc, UserProfileDoc } from '../types/kokiz';

const DATABASE_ID = (import.meta.env.VITE_FIREBASE_DATABASE_ID || '').trim();

const firebaseConfig = {
  apiKey: (import.meta.env.VITE_FIREBASE_API_KEY || '').trim(),
  authDomain: (import.meta.env.VITE_FIREBASE_AUTH_DOMAIN || '').trim(),
  projectId: (import.meta.env.VITE_FIREBASE_PROJECT_ID || '').trim(),
  storageBucket: (import.meta.env.VITE_FIREBASE_STORAGE_BUCKET || '').trim(),
  messagingSenderId: (import.meta.env.VITE_FIREBASE_MESSAGING_SENDER_ID || '').trim(),
  appId: (import.meta.env.VITE_FIREBASE_APP_ID || '').trim()
};

export const isFirebaseWebConfigured = Boolean(
  firebaseConfig.apiKey && firebaseConfig.projectId && firebaseConfig.appId
);

let appInstance: FirebaseApp | null = null;
let authInstance: Auth | null = null;
let dbInstance: Firestore | null = null;

if (isFirebaseWebConfigured) {
  try {
    appInstance = getApps().length ? getApps()[0] : initializeApp(firebaseConfig);
    authInstance = getAuth(appInstance);
    dbInstance = DATABASE_ID
      ? getFirestore(appInstance, DATABASE_ID)
      : getFirestore(appInstance);

    const recaptchaSiteKey = (import.meta.env.VITE_RECAPTCHA_SITE_KEY || '').trim();
    if (recaptchaSiteKey && typeof window !== 'undefined') {
      try {
        initializeAppCheck(appInstance, {
          provider: new ReCaptchaV3Provider(recaptchaSiteKey),
          isTokenAutoRefreshEnabled: true
        });
      } catch {
        // App Check already initialized or unavailable
      }
    }
  } catch {
    appInstance = null;
    authInstance = null;
    dbInstance = null;
  }
}

export function getFirebaseApp(): FirebaseApp | null {
  return appInstance;
}

export function subscribeAuth(callback: (user: User | null) => void): () => void {
  if (!authInstance) {
    callback(null);
    return () => {};
  }
  return onAuthStateChanged(authInstance, callback);
}

export async function signInWithGooglePopup(): Promise<User> {
  if (!authInstance) {
    throw new Error(
      'Firebase Web yapılandırması eksik. web/.env dosyasına VITE_FIREBASE_API_KEY ve VITE_FIREBASE_APP_ID ekleyin.'
    );
  }
  const provider = new GoogleAuthProvider();
  provider.setCustomParameters({ prompt: 'select_account' });
  const cred = await signInWithPopup(authInstance, provider);
  return cred.user;
}

export async function signOutFirebase(): Promise<void> {
  if (!authInstance) return;
  await signOut(authInstance);
}

function toMillis(value: unknown): number {
  if (value instanceof Timestamp) return value.toMillis();
  if (typeof value === 'number') return value;
  return Date.now();
}

export async function ensureCloudUserProfile(uid: string, initialKvkkConsent: boolean): Promise<UserProfileDoc> {
  if (!dbInstance) throw new Error('Firestore bağlantısı hazır değil.');
  const ref = doc(dbInstance, 'users', uid);
  const snap = await getDoc(ref);
  if (!snap.exists()) {
    const payload = {
      userId: uid,
      kvkkConsent: initialKvkkConsent,
      completedQuestionIds: [] as string[],
      duelBestScore: 0,
      duelCount: 0,
      bookmarkedTopicIds: [] as string[],
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    };
    await setDoc(ref, payload);
    return {
      userId: uid,
      kvkkConsent: initialKvkkConsent,
      completedQuestionIds: [],
      duelBestScore: 0,
      duelCount: 0,
      bookmarkedTopicIds: []
    };
  }
  const data = snap.data();
  return {
    userId: uid,
    kvkkConsent: typeof data.kvkkConsent === 'boolean' ? data.kvkkConsent : true,
    completedQuestionIds: Array.isArray(data.completedQuestionIds) ? data.completedQuestionIds : [],
    duelBestScore: typeof data.duelBestScore === 'number' ? data.duelBestScore : 0,
    duelCount: typeof data.duelCount === 'number' ? data.duelCount : 0,
    bookmarkedTopicIds: Array.isArray(data.bookmarkedTopicIds) ? data.bookmarkedTopicIds : []
  };
}

export function observeCloudProfile(
  uid: string,
  onData: (profile: UserProfileDoc) => void,
  onError: (msg: string) => void
): () => void {
  if (!dbInstance) return () => {};
  const ref = doc(dbInstance, 'users', uid);
  return onSnapshot(
    ref,
    (snap) => {
      if (!snap.exists()) return;
      const data = snap.data();
      onData({
        userId: uid,
        kvkkConsent: typeof data.kvkkConsent === 'boolean' ? data.kvkkConsent : true,
        completedQuestionIds: Array.isArray(data.completedQuestionIds) ? data.completedQuestionIds : [],
        duelBestScore: typeof data.duelBestScore === 'number' ? data.duelBestScore : 0,
        duelCount: typeof data.duelCount === 'number' ? data.duelCount : 0,
        bookmarkedTopicIds: Array.isArray(data.bookmarkedTopicIds) ? data.bookmarkedTopicIds : []
      });
    },
    (err) => onError(err.message)
  );
}

export function observeCloudGaps(
  uid: string,
  onData: (gaps: MisconceptionGapDoc[]) => void,
  onError: (msg: string) => void
): () => void {
  if (!dbInstance) return () => {};
  const q = query(collection(dbInstance, 'users', uid, 'misconceptions'), orderBy('updatedAt', 'desc'));
  return onSnapshot(
    q,
    (snap) => {
      const list: MisconceptionGapDoc[] = snap.docs.map((d) => {
        const data = d.data();
        const rawStatus = data.status;
        const status: GapStatus =
          rawStatus === 'repairing' || rawStatus === 'repaired' ? rawStatus : 'active';
        const rawSource = data.source;
        const source: 'akis' | 'lab' | 'fetih' =
          rawSource === 'lab' || rawSource === 'fetih' ? rawSource : 'akis';
        return {
          id: d.id,
          userId: uid,
          questionId: String(data.questionId || ''),
          topic: String(data.topic || ''),
          misconceptionName: String(data.misconceptionName || ''),
          rootHint: String(data.rootHint || ''),
          learningOutcome: String(data.learningOutcome || ''),
          status,
          source,
          aiRepairSummary: typeof data.aiRepairSummary === 'string' ? data.aiRepairSummary : undefined,
          createdAtMillis: toMillis(data.createdAt)
        };
      });
      onData(list);
    },
    (err) => onError(err.message)
  );
}

export function observeCloudLabSessions(
  uid: string,
  onData: (sessions: LabSessionDoc[]) => void,
  onError: (msg: string) => void
): () => void {
  if (!dbInstance) return () => {};
  const q = query(collection(dbInstance, 'users', uid, 'labSessions'), orderBy('createdAt', 'desc'));
  return onSnapshot(
    q,
    (snap) => {
      const list: LabSessionDoc[] = snap.docs.map((d) => {
        const data = d.data();
        const rawMode = data.mode;
        const mode: LabMode = rawMode === 'ikna' || rawMode === 'kopma' ? rawMode : 'otopsi';
        return {
          id: d.id,
          userId: uid,
          mode,
          topic: String(data.topic || ''),
          misconceptionName: String(data.misconceptionName || ''),
          summary: String(data.summary || ''),
          createdAtMillis: toMillis(data.createdAt)
        };
      });
      onData(list);
    },
    (err) => onError(err.message)
  );
}

export async function updateCloudProfileFields(
  uid: string,
  patch: Partial<Pick<UserProfileDoc, 'kvkkConsent' | 'completedQuestionIds' | 'duelBestScore' | 'duelCount' | 'bookmarkedTopicIds'>>
): Promise<void> {
  if (!dbInstance) return;
  const ref = doc(dbInstance, 'users', uid);
  await updateDoc(ref, {
    ...patch,
    updatedAt: serverTimestamp()
  });
}

export async function addCloudGap(
  uid: string,
  gap: Omit<MisconceptionGapDoc, 'id' | 'userId' | 'createdAtMillis'>
): Promise<void> {
  if (!dbInstance) return;
  const id = crypto.randomUUID().replace(/-/g, '').slice(0, 24);
  const ref = doc(dbInstance, 'users', uid, 'misconceptions', id);
  const payload: Record<string, unknown> = {
    userId: uid,
    questionId: gap.questionId.slice(0, 64),
    topic: gap.topic.slice(0, 120),
    misconceptionName: gap.misconceptionName.slice(0, 160),
    rootHint: gap.rootHint.slice(0, 500),
    learningOutcome: gap.learningOutcome.slice(0, 500),
    status: gap.status,
    source: gap.source,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  };
  if (gap.aiRepairSummary && gap.aiRepairSummary.trim()) {
    payload.aiRepairSummary = gap.aiRepairSummary.trim().slice(0, 1200);
  }
  await setDoc(ref, payload);
}

export async function updateCloudGapStatus(uid: string, gapId: string, status: GapStatus): Promise<void> {
  if (!dbInstance) return;
  const ref = doc(dbInstance, 'users', uid, 'misconceptions', gapId);
  await updateDoc(ref, {
    status,
    updatedAt: serverTimestamp()
  });
}

export async function deleteCloudGap(uid: string, gapId: string): Promise<void> {
  if (!dbInstance) return;
  await deleteDoc(doc(dbInstance, 'users', uid, 'misconceptions', gapId));
}

export async function addCloudLabSession(
  uid: string,
  session: Omit<LabSessionDoc, 'id' | 'userId' | 'createdAtMillis'>
): Promise<void> {
  if (!dbInstance) return;
  const id = crypto.randomUUID().replace(/-/g, '').slice(0, 24);
  const ref = doc(dbInstance, 'users', uid, 'labSessions', id);
  await setDoc(ref, {
    userId: uid,
    mode: session.mode,
    topic: session.topic.slice(0, 120),
    misconceptionName: session.misconceptionName.slice(0, 160),
    summary: session.summary.slice(0, 1500),
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  });
}
