import React from 'react';
import {
  ArrowRight,
  CheckCircle2,
  ChevronRight,
  Cookie,
  FileText,
  Lock,
  Scale,
  ShieldCheck,
  Sparkles,
  UserPlus
} from 'lucide-react';
import {
  GUEST_TRIAL_FEATURES,
  GuestTrialFeatureKey,
  LEGAL_DOCUMENT_META,
  LegalDocumentType
} from '../types/kokiz';

export const KokizSwitch: React.FC<{
  checked: boolean;
  onChange?: (next: boolean) => void;
  disabled?: boolean;
  label?: string;
}> = ({ checked, onChange, disabled, label }) => (
  <button
    type="button"
    role="switch"
    aria-checked={checked}
    aria-label={label}
    disabled={disabled}
    onClick={() => onChange?.(!checked)}
    className={`kokiz-switch ${checked ? 'on' : ''}`}
  >
    <span className="kokiz-switch-thumb" />
  </button>
);

export const AiTransparencyBadge: React.FC<{ compact?: boolean }> = ({ compact = false }) => (
  <div
    style={{
      width: '100%',
      background: 'color-mix(in srgb, var(--amber-container) 55%, transparent)',
      border: '1px solid color-mix(in srgb, var(--amber) 34%, transparent)',
      borderRadius: 16,
      padding: compact ? '11px 14px' : '14px 16px',
      display: 'flex',
      alignItems: 'flex-start',
      gap: 12
    }}
  >
    <div
      style={{
        marginTop: 2,
        width: 28,
        height: 28,
        borderRadius: '50%',
        background: 'color-mix(in srgb, var(--amber) 16%, transparent)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        flexShrink: 0,
        color: 'var(--amber-bright)'
      }}
    >
      <Sparkles size={15} />
    </div>
    <div style={{ flex: 1, minWidth: 0 }}>
      {!compact && (
        <div
          className="font-headline"
          style={{ fontSize: 12, fontWeight: 600, color: 'var(--amber-bright)', marginBottom: 4 }}
        >
          Yapay Zekâ Şeffaflık Bildirimi
        </div>
      )}
      <p style={{ fontSize: 12, lineHeight: '18px', color: 'var(--ink-secondary)' }}>
        kökiz yapay zekâ destekli bir öğrenme asistanıdır; ürettiği analizler hata yapabilir.
        Kritik akademik kararlarda temel kaynaklarla doğrulama önerilir.
      </p>
    </div>
  </div>
);

export const SecurityStandardBullet: React.FC<{ text: string }> = ({ text }) => (
  <div style={{ display: 'flex', alignItems: 'flex-start', gap: 8, padding: '3px 0' }}>
    <CheckCircle2
      size={14}
      style={{ color: 'var(--success)', flexShrink: 0, marginTop: 2 }}
    />
    <span style={{ fontSize: 12, lineHeight: '18px', color: 'var(--ink-secondary)' }}>{text}</span>
  </div>
);

export const LegalSecurityCenterCard: React.FC<{
  kvkkConsent: boolean;
  analyticsCookiesEnabled: boolean;
  onToggleKvkkConsent: (enabled: boolean) => void;
  onOpenDocument: (doc: LegalDocumentType) => void;
}> = ({ kvkkConsent, analyticsCookiesEnabled, onToggleKvkkConsent, onOpenDocument }) => {
  const rows: {
    doc: LegalDocumentType;
    icon: React.ReactNode;
    title: string;
    badge: string;
    accent: string;
  }[] = [
    {
      doc: 'kvkk_aydinlatma',
      icon: <ShieldCheck size={19} />,
      title: 'KVKK Aydınlatma ve Açık Rıza Metni',
      badge: 'Zorunlu Bilgilendirme',
      accent: 'var(--violet-bright)'
    },
    {
      doc: 'gizlilik_politikasi',
      icon: <Lock size={19} />,
      title: 'Gizlilik Politikası',
      badge: 'Anonim AI Hattı',
      accent: 'var(--cyan-bright)'
    },
    {
      doc: 'kullanim_kosullari',
      icon: <Scale size={19} />,
      title: 'Kullanım Koşulları',
      badge: 'Eğitim Lisansı',
      accent: 'var(--ink-secondary)'
    },
    {
      doc: 'cerez_tercihleri',
      icon: <Cookie size={19} />,
      title: 'Çerez Tercihleri',
      badge: analyticsCookiesEnabled ? 'Zorunlu + Analitik' : 'Yalnızca Zorunlu',
      accent: 'var(--amber-bright)'
    }
  ];

  return (
    <div
      className="kokiz-card"
      style={{ borderColor: 'var(--surface-outline)' }}
      data-testid="legal_security_center_card"
    >
      <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
        <div
          style={{
            width: 40,
            height: 40,
            borderRadius: 12,
            background: 'var(--cyan-container)',
            color: 'var(--cyan-bright)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            flexShrink: 0
          }}
        >
          <ShieldCheck size={21} />
        </div>
        <div>
          <h3 style={{ fontSize: 15, fontWeight: 600, color: 'var(--ink-primary)' }}>
            Yasal ve Güvenlik Merkezi
          </h3>
          <p style={{ fontSize: 12, color: 'var(--ink-tertiary)' }}>
            Şeffaf veri koruma, çerez kontrolü ve güvenli oturum ilkeleri
          </p>
        </div>
      </div>

      <div style={{ height: 16 }} />
      <AiTransparencyBadge />
      <div style={{ height: 16 }} />

      {/* KVKK Consent Toggle Surface */}
      <div
        className="kokiz-surface-inner"
        style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          gap: 14,
          borderRadius: 16,
          padding: '14px 16px'
        }}
      >
        <div style={{ flex: 1 }}>
          <div style={{ fontSize: 13, fontWeight: 600, color: 'var(--ink-primary)' }}>
            KVKK Anonim Yapay Zekâ İşleme Onayı
          </div>
          <p style={{ fontSize: 12, color: 'var(--ink-tertiary)', marginTop: 3 }}>
            Çözüm açıklamalarının kişisel kimlik bilgileri arındırılarak analiz edilmesine onay veriyorum.
          </p>
        </div>
        <KokizSwitch
          checked={kvkkConsent}
          onChange={onToggleKvkkConsent}
          label="KVKK Anonim Yapay Zekâ İşleme Onayı"
        />
      </div>

      <div style={{ height: 16 }} />

      {/* Interactive Legal Document Links */}
      <div
        style={{
          background: 'var(--bg-secondary)',
          border: '1px solid var(--surface-outline-subtle)',
          borderRadius: 16,
          overflow: 'hidden'
        }}
      >
        {rows.map((row, idx) => (
          <React.Fragment key={row.doc}>
            <button
              type="button"
              onClick={() => onOpenDocument(row.doc)}
              style={{
                width: '100%',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'space-between',
                gap: 12,
                padding: '14px 16px',
                background: 'transparent',
                border: 'none',
                cursor: 'pointer',
                textAlign: 'left',
                color: 'inherit',
                minHeight: 56
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: 12, flex: 1, minWidth: 0 }}>
                <span style={{ color: row.accent, display: 'flex', flexShrink: 0 }}>{row.icon}</span>
                <div style={{ minWidth: 0 }}>
                  <div style={{ fontSize: 13, fontWeight: 600, color: 'var(--ink-primary)' }}>
                    {row.title}
                  </div>
                  <div style={{ fontSize: 11.5, color: 'var(--ink-tertiary)' }}>{row.badge}</div>
                </div>
              </div>
              <ChevronRight size={18} style={{ color: 'var(--ink-tertiary)', flexShrink: 0 }} />
            </button>
            {idx < rows.length - 1 && <hr className="kokiz-divider" />}
          </React.Fragment>
        ))}
      </div>

      <div style={{ height: 16 }} />

      {/* Security Standards Summary */}
      <div
        style={{
          background: 'var(--bg-base)',
          border: '1px solid var(--surface-outline-subtle)',
          borderRadius: 14,
          padding: 14
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 8 }}>
          <FileText size={15} style={{ color: 'var(--cyan-bright)' }} />
          <span
            className="font-headline"
            style={{ fontSize: 11.5, fontWeight: 600, color: 'var(--cyan-bright)' }}
          >
            AKTİF GÜVENLİK STANDARTLARI
          </span>
        </div>
        <SecurityStandardBullet text="İstemci tarafı girdi doğrulama ve zararlı içerik arındırma" />
        <SecurityStandardBullet text="Tuzlanmış PBKDF2-SHA256 yerel şifre koruması ve maskeleme" />
        <SecurityStandardBullet text="Yapay zekâ isteklerinden ad, soyad ve e-posta izolasyonu" />
        <SecurityStandardBullet text="Kontrollü yerel ve bulut oturum yönetimi" />
      </div>
    </div>
  );
};

export const LegalDocumentSheet: React.FC<{
  documentType: LegalDocumentType;
  analyticsCookiesEnabled: boolean;
  onToggleAnalyticsCookies: (enabled: boolean) => void;
  onDismiss: () => void;
}> = ({ documentType, analyticsCookiesEnabled, onToggleAnalyticsCookies, onDismiss }) => {
  const meta = LEGAL_DOCUMENT_META[documentType];

  return (
    <div className="kokiz-sheet-backdrop" onClick={onDismiss} role="dialog" aria-modal="true">
      <div className="kokiz-sheet" onClick={(e) => e.stopPropagation()}>
        <div className="kokiz-sheet-handle" />
        <span
          className="kokiz-tag"
          style={{
            background: 'var(--cyan-container)',
            color: 'var(--cyan-bright)',
            border: '1px solid color-mix(in srgb, var(--cyan-bright) 22%, transparent)'
          }}
        >
          YASAL VE GÜVENLİK MERKEZİ
        </span>
        <h2 style={{ fontSize: 19, fontWeight: 600, marginTop: 10, color: 'var(--ink-primary)' }}>
          {meta.title}
        </h2>
        <p style={{ fontSize: 12, color: 'var(--ink-tertiary)', marginTop: 4 }}>{meta.subtitle}</p>

        <hr className="kokiz-divider" style={{ margin: '16px 0' }} />

        {documentType === 'kvkk_aydinlatma' && (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
            <LegalParagraph
              heading="1. Veri Sorumlusu ve İşleme Amacı"
              body="kökiz öğrenme uygulaması kapsamında paylaştığın ad, soyad ve e-posta bilgileri yalnızca bireysel üyelik hesabını cihazında yönetmek, öğrenme ilerlemeni saklamak ve oturum güvenliğini sağlamak amacıyla 6698 sayılı Kişisel Verilerin Korunması Kanunu (KVKK) ilkelerine uygun olarak işlenir."
            />
            <LegalParagraph
              heading="2. Yapay Zekâ İsteklerinde Tam Anonimleştirme"
              body="Akış, kökiz Lab ve kökiz Sohbet modüllerinde yapay zekâya iletilen akıl yürütme metinlerine adın, soyadın, e-posta adresin veya hesap kimliğin kesinlikle eklenmez. Tüm teşhis istekleri kimlik bilgisinden arındırılmış bağlamla yürütülür."
            />
            <LegalParagraph
              heading="3. Açık Rıza ve Hakların"
              body="Anonim yapay zekâ teşhisi için verdiğin açık rızayı Ayarlar veya Yardım / KVKK bölümünden dilediğin zaman geri çekebilir, yerel oturumunu kapatabilir veya demo verilerini sıfırlayabilirsin. KVKK madde 11 kapsamındaki bilgi talep etme ve silme hakların saklıdır."
            />
          </div>
        )}

        {documentType === 'gizlilik_politikasi' && (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
            <LegalParagraph
              heading="Veri Minimizasyonu İlkesi"
              body="kökiz yalnızca öğrenme deneyimini sürdürmek için gerekli asgari bilgileri toplar. Üye olmadan misafir modunda her aracı 1 kez kimlik paylaşmadan deneyebilirsin."
            />
            <LegalParagraph
              heading="Şifre Güvenliği ve Saklama"
              body="Bireysel üyelik şifrelerin düz metin olarak hiçbir yerde saklanmaz. Şifreler her kullanıcı için rastgele üretilmiş tuz (salt) ile PBKDF2-HMAC-SHA256 algoritmasıyla tek yönlü özetlenerek cihazındaki yerel veritabanında korunur."
            />
            <LegalParagraph
              heading="İsteğe Bağlı Bulut Senkronizasyonu"
              body="Google ile giriş yapmayı seçersen yalnızca öğrenme ilerlemen (teşhis edilen kavram yanılgıları, yer imleri ve Sinaptik rekorları) kullanıcı kimliğine izole edilmiş güvenlik kurallarıyla saklanır."
            />
          </div>
        )}

        {documentType === 'kullanim_kosullari' && (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
            <LegalParagraph
              heading="Eğitim ve Bireysel Kullanım Kapsamı"
              body="kökiz; Türev, Newton'un Hareket Yasaları ve benzeri ders konularında kavram yanılgılarını fark etmene yardımcı olmak için tasarlanmış bireysel bir öğrenme asistanıdır."
            />
            <LegalParagraph
              heading="Yapay Zekâ İçerik Sorumluluğu"
              body="kökiz yapay zekâ destekli bir öğrenme asistanıdır; ürettiği analizler hata yapabilir. Kritik akademik kararlarda ve sınav hazırlık süreçlerinde ders kitapları ve öğretmen rehberliğiyle doğrulama önerilir."
            />
            <LegalParagraph
              heading="Misafir Deneme ve Ücretsiz Üyelik"
              body="Misafir kullanıcılar her öğrenme modülünü 1 kez deneyimleyebilir. Ücretsiz bireysel üyelik oluşturarak tüm araçları sınırsız kullanabilirsin."
            />
          </div>
        )}

        {documentType === 'cerez_tercihleri' && (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
            <p style={{ fontSize: 14, color: 'var(--ink-secondary)' }}>
              Uygulama içi yerel depolama ve tercih verilerini aşağıdan yönetebilirsin.
            </p>
            <div
              className="kokiz-card"
              style={{
                padding: 16,
                borderRadius: 16,
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'space-between',
                gap: 12
              }}
            >
              <div>
                <div style={{ fontSize: 13, fontWeight: 600, color: 'var(--ink-primary)' }}>
                  Zorunlu Oturum ve Güvenlik Verileri
                </div>
                <p style={{ fontSize: 12, color: 'var(--ink-tertiary)', marginTop: 3 }}>
                  Üyelik oturumu, KVKK onay durumu ve deneme sayacının çalışması için gereklidir. Kapatılamaz.
                </p>
              </div>
              <KokizSwitch checked={true} disabled label="Zorunlu Oturum Verileri" />
            </div>

            <div
              className="kokiz-card"
              style={{
                padding: 16,
                borderRadius: 16,
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'space-between',
                gap: 12
              }}
            >
              <div>
                <div style={{ fontSize: 13, fontWeight: 600, color: 'var(--ink-primary)' }}>
                  Analitik ve Deneyim İyileştirme Tercihi
                </div>
                <p style={{ fontSize: 12, color: 'var(--ink-tertiary)', marginTop: 3 }}>
                  Hangi öğrenme modüllerinin daha faydalı olduğunu anonim olarak ölçmemize yardımcı olur. Tamamen isteğe bağlıdır.
                </p>
              </div>
              <KokizSwitch
                checked={analyticsCookiesEnabled}
                onChange={onToggleAnalyticsCookies}
                label="Analitik Tercihi"
              />
            </div>
          </div>
        )}

        <div style={{ height: 22 }} />
        <button
          type="button"
          onClick={onDismiss}
          className="kokiz-btn kokiz-btn-primary"
          style={{ width: '100%' }}
        >
          Anladım ve Kapat
        </button>
      </div>
    </div>
  );
};

const LegalParagraph: React.FC<{ heading: string; body: string }> = ({ heading, body }) => (
  <div>
    <div style={{ fontSize: 13, fontWeight: 600, color: 'var(--violet-bright)', marginBottom: 4 }}>
      {heading}
    </div>
    <p style={{ fontSize: 14, lineHeight: '21px', color: 'var(--ink-secondary)' }}>{body}</p>
  </div>
);

export const GuestTrialLimitSheet: React.FC<{
  feature: GuestTrialFeatureKey;
  onSignUpClick: () => void;
  onSignInClick: () => void;
  onDismiss: () => void;
}> = ({ feature, onSignUpClick, onSignInClick, onDismiss }) => {
  const info = GUEST_TRIAL_FEATURES[feature];

  return (
    <div className="kokiz-sheet-backdrop" onClick={onDismiss} role="dialog" aria-modal="true">
      <div className="kokiz-sheet" onClick={(e) => e.stopPropagation()}>
        <div className="kokiz-sheet-handle" />
        <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
          <div
            style={{
              width: 44,
              height: 44,
              borderRadius: 14,
              background: 'var(--violet-container)',
              color: 'var(--violet-bright)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              flexShrink: 0
            }}
          >
            <UserPlus size={22} />
          </div>
          <span
            className="kokiz-tag"
            style={{
              background: 'var(--cyan-container)',
              color: 'var(--cyan-bright)',
              border: '1px solid color-mix(in srgb, var(--cyan-bright) 22%, transparent)'
            }}
          >
            DENEYİMLENEN ARAÇ: {info.displayName.toUpperCase()}
          </span>
        </div>

        <h2 style={{ fontSize: 19, fontWeight: 600, marginTop: 16, color: 'var(--ink-primary)' }}>
          Ücretsiz deneme hakkını tamamladın
        </h2>
        <p style={{ fontSize: 15, lineHeight: '22px', color: 'var(--ink-secondary)', marginTop: 8 }}>
          Tüm özellikleri sınırsız kullanmak ve gelişimini kaydetmek için ücretsiz üye ol.
        </p>

        <div className="kokiz-card" style={{ marginTop: 16, padding: 16, borderRadius: 16 }}>
          <SecurityStandardBullet text="Akış, kökiz Lab, Sinaptik, 3D Lab ve Sohbet sınırsız açılır" />
          <SecurityStandardBullet text="Eksiklerim haritan ve ilerlemen hesabında güvenle saklanır" />
          <SecurityStandardBullet text="Yapay zekâ analizlerinde adın ve soyadın kesinlikle paylaşılmaz" />
        </div>

        <div style={{ height: 18 }} />
        <button
          type="button"
          onClick={onSignUpClick}
          className="kokiz-btn kokiz-btn-primary kokiz-btn-lg"
          style={{ width: '100%' }}
        >
          <span>Ücretsiz Üye Ol</span>
          <ArrowRight size={18} />
        </button>

        <button
          type="button"
          onClick={onSignInClick}
          className="kokiz-btn kokiz-btn-outline"
          style={{ width: '100%', marginTop: 10 }}
        >
          Zaten üyeyim, giriş yap
        </button>

        <button
          type="button"
          onClick={onDismiss}
          className="kokiz-btn kokiz-btn-ghost"
          style={{ width: '100%', marginTop: 4 }}
        >
          Şimdilik kapat
        </button>
      </div>
    </div>
  );
};

export const GuestTrialInlineBanner: React.FC<{
  featureName: string;
  onSignUpClick: () => void;
}> = ({ featureName, onSignUpClick }) => (
  <div
    style={{
      width: '100%',
      background: 'color-mix(in srgb, var(--violet-container) 65%, transparent)',
      border: '1px solid color-mix(in srgb, var(--violet) 42%, transparent)',
      borderRadius: 18,
      padding: 16
    }}
  >
    <div style={{ fontSize: 13, fontWeight: 600, color: 'var(--violet-bright)' }}>
      {featureName} ücretsiz denemeni tamamladın
    </div>
    <p style={{ fontSize: 12, lineHeight: '18px', color: 'var(--ink-secondary)', marginTop: 5 }}>
      Tüm özellikleri sınırsız kullanmak ve gelişimini kaydetmek için ücretsiz üye ol.
    </p>
    <button
      type="button"
      onClick={onSignUpClick}
      className="kokiz-btn kokiz-btn-primary"
      style={{ marginTop: 12, borderRadius: 12 }}
    >
      <span>Ücretsiz Üye Ol</span>
      <ArrowRight size={16} />
    </button>
  </div>
);
