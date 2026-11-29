import React, { useMemo, useState } from 'react';
import { Bookmark, ExternalLink, HelpCircle, Palette, Search, ShieldCheck, Volume2 } from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import { buildYouTubeSearchUrl, FAQ_ITEMS, LIBRARY_ENTRIES } from '../data/seedData';
import { GUEST_TRIAL_FEATURES, GuestTrialFeatureKey, KokizThemeMode } from '../types/kokiz';
import { isFirebaseWebConfigured } from '../services/firebase';

export const KutuphanePage: React.FC = () => {
  const { bookmarkedTopicIds, toggleBookmark } = useKokiz();
  const [query, setQuery] = useState('');
  const [onlyBookmarks, setOnlyBookmarks] = useState(false);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return LIBRARY_ENTRIES.filter((entry) => {
      if (onlyBookmarks && !bookmarkedTopicIds.includes(entry.id)) return false;
      if (!q) return true;
      return (
        entry.topic.toLowerCase().includes(q) ||
        entry.subject.toLowerCase().includes(q) ||
        entry.misconceptionName.toLowerCase().includes(q) ||
        entry.commonMistake.toLowerCase().includes(q)
      );
    });
  }, [query, onlyBookmarks, bookmarkedTopicIds]);

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <h1 className="font-display" style={{ fontSize: 24 }}>
          Kavram Yanılgıları Kütüphanesi
        </h1>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 10, alignItems: 'center' }}>
          <div style={{ position: 'relative', flex: 1, minWidth: 220 }}>
            <Search
              size={16}
              style={{ position: 'absolute', left: 12, top: '50%', transform: 'translateY(-50%)', color: 'var(--ink-tertiary)' }}
            />
            <input
              type="text"
              className="kokiz-input"
              style={{ paddingLeft: 36 }}
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder="Konu, ders veya yanılgı adı ara..."
            />
          </div>
          <button
            type="button"
            className={`kokiz-chip ${onlyBookmarks ? 'selected' : ''}`}
            onClick={() => setOnlyBookmarks((v) => !v)}
          >
            <Bookmark size={14} />
            Yalnızca Yer İmleri ({bookmarkedTopicIds.length})
          </button>
        </div>
      </section>

      <div className="kokiz-grid-2">
        {filtered.map((entry) => {
          const isSaved = bookmarkedTopicIds.includes(entry.id);
          return (
            <article key={entry.id} className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8 }}>
                <span className="kokiz-tag" style={{ background: 'var(--violet-container)', color: 'var(--violet-bright)' }}>
                  {entry.subject} • {entry.topic}
                </span>
                <button
                  type="button"
                  className={`kokiz-chip ${isSaved ? 'selected' : ''}`}
                  onClick={() => toggleBookmark(entry.id)}
                >
                  <Bookmark size={14} />
                  {isSaved ? 'Kaydedildi' : 'Kaydet'}
                </button>
              </div>
              <h2 className="font-display" style={{ fontSize: 18 }}>
                {entry.misconceptionName}
              </h2>
              <p style={{ margin: 0, fontSize: 13.5, color: 'var(--ink-secondary)' }}>
                <strong>Sık Yapılan Hata:</strong> {entry.commonMistake}
              </p>
              <p style={{ margin: 0, fontSize: 13.5, color: 'var(--ink-primary)' }}>
                <strong>Kök İpucu:</strong> {entry.rootHint}
              </p>
              <div className="kokiz-card-muted" style={{ fontSize: 13, color: 'var(--ink-secondary)' }}>
                <strong>Hızlı Kontrol:</strong> {entry.quickCheck}
              </div>
              <div>
                <a
                  href={buildYouTubeSearchUrl(`${entry.topic} ${entry.misconceptionName}`)}
                  target="_blank"
                  rel="noreferrer"
                  className="kokiz-btn kokiz-btn-outline"
                  style={{ textDecoration: 'none' }}
                >
                  YouTube Konu Ara
                  <ExternalLink size={14} />
                </a>
              </div>
            </article>
          );
        })}
      </div>
    </div>
  );
};

export const YardimKvkkPage: React.FC = () => {
  const { prefs, setKvkkConsent } = useKokiz();

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
          <ShieldCheck size={22} color="var(--success)" />
          <h1 className="font-display" style={{ fontSize: 24 }}>
            Yardım, Şeffaflık & KVKK Aydınlatması
          </h1>
        </div>
        <p style={{ margin: 0, fontSize: 14, color: 'var(--ink-secondary)', lineHeight: 1.6 }}>
          kökiz, 6698 sayılı Kişisel Verilerin Korunması Kanunu (KVKK) kapsamında veri minimizasyonu uygular. Hiçbir yapay
          zekâ analizine kullanıcının adı, soyadı, okul adı veya e-posta adresi gönderilmez.
        </p>
        <div className="kokiz-card-muted" style={{ display: 'flex', flexWrap: 'wrap', justifyContent: 'space-between', alignItems: 'center', gap: 12 }}>
          <div>
            <strong>Anonim Yapay Zekâ İşleme Onayı</strong>
            <div style={{ fontSize: 13, color: 'var(--ink-secondary)' }}>
              Kapattığında yapay zekâ destekli üretim ve teşhis adımları durdurulur.
            </div>
          </div>
          <button
            type="button"
            className={`kokiz-btn ${prefs.kvkkConsent ? 'kokiz-btn-primary' : 'kokiz-btn-outline'}`}
            onClick={() => setKvkkConsent(!prefs.kvkkConsent)}
          >
            {prefs.kvkkConsent ? 'KVKK Onayı Açık' : 'KVKK Onayı Kapalı'}
          </button>
        </div>
        <div style={{ fontSize: 13, color: 'var(--ink-tertiary)' }}>
          Yapay zekâ hata yapabilir; önerilen çözümleri ders kitapların ve öğretmeninle doğrulamayı unutma.
        </div>
      </section>

      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
          <HelpCircle size={20} color="var(--violet-bright)" />
          <h2 className="font-display" style={{ fontSize: 20 }}>
            Sıkça Sorulan Sorular
          </h2>
        </div>
        {FAQ_ITEMS.map((faq) => (
          <div key={faq.id} className="kokiz-card-muted" style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
            <strong style={{ fontSize: 15 }}>{faq.question}</strong>
            <p style={{ margin: 0, fontSize: 13.5, color: 'var(--ink-secondary)', lineHeight: 1.55 }}>{faq.answer}</p>
          </div>
        ))}
      </section>
    </div>
  );
};

export const AyarlarPage: React.FC = () => {
  const {
    prefs,
    setThemeMode,
    setKvkkConsent,
    setSoundEnabled,
    setTtsEnabled,
    setVibrationEnabled,
    isSignedIn,
    signInWithGoogle,
    signOutUser,
    hasUsedGuestTrial
  } = useKokiz();

  const themes: Array<{ mode: KokizThemeMode; label: string }> = [
    { mode: 'warm_linen', label: 'Sıcak Keten' },
    { mode: 'pure_black', label: 'Tam Siyah' },
    { mode: 'light', label: 'Aydınlık' }
  ];

  const trialKeys = Object.keys(GUEST_TRIAL_FEATURES) as GuestTrialFeatureKey[];

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
          <Palette size={20} color="var(--violet-bright)" />
          <h1 className="font-display" style={{ fontSize: 24 }}>
            Ayarlar
          </h1>
        </div>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
          {themes.map((t) => (
            <button
              key={t.mode}
              type="button"
              className={`kokiz-chip ${prefs.themeMode === t.mode ? 'selected' : ''}`}
              onClick={() => setThemeMode(t.mode)}
            >
              {t.label}
            </button>
          ))}
        </div>
      </section>

      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
          <Volume2 size={18} color="var(--cyan-bright)" />
          <h2 className="font-display" style={{ fontSize: 18 }}>
            Ses, Okuma, Titreşim & Gizlilik
          </h2>
        </div>

        {[
          {
            label: 'Uygulama İçi Ses Efektleri',
            value: prefs.soundEnabled,
            toggle: () => setSoundEnabled(!prefs.soundEnabled)
          },
          {
            label: 'Türkçe Sesli Okuma (TTS)',
            value: prefs.ttsEnabled,
            toggle: () => setTtsEnabled(!prefs.ttsEnabled)
          },
          {
            label: 'Yanlış Cevap Titreşimi',
            value: prefs.vibrationEnabled,
            toggle: () => setVibrationEnabled(!prefs.vibrationEnabled)
          },
          {
            label: 'KVKK Anonim Yapay Zekâ Onayı',
            value: prefs.kvkkConsent,
            toggle: () => setKvkkConsent(!prefs.kvkkConsent)
          }
        ].map((item) => (
          <div
            key={item.label}
            className="kokiz-card-muted"
            style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 10 }}
          >
            <span style={{ fontSize: 14, fontWeight: 500 }}>{item.label}</span>
            <button
              type="button"
              className={`kokiz-btn ${item.value ? 'kokiz-btn-primary' : 'kokiz-btn-outline'}`}
              onClick={item.toggle}
            >
              {item.value ? 'Açık' : 'Kapalı'}
            </button>
          </div>
        ))}
      </section>

      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <h2 className="font-display" style={{ fontSize: 18 }}>
          Bulut Hesabı & Misafir Kota Durumu
        </h2>
        <div style={{ fontSize: 13.5, color: 'var(--ink-secondary)' }}>
          {isSignedIn
            ? 'Google hesabın bağlı. Tüm modüller sınırsız ve Cloud Firestore ile eşitleniyor.'
            : 'Misafir modundasın. Her modül için ayrılmış tek seferlik deneme kotalarını aşağıda görebilirsin.'}
        </div>
        {!isSignedIn && (
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
            {trialKeys.map((k) => {
              const used = hasUsedGuestTrial(k);
              return (
                <span
                  key={k}
                  className="kokiz-tag"
                  style={{
                    background: used ? 'var(--amber-container)' : 'var(--success-container)',
                    color: used ? 'var(--amber-bright)' : 'var(--success)'
                  }}
                >
                  {GUEST_TRIAL_FEATURES[k].displayName}: {used ? 'Kullanıldı' : 'Hazır'}
                </span>
              );
            })}
          </div>
        )}
        <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', gap: 10 }}>
          {isSignedIn ? (
            <button type="button" className="kokiz-btn kokiz-btn-outline" onClick={signOutUser}>
              Güvenli Çıkış Yap
            </button>
          ) : (
            <button type="button" className="kokiz-btn kokiz-btn-primary" onClick={signInWithGoogle}>
              Google ile Giriş Yap
            </button>
          )}
          {!isFirebaseWebConfigured && (
            <span style={{ fontSize: 12, color: 'var(--amber-bright)' }}>
              Bulut girişi için web/.env Firebase yapılandırması gerekir.
            </span>
          )}
        </div>
      </section>
    </div>
  );
};
