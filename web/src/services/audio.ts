class KokizAudioEngine {
  private audioCtx: AudioContext | null = null;

  private getContext(): AudioContext | null {
    if (typeof window === 'undefined') return null;
    const Ctx = window.AudioContext || (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
    if (!Ctx) return null;
    if (!this.audioCtx) {
      this.audioCtx = new Ctx();
    }
    if (this.audioCtx.state === 'suspended') {
      void this.audioCtx.resume().catch(() => {});
    }
    return this.audioCtx;
  }

  private playTone(freq: number, durationSec: number, type: OscillatorType, gainPeak = 0.08, delaySec = 0) {
    const ctx = this.getContext();
    if (!ctx) return;
    try {
      const now = ctx.currentTime + delaySec;
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = type;
      osc.frequency.setValueAtTime(freq, now);
      gain.gain.setValueAtTime(0.0001, now);
      gain.gain.exponentialRampToValueAtTime(gainPeak, now + 0.015);
      gain.gain.exponentialRampToValueAtTime(0.0001, now + durationSec);
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start(now);
      osc.stop(now + durationSec + 0.02);
    } catch {
      // Audio playback blocked or unsupported
    }
  }

  playCorrect(enabled: boolean) {
    if (!enabled) return;
    this.playTone(523.25, 0.14, 'sine', 0.08, 0);
    this.playTone(659.25, 0.18, 'sine', 0.08, 0.09);
  }

  playWrong(soundEnabled: boolean, vibrationEnabled: boolean) {
    if (soundEnabled) {
      this.playTone(210, 0.16, 'triangle', 0.09, 0);
      this.playTone(155, 0.22, 'sawtooth', 0.06, 0.11);
    }
    if (vibrationEnabled && typeof navigator !== 'undefined' && typeof navigator.vibrate === 'function') {
      try {
        navigator.vibrate([110, 40, 110]);
      } catch {
        // Vibration not supported
      }
    }
  }

  playLifeBonus(enabled: boolean) {
    if (!enabled) return;
    this.playTone(587.33, 0.12, 'sine', 0.07, 0);
    this.playTone(783.99, 0.14, 'sine', 0.07, 0.09);
    this.playTone(1046.5, 0.24, 'sine', 0.08, 0.18);
  }

  speakTurkish(text: string, ttsEnabled: boolean) {
    if (!ttsEnabled || typeof window === 'undefined' || !('speechSynthesis' in window)) return;
    const cleaned = text.trim();
    if (!cleaned) return;
    try {
      window.speechSynthesis.cancel();
      const utterance = new SpeechSynthesisUtterance(cleaned);
      utterance.lang = 'tr-TR';
      utterance.rate = 0.98;
      window.speechSynthesis.speak(utterance);
    } catch {
      // SpeechSynthesis unavailable
    }
  }

  stopSpeaking() {
    if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
      try {
        window.speechSynthesis.cancel();
      } catch {
        // Ignore
      }
    }
  }
}

export const kokizAudio = new KokizAudioEngine();
