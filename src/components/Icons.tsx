import React from 'react';

export const YouTubeLogo: React.FC<{ className?: string }> = ({ className = '' }) => (
  <span className={`inline-flex items-center gap-1.5 select-none ${className}`}>
    <svg
      width="30"
      height="21"
      viewBox="0 0 30 21"
      fill="none"
      aria-hidden="true"
      className="shrink-0 drop-shadow-[0_2px_8px_rgba(255,0,51,0.45)]"
    >
      <rect width="30" height="21" rx="6" fill="#FF0033" />
      <path d="M12.2 6.3L19.8 10.5L12.2 14.7V6.3Z" fill="#FFFFFF" />
    </svg>
    <span className="font-display text-[21px] font-bold tracking-[-0.03em] text-white leading-none">
      YouTube
    </span>
  </span>
);

export const AiSparkleIcon: React.FC<{ className?: string }> = ({ className = 'w-6 h-6' }) => (
  <svg viewBox="0 0 24 24" fill="none" aria-hidden="true" className={className}>
    <defs>
      <linearGradient id="ai-sparkle-grad" x1="2" y1="2" x2="22" y2="22" gradientUnits="userSpaceOnUse">
        <stop offset="0%" stopColor="#d8b4fe" />
        <stop offset="55%" stopColor="#a78bfa" />
        <stop offset="100%" stopColor="#818cf8" />
      </linearGradient>
    </defs>
    <path
      d="M12 2.2C12.8 7.5 16.5 11.2 21.8 12C16.5 12.8 12.8 16.5 12 21.8C11.2 16.5 7.5 12.8 2.2 12C7.5 11.2 11.2 7.5 12 2.2Z"
      fill="url(#ai-sparkle-grad)"
    />
  </svg>
);

export const ChipSparkleIcon: React.FC<{ className?: string }> = ({ className = 'w-3.5 h-3.5' }) => (
  <svg viewBox="0 0 24 24" fill="none" aria-hidden="true" className={className}>
    <path
      d="M10.5 2.5C11.2 6.8 14.2 9.8 18.5 10.5C14.2 11.2 11.2 14.2 10.5 18.5C9.8 14.2 6.8 11.2 2.5 10.5C6.8 9.8 9.8 6.8 10.5 2.5Z"
      fill="currentColor"
    />
    <path
      d="M18.5 14.5C18.85 16.55 20.45 18.15 22.5 18.5C20.45 18.85 18.85 20.45 18.5 22.5C18.15 20.45 16.55 18.85 14.5 18.5C16.55 18.15 18.15 16.55 18.5 14.5Z"
      fill="currentColor"
      opacity="0.9"
    />
  </svg>
);

export const HomeNavIcon: React.FC<{ active?: boolean; className?: string }> = ({
  active = false,
  className = 'w-[22px] h-[22px]',
}) => (
  <svg viewBox="0 0 24 24" fill="none" aria-hidden="true" className={className}>
    {active ? (
      <path
        d="M12 3.1L3.5 10.2C3.18 10.47 3 10.87 3 11.29V20C3 20.55 3.45 21 4 21H9.5V15.2C9.5 14.65 9.95 14.2 10.5 14.2H13.5C14.05 14.2 14.5 14.65 14.5 15.2V21H20C20.55 21 21 20.55 21 20V11.29C21 10.87 20.82 10.47 20.5 10.2L12 3.1Z"
        fill="currentColor"
      />
    ) : (
      <path
        d="M12 3.6L4 10.3V20H9.5V14.5H14.5V20H20V10.3L12 3.6Z"
        stroke="currentColor"
        strokeWidth="1.75"
        strokeLinejoin="round"
      />
    )}
  </svg>
);

export const ShortsNavIcon: React.FC<{ active?: boolean; className?: string }> = ({
  active = false,
  className = 'w-[22px] h-[22px]',
}) => (
  <svg viewBox="0 0 24 24" fill="none" aria-hidden="true" className={className}>
    <path
      d="M14.7 3.6L7.4 7.8C6.3 8.4 6 9.9 6.8 10.9L8.2 12.1L6.9 12.8C5.7 13.5 5.4 15.1 6.2 16.2L7.5 18.2C8.3 19.4 9.8 19.8 11 19.1L17.4 15.4C18.5 14.8 18.9 13.3 18.1 12.2L16.7 11L18 10.2C19.1 9.5 19.5 8 18.7 6.9L17.5 4.9C16.8 3.7 15.8 3 14.7 3.6Z"
      fill={active ? 'currentColor' : 'none'}
      stroke="currentColor"
      strokeWidth="1.75"
      strokeLinejoin="round"
    />
    <path
      d="M10.8 9.2L15.1 11.7L10.8 14.2V9.2Z"
      fill={active ? '#1d1037' : 'currentColor'}
    />
  </svg>
);

export const SubscriptionsNavIcon: React.FC<{ active?: boolean; className?: string }> = ({
  active = false,
  className = 'w-[22px] h-[22px]',
}) => (
  <svg viewBox="0 0 24 24" fill="none" aria-hidden="true" className={className}>
    <path d="M7 4H17" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" />
    <path d="M5 7.5H19" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" />
    <rect
      x="3.5"
      y="10.5"
      width="17"
      height="10"
      rx="2.5"
      fill={active ? 'currentColor' : 'none'}
      stroke="currentColor"
      strokeWidth="1.7"
    />
    <path
      d="M10.4 13.4L14.5 15.5L10.4 17.6V13.4Z"
      fill={active ? '#1d1037' : 'currentColor'}
    />
  </svg>
);

export const VerifiedBadge: React.FC<{ className?: string }> = ({ className = 'w-3.5 h-3.5' }) => (
  <svg
    viewBox="0 0 16 16"
    fill="none"
    role="img"
    aria-label="Kênh đã xác minh"
    className={`inline-block shrink-0 ${className}`}
  >
    <circle cx="8" cy="8" r="6.8" fill="#a8a0be" />
    <path
      d="M5.1 8.15L7.05 10.1L11.1 6.05"
      stroke="#140f24"
      strokeWidth="1.7"
      strokeLinecap="round"
      strokeLinejoin="round"
    />
  </svg>
);

export const BroadcastWavesIcon: React.FC<{ className?: string }> = ({
  className = 'w-3.5 h-3.5',
}) => (
  <svg viewBox="0 0 20 20" fill="none" aria-hidden="true" className={`shrink-0 ${className}`}>
    <circle cx="10" cy="10" r="1.9" fill="currentColor" />
    <path
      d="M6.8 6.8C5.1 8.5 5.1 11.5 6.8 13.2M13.2 6.8C14.9 8.5 14.9 11.5 13.2 13.2"
      stroke="currentColor"
      strokeWidth="1.65"
      strokeLinecap="round"
    />
    <path
      d="M4.3 4.3C1.3 7.4 1.3 12.6 4.3 15.7M15.7 4.3C18.7 7.4 18.7 12.6 15.7 15.7"
      stroke="currentColor"
      strokeWidth="1.5"
      strokeLinecap="round"
      opacity="0.82"
    />
  </svg>
);

export const FlameSectionIcon: React.FC<{ className?: string }> = ({ className = 'w-6 h-6' }) => (
  <svg viewBox="0 0 24 24" fill="none" aria-hidden="true" className={className}>
    <defs>
      <linearGradient id="flame-grad" x1="12" y1="2" x2="12" y2="22" gradientUnits="userSpaceOnUse">
        <stop offset="0%" stopColor="#ff3b30" />
        <stop offset="55%" stopColor="#ff6b2b" />
        <stop offset="100%" stopColor="#ffb020" />
      </linearGradient>
    </defs>
    <path
      d="M12.7 2.4C12.9 5.5 10.6 7.4 9.5 9.1C8.8 10.1 8.5 11.3 8.8 12.4C8.1 11.9 7.6 11 7.6 9.8C5.5 11.4 4.5 13.9 5.1 16.5C5.7 19.3 8.4 21.5 12 21.5C16.2 21.5 19.2 18.4 19.2 14.3C19.2 9.4 15.8 5.2 12.7 2.4Z"
      fill="url(#flame-grad)"
    />
    <path
      d="M12.2 12.6C11.1 14 10.2 15.2 10.4 16.9C10.6 18.3 11.6 19.2 12.8 19.2C14.3 19.2 15.4 18 15.4 16.4C15.4 14.7 13.9 13.4 12.2 12.6Z"
      fill="#ffe17d"
      opacity="0.92"
    />
  </svg>
);
