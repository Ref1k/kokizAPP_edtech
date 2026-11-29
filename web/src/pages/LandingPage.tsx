import React, { useState } from 'react';
import {
  Activity,
  ArrowRight,
  Box,
  ChevronDown,
  ChevronUp,
  FlaskConical,
  MessageSquare,
  Target,
  Zap
} from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import { FAQ_ITEMS } from '../data/seedData';
import { KokizWordmarkImg } from '../components/KokizChrome';
import { LegalSecurityCenterCard } from '../components/LegalSecurity';
import { SubjectPieStatusCard } from '../components/SubjectStatus';
import figureArt from '../assets/kokiz_figure_art.jpg';
import vortexArt from '../assets/kokiz_vortex_art.jpg';

const SectionHeading: React.FC<{ eyebrow: string; title: string; rightMeta?: string }> = ({
  eyebrow,
  title,
  rightMeta
}) => (
  <div
    style={{
      width: '100%',
      display: 'flex',
      alignItems: 'flex-end',
      justifyContent: 'space-between',
      gap: 12,
      flexWrap: 'wrap',
      paddingBottom: 10,
      borderBottom: '1px solid var(--surface-outline-subtle)'
    }}
  >
    <div>
      <div className="kokiz-eyebrow" style={{ color: 'var(--violet-bright)' }}>
        {eyebrow}
      </div>
      <h2
        className="font-headline"
        style={{ fontSize: 22, lineHeight: '28px', fontWeight: 700, color: 'var(--ink-primary)', marginTop: 4 }}
      >
        {title}
      </h2>
    </div>
    {rightMeta && (
      <span className="font-mono" style={{ fontSize: 11.5, color: 'var(--ink-tertiary)' }}>
        {rightMeta}
      </span>
    )}
  </div>
);

const STUDIO_ROWS = [
  {
    code: '1',
    hasBrandPrefix: false,
    title: 'Akış',
    tag: 'TEŞHİS',
    description:
      'Seçtiğin cevabın ardındaki düşünme izini yakala, kök yanılgını net bir isimle tanı ve hedefli ipucuyla pekiştir.',
    icon: <Activity size={19} />,
    accentColor: 'var(--violet-bright)',
    containerColor: 'var(--violet-container)',
    testId: 'feature_card_akis',
    dest: 'akis' as const
  },
  {
    code: '2',
    hasBrandPrefix: true,
    title: 'Lab',
    tag: 'DERİN ANALİZ',
    description:
      'Beni İkna Et, Nerede Koptun ve Düşünce Otopsisi ile akıl yürütmendeki tam kırılma noktasını keşfet.',
    icon: <FlaskConical size={19} />,
    accentColor: 'var(--cyan-bright)',
    containerColor: 'var(--cyan-container)',
    testId: 'feature_card_lab',
    dest: 'kokiz_lab' as const
  },
  {
    code: '3',
    hasBrandPrefix: false,
    title: 'Sinaptik',
    tag: 'PEKİŞTİRME',
    description:
      'Kademene ve seçtiğin 3 alana göre sonsuz soruda sinaptik beyin ağını büyüt, 3 canla başla ve her 5 soruda +1 can kazan.',
    icon: <Zap size={19} />,
    accentColor: 'var(--amber-bright)',
    containerColor: 'var(--amber-container)',
    testId: 'feature_card_fetih',
    dest: 'fetih' as const
  },
  {
    code: '4',
    hasBrandPrefix: false,
    title: '3D Lab',
    tag: 'GÖRSEL MODEL',
    description: 'İstediğin herhangi bir konuyu, akışı veya fizik sistemini 3B sahnede incele.',
    icon: <Box size={19} />,
    accentColor: 'var(--cyan-bright)',
    containerColor: 'var(--cyan-container)',
    testId: 'feature_card_3d',
    dest: 'sahne_3d' as const
  },
  {
    code: '5',
    hasBrandPrefix: true,
    title: 'Sohbet',
    tag: 'SOKRATİK KOÇ',
    description: 'Çok turlu Gemini Sokratik koçla anlık kavram sohbeti ve programa eklenebilir notlar.',
    icon: <MessageSquare size={19} />,
    accentColor: 'var(--violet-bright)',
    containerColor: 'var(--violet-container)',
    testId: 'feature_card_sohbet',
    dest: 'kokiz_sohbet' as const
  },
  {
    code: '6',
    hasBrandPrefix: false,
    title: 'Eksiklerim ve Notlar',
    tag: 'ONARIM TAKİBİ',
    description: 'Ders bazlı eksik başlıklar, YouTube konu anlatım bağlantıları ve kalıcı kişisel notların.',
    icon: <Target size={19} />,
    accentColor: 'var(--amber-bright)',
    containerColor: 'var(--amber-container)',
    testId: 'feature_card_eksiklerim',
    dest: 'eksiklerim' as const
  }
];

export const LandingPage: React.FC = () => {
  const {
    isSignedIn,
    subjects,
    prefs,
    setKvkkConsent,
    openLegalDoc,
    navigate
  } = useKokiz();

  const [expandedFaqId, setExpandedFaqId] = useState<string | null>(FAQ_ITEMS[0]?.id ?? null);

  if (isSignedIn) {
    return (
      <div
        style={{
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          justifyContent: 'center',
          minHeight: 'calc(100vh - 140px)',
          width: '100%'
        }}
      >
        <div style={{ width: '100%', maxWidth: 680 }}>
          <SubjectPieStatusCard
            subjects={subjects}
            onOpenDerslerim={() => navigate('derslerim')}
            showTouchHint={true}
          />
        </div>
      </div>
    );
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', width: '100%' }}>
      {/* Two-Column Balanced Hero Showcase over 2web.jpg (vortexArt) + Dark Balance Scrim */}
      <div
        className="kokiz-art-banner"
        style={{
          width: '100%',
          padding: '32px 28px',
          borderColor: 'color-mix(in srgb, var(--violet) 32%, transparent)'
        }}
      >
        <img
          src={vortexArt}
          alt=""
          aria-hidden="true"
          className="kokiz-art-banner-img"
          style={{ opacity: 0.6 }}
        />
        <div
          className="kokiz-art-banner-scrim"
          style={{
            background:
              'linear-gradient(115deg, rgba(6,6,14,0.86) 0%, rgba(7,7,14,0.72) 50%, rgba(8,8,14,0.92) 100%)'
          }}
        />

        <div className="kokiz-art-banner-body kokiz-hero-split">
          {/* Left Column: Brand PNG Wordmark + Technical Uppercase Sub-label (skills.sh style) */}
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'flex-start', gap: 10 }}>
            <KokizWordmarkImg height={74} testId="hero_title_kokiz" />
            <div className="kokiz-eyebrow" style={{ color: '#A6A8BA', letterSpacing: '0.16em' }}>
              Bilişsel Kavram ve Yanılgı Laboratuvarı
            </div>
            <p
              className="font-headline"
              style={{
                fontSize: 17,
                lineHeight: '24px',
                fontWeight: 600,
                color: '#F1F5F9',
                marginTop: 2
              }}
            >
              Yanılgıyı teşhis et, adlandır ve kalıcı olarak onar.
            </p>
          </div>

          {/* Right Column: Concise Summary + Primary Actions */}
          <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
            <p
              style={{
                fontSize: 14.5,
                lineHeight: '22px',
                color: '#D7D8E5'
              }}
            >
              kökiz, yanlış cevabın yalnızca sonucuna değil, ardındaki düşünme kırılmasına odaklanan
              kişisel öğrenme rehberidir. Hatanı somut karşı örneklerle açıklar ve sana özel adımlarla
              onarır.
            </p>

            <button
              type="button"
              onClick={() => navigate('akis')}
              className="kokiz-btn kokiz-btn-primary kokiz-btn-lg"
              style={{ width: '100%', height: 50, marginTop: 4 }}
              data-testid="hero_cta_basla"
            >
              <span>Hadi Başlayalım</span>
              <ArrowRight size={20} />
            </button>

            <button
              type="button"
              onClick={() => navigate('profil')}
              className="kokiz-btn kokiz-btn-outline"
              style={{
                width: '100%',
                minHeight: 48,
                borderRadius: 8,
                background: 'rgba(8, 8, 12, 0.78)',
                borderColor: 'rgba(255, 255, 255, 0.16)',
                color: '#E6E7F2'
              }}
              data-testid="hero_cta_profil"
            >
              Profilim, Ders Durumu ve Çalışma Programı
            </button>
          </div>
        </div>
      </div>

      <div style={{ height: 32 }} />

      {/* Pie Chart Study Distribution */}
      <div style={{ width: '100%' }}>
        <SectionHeading
          eyebrow="Status Bar • Çalışma Saatleri"
          title="Ders Bazlı Durumun"
          rightMeta={`${subjects.length} AKTİF DERS`}
        />
        <div style={{ height: 14 }} />
        <SubjectPieStatusCard
          subjects={subjects}
          onOpenDerslerim={() => navigate('derslerim')}
          showTouchHint={true}
        />
      </div>

      <div style={{ height: 32 }} />

      {/* 1web.jpg (figureArt) Geometric Showcase Banner */}
      <button
        type="button"
        onClick={() => navigate('kokiz_lab')}
        className="kokiz-art-banner kokiz-clickable-card"
        style={{
          width: '100%',
          height: 158,
          padding: '20px 24px',
          display: 'flex',
          alignItems: 'flex-end',
          borderColor: 'color-mix(in srgb, var(--cyan) 32%, transparent)'
        }}
      >
        <img
          src={figureArt}
          alt="kökiz Lab düşünce analizi görseli"
          className="kokiz-art-banner-img"
          style={{ objectPosition: 'center 28%', opacity: 0.78 }}
        />
        <div className="kokiz-art-banner-scrim" />
        <div
          className="kokiz-art-banner-body"
          style={{ width: '100%', display: 'flex', alignItems: 'flex-end', justifyContent: 'space-between', gap: 12 }}
        >
          <div>
            <div className="kokiz-eyebrow" style={{ color: '#7DD3FC' }}>
              Derin Zihin Haritası
            </div>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap', marginTop: 6 }}>
              <KokizWordmarkImg height={22} />
              <span
                className="font-headline"
                style={{ fontSize: 19, fontWeight: 700, color: '#F8FAFC' }}
              >
                Lab ile Akıl Yürütmeni Çözümle
              </span>
            </div>
          </div>
          <ArrowRight size={20} style={{ color: '#7DD3FC', flexShrink: 0 }} />
        </div>
      </button>

      <div style={{ height: 36 }} />

      {/* Learning Studio: skills.sh-inspired Hairline-Divided Registry Table */}
      <div style={{ width: '100%' }}>
        <SectionHeading
          eyebrow="Öğrenme Stüdyosu"
          title="Teşhis, Derin Analiz ve Pekiştirme"
          rightMeta="6 MODÜL"
        />
        <div style={{ height: 14 }} />

        <div className="kokiz-row-table">
          <div className="kokiz-row-header kokiz-studio-row-grid">
            <span>#</span>
            <span>MODÜL</span>
            <span>AÇIKLAMA</span>
            <span style={{ justifySelf: 'end' }}>ERİŞİM</span>
          </div>
          {STUDIO_ROWS.map((row) => (
            <button
              key={row.testId}
              type="button"
              onClick={() => navigate(row.dest)}
              className="kokiz-row-item kokiz-studio-row-grid"
              data-testid={row.testId}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <span className="font-mono" style={{ fontSize: 12, color: 'var(--ink-tertiary)', minWidth: 14 }}>
                  {row.code}
                </span>
                <span
                  style={{
                    width: 32,
                    height: 32,
                    borderRadius: 8,
                    background: row.containerColor,
                    color: row.accentColor,
                    display: 'inline-flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    flexShrink: 0
                  }}
                >
                  {row.icon}
                </span>
              </div>

              <div style={{ minWidth: 0 }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: 6, flexWrap: 'wrap' }}>
                  {row.hasBrandPrefix && <KokizWordmarkImg height={17} />}
                  <span className="font-headline" style={{ fontSize: 15.5, fontWeight: 700, color: 'var(--ink-primary)' }}>
                    {row.title}
                  </span>
                </div>
                <div className="kokiz-eyebrow" style={{ fontSize: 10, color: row.accentColor, marginTop: 2 }}>
                  {row.tag}
                </div>
              </div>

              <p style={{ fontSize: 13.5, lineHeight: '20px', color: 'var(--ink-secondary)', margin: 0 }}>
                {row.description}
              </p>

              <div
                className="font-mono"
                style={{
                  display: 'inline-flex',
                  alignItems: 'center',
                  gap: 6,
                  fontSize: 12,
                  fontWeight: 600,
                  color: row.accentColor,
                  justifySelf: 'end'
                }}
              >
                <span>AÇ</span>
                <ArrowRight size={15} />
              </div>
            </button>
          ))}
        </div>
      </div>

      <div style={{ height: 36 }} />

      {/* FAQ Section: Hairline-Divided Rows */}
      <div style={{ width: '100%' }}>
        <SectionHeading
          eyebrow="Merak Edilenler"
          title="Sık Sorulan Sorular"
          rightMeta={`${FAQ_ITEMS.length} BAŞLIK`}
        />
        <div style={{ height: 14 }} />
        <div className="kokiz-row-table">
          {FAQ_ITEMS.map((faq, idx) => {
            const expanded = expandedFaqId === faq.id;
            const num = String(idx + 1).padStart(2, '0');
            return (
              <button
                key={faq.id}
                type="button"
                onClick={() => setExpandedFaqId(expanded ? null : faq.id)}
                className="kokiz-row-item"
              >
                <div
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    gap: 12
                  }}
                >
                  <div style={{ display: 'flex', alignItems: 'center', gap: 12, minWidth: 0 }}>
                    <span className="font-mono" style={{ fontSize: 11.5, color: 'var(--violet-bright)', flexShrink: 0 }}>
                      {num}
                    </span>
                    <span
                      className="font-headline"
                      style={{ fontSize: 14.5, fontWeight: 600, color: 'var(--ink-primary)' }}
                    >
                      {faq.question}
                    </span>
                  </div>
                  <span style={{ color: 'var(--violet-bright)', flexShrink: 0 }}>
                    {expanded ? <ChevronUp size={18} /> : <ChevronDown size={18} />}
                  </span>
                </div>
                {expanded && (
                  <p
                    style={{
                      marginTop: 10,
                      paddingLeft: 28,
                      fontSize: 13.5,
                      lineHeight: '21px',
                      color: 'var(--ink-secondary)'
                    }}
                  >
                    {faq.answer}
                  </p>
                )}
              </button>
            );
          })}
        </div>
      </div>

      <div style={{ height: 36 }} />

      {/* Legal & Security Footer */}
      <div style={{ width: '100%' }}>
        <SectionHeading
          eyebrow="Yayın ve Veri Koruma Standartları"
          title="Yasal ve Güvenlik Merkezi"
        />
        <div style={{ height: 14 }} />
        <LegalSecurityCenterCard
          kvkkConsent={prefs.kvkkConsent}
          analyticsCookiesEnabled={prefs.analyticsCookiesEnabled}
          onToggleKvkkConsent={setKvkkConsent}
          onOpenDocument={openLegalDoc}
        />
      </div>
    </div>
  );
};
