import React from 'react';
import { Bell } from 'lucide-react';
import { AiSparkleIcon, YouTubeLogo } from './Icons';
import { USER_PROFILE } from '../data/mockData';

interface HeaderProps {
  unreadCount: number;
  onLogoClick: () => void;
  onOpenAi: () => void;
  onOpenNotifications: () => void;
  onOpenProfile: () => void;
}

export const Header: React.FC<HeaderProps> = ({
  unreadCount,
  onLogoClick,
  onOpenAi,
  onOpenNotifications,
  onOpenProfile,
}) => {
  return (
    <header className="relative z-20 flex items-center justify-between px-3.5 pt-2.5 pb-2 shrink-0">
      <button
        type="button"
        onClick={onLogoClick}
        aria-label="YouTube Trang chủ"
        className="inline-flex items-center rounded-xl py-1 pr-2 transition-opacity hover:opacity-90 active:scale-[0.98]"
      >
        <YouTubeLogo />
      </button>

      <div className="flex items-center gap-2">
        <button
          type="button"
          onClick={onOpenAi}
          aria-label="Khám phá thông minh bằng AI"
          className="relative flex h-9 w-9 items-center justify-center rounded-full transition-all hover:bg-purple-500/15 active:scale-95"
        >
          <AiSparkleIcon className="h-[22px] w-[22px] drop-shadow-[0_0_10px_rgba(167,139,250,0.65)]" />
        </button>

        <button
          type="button"
          onClick={onOpenNotifications}
          aria-label={unreadCount > 0 ? 'Thông báo, hơn 9 thông báo chưa đọc' : 'Thông báo'}
          className="relative flex h-9 w-9 items-center justify-center rounded-full text-white transition-all hover:bg-white/10 active:scale-95"
        >
          <Bell className="h-[21px] w-[21px]" strokeWidth={1.85} aria-hidden="true" />
          {unreadCount > 0 && (
            <span
              aria-hidden="true"
              className="absolute -top-0.5 -right-0.5 flex min-w-[20px] h-[16px] items-center justify-center rounded-full bg-[#ff1744] px-1 text-[9.5px] font-bold leading-none text-white ring-2 ring-[#0b0816] shadow-[0_2px_8px_rgba(255,23,68,0.65)]"
            >
              9+
            </span>
          )}
        </button>

        <button
          type="button"
          onClick={onOpenProfile}
          aria-label={`Tài khoản ${USER_PROFILE.name}`}
          className="ml-0.5 flex h-8 w-8 items-center justify-center overflow-hidden rounded-full ring-1 ring-purple-300/45 transition-transform hover:scale-105 active:scale-95 shadow-[0_0_14px_rgba(168,85,247,0.35)]"
        >
          <img
            src={USER_PROFILE.avatar}
            alt={`Ảnh đại diện ${USER_PROFILE.name}`}
            className="h-full w-full object-cover"
          />
        </button>
      </div>
    </header>
  );
};
