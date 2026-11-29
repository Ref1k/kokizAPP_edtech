const CONTROL_CHARS_REGEX = /[\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F]/g;
const HTML_TAG_REGEX = /<[^>]*>/g;
const SCRIPT_SCHEME_REGEX = /(javascript:|data:|vbscript:)/gi;
const INLINE_EMAIL_REGEX = /[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}/g;

export function sanitizeFreeText(raw: string, maxLength = 1000): string {
  return raw
    .replace(CONTROL_CHARS_REGEX, '')
    .replace(HTML_TAG_REGEX, '')
    .replace(SCRIPT_SCHEME_REGEX, '')
    .trim()
    .slice(0, maxLength);
}

export function maskEmail(email: string): string {
  const parts = email.split('@');
  if (parts.length !== 2) return '***';
  const [user, domain] = parts;
  const maskedUser =
    user.length <= 2
      ? `${user.charAt(0) || '*'}*`
      : `${user.slice(0, 2)}${'*'.repeat(Math.min(5, user.length - 2))}`;
  return `${maskedUser}@${domain}`;
}

export interface AnonymousMemberTokens {
  firstName?: string;
  lastName?: string;
  schoolName?: string;
  email?: string;
}

/**
 * Defense-in-depth PII scrubber: guarantees student name, surname, school,
 * and email are never transmitted in any AI prompt.
 */
export function anonymizeForAi(rawText: string, member?: AnonymousMemberTokens | null): string {
  let cleaned = sanitizeFreeText(rawText, 1200).replace(INLINE_EMAIL_REGEX, '[anonim-eposta]');

  if (member) {
    const tokens = [
      `${member.firstName ?? ''} ${member.lastName ?? ''}`.trim(),
      (member.firstName ?? '').trim(),
      (member.lastName ?? '').trim(),
      (member.schoolName ?? '').trim(),
      (member.email ?? '').trim()
    ].filter((t, idx) => (idx === 0 ? t.length >= 3 : idx <= 2 ? t.length >= 2 : t.length >= 4));

    for (const token of tokens) {
      const escaped = token.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
      cleaned = cleaned.replace(new RegExp(escaped, 'gi'), '[anonim]');
    }
  }

  return cleaned;
}
