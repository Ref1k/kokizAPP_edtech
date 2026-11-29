import React, { useRef, useState } from 'react';
import {
  Activity,
  Bell,
  CalendarPlus,
  Check,
  CheckCircle2,
  Circle,
  Clock,
  Edit3,
  Plus,
  RotateCcw,
  Sparkles,
  Target,
  Trash2
} from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import {
  EDUCATION_LEVEL_LABELS,
  EducationLevel,
  LEARNING_PACE_META,
  LearningPaceMode,
  StudyProgramItem,
  UserSubject
} from '../types/kokiz';
import { UNIVERSITY_DEPARTMENT_PRESETS } from '../data/seedData';
import { AccentTag } from '../components/KokizChrome';
import { KokizSwitch } from '../components/LegalSecurity';
import {
  formatTrDecimal,
  ProfileAvatarCircle,
  subjectPieColor,
  SubjectPieStatusCard,
  SubjectStatusBarCard
} from '../components/SubjectStatus';

const QUICK_ADD_SUBJECTS = ['Biyoloji', 'Tarih', 'Coğrafya', 'Edebiyat', 'İngilizce', 'Geometri'];
const REMINDER_TIMES = ['18:00', '19:30', '20:00', '21:30'];

export const DerslerimPage: React.FC = () => {
  const {
    subjects,
    adjustSubjectHours,
    resetSubjectHours,
    addSubjectValidated,
    editSubjectValidated,
    deleteSubject,
    setSelectedEksiklerimSubject,
    setContinuousTopicPrompt,
    navigate
  } = useKokiz();

  const [showAddDialog, setShowAddDialog] = useState(false);
  const [editingSubject, setEditingSubject] = useState<UserSubject | null>(null);
  const [pendingDelete, setPendingDelete] = useState<UserSubject | null>(null);

  const totalHours = subjects.reduce((s, x) => s + Math.max(0, x.studyHours), 0);
  const totalTarget = subjects.reduce((s, x) => s + Math.max(0.5, x.targetHours), 0);
  const ratio = totalTarget > 0 ? Math.min(1, totalHours / totalTarget) : 0;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 12 }}>
        <div>
          <div className="font-headline" style={{ fontSize: 11.5, color: 'var(--cyan-bright)', fontWeight: 600 }}>
            DERS VE ÇALIŞMA YÖNETİMİ
          </div>
          <h1 style={{ fontSize: 22, fontWeight: 700, color: 'var(--ink-primary)', marginTop: 2 }}>
            Derslerim
          </h1>
        </div>
        <button
          type="button"
          onClick={() => setShowAddDialog(true)}
          className="kokiz-btn kokiz-btn-primary"
          data-testid="add_subject_open_button"
        >
          <Plus size={18} />
          <span>Yeni Ders Ekle</span>
        </button>
      </div>

      <SubjectPieStatusCard
        subjects={subjects}
        onOpenDerslerim={() => {}}
        showTouchHint={false}
      />

      {/* Weekly Target Summary */}
      <div className="kokiz-card" style={{ padding: 16 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 10 }}>
          <span style={{ fontSize: 14, fontWeight: 600, color: 'var(--ink-primary)' }}>
            Haftalık Toplam Hedef
          </span>
          <span className="font-headline" style={{ fontSize: 13, fontWeight: 700, color: 'var(--violet-bright)' }}>
            {formatTrDecimal(totalHours)} / {formatTrDecimal(totalTarget)} sa
          </span>
        </div>
        <div
          style={{
            marginTop: 10,
            height: 8,
            borderRadius: 999,
            background: 'var(--surface-highlight)',
            overflow: 'hidden'
          }}
        >
          <div
            style={{
              width: `${Math.round(ratio * 100)}%`,
              height: '100%',
              background: 'linear-gradient(90deg, var(--violet), var(--cyan))',
              borderRadius: 999
            }}
          />
        </div>
        <p style={{ fontSize: 12, color: 'var(--ink-tertiary)', marginTop: 8 }}>
          Buradaki ders adları, eklediğin saatler ve hedefler Ana Menü Pasta Grafiğine, Akış konu
          önerilerine ve Eksiklerim filtrelerine doğrudan bağlanır.
        </p>
      </div>

      {/* Quick Subject Presets */}
      <div>
        <div className="font-headline" style={{ fontSize: 11.5, color: 'var(--ink-tertiary)', marginBottom: 8 }}>
          HIZLI DERS EKLE
        </div>
        <div className="kokiz-chip-scroll">
          {QUICK_ADD_SUBJECTS.filter(
            (name) => !subjects.some((s) => s.name.toLowerCase() === name.toLowerCase())
          ).map((name) => (
            <button
              key={name}
              type="button"
              onClick={() => void addSubjectValidated(name, '0', '4')}
              className="kokiz-chip"
            >
              <Plus size={14} />
              <span>{name}</span>
            </button>
          ))}
        </div>
      </div>

      {/* Subject List */}
      {subjects.length === 0 ? (
        <div className="kokiz-card" style={{ textAlign: 'center', padding: 24 }}>
          <p style={{ fontSize: 14, color: 'var(--ink-secondary)' }}>
            Henüz listenizde ders bulunmuyor. Yukarıdaki Yeni Ders Ekle düğmesiyle ilk dersini ekleyebilirsin.
          </p>
        </div>
      ) : (
        subjects.map((subj) => {
          const accent = subjectPieColor(subj.colorIndex);
          const pct = subj.targetHours > 0 ? Math.min(100, Math.round((subj.studyHours / subj.targetHours) * 100)) : 0;
          return (
            <div
              key={subj.id}
              className="kokiz-card"
              style={{ padding: 18, borderColor: `color-mix(in srgb, ${accent} 32%, transparent)` }}
            >
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 10 }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: 10, minWidth: 0, flex: 1 }}>
                  <span
                    style={{
                      width: 12,
                      height: 12,
                      borderRadius: '50%',
                      background: accent,
                      flexShrink: 0
                    }}
                  />
                  <div style={{ minWidth: 0 }}>
                    <div style={{ fontSize: 16, fontWeight: 600, color: 'var(--ink-primary)' }}>
                      {subj.name}
                    </div>
                    <div style={{ fontSize: 12, color: 'var(--ink-tertiary)' }}>
                      {formatTrDecimal(subj.studyHours)} sa / Hedef {formatTrDecimal(subj.targetHours)} sa (%{pct})
                    </div>
                  </div>
                </div>

                <div style={{ display: 'flex', alignItems: 'center', gap: 2 }}>
                  <button
                    type="button"
                    className="kokiz-icon-btn"
                    onClick={() => setEditingSubject(subj)}
                    aria-label={`${subj.name} düzenle`}
                  >
                    <Edit3 size={17} style={{ color: 'var(--ink-secondary)' }} />
                  </button>
                  <button
                    type="button"
                    className="kokiz-icon-btn"
                    onClick={() => setPendingDelete(subj)}
                    aria-label={`${subj.name} sil`}
                  >
                    <Trash2 size={17} style={{ color: 'var(--danger)' }} />
                  </button>
                </div>
              </div>

              <div
                style={{
                  marginTop: 12,
                  height: 7,
                  borderRadius: 999,
                  background: 'var(--surface-highlight)',
                  overflow: 'hidden'
                }}
              >
                <div
                  style={{
                    width: `${pct}%`,
                    height: '100%',
                    background: accent,
                    borderRadius: 999
                  }}
                />
              </div>

              <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginTop: 14 }}>
                <button
                  type="button"
                  onClick={() => adjustSubjectHours(subj.id, -0.5)}
                  className="kokiz-btn kokiz-btn-outline kokiz-btn-sm"
                  style={{ flex: 1, minWidth: 74 }}
                >
                  -0.5 sa
                </button>
                <button
                  type="button"
                  onClick={() => adjustSubjectHours(subj.id, 0.5)}
                  className="kokiz-btn kokiz-btn-outline kokiz-btn-sm"
                  style={{ flex: 1, minWidth: 74 }}
                >
                  +0.5 sa
                </button>
                <button
                  type="button"
                  onClick={() => adjustSubjectHours(subj.id, 1.0)}
                  className="kokiz-btn kokiz-btn-primary kokiz-btn-sm"
                  style={{ flex: 1, minWidth: 74 }}
                >
                  +1 sa
                </button>
                <button
                  type="button"
                  onClick={() => resetSubjectHours(subj.id)}
                  className="kokiz-btn kokiz-btn-ghost kokiz-btn-sm"
                  aria-label="Sıfırla"
                >
                  <RotateCcw size={15} />
                  <span>Sıfırla</span>
                </button>
              </div>

              <div className="kokiz-grid-2" style={{ marginTop: 10 }}>
                <button
                  type="button"
                  onClick={() => {
                    setSelectedEksiklerimSubject(subj.name);
                    navigate('eksiklerim');
                  }}
                  className="kokiz-btn kokiz-btn-outline kokiz-btn-sm"
                >
                  <Target size={15} style={{ color: 'var(--amber-bright)' }} />
                  <span>Eksikleri Gör</span>
                </button>
                <button
                  type="button"
                  onClick={() => {
                    setContinuousTopicPrompt(subj.name);
                    navigate('akis');
                  }}
                  className="kokiz-btn kokiz-btn-outline kokiz-btn-sm"
                >
                  <Activity size={15} style={{ color: 'var(--cyan-bright)' }} />
                  <span>Akış'ta Çalış</span>
                </button>
              </div>
            </div>
          );
        })
      )}

      {(showAddDialog || editingSubject) && (
        <SubjectEditorDialog
          editingSubject={editingSubject}
          defaultColorIndex={editingSubject ? editingSubject.colorIndex : subjects.length % 6}
          onDismiss={() => {
            setShowAddDialog(false);
            setEditingSubject(null);
          }}
          onSave={(name, studyRaw, targetRaw, colorIdx) => {
            const err = editingSubject
              ? editSubjectValidated(editingSubject.id, name, studyRaw, targetRaw, colorIdx)
              : addSubjectValidated(name, studyRaw, targetRaw);
            if (!err) {
              setShowAddDialog(false);
              setEditingSubject(null);
            }
            return err;
          }}
        />
      )}

      {pendingDelete && (
        <div className="kokiz-dialog-backdrop" onClick={() => setPendingDelete(null)}>
          <div className="kokiz-dialog" onClick={(e) => e.stopPropagation()}>
            <h3 style={{ fontSize: 18, fontWeight: 700, color: 'var(--ink-primary)' }}>
              Dersi Listeden Çıkar
            </h3>
            <p style={{ fontSize: 14, color: 'var(--ink-secondary)', marginTop: 10 }}>
              &apos;{pendingDelete.name}&apos; dersini çıkarmak istediğine emin misin? Bu ders ana
              sayfadaki Pasta Grafik, Akış hedefi ve Eksiklerim filtrelerinden kaldırılır.
            </p>
            <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end', marginTop: 18 }}>
              <button
                type="button"
                onClick={() => setPendingDelete(null)}
                className="kokiz-btn kokiz-btn-ghost"
              >
                Vazgeç
              </button>
              <button
                type="button"
                onClick={() => {
                  deleteSubject(pendingDelete.id);
                  setPendingDelete(null);
                }}
                className="kokiz-btn kokiz-btn-danger"
              >
                Evet, Çıkar
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

const SubjectEditorDialog: React.FC<{
  editingSubject: UserSubject | null;
  defaultColorIndex: number;
  onDismiss: () => void;
  onSave: (name: string, studyRaw: string, targetRaw: string, colorIdx: number) => string | null;
}> = ({ editingSubject, defaultColorIndex, onDismiss, onSave }) => {
  const isEdit = Boolean(editingSubject);
  const [name, setName] = useState(editingSubject?.name ?? '');
  const [studyHours, setStudyHours] = useState(editingSubject?.studyHours.toString() ?? '0.0');
  const [targetHours, setTargetHours] = useState(editingSubject?.targetHours.toString() ?? '5.0');
  const [colorIndex, setColorIndex] = useState(editingSubject?.colorIndex ?? defaultColorIndex);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  return (
    <div className="kokiz-dialog-backdrop" onClick={onDismiss} role="dialog" aria-modal="true">
      <div className="kokiz-dialog" onClick={(e) => e.stopPropagation()}>
        <h3 style={{ fontSize: 18, fontWeight: 700, color: 'var(--ink-primary)' }}>
          {isEdit ? 'Dersi ve Hedefi Düzenle' : 'Yeni Ders Ekle'}
        </h3>
        <p style={{ fontSize: 12, color: 'var(--ink-tertiary)', marginTop: 6 }}>
          {isEdit
            ? 'Ders adını, çalışma saatini, haftalık hedefini ve grafik rengini güncelleyebilirsin.'
            : 'Eklediğin ders hemen Pasta Grafiğe, Akış ve Eksiklerim modüllerine senkronize edilir.'}
        </p>

        <div style={{ display: 'flex', flexDirection: 'column', gap: 10, marginTop: 14 }}>
          <div>
            <label className="font-headline" style={{ fontSize: 11.5, color: 'var(--ink-tertiary)' }}>
              Ders Adı
            </label>
            <input
              className="kokiz-input"
              style={{ marginTop: 4 }}
              placeholder="Örn: Biyoloji, Tarih, Lineer Cebir"
              value={name}
              onChange={(e) => {
                setName(e.target.value.slice(0, 42));
                setErrorMsg(null);
              }}
            />
          </div>

          <div className="kokiz-grid-2">
            <div>
              <label className="font-headline" style={{ fontSize: 11.5, color: 'var(--ink-tertiary)' }}>
                {isEdit ? 'Çalışma (sa)' : 'Başlangıç (sa)'}
              </label>
              <input
                className="kokiz-input"
                style={{ marginTop: 4 }}
                inputMode="decimal"
                value={studyHours}
                onChange={(e) => {
                  setStudyHours(e.target.value.replace(',', '.').slice(0, 6));
                  setErrorMsg(null);
                }}
              />
            </div>
            <div>
              <label className="font-headline" style={{ fontSize: 11.5, color: 'var(--ink-tertiary)' }}>
                Hedef (sa)
              </label>
              <input
                className="kokiz-input"
                style={{ marginTop: 4 }}
                inputMode="decimal"
                value={targetHours}
                onChange={(e) => {
                  setTargetHours(e.target.value.replace(',', '.').slice(0, 6));
                  setErrorMsg(null);
                }}
              />
            </div>
          </div>

          {isEdit && (
            <div>
              <div className="font-headline" style={{ fontSize: 11.5, color: 'var(--ink-tertiary)', marginBottom: 6 }}>
                Pasta Grafik Rengi
              </div>
              <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
                {[0, 1, 2, 3, 4, 5].map((idx) => {
                  const swatch = subjectPieColor(idx);
                  const selected = colorIndex === idx;
                  return (
                    <button
                      key={idx}
                      type="button"
                      onClick={() => setColorIndex(idx)}
                      aria-label={`Renk seçeneği ${idx + 1}`}
                      style={{
                        width: 38,
                        height: 38,
                        borderRadius: '50%',
                        background: swatch,
                        border: selected ? '2.5px solid var(--ink-primary)' : '1px solid var(--surface-outline)',
                        color: '#ffffff',
                        display: 'inline-flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        cursor: 'pointer'
                      }}
                    >
                      {selected && <Check size={16} />}
                    </button>
                  );
                })}
              </div>
            </div>
          )}

          {errorMsg && (
            <div style={{ fontSize: 12, color: 'var(--danger)' }}>{errorMsg}</div>
          )}
        </div>

        <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end', marginTop: 18 }}>
          <button type="button" onClick={onDismiss} className="kokiz-btn kokiz-btn-ghost">
            Vazgeç
          </button>
          <button
            type="button"
            onClick={() => {
              const err = onSave(name, studyHours, targetHours, colorIndex);
              if (err) setErrorMsg(err);
            }}
            className="kokiz-btn kokiz-btn-primary"
          >
            {isEdit ? 'Değişiklikleri Kaydet' : 'Dersi Ekle'}
          </button>
        </div>
      </div>
    </div>
  );
};

export const ProfilPage: React.FC = () => {
  const {
    isSignedIn,
    localMember,
    memberInitials,
    educationLevel,
    universityDepartment,
    subjects,
    subjectSummaries,
    programItems,
    learningPace,
    setLearningPace,
    prefs,
    setNotificationsEnabled,
    setReminderTime,
    sendReminderPreview,
    saveProgramItem,
    generateAiProgram,
    toggleProgramItem,
    deleteProgramItem,
    updateProfileDetails,
    updateAvatarDataUrl,
    openAuthSheet,
    navigate
  } = useKokiz();

  const [activeTab, setActiveTab] = useState<'status' | 'program'>('status');
  const [showEditProfile, setShowEditProfile] = useState(false);
  const [showNewProgram, setShowNewProgram] = useState(false);
  const [editingProgram, setEditingProgram] = useState<StudyProgramItem | null>(null);
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const handleAvatarSelected = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result === 'string') {
        updateAvatarDataUrl(reader.result);
      }
    };
    reader.readAsDataURL(file);
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
      <input
        ref={fileInputRef}
        type="file"
        accept="image/*"
        style={{ display: 'none' }}
        onChange={handleAvatarSelected}
      />

      {/* Profile Header Card */}
      <div className="kokiz-card" style={{ borderColor: 'color-mix(in srgb, var(--violet) 35%, transparent)' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 16, flexWrap: 'wrap' }}>
          <ProfileAvatarCircle
            avatarUri={localMember?.avatarUri ?? null}
            initials={memberInitials}
            size={76}
            showEditBadge={true}
            onClick={() => fileInputRef.current?.click()}
          />
          <div style={{ flex: 1, minWidth: 190 }}>
            <h1 style={{ fontSize: 19, fontWeight: 700, color: 'var(--ink-primary)' }}>
              {localMember
                ? `${localMember.firstName} ${localMember.lastName}`
                : isSignedIn
                  ? 'Bulut Öğrenme Profilin'
                  : 'Misafir Öğrenci'}
            </h1>
            <div className="font-headline" style={{ fontSize: 12, color: 'var(--cyan-bright)', marginTop: 3 }}>
              {EDUCATION_LEVEL_LABELS[educationLevel]}
              {localMember ? ` • ${localMember.age} yaş` : ''}
              {educationLevel === 'universite' ? ` • ${universityDepartment}` : ''}
            </div>
            {localMember?.schoolName && (
              <div style={{ fontSize: 12, color: 'var(--ink-secondary)', marginTop: 2 }}>
                {localMember.schoolName}
              </div>
            )}
            <div style={{ display: 'flex', gap: 8, marginTop: 10, flexWrap: 'wrap' }}>
              <button
                type="button"
                onClick={() => fileInputRef.current?.click()}
                className="kokiz-btn kokiz-btn-outline kokiz-btn-sm"
              >
                Fotoğraf Seç
              </button>
              {localMember ? (
                <button
                  type="button"
                  onClick={() => setShowEditProfile(true)}
                  className="kokiz-btn kokiz-btn-outline kokiz-btn-sm"
                >
                  Bilgileri Düzenle
                </button>
              ) : (
                <button
                  type="button"
                  onClick={() => openAuthSheet('register')}
                  className="kokiz-btn kokiz-btn-primary kokiz-btn-sm"
                >
                  Ücretsiz Üye Ol
                </button>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* 2-Tab Segmented Control */}
      <div className="kokiz-segmented">
        <button
          type="button"
          onClick={() => setActiveTab('status')}
          className={`kokiz-segmented-btn ${activeTab === 'status' ? 'active' : ''}`}
          data-testid="profil_tab_status"
        >
          Ders Durumu
        </button>
        <button
          type="button"
          onClick={() => setActiveTab('program')}
          className={`kokiz-segmented-btn ${activeTab === 'program' ? 'active' : ''}`}
          data-testid="profil_tab_program"
        >
          Program ({programItems.length})
        </button>
      </div>

      {activeTab === 'status' ? (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          <SubjectPieStatusCard
            subjects={subjects}
            onOpenDerslerim={() => navigate('derslerim')}
            showTouchHint={true}
          />
          {subjectSummaries.map((summary) => (
            <SubjectStatusBarCard key={summary.subject} summary={summary} />
          ))}
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          {/* Pace Selector */}
          <div className="kokiz-card" style={{ padding: 16 }}>
            <div style={{ fontSize: 14, fontWeight: 600, color: 'var(--ink-primary)' }}>
              Öğrenme Hızın
            </div>
            <p style={{ fontSize: 12, color: 'var(--ink-secondary)', marginTop: 4 }}>
              {LEARNING_PACE_META[learningPace].summary}
            </p>
            <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginTop: 10 }}>
              {(['steady', 'balanced', 'intensive'] as LearningPaceMode[]).map((mode) => (
                <button
                  key={mode}
                  type="button"
                  onClick={() => setLearningPace(mode)}
                  className={`kokiz-chip ${learningPace === mode ? 'selected' : ''}`}
                >
                  {LEARNING_PACE_META[mode].label}
                </button>
              ))}
            </div>
          </div>

          {/* Notifications & Reminder */}
          <div className="kokiz-card" style={{ padding: 16 }}>
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 12 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                <Bell size={18} style={{ color: 'var(--cyan-bright)' }} />
                <div>
                  <div style={{ fontSize: 14, fontWeight: 600, color: 'var(--ink-primary)' }}>
                    Bildirimler ve Hatırlatıcı
                  </div>
                  <div style={{ fontSize: 12, color: 'var(--ink-tertiary)' }}>
                    Günlük çalışma saati: {prefs.reminderTime}
                  </div>
                </div>
              </div>
              <KokizSwitch
                checked={prefs.notificationsEnabled}
                onChange={setNotificationsEnabled}
                label="Bildirimleri aç/kapat"
              />
            </div>

            <div className="kokiz-chip-scroll" style={{ marginTop: 12 }}>
              {REMINDER_TIMES.map((time) => (
                <button
                  key={time}
                  type="button"
                  onClick={() => setReminderTime(time)}
                  className={`kokiz-chip ${prefs.reminderTime === time ? 'cyan-selected' : ''}`}
                >
                  <Clock size={13} />
                  <span>{time}</span>
                </button>
              ))}
            </div>

            <button
              type="button"
              onClick={sendReminderPreview}
              className="kokiz-btn kokiz-btn-outline kokiz-btn-sm"
              style={{ width: '100%', marginTop: 12 }}
            >
              Bildirimi Şimdi Test Et
            </button>
          </div>

          {/* Program Action Buttons */}
          <div className="kokiz-grid-2">
            <button
              type="button"
              onClick={() => void generateAiProgram()}
              className="kokiz-btn kokiz-btn-cyan"
            >
              <Sparkles size={17} />
              <span>Asistan Önerisi</span>
            </button>
            <button
              type="button"
              onClick={() => setShowNewProgram(true)}
              className="kokiz-btn kokiz-btn-primary"
            >
              <CalendarPlus size={17} />
              <span>Manuel Ekle</span>
            </button>
          </div>

          {programItems.length === 0 ? (
            <div className="kokiz-card" style={{ textAlign: 'center', padding: 24 }}>
              <p style={{ fontSize: 14, color: 'var(--ink-secondary)' }}>
                Henüz çalışma programın boş. Asistan önerisi alabilir veya kendi ders bloğunu ekleyebilirsin.
              </p>
            </div>
          ) : (
            programItems.map((item) => (
              <StudyProgramRowCard
                key={item.id}
                item={item}
                onToggleCompleted={() => toggleProgramItem(item.id)}
                onEdit={() => setEditingProgram(item)}
                onDelete={() => deleteProgramItem(item.id)}
              />
            ))
          )}
        </div>
      )}

      {showEditProfile && localMember && (
        <EditEducationProfileDialog
          initialAge={localMember.age.toString()}
          initialSchool={localMember.schoolName}
          initialLevel={localMember.educationLevel}
          initialDepartment={universityDepartment}
          onDismiss={() => setShowEditProfile(false)}
          onSave={(age, school, lvl, dept) => {
            updateProfileDetails(age, school, lvl, dept);
            setShowEditProfile(false);
          }}
        />
      )}

      {(showNewProgram || editingProgram) && (
        <StudyProgramEditorDialog
          existing={editingProgram}
          onDismiss={() => {
            setShowNewProgram(false);
            setEditingProgram(null);
          }}
          onSave={(day, time, subject, topic, note) => {
            saveProgramItem(editingProgram?.id ?? null, day, time, subject, topic, note);
            setShowNewProgram(false);
            setEditingProgram(null);
          }}
        />
      )}
    </div>
  );
};

const StudyProgramRowCard: React.FC<{
  item: StudyProgramItem;
  onToggleCompleted: () => void;
  onEdit: () => void;
  onDelete: () => void;
}> = ({ item, onToggleCompleted, onEdit, onDelete }) => {
  const isAi = item.source === 'ai';
  return (
    <div
      className="kokiz-card"
      style={{
        padding: 16,
        borderColor: item.isCompleted
          ? 'color-mix(in srgb, var(--success) 45%, transparent)'
          : 'var(--surface-outline)'
      }}
    >
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 8 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
          <AccentTag
            text={`${item.dayLabel} • ${item.timeSlot}`}
            accentColor="var(--cyan-bright)"
            containerColor="var(--cyan-container)"
          />
          <AccentTag
            text={isAi ? 'ASİSTAN' : 'KİŞİSEL'}
            accentColor={isAi ? 'var(--violet-bright)' : 'var(--amber-bright)'}
            containerColor={isAi ? 'var(--violet-container)' : 'var(--amber-container)'}
          />
        </div>
        <div style={{ display: 'flex', alignItems: 'center' }}>
          <button type="button" className="kokiz-icon-btn" onClick={onEdit} aria-label="Programı düzenle">
            <Edit3 size={17} style={{ color: 'var(--ink-tertiary)' }} />
          </button>
          <button type="button" className="kokiz-icon-btn" onClick={onDelete} aria-label="Program satırını sil">
            <Trash2 size={17} style={{ color: 'var(--ink-tertiary)' }} />
          </button>
        </div>
      </div>

      <button
        type="button"
        onClick={onToggleCompleted}
        style={{
          marginTop: 10,
          width: '100%',
          display: 'flex',
          alignItems: 'flex-start',
          gap: 10,
          border: 'none',
          background: 'transparent',
          padding: 0,
          cursor: 'pointer',
          textAlign: 'left',
          color: 'inherit'
        }}
      >
        <span style={{ color: item.isCompleted ? 'var(--success)' : 'var(--ink-tertiary)', marginTop: 2 }}>
          {item.isCompleted ? <CheckCircle2 size={21} /> : <Circle size={21} />}
        </span>
        <div style={{ flex: 1 }}>
          <div style={{ fontSize: 15, fontWeight: 600, color: 'var(--ink-primary)' }}>
            {item.subject} • {item.topic}
          </div>
          <p style={{ fontSize: 12, color: 'var(--ink-secondary)', marginTop: 4 }}>{item.goalNote}</p>
        </div>
      </button>
    </div>
  );
};

const EditEducationProfileDialog: React.FC<{
  initialAge: string;
  initialSchool: string;
  initialLevel: EducationLevel;
  initialDepartment: string;
  onDismiss: () => void;
  onSave: (age: string, school: string, level: EducationLevel, dept: string) => void;
}> = ({ initialAge, initialSchool, initialLevel, initialDepartment, onDismiss, onSave }) => {
  const [age, setAge] = useState(initialAge);
  const [school, setSchool] = useState(initialSchool);
  const [level, setLevel] = useState<EducationLevel>(initialLevel);
  const [department, setDepartment] = useState(initialDepartment);

  return (
    <div className="kokiz-dialog-backdrop" onClick={onDismiss} role="dialog" aria-modal="true">
      <div className="kokiz-dialog" onClick={(e) => e.stopPropagation()}>
        <h3 style={{ fontSize: 18, fontWeight: 700, color: 'var(--ink-primary)' }}>
          Eğitim Bilgilerini Düzenle
        </h3>
        <div style={{ display: 'flex', flexDirection: 'column', gap: 12, marginTop: 14 }}>
          <input
            className="kokiz-input"
            placeholder="Yaş"
            inputMode="numeric"
            value={age}
            onChange={(e) => setAge(e.target.value.replace(/\D/g, '').slice(0, 2))}
          />
          <input
            className="kokiz-input"
            placeholder="Okul Adı"
            value={school}
            onChange={(e) => setSchool(e.target.value.slice(0, 80))}
          />
          <div style={{ display: 'flex', gap: 8 }}>
            {(['lise', 'universite'] as EducationLevel[]).map((item) => (
              <button
                key={item}
                type="button"
                onClick={() => setLevel(item)}
                className={`kokiz-chip ${level === item ? 'selected' : ''}`}
              >
                {EDUCATION_LEVEL_LABELS[item]}
              </button>
            ))}
          </div>
          {level === 'universite' && (
            <>
              <input
                className="kokiz-input"
                placeholder="Bölüm (Örn: Bilgisayar Mühendisliği)"
                value={department}
                onChange={(e) => setDepartment(e.target.value.slice(0, 80))}
              />
              <div className="kokiz-chip-scroll">
                {UNIVERSITY_DEPARTMENT_PRESETS.map((preset) => (
                  <button
                    key={preset}
                    type="button"
                    onClick={() => setDepartment(preset)}
                    className={`kokiz-chip ${department === preset ? 'cyan-selected' : ''}`}
                  >
                    {preset}
                  </button>
                ))}
              </div>
            </>
          )}
        </div>
        <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end', marginTop: 18 }}>
          <button type="button" onClick={onDismiss} className="kokiz-btn kokiz-btn-ghost">
            Vazgeç
          </button>
          <button
            type="button"
            onClick={() => onSave(age, school, level, department)}
            className="kokiz-btn kokiz-btn-primary"
          >
            Kaydet
          </button>
        </div>
      </div>
    </div>
  );
};

const StudyProgramEditorDialog: React.FC<{
  existing: StudyProgramItem | null;
  onDismiss: () => void;
  onSave: (day: string, time: string, subject: string, topic: string, note: string) => void;
}> = ({ existing, onDismiss, onSave }) => {
  const [day, setDay] = useState(existing?.dayLabel ?? 'Salı');
  const [time, setTime] = useState(existing?.timeSlot ?? '19:30 - 20:15');
  const [subject, setSubject] = useState(existing?.subject ?? 'Matematik');
  const [topic, setTopic] = useState(existing?.topic ?? '');
  const [note, setNote] = useState(existing?.goalNote ?? '');

  return (
    <div className="kokiz-dialog-backdrop" onClick={onDismiss} role="dialog" aria-modal="true">
      <div className="kokiz-dialog" onClick={(e) => e.stopPropagation()}>
        <h3 style={{ fontSize: 18, fontWeight: 700, color: 'var(--ink-primary)' }}>
          {existing ? 'Program Bloğunu Düzenle' : 'Program Bloğu Ekle'}
        </h3>
        <div style={{ display: 'flex', flexDirection: 'column', gap: 10, marginTop: 14 }}>
          <input
            className="kokiz-input"
            placeholder="Gün (ör. Pazartesi)"
            value={day}
            onChange={(e) => setDay(e.target.value.slice(0, 24))}
          />
          <input
            className="kokiz-input"
            placeholder="Saat Aralığı"
            value={time}
            onChange={(e) => setTime(e.target.value.slice(0, 24))}
          />
          <input
            className="kokiz-input"
            placeholder="Ders"
            value={subject}
            onChange={(e) => setSubject(e.target.value.slice(0, 40))}
          />
          <input
            className="kokiz-input"
            placeholder="Konu"
            value={topic}
            onChange={(e) => setTopic(e.target.value.slice(0, 80))}
          />
          <textarea
            className="kokiz-textarea"
            rows={3}
            placeholder="Hedef / Not"
            value={note}
            onChange={(e) => setNote(e.target.value.slice(0, 200))}
          />
        </div>
        <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end', marginTop: 18 }}>
          <button type="button" onClick={onDismiss} className="kokiz-btn kokiz-btn-ghost">
            Vazgeç
          </button>
          <button
            type="button"
            onClick={() => onSave(day, time, subject, topic, note)}
            className="kokiz-btn kokiz-btn-primary"
          >
            Kaydet
          </button>
        </div>
      </div>
    </div>
  );
};
