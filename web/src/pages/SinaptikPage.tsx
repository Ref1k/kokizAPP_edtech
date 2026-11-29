import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowRight,
  Award,
  Brain,
  CheckCircle2,
  Clock,
  Heart,
  Layers,
  Lock,
  Pause,
  Play,
  RotateCcw,
  School,
  Trophy,
  Volume2,
  VolumeX,
  X,
  Zap
} from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import { AccentTag } from '../components/KokizChrome';
import { AiTransparencyBadge, GuestTrialInlineBanner } from '../components/LegalSecurity';
import {
  SINAPTIK_LISE_AREAS,
  UNIVERSITY_DEPARTMENT_PRESETS,
  universityAreasFor
} from '../data/seedData';
import { EDUCATION_LEVEL_LABELS, EducationLevel, SynapseNode } from '../types/kokiz';
import vortexArt from '../assets/kokiz_vortex_art.jpg';

const OPTION_LETTERS = ['A', 'B', 'C', 'D'];

export const SinaptikPage: React.FC = () => {
  const {
    isSignedIn,
    localMember,
    educationLevel,
    universityDepartment,
    setUniversityDepartment,
    subjects,
    sinaptikRun,
    duelBestScore,
    startSinaptikRun,
    submitSinaptikOption,
    nextSinaptikQuestion,
    setSinaptikPaused,
    resetSinaptikRun,
    getSinaptikLeaderboard,
    prefs,
    setSoundEnabled,
    hasUsedGuestTrial,
    openAuthSheet,
    navigate
  } = useKokiz();

  const [setupTab, setSetupTab] = useState<'play' | 'ranking'>('play');
  const isLevelLocked = isSignedIn && Boolean(localMember);
  const profileLevel = localMember?.educationLevel ?? educationLevel;
  const [guestLevel, setGuestLevel] = useState<EducationLevel>(profileLevel);
  const effectiveLevel = isLevelLocked ? profileLevel : guestLevel;

  const [selectedLiseAreas, setSelectedLiseAreas] = useState<string[]>(['İngilizce', 'Matematik', 'Fizik']);
  const availableUniAreas = useMemo(
    () => universityAreasFor(universityDepartment, subjects),
    [universityDepartment, subjects]
  );
  const [selectedUniAreas, setSelectedUniAreas] = useState<string[]>(() => availableUniAreas.slice(0, 3));

  useEffect(() => {
    setSelectedUniAreas((prev) => {
      const valid = prev.filter((a) => availableUniAreas.includes(a)).slice(0, 3);
      for (const candidate of availableUniAreas) {
        if (valid.length >= 3) break;
        if (!valid.includes(candidate)) valid.push(candidate);
      }
      return valid;
    });
  }, [availableUniAreas]);

  const [rankingLevel, setRankingLevel] = useState<EducationLevel>(profileLevel);
  const [rankingSubject, setRankingSubject] = useState('Genel');

  const rankingSubjectFilters = useMemo(() => {
    if (rankingLevel === 'lise') {
      return ['Genel', ...SINAPTIK_LISE_AREAS];
    }
    return ['Genel', ...universityAreasFor(universityDepartment, subjects)].filter(
      (v, idx, arr) => arr.indexOf(v) === idx
    );
  }, [rankingLevel, universityDepartment, subjects]);

  const leaderboard = useMemo(
    () => getSinaptikLeaderboard(rankingLevel, rankingSubject),
    [getSinaptikLeaderboard, rankingLevel, rankingSubject]
  );
  const currentUserEntry = leaderboard.find((e) => e.isCurrentUser) ?? null;

  const toggleArea = (area: string, list: string[], setter: React.Dispatch<React.SetStateAction<string[]>>) => {
    setter(() => {
      if (list.includes(area)) {
        return list.length > 1 ? list.filter((a) => a !== area) : list;
      }
      if (list.length >= 3) {
        return [...list.slice(1), area];
      }
      return [...list, area];
    });
  };

  const chosenAreas = effectiveLevel === 'lise' ? selectedLiseAreas : selectedUniAreas;
  const canLaunch = chosenAreas.length === 3;

  // --- SETUP & RANKING VIEW ---
  if (!sinaptikRun.active && !sinaptikRun.finished) {
    return (
      <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }} data-testid="sinaptik_setup_root">
        <section
          className="kokiz-art-banner"
          style={{
            padding: 20,
            borderColor: 'color-mix(in srgb, var(--violet) 40%, transparent)'
          }}
        >
          <img
            src={vortexArt}
            alt=""
            aria-hidden="true"
            className="kokiz-art-banner-img"
            style={{ opacity: 0.45 }}
          />
          <div
            className="kokiz-art-banner-scrim"
            style={{
              background:
                'linear-gradient(180deg, rgba(8,8,14,0.58) 0%, rgba(10,10,16,0.88) 70%, rgba(10,10,16,0.95) 100%)'
            }}
          />
          <div className="kokiz-art-banner-body">
            <div style={{ display: 'flex', alignItems: 'flex-start', justifyContent: 'space-between', gap: 12 }}>
              <div style={{ flex: 1 }}>
                <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 600, color: '#7DD3FC' }}>
                  Sinaptik Beyin Ağı • Sonsuz Mod
                </div>
                <h1
                  className="font-headline"
                  style={{ fontSize: 24, fontWeight: 700, color: '#F8FAFC', marginTop: 4 }}
                >
                  Sinaptik
                </h1>
                <p style={{ fontSize: 13.5, lineHeight: '20px', color: '#D4D6E4', marginTop: 4 }}>
                  Her doğru cevap beynine yeni bir sinir bağlantısı ekler. 3 canla başla, her 5 soruda +1 can kazan;
                  yanlışlar Eksiklerim&apos;e kaydedilir.
                </p>
              </div>
              <Brain size={28} style={{ color: '#C4B5FD', flexShrink: 0, marginTop: 4 }} />
            </div>

          <div className="kokiz-segmented" style={{ marginTop: 14 }}>
            <button
              type="button"
              className={`kokiz-segmented-btn ${setupTab === 'play' ? 'active' : ''}`}
              onClick={() => setSetupTab('play')}
              data-testid="sinaptik_tab_play"
            >
              <Layers size={17} />
              <span>Oyna</span>
            </button>
            <button
              type="button"
              className={`kokiz-segmented-btn ${setupTab === 'ranking' ? 'active' : ''}`}
              onClick={() => setSetupTab('ranking')}
              data-testid="sinaptik_tab_ranking"
            >
              <Trophy size={17} />
              <span>Sıralama (Ranking)</span>
            </button>
          </div>
          </div>
        </section>

        {setupTab === 'play' ? (
          <>
            <section
              className="kokiz-card"
              style={{ borderColor: 'var(--surface-outline)', display: 'flex', flexDirection: 'column', gap: 12 }}
            >
              <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--violet-bright)' }}>
                EĞİTİM KADEMESİ VE ALAN SEÇİMİ
              </div>
              <p style={{ fontSize: 13, lineHeight: '19px', color: 'var(--ink-secondary)' }}>
                {isLevelLocked
                  ? `Profil kademesi algılandı ve kilitlendi: ${EDUCATION_LEVEL_LABELS[effectiveLevel]}. Üyeler yalnızca kendi eğitim kademesinde yarışır.`
                  : 'Misafir modundasın. Kademeni ve yarışacağın 3 alanı seç; Gemini soruları kademene göre üretsin.'}
              </p>

              {isLevelLocked && (
                <div>
                  <AccentTag
                    text={`KADEME KİLİTLİ: ${EDUCATION_LEVEL_LABELS[effectiveLevel].toUpperCase()}`}
                    accentColor="var(--cyan-bright)"
                    containerColor="var(--cyan-container)"
                  />
                </div>
              )}

              <div className="kokiz-grid-2">
                {(['lise', 'universite'] as EducationLevel[]).map((lvl) => {
                  const selected = effectiveLevel === lvl;
                  const enabled = !isLevelLocked || selected;
                  return (
                    <button
                      key={lvl}
                      type="button"
                      disabled={!enabled}
                      onClick={() => {
                        if (!isLevelLocked) setGuestLevel(lvl);
                      }}
                      data-testid={`sinaptik_level_${lvl}`}
                      style={{
                        minHeight: 48,
                        padding: '10px 12px',
                        borderRadius: 14,
                        border: `1.2px solid ${selected ? 'var(--violet-bright)' : 'var(--surface-outline)'}`,
                        background: selected ? 'var(--violet-container)' : 'var(--bg-base)',
                        color: selected ? 'var(--ink-primary)' : 'var(--ink-secondary)',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        gap: 8,
                        cursor: enabled ? 'pointer' : 'not-allowed',
                        opacity: enabled ? 1 : 0.45,
                        fontFamily: 'Nunito, sans-serif',
                        fontSize: 14,
                        fontWeight: 700
                      }}
                    >
                      {isLevelLocked && selected ? (
                        <Lock size={17} style={{ color: 'var(--violet-bright)' }} />
                      ) : (
                        <School size={17} style={{ color: selected ? 'var(--violet-bright)' : 'var(--ink-tertiary)' }} />
                      )}
                      <span>{EDUCATION_LEVEL_LABELS[lvl]}</span>
                    </button>
                  );
                })}
              </div>

              {effectiveLevel === 'lise' ? (
                <div>
                  <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--cyan-bright)' }}>
                    LİSE ALANLARI (3 ALAN SEÇ • {selectedLiseAreas.length}/3)
                  </div>
                  <p style={{ fontSize: 12, color: 'var(--ink-tertiary)', marginTop: 4, marginBottom: 10 }}>
                    Seçilen 3 alandan Lise müfredatına uygun sonsuz soru üretilir.
                  </p>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
                    {SINAPTIK_LISE_AREAS.map((area) => {
                      const active = selectedLiseAreas.includes(area);
                      return (
                        <button
                          key={area}
                          type="button"
                          className={`kokiz-chip ${active ? 'cyan-selected' : ''}`}
                          onClick={() => toggleArea(area, selectedLiseAreas, setSelectedLiseAreas)}
                          data-testid={`sinaptik_lise_area_${area}`}
                        >
                          {area}
                        </button>
                      );
                    })}
                  </div>
                </div>
              ) : (
                <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                  <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--cyan-bright)' }}>
                    ÜNİVERSİTE BÖLÜMÜN
                  </div>
                  <input
                    className="kokiz-input"
                    value={universityDepartment}
                    onChange={(e) => setUniversityDepartment(e.target.value)}
                    placeholder="Bölüm Adı (Örn: Bilgisayar Mühendisliği)"
                    data-testid="sinaptik_department_input"
                  />
                  <div className="kokiz-chip-scroll">
                    {UNIVERSITY_DEPARTMENT_PRESETS.map((preset) => (
                      <button
                        key={preset}
                        type="button"
                        className={`kokiz-chip ${universityDepartment.toLowerCase() === preset.toLowerCase() ? 'selected' : ''}`}
                        onClick={() => setUniversityDepartment(preset)}
                      >
                        {preset}
                      </button>
                    ))}
                  </div>
                  <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--amber-bright)' }}>
                    DERS VE ALANLARIN (3 ALAN SEÇ • {selectedUniAreas.length}/3)
                  </div>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
                    {availableUniAreas.map((area) => {
                      const active = selectedUniAreas.includes(area);
                      return (
                        <button
                          key={area}
                          type="button"
                          className={`kokiz-chip ${active ? 'selected' : ''}`}
                          onClick={() => toggleArea(area, selectedUniAreas, setSelectedUniAreas)}
                          data-testid={`sinaptik_uni_area_${area}`}
                        >
                          {area}
                        </button>
                      );
                    })}
                  </div>
                </div>
              )}

              <AiTransparencyBadge compact />
            </section>

            {/* Rules Strip */}
            <section
              className="kokiz-card"
              style={{
                background: 'var(--bg-secondary)',
                borderColor: 'color-mix(in srgb, var(--amber) 35%, transparent)',
                padding: 16
              }}
            >
              <div className="kokiz-grid-3">
                <RuleStatPill label="Başlangıç" value="3 Can" accent="var(--danger)" />
                <RuleStatPill label="Her 5 Soruda" value="+1 Can" accent="var(--success)" />
                <RuleStatPill label="En İyi Skor" value={`${duelBestScore}`} accent="var(--amber-bright)" />
              </div>
            </section>

            {hasUsedGuestTrial('fetih') && (
              <GuestTrialInlineBanner
                featureName="Sinaptik"
                onSignUpClick={() => openAuthSheet('register')}
              />
            )}

            <button
              type="button"
              disabled={!canLaunch}
              onClick={() => void startSinaptikRun(effectiveLevel, chosenAreas)}
              className="kokiz-btn kokiz-btn-primary kokiz-btn-lg"
              style={{ width: '100%' }}
              data-testid="sinaptik_start_button"
            >
              <Zap size={19} />
              <span>
                {canLaunch
                  ? 'Sinaptik Ağını Başlat'
                  : `Devam Etmek İçin 3 Alan Seç (${chosenAreas.length}/3)`}
              </span>
            </button>
          </>
        ) : (
          /* RANKING TAB */
          <section
            className="kokiz-card"
            style={{ borderColor: 'color-mix(in srgb, var(--amber) 35%, transparent)', display: 'flex', flexDirection: 'column', gap: 12 }}
          >
            <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--amber-bright)' }}>
              KADEME VE DERS BAZLI SIRALAMA
            </div>
            <p style={{ fontSize: 13, color: 'var(--ink-secondary)' }}>
              Lise ve Üniversite öğrencileri kendi kademesinde ders bazlı puanlarıyla yarışır.
            </p>

            <div className="kokiz-grid-2">
              {(['lise', 'universite'] as EducationLevel[]).map((lvl) => {
                const selected = rankingLevel === lvl;
                return (
                  <button
                    key={lvl}
                    type="button"
                    onClick={() => {
                      setRankingLevel(lvl);
                      setRankingSubject('Genel');
                    }}
                    data-testid={`ranking_level_${lvl}`}
                    style={{
                      minHeight: 48,
                      borderRadius: 12,
                      border: `1px solid ${selected ? 'var(--amber-bright)' : 'var(--surface-outline)'}`,
                      background: selected ? 'var(--amber-container)' : 'var(--bg-base)',
                      color: selected ? 'var(--amber-bright)' : 'var(--ink-secondary)',
                      fontFamily: 'Nunito, sans-serif',
                      fontSize: 13.5,
                      fontWeight: 700,
                      cursor: 'pointer'
                    }}
                  >
                    {EDUCATION_LEVEL_LABELS[lvl]} Sıralaması
                  </button>
                );
              })}
            </div>

            <div className="kokiz-chip-scroll">
              {rankingSubjectFilters.map((subj) => (
                <button
                  key={subj}
                  type="button"
                  className={`kokiz-chip ${rankingSubject.toLowerCase() === subj.toLowerCase() ? 'cyan-selected' : ''}`}
                  onClick={() => setRankingSubject(subj)}
                  data-testid={`ranking_subject_${subj}`}
                >
                  {subj}
                </button>
              ))}
            </div>

            {currentUserEntry && (
              <div
                style={{
                  background: 'var(--violet-container)',
                  border: '1.2px solid color-mix(in srgb, var(--violet-bright) 60%, transparent)',
                  borderRadius: 14,
                  padding: 14,
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  gap: 12
                }}
              >
                <div>
                  <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--violet-bright)' }}>
                    SENİN SIRAN ({EDUCATION_LEVEL_LABELS[rankingLevel].toUpperCase()} • {rankingSubject})
                  </div>
                  <div className="font-headline" style={{ fontSize: 17, fontWeight: 700, color: 'var(--ink-primary)', marginTop: 2 }}>
                    #{currentUserEntry.rank} • {currentUserEntry.score} Puan
                  </div>
                </div>
                <Award size={26} style={{ color: 'var(--amber-bright)' }} />
              </div>
            )}

            <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
              {leaderboard.map((entry) => {
                const medalColor =
                  entry.rank === 1
                    ? 'var(--amber-bright)'
                    : entry.rank === 2
                      ? 'var(--cyan-bright)'
                      : entry.rank === 3
                        ? 'var(--violet-bright)'
                        : 'var(--ink-tertiary)';
                return (
                  <div
                    key={`${entry.rank}_${entry.displayName}`}
                    style={{
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'space-between',
                      padding: '12px 14px',
                      borderRadius: 14,
                      background: entry.isCurrentUser
                        ? 'color-mix(in srgb, var(--cyan-container) 55%, transparent)'
                        : 'var(--bg-base)',
                      border: `1px solid ${entry.isCurrentUser ? 'var(--cyan-bright)' : 'var(--surface-outline-subtle)'}`
                    }}
                  >
                    <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
                      <span
                        className="font-headline"
                        style={{
                          width: 32,
                          height: 32,
                          borderRadius: '50%',
                          background: `color-mix(in srgb, ${medalColor} 16%, transparent)`,
                          color: medalColor,
                          fontSize: 12.5,
                          fontWeight: 700,
                          display: 'inline-flex',
                          alignItems: 'center',
                          justifyContent: 'center'
                        }}
                      >
                        #{entry.rank}
                      </span>
                      <div>
                        <div style={{ fontSize: 14, fontWeight: entry.isCurrentUser ? 700 : 600, color: 'var(--ink-primary)' }}>
                          {entry.displayName}
                        </div>
                        <div style={{ fontSize: 11.5, color: 'var(--ink-tertiary)' }}>
                          {EDUCATION_LEVEL_LABELS[entry.level]} • {entry.subject}
                        </div>
                      </div>
                    </div>
                    <span
                      className="font-headline"
                      style={{
                        fontSize: 14,
                        fontWeight: 700,
                        color: entry.isCurrentUser ? 'var(--cyan-bright)' : 'var(--ink-primary)'
                      }}
                    >
                      {entry.score} P
                    </span>
                  </div>
                );
              })}
            </div>
          </section>
        )}
      </div>
    );
  }

  // --- ACTIVE GAMEPLAY STAGE ---
  const healthyCount = sinaptikRun.nodes.filter((n) => !n.isDamaged).length;
  const damagedCount = sinaptikRun.nodes.filter((n) => n.isDamaged).length;
  const untilBonus = 5 - (sinaptikRun.answeredCount % 5);
  const timerColor =
    sinaptikRun.secondsRemaining <= 5
      ? 'var(--danger)'
      : sinaptikRun.secondsRemaining <= 12
        ? 'var(--amber-bright)'
        : 'var(--cyan-bright)';

  const totalHeartSlots = Math.max(3, sinaptikRun.lives);
  const lastFeedbackGood =
    sinaptikRun.answerSubmitted &&
    sinaptikRun.selectedOptionIndex !== null &&
    sinaptikRun.currentQuestion?.correctIndex === sinaptikRun.selectedOptionIndex;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }} data-testid="sinaptik_gameplay_root">
      {/* Top HUD */}
      <section className="kokiz-card" style={{ padding: 12, borderRadius: 18 }}>
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 8 }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 4 }} data-testid="sinaptik_lives_counter">
            {Array.from({ length: totalHeartSlots }).map((_, i) => {
              const active = i < sinaptikRun.lives;
              return (
                <Heart
                  key={i}
                  size={18}
                  fill={active ? 'var(--danger)' : 'transparent'}
                  style={{ color: active ? 'var(--danger)' : 'var(--surface-outline)' }}
                />
              );
            })}
            <span className="font-headline" style={{ fontSize: 13.5, fontWeight: 700, marginLeft: 4 }}>
              {sinaptikRun.lives} Can
            </span>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
            <AccentTag
              text={`${sinaptikRun.score} P`}
              accentColor="var(--cyan-bright)"
              containerColor="var(--cyan-container)"
            />
            <button
              type="button"
              className="kokiz-icon-btn"
              onClick={() => setSoundEnabled(!prefs.soundEnabled)}
              aria-label={prefs.soundEnabled ? 'Sesi kapat' : 'Sesi aç'}
              data-testid="sinaptik_mute_button"
            >
              {prefs.soundEnabled ? <Volume2 size={19} /> : <VolumeX size={19} style={{ color: 'var(--ink-tertiary)' }} />}
            </button>
            <button
              type="button"
              className="kokiz-icon-btn"
              onClick={() => setSinaptikPaused(!sinaptikRun.paused)}
              aria-label="Duraklat"
              data-testid="sinaptik_pause_button"
            >
              {sinaptikRun.paused ? <Play size={19} /> : <Pause size={19} />}
            </button>
          </div>
        </div>

        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            gap: 8,
            marginTop: 8,
            flexWrap: 'wrap'
          }}
        >
          <span style={{ fontSize: 12, color: 'var(--ink-secondary)' }}>
            Soru #{sinaptikRun.answeredCount + (sinaptikRun.answerSubmitted ? 0 : 1)} (Sonsuz) •{' '}
            {EDUCATION_LEVEL_LABELS[sinaptikRun.educationLevel]}
          </span>
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <span
              style={{
                display: 'inline-flex',
                alignItems: 'center',
                gap: 4,
                padding: '3px 8px',
                borderRadius: 8,
                background: `color-mix(in srgb, ${timerColor} 14%, transparent)`,
                border: `1px solid color-mix(in srgb, ${timerColor} 45%, transparent)`,
                color: timerColor,
                fontSize: 12,
                fontWeight: 700
              }}
              data-testid="sinaptik_timer_badge"
            >
              <Clock size={13} />
              <span>{sinaptikRun.secondsRemaining} sn</span>
            </span>
            <span style={{ fontSize: 12, fontWeight: 600, color: 'var(--success)' }}>
              +1 Can için {untilBonus} soru
            </span>
          </div>
        </div>

        <div
          style={{
            marginTop: 8,
            width: '100%',
            height: 5,
            borderRadius: 3,
            background: 'var(--surface-highlight)',
            overflow: 'hidden'
          }}
        >
          <div
            style={{
              height: '100%',
              width: `${clamp01(sinaptikRun.secondsRemaining / 30) * 100}%`,
              background: timerColor,
              transition: 'width 250ms linear'
            }}
          />
        </div>
      </section>

      {/* Interactive Brain Canvas */}
      <SinaptikBrainNetworkCanvas
        nodes={sinaptikRun.nodes}
        healthyCount={healthyCount}
        damagedCount={damagedCount}
        answeredCount={sinaptikRun.answeredCount}
        lastFeedbackGood={lastFeedbackGood}
        paused={sinaptikRun.paused}
      />

      {/* Question Card */}
      {sinaptikRun.loadingQuestion || !sinaptikRun.currentQuestion ? (
        <div className="kokiz-card" style={{ textAlign: 'center', padding: '28px 20px' }}>
          <span className="kokiz-spinner" style={{ color: 'var(--violet-bright)' }} />
          <p style={{ fontSize: 14, color: 'var(--ink-primary)', marginTop: 12 }}>
            Gemini {EDUCATION_LEVEL_LABELS[sinaptikRun.educationLevel]} için seçtiğin 3 alanda sinaptik soruları hazırlıyor...
          </p>
          <div style={{ fontSize: 12.5, fontWeight: 600, color: 'var(--cyan-bright)', marginTop: 6 }}>
            {sinaptikRun.selectedAreas.join(' • ')}
          </div>
        </div>
      ) : (
        <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 8 }}>
            <AccentTag
              text={sinaptikRun.currentQuestion.area}
              accentColor="var(--amber-bright)"
              containerColor="var(--amber-container)"
            />
            <span style={{ fontSize: 12, color: 'var(--ink-tertiary)' }}>
              {sinaptikRun.currentQuestion.isAiGenerated ? 'Gemini Uyarlamalı' : 'Çevrimdışı Havuz'}
            </span>
          </div>

          <h2 className="font-headline" style={{ fontSize: 17.5, lineHeight: '25px', fontWeight: 700, color: 'var(--ink-primary)' }}>
            {sinaptikRun.currentQuestion.question}
          </h2>

          <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
            {sinaptikRun.currentQuestion.options.map((optText, idx) => {
              const isChosen = sinaptikRun.selectedOptionIndex === idx;
              const isCorrectOpt = sinaptikRun.currentQuestion?.correctIndex === idx;
              const isAnswered = sinaptikRun.answerSubmitted;

              const bg = !isAnswered
                ? 'var(--bg-base)'
                : isCorrectOpt
                  ? 'var(--success-container)'
                  : isChosen
                    ? 'var(--danger-container)'
                    : 'color-mix(in srgb, var(--bg-base) 65%, transparent)';
              const border = !isAnswered
                ? 'var(--surface-outline)'
                : isCorrectOpt
                  ? 'var(--success)'
                  : isChosen
                    ? 'var(--danger)'
                    : 'var(--surface-outline-subtle)';

              return (
                <button
                  key={idx}
                  type="button"
                  disabled={isAnswered || sinaptikRun.paused}
                  onClick={() => submitSinaptikOption(idx)}
                  data-testid={`sinaptik_option_${idx}`}
                  style={{
                    width: '100%',
                    minHeight: 52,
                    display: 'flex',
                    alignItems: 'center',
                    gap: 12,
                    padding: '12px 14px',
                    borderRadius: 14,
                    border: `1.2px solid ${border}`,
                    background: bg,
                    color: 'var(--ink-primary)',
                    textAlign: 'left',
                    cursor: isAnswered || sinaptikRun.paused ? 'default' : 'pointer',
                    fontSize: 14
                  }}
                >
                  <span
                    className="font-headline"
                    style={{
                      width: 28,
                      height: 28,
                      borderRadius: '50%',
                      background: `color-mix(in srgb, ${border} 22%, transparent)`,
                      fontSize: 12,
                      fontWeight: 700,
                      display: 'inline-flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      flexShrink: 0
                    }}
                  >
                    {OPTION_LETTERS[idx] ?? String(idx + 1)}
                  </span>
                  <span style={{ flex: 1 }}>{optText}</span>
                  {isAnswered && isCorrectOpt && <CheckCircle2 size={19} style={{ color: 'var(--success)', flexShrink: 0 }} />}
                  {isAnswered && isChosen && !isCorrectOpt && <X size={19} style={{ color: 'var(--danger)', flexShrink: 0 }} />}
                </button>
              );
            })}
          </div>

          {sinaptikRun.answerSubmitted && sinaptikRun.lastOutcomeMessage && (
            <>
              <div
                style={{
                  padding: 12,
                  borderRadius: 14,
                  background: lastFeedbackGood ? 'var(--success-container)' : 'var(--danger-container)',
                  border: `1px solid ${lastFeedbackGood ? 'var(--success)' : 'var(--danger)'}`
                }}
              >
                <div style={{ fontSize: 13.5, fontWeight: 700, color: 'var(--ink-primary)' }}>
                  {sinaptikRun.lastOutcomeMessage}
                </div>
                {!lastFeedbackGood && sinaptikRun.lastMisconceptionHint && (
                  <p style={{ fontSize: 12.5, lineHeight: '18px', color: 'var(--ink-secondary)', marginTop: 4 }}>
                    Kök İpucu: {sinaptikRun.lastMisconceptionHint}
                  </p>
                )}
              </div>

              {!sinaptikRun.finished && (
                <button
                  type="button"
                  onClick={() => void nextSinaptikQuestion()}
                  className="kokiz-btn kokiz-btn-primary"
                  style={{ width: '100%' }}
                  data-testid="sinaptik_next_question_button"
                >
                  <span>Sonraki Soru</span>
                  <ArrowRight size={17} />
                </button>
              )}
            </>
          )}

          <AiTransparencyBadge compact />
        </section>
      )}

      {/* Pause Overlay Dialog */}
      {sinaptikRun.paused && !sinaptikRun.finished && (
        <SinaptikOverlayDialog
          title="Sinaptik Duraklatıldı"
          subtitle={`Skor: ${sinaptikRun.score} • Can: ${sinaptikRun.lives} • Sağlam Sinaps: ${healthyCount}`}
          primaryLabel="Devam Et"
          onPrimary={() => setSinaptikPaused(false)}
          secondaryLabel="Baştan Başlat"
          onSecondary={() => void startSinaptikRun(sinaptikRun.educationLevel, sinaptikRun.selectedAreas)}
          tertiaryLabel="Kurulum ve Sıralamaya Dön"
          onTertiary={resetSinaptikRun}
        />
      )}

      {/* Game Over Overlay Dialog */}
      {sinaptikRun.finished && (
        <SinaptikOverlayDialog
          title="Canlar Tükendi"
          subtitle={`Skor: ${sinaptikRun.score} • Çözülen: ${sinaptikRun.answeredCount} Soru • Sağlam Bağ: ${healthyCount} • Hasarlı: ${damagedCount}`}
          caughtMisconceptions={sinaptikRun.caughtMisconceptions}
          primaryLabel="Tekrar Oyna"
          onPrimary={() => void startSinaptikRun(sinaptikRun.educationLevel, sinaptikRun.selectedAreas)}
          secondaryLabel="Sıralamayı Gör"
          onSecondary={() => {
            setRankingLevel(sinaptikRun.educationLevel);
            setRankingSubject('Genel');
            setSetupTab('ranking');
            resetSinaptikRun();
          }}
          tertiaryLabel="Eksiklerim'e Git"
          onTertiary={() => {
            resetSinaptikRun();
            navigate('eksiklerim');
          }}
        />
      )}
    </div>
  );
};

function clamp01(v: number): number {
  return Math.max(0, Math.min(1, v));
}

const RuleStatPill: React.FC<{ label: string; value: string; accent: string }> = ({
  label,
  value,
  accent
}) => (
  <div
    style={{
      background: 'var(--surface-card)',
      border: `1px solid color-mix(in srgb, ${accent} 25%, transparent)`,
      borderRadius: 12,
      padding: '10px 8px',
      textAlign: 'center'
    }}
  >
    <div style={{ fontSize: 11.5, color: 'var(--ink-tertiary)' }}>{label}</div>
    <div className="font-headline" style={{ fontSize: 14, fontWeight: 700, color: accent, marginTop: 2 }}>
      {value}
    </div>
  </div>
);

const SinaptikBrainNetworkCanvas: React.FC<{
  nodes: SynapseNode[];
  healthyCount: number;
  damagedCount: number;
  answeredCount: number;
  lastFeedbackGood: boolean;
  paused: boolean;
}> = ({ nodes, healthyCount, damagedCount, answeredCount, lastFeedbackGood, paused }) => {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const fxRef = useRef({ shake: 0, flashAlpha: 0, flashColor: '#10b981', animTime: 0, prevCount: 0 });

  useEffect(() => {
    if (answeredCount > fxRef.current.prevCount) {
      fxRef.current.prevCount = answeredCount;
      if (lastFeedbackGood) {
        fxRef.current.flashColor = '#10b981';
        fxRef.current.flashAlpha = 0.18;
      } else {
        fxRef.current.flashColor = '#f43f5e';
        fxRef.current.flashAlpha = 0.28;
        fxRef.current.shake = 12;
      }
    } else if (answeredCount === 0) {
      fxRef.current.prevCount = 0;
    }
  }, [answeredCount, lastFeedbackGood]);

  useEffect(() => {
    let rafId = 0;
    let lastTs = performance.now();

    const frame = (now: number) => {
      const dt = Math.min(0.05, Math.max(0.001, (now - lastTs) / 1000));
      lastTs = now;
      const fx = fxRef.current;
      if (!paused) {
        fx.animTime += dt;
        fx.shake *= Math.exp(-10 * dt);
        fx.flashAlpha = Math.max(0, fx.flashAlpha - dt * 1.4);
      }

      const canvas = canvasRef.current;
      if (canvas) {
        const dpr = window.devicePixelRatio || 1;
        const rect = canvas.getBoundingClientRect();
        if (rect.width > 0 && rect.height > 0) {
          const tw = Math.round(rect.width * dpr);
          const th = Math.round(rect.height * dpr);
          if (canvas.width !== tw || canvas.height !== th) {
            canvas.width = tw;
            canvas.height = th;
          }
          const ctx = canvas.getContext('2d');
          if (ctx) {
            ctx.save();
            ctx.scale(dpr, dpr);
            const w = rect.width;
            const h = rect.height;

            const bg = ctx.createLinearGradient(0, 0, 0, h);
            bg.addColorStop(0, '#05060c');
            bg.addColorStop(1, '#0b1022');
            ctx.fillStyle = bg;
            ctx.fillRect(0, 0, w, h);

            const sx = fx.shake > 0.35 ? Math.sin(fx.animTime * 42) * fx.shake : 0;
            const sy = fx.shake > 0.35 ? Math.cos(fx.animTime * 51) * fx.shake * 0.6 : 0;
            const cx = w * 0.5 + sx;
            const cy = h * 0.52 + sy;
            const maxR = Math.max(48, Math.min(w, h) * 0.44);

            for (let ring = 1; ring <= 3; ring++) {
              ctx.beginPath();
              ctx.arc(cx, cy, maxR * (ring / 3), 0, Math.PI * 2);
              ctx.strokeStyle = 'rgba(196, 181, 253, 0.14)';
              ctx.lineWidth = 1.2;
              ctx.stroke();
            }

            nodes.forEach((node, idx) => {
              const rad = (node.angleDeg * Math.PI) / 180;
              const ringFactor = Math.min(0.96, 0.42 + Math.min(3, node.ringLayer) * 0.19);
              const dist = maxR * ringFactor;
              const nx = cx + Math.cos(rad) * dist;
              const ny = cy + Math.sin(rad) * dist;

              if (node.isDamaged) {
                const midX = (cx + nx) * 0.5 + Math.sin(idx * 2.3) * 10;
                const midY = (cy + ny) * 0.5 + Math.cos(idx * 2.1) * 10;
                ctx.save();
                ctx.setLineDash([7, 5]);
                ctx.lineDashOffset = -fx.animTime * 20;
                ctx.strokeStyle = 'rgba(251, 113, 133, 0.75)';
                ctx.lineWidth = 2;
                ctx.beginPath();
                ctx.moveTo(cx, cy);
                ctx.lineTo(midX, midY);
                ctx.lineTo(nx, ny);
                ctx.stroke();
                ctx.restore();

                ctx.beginPath();
                ctx.arc(nx, ny, 9, 0, Math.PI * 2);
                ctx.fillStyle = 'rgba(251, 113, 133, 0.25)';
                ctx.fill();
                ctx.beginPath();
                ctx.arc(nx, ny, 4.8, 0, Math.PI * 2);
                ctx.strokeStyle = '#fb7185';
                ctx.lineWidth = 2;
                ctx.stroke();
              } else {
                ctx.strokeStyle = 'rgba(125, 211, 252, 0.65)';
                ctx.lineWidth = 2.2;
                ctx.lineCap = 'round';
                ctx.beginPath();
                ctx.moveTo(cx, cy);
                ctx.lineTo(nx, ny);
                ctx.stroke();

                const pulseT = (fx.animTime * 0.65 + idx * 0.19) % 1;
                const px = cx + (nx - cx) * pulseT;
                const py = cy + (ny - cy) * pulseT;
                ctx.beginPath();
                ctx.arc(px, py, 2.3, 0, Math.PI * 2);
                ctx.fillStyle = 'rgba(255, 255, 255, 0.88)';
                ctx.fill();

                ctx.beginPath();
                ctx.arc(nx, ny, 9.5, 0, Math.PI * 2);
                ctx.fillStyle = 'rgba(125, 211, 252, 0.24)';
                ctx.fill();
                ctx.beginPath();
                ctx.arc(nx, ny, 4.8, 0, Math.PI * 2);
                ctx.fillStyle = '#7dd3fc';
                ctx.fill();
              }
            });

            // Central Dual Hemisphere Brain Core
            const pulseScale = 1 + Math.sin(fx.animTime * 2.8) * 0.05;
            const coreR = 24 * pulseScale;
            const glow = ctx.createRadialGradient(cx, cy, 0, cx, cy, coreR * 2.2);
            glow.addColorStop(0, 'rgba(196, 181, 253, 0.55)');
            glow.addColorStop(1, 'transparent');
            ctx.fillStyle = glow;
            ctx.beginPath();
            ctx.arc(cx, cy, coreR * 2.2, 0, Math.PI * 2);
            ctx.fill();

            const lobeOffset = coreR * 0.44;
            ctx.fillStyle = 'rgba(139, 92, 246, 0.9)';
            ctx.strokeStyle = 'rgba(125, 211, 252, 0.85)';
            ctx.lineWidth = 1.8;

            ctx.beginPath();
            ctx.arc(cx - lobeOffset, cy, coreR * 0.78, 0, Math.PI * 2);
            ctx.fill();
            ctx.stroke();

            ctx.beginPath();
            ctx.arc(cx + lobeOffset, cy, coreR * 0.78, 0, Math.PI * 2);
            ctx.fill();
            ctx.stroke();

            ctx.strokeStyle = 'rgba(255,255,255,0.75)';
            ctx.lineWidth = 2;
            ctx.beginPath();
            ctx.moveTo(cx, cy - coreR * 0.65);
            ctx.lineTo(cx, cy + coreR * 0.65);
            ctx.stroke();

            if (fx.flashAlpha > 0.01) {
              ctx.globalAlpha = fx.flashAlpha;
              ctx.fillStyle = fx.flashColor;
              ctx.fillRect(0, 0, w, h);
              ctx.globalAlpha = 1;
            }

            ctx.restore();
          }
        }
      }
      rafId = window.requestAnimationFrame(frame);
    };

    rafId = window.requestAnimationFrame(frame);
    return () => window.cancelAnimationFrame(rafId);
  }, [nodes, paused]);

  return (
    <div
      style={{
        position: 'relative',
        width: '100%',
        height: 228,
        borderRadius: 22,
        overflow: 'hidden',
        border: `1.2px solid ${
          damagedCount > 0 && !lastFeedbackGood
            ? 'color-mix(in srgb, var(--danger) 55%, transparent)'
            : 'color-mix(in srgb, var(--violet) 45%, transparent)'
        }`
      }}
    >
      <canvas ref={canvasRef} style={{ width: '100%', height: '100%', display: 'block' }} />
      <div
        style={{
          position: 'absolute',
          top: 10,
          left: 10,
          display: 'flex',
          alignItems: 'center',
          gap: 6
        }}
      >
        <AccentTag
          text={`Sinaps: ${healthyCount}`}
          accentColor="var(--cyan-bright)"
          containerColor="color-mix(in srgb, var(--surface-card) 88%, transparent)"
        />
        {damagedCount > 0 && (
          <AccentTag
            text={`Hasarlı: ${damagedCount}`}
            accentColor="var(--danger)"
            containerColor="color-mix(in srgb, var(--surface-card) 88%, transparent)"
          />
        )}
      </div>
    </div>
  );
};

const SinaptikOverlayDialog: React.FC<{
  title: string;
  subtitle: string;
  caughtMisconceptions?: string[];
  primaryLabel: string;
  onPrimary: () => void;
  secondaryLabel: string;
  onSecondary: () => void;
  tertiaryLabel?: string;
  onTertiary?: () => void;
}> = ({
  title,
  subtitle,
  caughtMisconceptions = [],
  primaryLabel,
  onPrimary,
  secondaryLabel,
  onSecondary,
  tertiaryLabel,
  onTertiary
}) => (
  <div className="kokiz-dialog-backdrop" role="dialog" aria-modal="true">
    <div
      className="kokiz-dialog"
      style={{ borderColor: 'var(--violet)', textAlign: 'center', display: 'flex', flexDirection: 'column', gap: 10 }}
    >
      <div style={{ display: 'flex', justifyContent: 'center' }}>
        <Brain size={38} style={{ color: 'var(--cyan-bright)' }} />
      </div>
      <h2 className="font-headline" style={{ fontSize: 22, fontWeight: 700, color: 'var(--ink-primary)' }}>
        {title}
      </h2>
      <div style={{ fontSize: 12.5, fontWeight: 600, color: 'var(--cyan-bright)' }}>{subtitle}</div>

      {caughtMisconceptions.length > 0 && (
        <div
          className="kokiz-surface-inner"
          style={{
            textAlign: 'left',
            borderColor: 'color-mix(in srgb, var(--amber) 40%, transparent)'
          }}
        >
          <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--amber-bright)' }}>
            EKSİKLERİM'E KAYDEDİLEN YANILGILAR
          </div>
          <div style={{ marginTop: 4, display: 'flex', flexDirection: 'column', gap: 3 }}>
            {caughtMisconceptions.map((m) => (
              <div key={m} style={{ fontSize: 12.5, color: 'var(--ink-secondary)' }}>
                - {m}
              </div>
            ))}
          </div>
        </div>
      )}

      <div style={{ display: 'flex', flexDirection: 'column', gap: 10, marginTop: 8 }}>
        <button type="button" onClick={onPrimary} className="kokiz-btn kokiz-btn-primary" style={{ width: '100%' }}>
          <RotateCcw size={17} />
          <span>{primaryLabel}</span>
        </button>
        <button type="button" onClick={onSecondary} className="kokiz-btn kokiz-btn-outline" style={{ width: '100%' }}>
          {secondaryLabel}
        </button>
        {tertiaryLabel && onTertiary && (
          <button
            type="button"
            onClick={onTertiary}
            className="kokiz-btn kokiz-btn-ghost"
            style={{ width: '100%', color: 'var(--cyan-bright)' }}
          >
            {tertiaryLabel}
          </button>
        )}
      </div>
    </div>
  </div>
);
