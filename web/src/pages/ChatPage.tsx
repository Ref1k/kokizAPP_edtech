import React, { useEffect, useRef, useState } from 'react';
import { Calendar, Lock, RefreshCw, Send, Sparkles, Trash2, Volume2 } from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import { AiDisclaimerStrip, KokizWordmarkImg } from '../components/KokizChrome';
import { GuestTrialInlineBanner } from '../components/LegalSecurity';
import { kokizAudio } from '../services/audio';
import { CHAT_ROLE_META, ChatRoleKey } from '../types/kokiz';

const STARTER_PROMPTS = [
  'Kapalı aralıkta neden uç noktaları da kontrol ediyoruz?',
  'Sabit hızda neden net kuvvet sıfır olur?',
  'Etki-tepki ile denge kuvveti arasındaki fark nedir?',
  "f'(0) = 0 olduğu halde neden ekstremum olmayabilir?"
];

export const ChatPage: React.FC = () => {
  const {
    chatRole,
    setChatRole,
    chatMessages,
    chatLoading,
    sendChatMessage,
    retryChatMessage,
    saveMessageToProgram,
    clearChatHistory,
    prefs,
    setKvkkConsent,
    hasUsedGuestTrial,
    openAuthSheet
  } = useKokiz();

  const [input, setInput] = useState('');
  const threadEndRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    threadEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [chatMessages.length, chatLoading]);

  const handleSend = () => {
    const trimmed = input.trim();
    if (!trimmed || chatLoading) return;
    setInput('');
    void sendChatMessage(trimmed);
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
      {/* Header & Clear */}
      <div className="kokiz-header-split" style={{ paddingBottom: 10 }}>
        <div style={{ minWidth: 0 }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
            <KokizWordmarkImg height={30} />
            <h1
              className="font-headline"
              style={{ fontSize: 22, fontWeight: 700, color: 'var(--ink-primary)' }}
            >
              Sohbet
            </h1>
          </div>
          <p className="kokiz-eyebrow" style={{ color: 'var(--cyan-bright)', marginTop: 4 }}>
            {CHAT_ROLE_META[chatRole].title}
          </p>
        </div>
        <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
          <button
            type="button"
            className="kokiz-icon-btn"
            onClick={clearChatHistory}
            aria-label="Sohbeti temizle"
            data-testid="chat_clear_button"
          >
            <Trash2 size={19} style={{ color: 'var(--ink-tertiary)' }} />
          </button>
        </div>
      </div>

      {/* Role Chips */}
      <div className="kokiz-chip-scroll">
        {(Object.keys(CHAT_ROLE_META) as ChatRoleKey[]).map((key) => {
          const selected = chatRole === key;
          return (
            <button
              key={key}
              type="button"
              className={`kokiz-chip ${selected ? 'selected' : ''}`}
              onClick={() => setChatRole(key)}
              data-testid={`chat_role_${key}`}
            >
              {CHAT_ROLE_META[key].title}
            </button>
          );
        })}
      </div>

      <AiDisclaimerStrip />

      {/* Message Thread */}
      <section
        className="kokiz-card"
        style={{
          padding: 14,
          display: 'flex',
          flexDirection: 'column',
          gap: 10,
          minHeight: 340,
          maxHeight: '52vh',
          overflowY: 'auto'
        }}
        data-testid="chat_message_list"
      >
        {chatMessages.map((msg) => {
          const isCoachNote =
            !msg.isFromUser && !msg.isError && !msg.id.startsWith('welcome_') && msg.text.trim().length > 0;
          return (
            <div
              key={msg.id}
              style={{
                display: 'flex',
                justifyContent: msg.isFromUser ? 'flex-end' : 'flex-start'
              }}
            >
              <div
                style={{
                  maxWidth: '88%',
                  padding: '11px 14px',
                  borderRadius: msg.isFromUser ? '12px 12px 4px 12px' : '12px 12px 12px 4px',
                  background: msg.isError
                    ? 'var(--danger-container)'
                    : msg.isFromUser
                      ? 'var(--violet-container)'
                      : 'var(--bg-secondary)',
                  border: `1px solid ${
                    msg.isError
                      ? 'color-mix(in srgb, var(--danger) 50%, transparent)'
                      : msg.isFromUser
                        ? 'color-mix(in srgb, var(--violet) 55%, transparent)'
                        : 'var(--surface-outline)'
                  }`,
                  display: 'flex',
                  flexDirection: 'column',
                  gap: 6
                }}
              >
                {!msg.isFromUser && (
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 8 }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
                      <Sparkles size={14} style={{ color: 'var(--cyan-bright)' }} />
                      {msg.roleTitle ? (
                        <span className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--cyan-bright)' }}>
                          {msg.roleTitle}
                        </span>
                      ) : (
                        <span style={{ display: 'inline-flex', alignItems: 'center', gap: 5 }}>
                          <KokizWordmarkImg height={13} />
                          <span className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--cyan-bright)' }}>
                            Koç
                          </span>
                        </span>
                      )}
                    </div>
                    {msg.text.trim().length > 0 && (
                      <button
                        type="button"
                        onClick={() => kokizAudio.speakTurkish(msg.text, prefs.ttsEnabled)}
                        style={{
                          display: 'inline-flex',
                          alignItems: 'center',
                          gap: 4,
                          border: 'none',
                          background: 'transparent',
                          color: 'var(--ink-tertiary)',
                          fontSize: 11.5,
                          cursor: 'pointer',
                          padding: 2
                        }}
                        aria-label="Sesli Dinle"
                      >
                        <Volume2 size={14} />
                        <span>Dinle</span>
                      </button>
                    )}
                  </div>
                )}

                <div style={{ fontSize: 14, lineHeight: '21px', color: 'var(--ink-primary)', whiteSpace: 'pre-wrap' }}>
                  {msg.text}
                </div>

                {msg.isError && (
                  <button
                    type="button"
                    disabled={chatLoading}
                    onClick={() => void retryChatMessage(msg.id)}
                    className="kokiz-btn kokiz-btn-outline kokiz-btn-sm"
                    style={{ alignSelf: 'flex-start', marginTop: 4 }}
                    data-testid="chat_retry_button"
                  >
                    <RefreshCw size={15} />
                    <span>Tekrar Dene</span>
                  </button>
                )}

                {isCoachNote && (
                  <button
                    type="button"
                    onClick={() => saveMessageToProgram(msg)}
                    className="kokiz-btn kokiz-btn-outline kokiz-btn-sm"
                    style={{
                      alignSelf: 'flex-start',
                      marginTop: 4,
                      borderColor: 'color-mix(in srgb, var(--cyan) 45%, transparent)'
                    }}
                  >
                    <Calendar size={15} style={{ color: 'var(--cyan-bright)' }} />
                    <span>Programa Ekle</span>
                  </button>
                )}
              </div>
            </div>
          );
        })}

        {chatLoading && (
          <div style={{ display: 'flex', justifyContent: 'flex-start' }}>
            <div
              className="kokiz-surface-inner"
              style={{ width: 'auto', display: 'inline-flex', alignItems: 'center', gap: 8 }}
            >
              <span className="kokiz-spinner" style={{ color: 'var(--cyan-bright)' }} />
              <span style={{ fontSize: 13, color: 'var(--ink-secondary)' }}>Yanıt hazırlanıyor...</span>
            </div>
          </div>
        )}

        {chatMessages.length <= 1 && (
          <div style={{ marginTop: 6, display: 'flex', flexDirection: 'column', gap: 8 }}>
            <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--ink-tertiary)' }}>
              HIZLI BAŞLANGIÇ SORULARI
            </div>
            {STARTER_PROMPTS.map((prompt) => (
              <button
                key={prompt}
                type="button"
                onClick={() => void sendChatMessage(prompt)}
                className="kokiz-surface-inner kokiz-clickable-card"
                style={{ fontSize: 13, color: 'var(--ink-secondary)' }}
              >
                {prompt}
              </button>
            ))}
          </div>
        )}

        <div ref={threadEndRef} />
      </section>

      {hasUsedGuestTrial('sohbet') && !chatLoading && (
        <GuestTrialInlineBanner
          featureName="kökiz Sohbet"
          onSignUpClick={() => openAuthSheet('register')}
        />
      )}

      {/* KVKK Gate or Composer */}
      {!prefs.kvkkConsent ? (
        <div
          style={{
            padding: 12,
            borderRadius: 14,
            background: 'var(--amber-container)',
            border: '1px solid color-mix(in srgb, var(--amber) 50%, transparent)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            gap: 10
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', gap: 8, flex: 1 }}>
            <Lock size={17} style={{ color: 'var(--amber-bright)', flexShrink: 0 }} />
            <span style={{ fontSize: 12.5, color: 'var(--ink-primary)' }}>
              Sohbet için KVKK anonim yapay zekâ onayını açmalısın.
            </span>
          </div>
          <button
            type="button"
            onClick={() => setKvkkConsent(true)}
            className="kokiz-btn kokiz-btn-outline kokiz-btn-sm"
            style={{ borderColor: 'var(--amber-bright)', color: 'var(--amber-bright)' }}
          >
            Aç
          </button>
        </div>
      ) : (
        <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
          <input
            className="kokiz-input"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                handleSend();
              }
            }}
            placeholder="Takıldığın kavramı veya akıl yürütmeni yaz..."
            data-testid="chat_input_field"
          />
          <button
            type="button"
            disabled={!input.trim() || chatLoading}
            onClick={handleSend}
            aria-label="Gönder"
            data-testid="chat_send_button"
            style={{
              width: 50,
              height: 50,
              borderRadius: '50%',
              border: 'none',
              background: input.trim() && !chatLoading ? 'var(--violet)' : 'var(--surface-card)',
              color: input.trim() && !chatLoading ? '#ffffff' : 'var(--ink-tertiary)',
              display: 'inline-flex',
              alignItems: 'center',
              justifyContent: 'center',
              cursor: input.trim() && !chatLoading ? 'pointer' : 'not-allowed',
              flexShrink: 0
            }}
          >
            <Send size={19} />
          </button>
        </div>
      )}
    </div>
  );
};
