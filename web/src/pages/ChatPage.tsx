import React, { useState } from 'react';
import { MessageSquare, Send, Trash2, Volume2 } from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import { AiDisclaimerStrip } from '../components/KokizChrome';
import { ChatRoleKey } from '../types/kokiz';
import { kokizAudio } from '../services/audio';

const ROLES: Array<{ key: ChatRoleKey; label: string; desc: string }> = [
  { key: 'socratic', label: 'Sokratik Koç', desc: 'Cevabı doğrudan vermek yerine yönlendirici sorular sorar.' },
  { key: 'fast', label: 'Hızlı Kontrol', desc: 'Kavramı en fazla 4 net cümlede özetleyerek kontrol eder.' },
  { key: 'stem', label: 'Türev & Fizik Uzmanı', desc: 'Matematik ve mekanik problemlerinde adım adım kök neden arar.' }
];

export const ChatPage: React.FC = () => {
  const {
    chatRole,
    setChatRole,
    chatMessages,
    chatLoading,
    sendChatMessage,
    clearChatHistory,
    prefs,
    hasUsedGuestTrial,
    isSignedIn
  } = useKokiz();

  const [draft, setDraft] = useState('');
  const trialUsed = hasUsedGuestTrial('sohbet');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const text = draft.trim();
    if (!text || chatLoading) return;
    setDraft('');
    void sendChatMessage(text);
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 10 }}>
          <div>
            <h1 className="font-display" style={{ fontSize: 24 }}>
              kökiz Sohbet
            </h1>
            <p style={{ margin: '4px 0 0', fontSize: 14, color: 'var(--ink-secondary)' }}>
              İhtiyacına göre çalışma rolünü seç; ad ve soyad paylaşmadan kavramsal destek al.
            </p>
          </div>
          <button type="button" className="kokiz-btn kokiz-btn-outline" onClick={clearChatHistory}>
            <Trash2 size={15} />
            Sohbeti Temizle
          </button>
        </div>

        <div className="kokiz-grid-3">
          {ROLES.map((r) => (
            <button
              key={r.key}
              type="button"
              onClick={() => setChatRole(r.key)}
              className="kokiz-card-muted"
              style={{
                textAlign: 'left',
                cursor: 'pointer',
                borderColor: chatRole === r.key ? 'var(--violet)' : 'var(--surface-outline-subtle)',
                background: chatRole === r.key ? 'var(--violet-container)' : 'var(--bg-secondary)',
                color: 'var(--ink-primary)'
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: 8, fontWeight: 700, fontSize: 14 }}>
                <MessageSquare size={15} />
                {r.label}
              </div>
              <div style={{ fontSize: 12, color: 'var(--ink-secondary)', marginTop: 4, lineHeight: 1.45 }}>{r.desc}</div>
            </button>
          ))}
        </div>

        {!isSignedIn && (
          <div style={{ fontSize: 12.5, color: trialUsed ? 'var(--amber-bright)' : 'var(--ink-tertiary)' }}>
            {trialUsed
              ? 'kökiz Sohbet misafir hakkın kullanıldı. Sınırsız sohbet için Google ile giriş yap.'
              : 'Misafir Modu: 1 ücretsiz kökiz Sohbet yanıtı deneyebilirsin.'}
          </div>
        )}
      </section>

      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
        <div style={{ display: 'flex', flexDirection: 'column', gap: 10, maxHeight: 440, overflowY: 'auto', paddingRight: 4 }}>
          {chatMessages.length === 0 ? (
            <div style={{ textAlign: 'center', padding: 24, color: 'var(--ink-tertiary)', fontSize: 14 }}>
              Sohbet geçmişi temizlendi. Aşağıdan yeni bir soru yazabilirsin.
            </div>
          ) : (
            chatMessages.map((msg) => (
              <div
                key={msg.id}
                style={{
                  alignSelf: msg.isFromUser ? 'flex-end' : 'flex-start',
                  maxWidth: '85%',
                  padding: '12px 15px',
                  borderRadius: 16,
                  background: msg.isFromUser ? 'var(--violet-container)' : 'var(--bg-secondary)',
                  border: '1px solid var(--surface-outline-subtle)',
                  color: 'var(--ink-primary)'
                }}
              >
                <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 12, marginBottom: 4 }}>
                  <span style={{ fontSize: 11, fontWeight: 700, color: 'var(--ink-tertiary)' }}>
                    {msg.isFromUser ? 'Sen' : msg.roleTitle}
                  </span>
                  {!msg.isFromUser && (
                    <button
                      type="button"
                      className="kokiz-btn kokiz-btn-ghost"
                      style={{ minHeight: 28, padding: '2px 8px', fontSize: 11 }}
                      onClick={() => kokizAudio.speakTurkish(msg.text, prefs.ttsEnabled)}
                      aria-label="Yanıtı Sesli Oku"
                    >
                      <Volume2 size={14} />
                      Dinle
                    </button>
                  )}
                </div>
                <div style={{ fontSize: 14, lineHeight: 1.55, whiteSpace: 'pre-wrap' }}>{msg.text}</div>
              </div>
            ))
          )}
          {chatLoading && (
            <div style={{ alignSelf: 'flex-start', fontSize: 13, color: 'var(--ink-tertiary)' }}>
              kökiz düşünüyor...
            </div>
          )}
        </div>

        <form onSubmit={handleSubmit} style={{ display: 'flex', flexWrap: 'wrap', gap: 10 }}>
          <input
            type="text"
            className="kokiz-input"
            style={{ flex: 1, minWidth: 220 }}
            value={draft}
            onChange={(e) => setDraft(e.target.value)}
            placeholder="Takıldığın kavramı veya çözüm adımını yaz..."
          />
          <button type="submit" className="kokiz-btn kokiz-btn-primary" disabled={chatLoading || !draft.trim()}>
            <Send size={15} />
            Gönder
          </button>
        </form>
        <AiDisclaimerStrip />
      </section>
    </div>
  );
};
