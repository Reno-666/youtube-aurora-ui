import React from 'react';
import { motion } from 'framer-motion';
import { CircleUserRound } from 'lucide-react';
import { NavTabId } from '../data/mockData';
import { HomeNavIcon, ShortsNavIcon, SubscriptionsNavIcon } from './Icons';

interface LeftNavRailProps {
  activeTab: NavTabId;
  onSelectTab: (tab: NavTabId) => void;
}

const NAV_ITEMS: { id: NavTabId; label: string; ariaLabel: string }[] = [
  { id: 'home', label: 'Trang\nchủ', ariaLabel: 'Trang chủ' },
  { id: 'shorts', label: 'Shorts', ariaLabel: 'Shorts' },
  { id: 'subscriptions', label: 'Kênh\nđăng ký', ariaLabel: 'Kênh đăng ký' },
  { id: 'you', label: 'Bạn', ariaLabel: 'Bạn' },
];

export const LeftNavRail: React.FC<LeftNavRailProps> = ({ activeTab, onSelectTab }) => {
  const renderIcon = (id: NavTabId, isActive: boolean) => {
    switch (id) {
      case 'home':
        return <HomeNavIcon active={isActive} className="h-[22px] w-[22px]" />;
      case 'shorts':
        return <ShortsNavIcon active={isActive} className="h-[22px] w-[22px]" />;
      case 'subscriptions':
        return <SubscriptionsNavIcon active={isActive} className="h-[22px] w-[22px]" />;
      case 'you':
        return (
          <CircleUserRound
            className="h-[22px] w-[22px]"
            strokeWidth={isActive ? 2.2 : 1.75}
            aria-hidden="true"
          />
        );
    }
  };

  return (
    <nav
      aria-label="Điều hướng chính"
      className="relative z-10 flex w-[64px] sm:w-[68px] shrink-0 flex-col items-center gap-3 px-1.5 pt-1 pb-4 select-none"
    >
      {NAV_ITEMS.map((item) => {
        const isActive = activeTab === item.id;
        return (
          <button
            key={item.id}
            type="button"
            onClick={() => onSelectTab(item.id)}
            aria-label={item.ariaLabel}
            aria-current={isActive ? 'page' : undefined}
            className={`group relative flex w-full min-h-[62px] flex-col items-center justify-center gap-1 rounded-[18px] px-1 py-2.5 transition-colors duration-200 ${
              isActive ? 'text-white' : 'text-[#cfc9df] hover:text-white hover:bg-white/[0.05]'
            }`}
          >
            {isActive && (
              <motion.span
                layoutId="rail-active-pill"
                transition={{ type: 'spring', stiffness: 420, damping: 32 }}
                className="rail-active-pill absolute inset-0 rounded-[18px] border border-white/[0.14]"
                aria-hidden="true"
              />
            )}
            <span className="relative z-10 transition-transform duration-150 group-active:scale-90">
              {renderIcon(item.id, isActive)}
            </span>
            <span
              className={`relative z-10 whitespace-pre-line text-center text-[10.5px] leading-[1.2] tracking-[-0.01em] ${
                isActive ? 'font-semibold text-white' : 'font-normal text-[#c8c2da]'
              }`}
            >
              {item.label}
            </span>
          </button>
        );
      })}
    </nav>
  );
};
