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
import { LegalSecurityCenterCard } from '../components/LegalSecurity';
import { SubjectPieStatusCard } from '../components/SubjectStatus';
import figureArt from '../assets/kokiz_figure_art.jpg';
import vortexArt from '../assets/kokiz_vortex_art.jpg';

const SectionHeading: React.FC<{ eyebrow: string; title: string }> = ({ eyebrow, title }) => (
  <div style={{ width: '100%' }}>
    <div className="font-headline" style={{ fontSize: 12, fontWeight: 600, color: 'var(--violet-bright)' }}>
      {eyebrow}
    </div>
    <h2 style={{ fontSize: 22, lineHeight: '29px', fontWeight: 700, color: 'var(--ink-primary)', marginTop: 4 }}>
      {title}
    </h2>
  </div>
);

const FeatureToolCard: React.FC<{
  title: string;
  tag: string;
  description: string;
  icon: React.ReactNode;
  accentColor: string;
  containerColor: string;
  testId: string;
  onClick: () => void;
}> = ({ title, tag, description, icon, accentColor, containerColor, testId, onClick }) => (
  <button
    type="button"
    onClick={onClick}
    className="kokiz-card kokiz-clickable-card"
    style={{
      borderColor: `color-mix(in srgb, ${accentColor} 24%, transparent)`,
      display: 'flex',
      alignItems: 'flex-start',
      gap: 16
    }}
    data-testid={testId}
  >
    <div
      style={{
        width: 48,
        height: 48,
        borderRadius: 15,
        background: containerColor,
        border: `1px solid color-mix(in srgb, ${accentColor} 35%, transparent)`,
        color: accentColor,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        flexShrink: 0
      }}
    >
      {icon}
    </div>
    <div style={{ flex: 1, minWidth: 0 }}>
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          gap: 8,
          flexWrap: 'wrap'
        }}
      >
        <span className="font-headline" style={{ fontSize: 18, fontWeight: 600, color: 'var(--ink-primary)' }}>
          {title}
        </span>
        <span className="font-headline" style={{ fontSize: 12, fontWeight: 600, color: accentColor }}>
          {tag}
        </span>
      </div>
      <p style={{ fontSize: 14, lineHeight: '21px', color: 'var(--ink-secondary)', marginTop: 8 }}>
        {description}
      </p>
      <div
        className="font-headline"
        style={{
          display: 'inline-flex',
          alignItems: 'center',
          gap: 5,
          marginTop: 12,
          fontSize: 14,
          fontWeight: 600,
          color: accentColor
        }}
      >
        <span>Aracı aç</span>
        <ArrowRight size={16} />
      </div>
    </div>
  </button>
);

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
        <div style={{ width: '100%' }}>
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
      {/* Layered Hero Showcase — direct, modern web experience with zero auth gate */}
      <div
        className="kokiz-art-banner"
        style={{
          width: '100%',
          padding: '32px 24px 26px',
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          borderColor: 'color-mix(in srgb, var(--violet) 32%, transparent)'
        }}
      >
        <img
          src={vortexArt}
          alt=""
          aria-hidden="true"
          className="kokiz-art-banner-img"
          style={{ opacity: 0.65 }}
        />
        <div
          className="kokiz-art-banner-scrim"
          style={{
            background:
              'linear-gradient(180deg, rgba(6,6,14,0.36) 0%, rgba(7,7,14,0.74) 52%, rgba(8,8,14,0.94) 100%)'
          }}
        />

        <div
          className="kokiz-art-banner-body"
          style={{
            width: '100%',
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center'
          }}
        >
          <h1
            className="font-wordmark"
            style={{
              fontSize: 56,
              lineHeight: '62px',
              fontWeight: 600,
              letterSpacing: '-1.2px',
              color: '#F8FAFC',
              textAlign: 'center',
              textShadow: '0 4px 20px rgba(0, 0, 0, 0.7)'
            }}
            data-testid="hero_title_kokiz"
          >
            kökiz
          </h1>

          <p
            style={{
              marginTop: 14,
              fontSize: 15,
              lineHeight: '24px',
              color: '#D7D8E5',
              textAlign: 'center',
              padding: '0 6px'
            }}
          >
            kökiz, yanlış cevabın yalnızca sonucuna değil, ardındaki düşünme kırılmasına odaklanan
            kişisel öğrenme rehberidir. Kavram yanılgını adlandırır, somut karşı örneklerle açıklar ve
            sana özel adımlarla kalıcı biçimde onarır.
          </p>

          <button
            type="button"
            onClick={() => navigate('akis')}
            className="kokiz-btn kokiz-btn-primary kokiz-btn-lg"
            style={{ width: '100%', height: 56, marginTop: 24 }}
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
              marginTop: 10,
              minHeight: 48,
              borderRadius: 16,
              background: 'rgba(12, 12, 18, 0.72)',
              borderColor: 'rgba(255, 255, 255, 0.16)',
              color: '#E6E7F2'
            }}
            data-testid="hero_cta_profil"
          >
            Profilim, Ders Durumu ve Çalışma Programı
          </button>
        </div>
      </div>

      <div style={{ height: 32 }} />

      <div style={{ width: '100%' }}>
        <SectionHeading eyebrow="Status Bar • Çalışma Saatleri" title="Ders Bazlı Durumun" />
        <div style={{ height: 14 }} />
        <SubjectPieStatusCard
          subjects={subjects}
          onOpenDerslerim={() => navigate('derslerim')}
          showTouchHint={true}
        />
      </div>

      <div style={{ height: 36 }} />

      {/* Geometric illustration showcase linking into kökiz Lab */}
      <button
        type="button"
        onClick={() => navigate('kokiz_lab')}
        className="kokiz-art-banner kokiz-clickable-card"
        style={{
          width: '100%',
          height: 158,
          padding: '20px 22px',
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
            <div className="font-headline" style={{ fontSize: 12, fontWeight: 600, color: '#7DD3FC' }}>
              Derin Zihin Haritası
            </div>
            <div className="font-headline" style={{ fontSize: 20, fontWeight: 700, color: '#F8FAFC', marginTop: 2 }}>
              kökiz Lab ile Akıl Yürütmeni Çözümle
            </div>
          </div>
          <ArrowRight size={20} style={{ color: '#7DD3FC', flexShrink: 0 }} />
        </div>
      </button>

      <div style={{ height: 36 }} />

      {/* Learning Studio */}
      <div style={{ width: '100%' }}>
        <SectionHeading
          eyebrow="Öğrenme Stüdyosu"
          title="Teşhis, Derin Analiz ve Pekiştirme"
        />
        <div style={{ height: 18 }} />

        <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          <FeatureToolCard
            title="Akış"
            tag="1. Teşhis"
            description="Seçtiğin cevabın ardındaki düşünme izini yakala, kök yanılgını net bir isimle tanı ve hedefli ipucuyla pekiştir."
            icon={<Activity size={24} />}
            accentColor="var(--violet-bright)"
            containerColor="var(--violet-container)"
            testId="feature_card_akis"
            onClick={() => navigate('akis')}
          />

          <FeatureToolCard
            title="kökiz Lab"
            tag="2. Derin Analiz"
            description="Beni İkna Et, Nerede Koptun ve Düşünce Otopsisi ile akıl yürütmendeki tam kırılma noktasını keşfet."
            icon={<FlaskConical size={24} />}
            accentColor="var(--cyan-bright)"
            containerColor="var(--cyan-container)"
            testId="feature_card_lab"
            onClick={() => navigate('kokiz_lab')}
          />

          <FeatureToolCard
            title="Sinaptik"
            tag="3. Pekiştirme"
            description="Kademene ve seçtiğin 3 alana göre sonsuz soruda sinaptik beyin ağını büyüt, 3 canla başla ve her 5 soruda +1 can kazan."
            icon={<Zap size={24} />}
            accentColor="var(--amber-bright)"
            containerColor="var(--amber-container)"
            testId="feature_card_fetih"
            onClick={() => navigate('fetih')}
          />

          <div className="kokiz-grid-2 kokiz-grid-2-collapse" style={{ gap: 14 }}>
            <button
              type="button"
              onClick={() => navigate('sahne_3d')}
              className="kokiz-card kokiz-clickable-card"
              style={{
                padding: 18,
                borderColor: 'color-mix(in srgb, var(--cyan) 28%, transparent)'
              }}
              data-testid="feature_card_3d"
            >
              <div
                style={{
                  width: 40,
                  height: 40,
                  borderRadius: 12,
                  background: 'var(--cyan-container)',
                  color: 'var(--cyan-bright)',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center'
                }}
              >
                <Box size={21} />
              </div>
              <div style={{ fontSize: 15, fontWeight: 600, color: 'var(--ink-primary)', marginTop: 12 }}>
                3D Lab
              </div>
              <p style={{ fontSize: 12, lineHeight: '18px', color: 'var(--ink-secondary)', marginTop: 5 }}>
                İstediğin herhangi bir konuyu, akışı veya fizik sistemini 3B sahnede incele.
              </p>
            </button>

            <button
              type="button"
              onClick={() => navigate('kokiz_sohbet')}
              className="kokiz-card kokiz-clickable-card"
              style={{
                padding: 18,
                borderColor: 'color-mix(in srgb, var(--violet) 28%, transparent)'
              }}
              data-testid="feature_card_sohbet"
            >
              <div
                style={{
                  width: 40,
                  height: 40,
                  borderRadius: 12,
                  background: 'var(--violet-container)',
                  color: 'var(--violet-bright)',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center'
                }}
              >
                <MessageSquare size={21} />
              </div>
              <div style={{ fontSize: 15, fontWeight: 600, color: 'var(--ink-primary)', marginTop: 12 }}>
                kökiz Sohbet
              </div>
              <p style={{ fontSize: 12, lineHeight: '18px', color: 'var(--ink-secondary)', marginTop: 5 }}>
                Çok turlu Gemini Sokratik koçla anlık kavram sohbeti.
              </p>
            </button>
          </div>

          <button
            type="button"
            onClick={() => navigate('eksiklerim')}
            className="kokiz-card kokiz-clickable-card"
            style={{
              padding: 18,
              borderColor: 'color-mix(in srgb, var(--amber) 26%, transparent)',
              display: 'flex',
              alignItems: 'center',
              gap: 14
            }}
            data-testid="feature_card_eksiklerim"
          >
            <div
              style={{
                width: 44,
                height: 44,
                borderRadius: 14,
                background: 'var(--amber-container)',
                color: 'var(--amber-bright)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                flexShrink: 0
              }}
            >
              <Target size={22} />
            </div>
            <div style={{ flex: 1, minWidth: 0 }}>
              <div style={{ fontSize: 15, fontWeight: 600, color: 'var(--ink-primary)' }}>
                Eksiklerim ve Kişisel Notlar
              </div>
              <p style={{ fontSize: 12, lineHeight: '18px', color: 'var(--ink-secondary)', marginTop: 3 }}>
                Ders bazlı eksik başlıklar, YouTube konu anlatım bağlantıları ve kalıcı notların.
              </p>
            </div>
            <ArrowRight size={18} style={{ color: 'var(--amber-bright)', flexShrink: 0 }} />
          </button>
        </div>
      </div>

      <div style={{ height: 40 }} />

      {/* FAQ Section */}
      <div style={{ width: '100%' }}>
        <SectionHeading eyebrow="Merak Edilenler" title="Sık Sorulan Sorular" />
        <div style={{ height: 16 }} />
        <div className="kokiz-card" style={{ padding: 0, overflow: 'hidden' }}>
          {FAQ_ITEMS.map((faq, idx) => {
            const expanded = expandedFaqId === faq.id;
            return (
              <React.Fragment key={faq.id}>
                <button
                  type="button"
                  onClick={() => setExpandedFaqId(expanded ? null : faq.id)}
                  style={{
                    width: '100%',
                    padding: '16px 20px',
                    background: 'transparent',
                    border: 'none',
                    cursor: 'pointer',
                    textAlign: 'left',
                    color: 'inherit'
                  }}
                >
                  <div
                    style={{
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'space-between',
                      gap: 10
                    }}
                  >
                    <span style={{ fontSize: 13.5, fontWeight: 600, color: 'var(--ink-primary)' }}>
                      {faq.question}
                    </span>
                    <span style={{ color: 'var(--violet-bright)', flexShrink: 0 }}>
                      {expanded ? <ChevronUp size={18} /> : <ChevronDown size={18} />}
                    </span>
                  </div>
                  {expanded && (
                    <p style={{ marginTop: 12, fontSize: 14, lineHeight: '21px', color: 'var(--ink-secondary)' }}>
                      {faq.answer}
                    </p>
                  )}
                </button>
                {idx < FAQ_ITEMS.length - 1 && <hr className="kokiz-divider" />}
              </React.Fragment>
            );
          })}
        </div>
      </div>

      <div style={{ height: 40 }} />

      {/* Legal & Security Footer */}
      <div style={{ width: '100%' }}>
        <SectionHeading
          eyebrow="Yayın ve Veri Koruma Standartları"
          title="Yasal ve Güvenlik Merkezi"
        />
        <div style={{ height: 16 }} />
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
