import React, { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Bell, BellRing, Bookmark, MoreVertical, Share2, EyeOff } from 'lucide-react';
import { VideoItem } from '../data/mockData';
import { BroadcastWavesIcon, VerifiedBadge } from './Icons';

interface HeroPremiereCardProps {
  video: VideoItem;
  reminded: boolean;
  onToggleRemind: () => void;
  onPlayVideo: (video: VideoItem) => void;
  onActionNotice: (message: string) => void;
}

export const HeroPremiereCard: React.FC<HeroPremiereCardProps> = ({
  video,
  reminded,
  onToggleRemind,
  onPlayVideo,
  onActionNotice,
}) => {
  const [menuOpen, setMenuOpen] = useState(false);

  return (
    <motion.article
      layout
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.35, ease: 'easeOut' }}
      className="group relative overflow-hidden rounded-[24px] border border-white/[0.12] bg-[#140e24] shadow-glass-card"
    >
      {/* Hero artwork */}
      <div className="relative aspect-[16/10.2] w-full overflow-hidden">
        <button
          type="button"
          onClick={() => onPlayVideo(video)}
          aria-label={`Xem trước công chiếu ${video.title} của kênh ${video.channel}`}
          className="block h-full w-full text-left focus-visible:outline-offset-[-3px]"
        >
          <img
            src={video.thumbnail}
            alt={`Ảnh bìa MV công chiếu ${video.title}`}
            className="h-full w-full object-cover object-[center_18%] transition-transform duration-500 group-hover:scale-[1.03]"
          />
          <span
            aria-hidden="true"
            className="pointer-events-none absolute inset-0 bg-gradient-to-t from-[#140e24] via-[#140e24]/18 to-transparent"
          />
        </button>

        {/* Top-right 3 dots menu button */}
        <div className="absolute top-2.5 right-2.5 z-20">
          <button
            type="button"
            onClick={(e) => {
              e.stopPropagation();
              setMenuOpen((prev) => !prev);
            }}
            aria-label="Tùy chọn video công chiếu"
            aria-expanded={menuOpen}
            className="flex h-8 w-8 items-center justify-center rounded-full border border-white/15 bg-[#1b1433]/65 text-white backdrop-blur-md transition-colors hover:bg-[#231942]/85 active:scale-95"
          >
            <MoreVertical className="h-4 w-4" aria-hidden="true" />
          </button>

          <AnimatePresence>
            {menuOpen && (
              <motion.div
                initial={{ opacity: 0, scale: 0.92, y: -4 }}
                animate={{ opacity: 1, scale: 1, y: 0 }}
                exit={{ opacity: 0, scale: 0.92, y: -4 }}
                transition={{ duration: 0.16 }}
                className="absolute right-0 mt-1.5 w-44 overflow-hidden rounded-2xl border border-white/15 bg-[#19122e]/95 p-1 shadow-2xl backdrop-blur-xl"
              >
                <button
                  type="button"
                  onClick={() => {
                    setMenuOpen(false);
                    onActionNotice('Đã lưu vào danh sách Xem sau');
                  }}
                  className="flex w-full items-center gap-2 rounded-xl px-2.5 py-2 text-left text-[12px] text-[#e8e3f5] hover:bg-white/10"
                >
                  <Bookmark className="h-3.5 w-3.5 text-purple-300" aria-hidden="true" />
                  Lưu vào Xem sau
                </button>
                <button
                  type="button"
                  onClick={() => {
                    setMenuOpen(false);
                    onActionNotice('Đã sao chép liên kết công chiếu');
                  }}
                  className="flex w-full items-center gap-2 rounded-xl px-2.5 py-2 text-left text-[12px] text-[#e8e3f5] hover:bg-white/10"
                >
                  <Share2 className="h-3.5 w-3.5 text-purple-300" aria-hidden="true" />
                  Chia sẻ
                </button>
                <button
                  type="button"
                  onClick={() => {
                    setMenuOpen(false);
                    onActionNotice('Đã ẩn đề xuất tương tự');
                  }}
                  className="flex w-full items-center gap-2 rounded-xl px-2.5 py-2 text-left text-[12px] text-[#c7bfd9] hover:bg-white/10"
                >
                  <EyeOff className="h-3.5 w-3.5" aria-hidden="true" />
                  Không quan tâm
                </button>
              </motion.div>
            )}
          </AnimatePresence>
        </div>

        {/* Bottom glass overlay positioned over lower artwork */}
        <div className="hero-glass-overlay absolute inset-x-0 bottom-0 z-10 border-t border-white/[0.1]">
          {/* Status bar */}
          <div className="flex items-center gap-1.5 border-b border-white/[0.07] bg-black/20 px-3 py-1.5 text-[11px] font-medium text-[#e4def4]/90">
            <BroadcastWavesIcon className="h-3.5 w-3.5 text-purple-200/90" />
            <span>{video.premiereNotice}</span>
          </div>

          {/* Channel info & Remind pill */}
          <div className="flex items-center justify-between gap-2 px-3 py-2">
            <button
              type="button"
              onClick={() => onPlayVideo(video)}
              className="flex min-w-0 flex-1 items-center gap-2 text-left"
            >
              <img
                src={video.channelAvatar}
                alt={`Ảnh đại diện kênh ${video.channel}`}
                className="h-8 w-8 shrink-0 rounded-full object-cover ring-1 ring-white/25"
              />
              <div className="min-w-0">
                <h3 className="line-clamp-2 text-[11.5px] font-semibold leading-[1.28] text-white">
                  {video.title}
                </h3>
                <p className="mt-0.5 flex items-center gap-1 text-[10.5px] text-[#beb6d4]">
                  <span className="truncate">{video.channel}</span>
                  {video.verified && <VerifiedBadge className="h-3 w-3" />}
                </p>
              </div>
            </button>

            <motion.button
              type="button"
              whileTap={{ scale: 0.94 }}
              onClick={onToggleRemind}
              aria-pressed={reminded}
              className={`inline-flex shrink-0 items-center gap-1 rounded-full px-2.5 py-[7px] text-[11px] font-bold leading-none transition-all duration-200 ${
                reminded
                  ? 'border border-purple-300/45 bg-purple-500/25 text-[#ede9fe] hover:bg-purple-500/35'
                  : 'bg-[#d8b4fe] text-[#1a0f30] shadow-[0_4px_16px_-2px_rgba(216,180,254,0.45)] hover:bg-[#e4c8ff]'
              }`}
            >
              {reminded ? (
                <>
                  <BellRing className="h-3.5 w-3.5 shrink-0" aria-hidden="true" />
                  <span>Đã đặt</span>
                </>
              ) : (
                <>
                  <Bell className="h-3.5 w-3.5 shrink-0" strokeWidth={2.2} aria-hidden="true" />
                  <span>Đặt lời nhắc</span>
                </>
              )}
            </motion.button>
          </div>
        </div>
      </div>
    </motion.article>
  );
};
