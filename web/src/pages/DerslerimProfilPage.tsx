import React, { useState } from 'react';
import { BookOpen, CheckSquare, Plus, RotateCcw, Square, Trash2, User } from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import { StudyPieChart } from '../components/KokizChrome';
import { UNIVERSITY_DEPARTMENT_PRESETS } from '../data/seedData';
import { maskEmail } from '../services/security';

const DAYS = ['Pazartesi', 'Salı', 'Çarşamba', 'Perşembe', 'Cuma', 'Cumartesi', 'Pazar'];

export const DerslerimPage: React.FC = () => {
  const { subjects, adjustSubjectHours, resetSubjectHours, addSubject } = useKokiz();
  const [newName, setNewName] = useState('');
  const [newTarget, setNewTarget] = useState(4);

  const handleAdd = (e: React.FormEvent) => {
    e.preventDefault();
    if (!newName.trim()) return;
    addSubject(newName, newTarget);
    setNewName('');
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
      <section className="kokiz-card">
        <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 14 }}>
          <BookOpen size={20} color="var(--violet-bright)" />
          <h1 className="font-display" style={{ fontSize: 24 }}>
            Derslerim & Çalışma Süreleri
          </h1>
        </div>
        <StudyPieChart subjects={subjects} />
      </section>

      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <h2 className="font-display" style={{ fontSize: 18 }}>
          Yeni Ders Ekle
        </h2>
        <form onSubmit={handleAdd} style={{ display: 'flex', flexWrap: 'wrap', gap: 10 }}>
          <input
            type="text"
            className="kokiz-input"
            style={{ flex: 2, minWidth: 180 }}
            value={newName}
            onChange={(e) => setNewName(e.target.value)}
            placeholder="Ders adı (ör. Biyoloji, Algoritmalar)..."
          />
          <input
            type="number"
            min={1}
            max={40}
            className="kokiz-input"
            style={{ width: 130 }}
            value={newTarget}
            onChange={(e) => setNewTarget(Number(e.target.value) || 1)}
            aria-label="Haftalık Hedef Saat"
          />
          <button type="submit" className="kokiz-btn kokiz-btn-primary">
            <Plus size={16} />
            Ders Ekle
          </button>
        </form>
      </section>

      <section className="kokiz-grid-2">
        {subjects.map((sub) => (
          <article key={sub.id} className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8 }}>
              <h3 className="font-display" style={{ fontSize: 18 }}>
                {sub.name}
              </h3>
              <span className="font-mono" style={{ fontSize: 13, color: 'var(--cyan-bright)' }}>
                {sub.studyHours.toFixed(1).replace('.', ',')} / {sub.targetHours} sa
              </span>
            </div>
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
              <button
                type="button"
                className="kokiz-btn kokiz-btn-outline"
                onClick={() => adjustSubjectHours(sub.id, -0.5)}
              >
                -0,5 sa
              </button>
              <button
                type="button"
                className="kokiz-btn kokiz-btn-primary"
                onClick={() => adjustSubjectHours(sub.id, 0.5)}
              >
                +0,5 sa
              </button>
              <button type="button" className="kokiz-btn kokiz-btn-ghost" onClick={() => resetSubjectHours(sub.id)}>
                <RotateCcw size={15} />
                Sıfırla
              </button>
            </div>
          </article>
        ))}
      </section>
    </div>
  );
};

export const ProfilPage: React.FC = () => {
  const {
    cloudUser,
    isSignedIn,
    signInWithGoogle,
    educationLevel,
    setEducationLevel,
    universityDepartment,
    setUniversityDepartment,
    programItems,
    addProgramItem,
    toggleProgramItem,
    deleteProgramItem
  } = useKokiz();

  const [dayLabel, setDayLabel] = useState(DAYS[0]);
  const [timeSlot, setTimeSlot] = useState('19:00 - 20:00');
  const [subject, setSubject] = useState('Matematik');
  const [topic, setTopic] = useState('');
  const [goalNote, setGoalNote] = useState('');

  const handleAddProgram = (e: React.FormEvent) => {
    e.preventDefault();
    if (!topic.trim()) return;
    addProgramItem({
      dayLabel,
      timeSlot: timeSlot.trim() || '19:00 - 20:00',
      subject: subject.trim() || 'Genel',
      topic: topic.trim(),
      goalNote: goalNote.trim() || 'Kavram kontrolü ve tekrar',
      source: 'manual'
    });
    setTopic('');
    setGoalNote('');
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
        <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 12 }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
            <User size={22} color="var(--violet-bright)" />
            <div>
              <h1 className="font-display" style={{ fontSize: 22 }}>
                Profil & Eğitim Düzeyi
              </h1>
              <div style={{ fontSize: 13, color: 'var(--ink-secondary)' }}>
                {isSignedIn
                  ? `Bulut Hesabı: ${maskEmail(cloudUser?.email || 'kullanici@kokiz.app')}`
                  : 'Misafir oturumu (yerel depolama aktif)'}
              </div>
            </div>
          </div>
          {!isSignedIn && (
            <button type="button" className="kokiz-btn kokiz-btn-primary" onClick={signInWithGoogle}>
              Google ile Bağlan
            </button>
          )}
        </div>

        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
          <button
            type="button"
            className={`kokiz-chip ${educationLevel === 'lise' ? 'selected' : ''}`}
            onClick={() => setEducationLevel('lise')}
          >
            Lise (TYT / AYT)
          </button>
          <button
            type="button"
            className={`kokiz-chip ${educationLevel === 'universite' ? 'selected' : ''}`}
            onClick={() => setEducationLevel('universite')}
          >
            Üniversite
          </button>
        </div>

        {educationLevel === 'universite' && (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
            <label htmlFor="uni_dept" style={{ fontSize: 13, fontWeight: 600 }}>
              Üniversite Bölümü:
            </label>
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 6 }}>
              {UNIVERSITY_DEPARTMENT_PRESETS.map((dept) => (
                <button
                  key={dept}
                  type="button"
                  className={`kokiz-chip ${universityDepartment === dept ? 'selected' : ''}`}
                  onClick={() => setUniversityDepartment(dept)}
                >
                  {dept}
                </button>
              ))}
            </div>
            <input
              id="uni_dept"
              type="text"
              className="kokiz-input"
              value={universityDepartment}
              onChange={(e) => setUniversityDepartment(e.target.value)}
              placeholder="Bölümünü yaz..."
            />
          </div>
        )}
      </section>

      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
        <h2 className="font-display" style={{ fontSize: 20 }}>
          Haftalık Çalışma Programı
        </h2>

        <form onSubmit={handleAddProgram} className="kokiz-grid-2">
          <select className="kokiz-select" value={dayLabel} onChange={(e) => setDayLabel(e.target.value)} aria-label="Gün">
            {DAYS.map((d) => (
              <option key={d} value={d}>
                {d}
              </option>
            ))}
          </select>
          <input
            type="text"
            className="kokiz-input"
            value={timeSlot}
            onChange={(e) => setTimeSlot(e.target.value)}
            placeholder="Saat aralığı (örn. 19:00 - 20:00)"
          />
          <input
            type="text"
            className="kokiz-input"
            value={subject}
            onChange={(e) => setSubject(e.target.value)}
            placeholder="Ders adı"
          />
          <input
            type="text"
            className="kokiz-input"
            value={topic}
            onChange={(e) => setTopic(e.target.value)}
            placeholder="Konu başlığı..."
          />
          <input
            type="text"
            className="kokiz-input"
            style={{ gridColumn: '1 / -1' }}
            value={goalNote}
            onChange={(e) => setGoalNote(e.target.value)}
            placeholder="Hedef / onarım notu..."
          />
          <div>
            <button type="submit" className="kokiz-btn kokiz-btn-primary">
              <Plus size={16} />
              Programa Ekle
            </button>
          </div>
        </form>

        <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
          {programItems.map((item) => (
            <div
              key={item.id}
              className="kokiz-card-muted"
              style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 10 }}
            >
              <button
                type="button"
                onClick={() => toggleProgramItem(item.id)}
                style={{
                  display: 'flex',
                  alignItems: 'flex-start',
                  gap: 10,
                  background: 'transparent',
                  border: 'none',
                  color: 'var(--ink-primary)',
                  cursor: 'pointer',
                  textAlign: 'left',
                  flex: 1
                }}
              >
                {item.isCompleted ? <CheckSquare size={20} color="var(--success)" /> : <Square size={20} />}
                <div>
                  <div
                    style={{
                      fontWeight: 600,
                      fontSize: 15,
                      textDecoration: item.isCompleted ? 'line-through' : 'none'
                    }}
                  >
                    {item.dayLabel} ({item.timeSlot}) • {item.subject}: {item.topic}
                  </div>
                  <div style={{ fontSize: 13, color: 'var(--ink-secondary)' }}>{item.goalNote}</div>
                </div>
              </button>
              <button
                type="button"
                className="kokiz-btn kokiz-btn-ghost"
                onClick={() => deleteProgramItem(item.id)}
                aria-label="Program Öğesini Sil"
              >
                <Trash2 size={16} color="var(--danger)" />
              </button>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
};
