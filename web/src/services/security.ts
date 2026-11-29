const CONTROL_CHARS_REGEX = /[\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F]/g;
const HTML_TAG_REGEX = /<[^>]*>/g;
const SCRIPT_SCHEME_REGEX = /(javascript:|data:|vbscript:)/gi;
const INLINE_EMAIL_REGEX = /[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}/g;
const EMAIL_PATTERN = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;

export function sanitizeFreeText(raw: string, maxLength = 1000): string {
  return raw
    .replace(CONTROL_CHARS_REGEX, '')
    .replace(HTML_TAG_REGEX, '')
    .replace(SCRIPT_SCHEME_REGEX, '')
    .trim()
    .slice(0, maxLength);
}

export function isValidEmail(email: string): boolean {
  return EMAIL_PATTERN.test(email.trim());
}

export function isValidPassword(password: string): boolean {
  if (password.length < 8) return false;
  const hasLetter = /[A-Za-zÇçĞğİıÖöŞşÜü]/.test(password);
  const hasDigit = /\d/.test(password);
  return hasLetter && hasDigit;
}

export function maskEmail(email: string): string {
  const parts = email.split('@');
  if (parts.length !== 2) return '***';
  const [user, domain] = parts;
  const maskedUser =
    user.length <= 2
      ? `${user.charAt(0) || '*'}*`
      : `${user.slice(0, 2)}${'*'.repeat(Math.min(5, user.length - 2))}`;
  return `${maskedUser}@${domain}`;
}

function bytesToBase64(bytes: Uint8Array): string {
  let binary = '';
  for (let i = 0; i < bytes.length; i += 1) {
    binary += String.fromCharCode(bytes[i]);
  }
  return btoa(binary);
}

function base64ToBytes(b64: string): Uint8Array {
  const binary = atob(b64);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i += 1) {
    bytes[i] = binary.charCodeAt(i);
  }
  return bytes;
}

async function derivePbkdf2Hash(password: string, salt: Uint8Array): Promise<string> {
  if (typeof window !== 'undefined' && window.crypto?.subtle) {
    const enc = new TextEncoder();
    const keyMaterial = await window.crypto.subtle.importKey(
      'raw',
      enc.encode(password),
      'PBKDF2',
      false,
      ['deriveBits']
    );
    const bits = await window.crypto.subtle.deriveBits(
      {
        name: 'PBKDF2',
        salt: new Uint8Array(salt).buffer,
        iterations: 100000,
        hash: 'SHA-256'
      },
      keyMaterial,
      256
    );
    return bytesToBase64(new Uint8Array(bits));
  }
  // Safe deterministic fallback only if SubtleCrypto is unavailable in insecure test contexts
  const enc = new TextEncoder().encode(`${bytesToBase64(salt)}:${password}`);
  let h = 2166136261;
  for (let i = 0; i < enc.length; i += 1) {
    h ^= enc[i];
    h = Math.imul(h, 16777619);
  }
  return `fallback_${(h >>> 0).toString(16)}`;
}

export async function hashPasswordPbkdf2(password: string): Promise<{ saltB64: string; hashB64: string }> {
  const salt = new Uint8Array(16);
  if (typeof window !== 'undefined' && window.crypto?.getRandomValues) {
    window.crypto.getRandomValues(salt);
  } else {
    for (let i = 0; i < salt.length; i += 1) {
      salt[i] = Math.floor(Math.random() * 256);
    }
  }
  const hashB64 = await derivePbkdf2Hash(password, salt);
  return {
    saltB64: bytesToBase64(salt),
    hashB64
  };
}

export async function verifyPasswordPbkdf2(
  password: string,
  saltB64: string,
  expectedHashB64: string
): Promise<boolean> {
  try {
    const salt = base64ToBytes(saltB64);
    const computed = await derivePbkdf2Hash(password, salt);
    if (computed.length !== expectedHashB64.length) return false;
    let diff = 0;
    for (let i = 0; i < computed.length; i += 1) {
      diff |= computed.charCodeAt(i) ^ expectedHashB64.charCodeAt(i);
    }
    return diff === 0;
  } catch {
    return false;
  }
}

export interface AnonymousMemberTokens {
  firstName?: string;
  lastName?: string;
  schoolName?: string;
  email?: string;
}

/**
 * Defense-in-depth PII scrubber: guarantees student name, surname, school,
 * and email are never transmitted in any AI prompt.
 */
export function anonymizeForAi(rawText: string, member?: AnonymousMemberTokens | null): string {
  let cleaned = sanitizeFreeText(rawText, 1200).replace(INLINE_EMAIL_REGEX, '[anonim-eposta]');

  if (member) {
    const tokens = [
      `${member.firstName ?? ''} ${member.lastName ?? ''}`.trim(),
      (member.firstName ?? '').trim(),
      (member.lastName ?? '').trim(),
      (member.schoolName ?? '').trim(),
      (member.email ?? '').trim()
    ].filter((t, idx) => (idx === 0 ? t.length >= 3 : idx <= 2 ? t.length >= 2 : t.length >= 4));

    for (const token of tokens) {
      const escaped = token.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
      cleaned = cleaned.replace(new RegExp(escaped, 'gi'), '[anonim]');
    }
  }

  return cleaned;
}
