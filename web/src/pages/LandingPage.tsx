import React from 'react';
import {
  ArrowRight,
  BookOpen,
  Box,
  Brain,
  FlaskConical,
  Layers,
  ListChecks,
  MessageSquare,
  ShieldCheck
} from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import { StudyPieChart } from '../components/KokizChrome';
import { KokizDestination } from '../types/kokiz';

interface ModuleCardSpec {
  dest: KokizDestination;
  title: string;
  badge: string;
  description: string;
  accentBg: string;
  accentFg: string;
  icon: React.ReactNode;
}

const CORE_MODULES: ModuleCardSpec[] = [
  {
    dest: 'akis',
    title: 'Akış & Hızlı Tarama',
    badge: 'Teşhis Turu',
    description:
      'Konu bazlı sürekli soru akışı ve 10 soruluk Hızlı Tarama Denemesi ile hatalarının arkasındaki kavram yanılgısını anında adlandır.',
    accentBg: 'var(--violet-container)',
    accentFg: 'var(--violet-bright)',
    icon: <Layers size={20} />
  },
  {
    dest: 'kokiz_lab',
    title: 'kökiz Lab',
    badge: 'Derin Analiz',
    description:
      'Beni İkna Et, Nerede Koptun ve Düşünce Otopsisi modlarıyla akıl yürütmendeki kırılma anını ve bilişsel tetikleyiciyi keşfet.',
    accentBg: 'var(--cyan-container)',
    accentFg: 'var(--cyan-bright)',
    icon: <FlaskConical size={20} />
  },
  {
    dest: 'sahne_3d',
    title: '3D Lab',
    badge: 'Etkileşimli Sahne',
    description:
      'Fizik kuvvet vektörlerini, eğik düzlemi ve matematik yüzeylerini döndürülebilir 3 boyutlu sahnede parametre değiştirerek incele.',
    accentBg: 'var(--amber-container)',
    accentFg: 'var(--amber-bright)',
    icon: <Box size={20} />
  },
  {
    dest: 'fetih',
    title: 'Sinaptik',
    badge: '30 sn Beyin Ağı',
    description:
      '30 saniyelik sürede Lise veya Üniversite düzeyinde 3 alandan soruları çözerek sinaptik ağını büyüt ve sıralamada yüksel.',
    accentBg: 'var(--success-container)',
    accentFg: 'var(--success)',
    icon: <Brain size={20} />
  },
  {
    dest: 'kokiz_sohbet',
    title: 'kökiz Sohbet',
    badge: 'Sokratik Koç',
    description:
      'Doğrudan cevabı ezberletmeden doğru soruyu sorduran Sokratik Koç, Hızlı Kontrol ve Türev & Fizik Uzmanı ile çalış.',
    accentBg: 'var(--violet-container)',
    accentFg: 'var(--violet-bright)',
    icon: <MessageSquare size={20} />
  },
  {
    dest: 'eksiklerim',
    title: 'Eksiklerim',
    badge: 'Onarım Defteri',
    description:
      'Tespit edilen kavram yanılgılarını önceliklendir, kişisel notlarını ekle, YouTube aramaları ve Lab oturumuyla onar.',
    accentBg: 'var(--danger-container)',
    accentFg: 'var(--danger)',
    icon: <ListChecks size={20} />
  }
];

export const LandingPage: React.FC = () => {
  const {
    navigate,
    subjects,
    gaps,
    labSessions,
    isSignedIn,
    signInWithGoogle,
    educationLevel,
    prefs
  } = useKokiz();

  const activeGaps = gaps.filter((g) => g.status === 'active').length;
  const repairedGaps = gaps.filter((g) => g.status === 'repaired').length;
  const totalHours = subjects.reduce((sum, s) => sum + s.studyHours, 0);

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 24 }}>
      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
        <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 12 }}>
          <span className="kokiz-tag" style={{ background: 'var(--violet-container)', color: 'var(--violet-bright)' }}>
            kökiz Web Stüdyosu • {educationLevel === 'lise' ? 'Lise Düzeyi' : 'Üniversite Düzeyi'}
          </span>
          <span
            className="kokiz-tag"
            style={{
              background: prefs.kvkkConsent ? 'var(--success-container)' : 'var(--amber-container)',
              color: prefs.kvkkConsent ? 'var(--success)' : 'var(--amber-bright)'
            }}
          >
            <ShieldCheck size={14} />
            {prefs.kvkkConsent ? 'KVKK Anonim İşleme Açık' : 'KVKK Onayı Kapalı'}
          </span>
        </div>

        <h1 className="font-display" style={{ fontSize: 30, lineHeight: 1.2 }}>
          Yanlışı sadece işaretleme; kökündeki kavram yanılgısını adlandır ve onar.
        </h1>
        <p style={{ color: 'var(--ink-secondary)', fontSize: 15, lineHeight: 1.6, margin: 0, maxWidth: 760 }}>
          kökiz, yanlış yanıtlarının ardındaki düşünme kırılmasını tespit eden, adlandıran ve 3D fizik-matematik
          sahneleriyle kalıcı kavrayış kuran öğrenme alanıdır. Android uygulamanla aynı Firebase Authentication ve
          Cloud Firestore veritabanını paylaşır.
        </p>

        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 12 }}>
          <button type="button" className="kokiz-btn kokiz-btn-primary" onClick={() => navigate('akis')}>
            Teşhis Akışını Başlat
            <ArrowRight size={16} />
          </button>
          <button type="button" className="kokiz-btn kokiz-btn-outline" onClick={() => navigate('kokiz_lab')}>
            kökiz Lab'a Gir
          </button>
          {!isSignedIn && (
            <button type="button" className="kokiz-btn kokiz-btn-cyan" onClick={signInWithGoogle}>
              Google ile Senkronize Et
            </button>
          )}
        </div>
      </section>

      <section className="kokiz-grid-3">
        <div className="kokiz-card-muted">
          <div style={{ fontSize: 12, color: 'var(--ink-tertiary)' }}>Aktif Kavram Yanılgısı</div>
          <div className="font-display" style={{ fontSize: 28, fontWeight: 800, marginTop: 6, color: 'var(--amber-bright)' }}>
            {activeGaps}
          </div>
          <div style={{ fontSize: 13, color: 'var(--ink-secondary)', marginTop: 4 }}>
            Onarılan yanılgı sayısı: {repairedGaps}
          </div>
        </div>
        <div className="kokiz-card-muted">
          <div style={{ fontSize: 12, color: 'var(--ink-tertiary)' }}>Kaydedilen Çalışma</div>
          <div className="font-display" style={{ fontSize: 28, fontWeight: 800, marginTop: 6, color: 'var(--violet-bright)' }}>
            {totalHours.toFixed(1).replace('.', ',')} sa
          </div>
          <div style={{ fontSize: 13, color: 'var(--ink-secondary)', marginTop: 4 }}>
            Takip edilen ders: {subjects.length}
          </div>
        </div>
        <div className="kokiz-card-muted">
          <div style={{ fontSize: 12, color: 'var(--ink-tertiary)' }}>Lab Oturumları</div>
          <div className="font-display" style={{ fontSize: 28, fontWeight: 800, marginTop: 6, color: 'var(--cyan-bright)' }}>
            {labSessions.length}
          </div>
          <div style={{ fontSize: 13, color: 'var(--ink-secondary)', marginTop: 4 }}>
            Son teşhis kayıtları bulutla uyumlu
          </div>
        </div>
      </section>

      <section className="kokiz-card">
        <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 12, marginBottom: 16 }}>
          <div>
            <h2 className="font-display" style={{ fontSize: 20 }}>
              Ders Çalışma Dağılımı
            </h2>
            <p style={{ margin: '4px 0 0', fontSize: 13, color: 'var(--ink-tertiary)' }}>
              Akış, Lab ve Sinaptik oturumların tamamladıkça ilgili dersin saati otomatik artar.
            </p>
          </div>
          <button type="button" className="kokiz-btn kokiz-btn-outline" onClick={() => navigate('derslerim')}>
            <BookOpen size={16} />
            Derslerimi Düzenle
          </button>
        </div>
        <StudyPieChart subjects={subjects} />
      </section>

      <section style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <h2 className="font-display" style={{ fontSize: 20 }}>
          Öğrenme Modülleri
        </h2>
        <div className="kokiz-grid-2">
          {CORE_MODULES.map((mod) => (
            <article key={mod.dest} className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 10 }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                  <div
                    style={{
                      width: 40,
                      height: 40,
                      borderRadius: 12,
                      background: mod.accentBg,
                      color: mod.accentFg,
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center'
                    }}
                  >
                    {mod.icon}
                  </div>
                  <h3 className="font-display" style={{ fontSize: 18 }}>
                    {mod.title}
                  </h3>
                </div>
                <span className="kokiz-tag" style={{ background: mod.accentBg, color: mod.accentFg }}>
                  {mod.badge}
                </span>
              </div>
              <p style={{ margin: 0, fontSize: 14, color: 'var(--ink-secondary)', lineHeight: 1.55, flex: 1 }}>
                {mod.description}
              </p>
              <div>
                <button
                  type="button"
                  className="kokiz-btn kokiz-btn-outline"
                  onClick={() => navigate(mod.dest)}
                >
                  Modülü Aç
                  <ArrowRight size={15} />
                </button>
              </div>
            </article>
          ))}
        </div>
      </section>
    </div>
  );
};
