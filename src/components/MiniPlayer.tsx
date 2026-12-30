import React from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Pause, Play, X } from 'lucide-react';
import { VideoItem } from '../data/mockData';

interface MiniPlayerProps {
  video: VideoItem | null;
  isPlaying: boolean;
  progress: number;
  onTogglePlay: () => void;
  onClose: () => void;
  onExpand: () => void;
}

export const MiniPlayer: React.FC<MiniPlayerProps> = ({
  video,
  isPlaying,
  progress,
  onTogglePlay,
  onClose,
  onExpand,
}) => {
  return (
    <AnimatePresence>
      {video && (
        <motion.aside
          aria-label="Trình phát thu nhỏ"
          initial={{ y: 76, opacity: 0 }}
          animate={{ y: 0, opacity: 1 }}
          exit={{ y: 76, opacity: 0 }}
          transition={{ type: 'spring', stiffness: 360, damping: 32 }}
          className="relative z-30 shrink-0 overflow-hidden rounded-t-[18px] border-t border-white/[0.11] bg-[#130f22]/95 shadow-[0_-10px_28px_rgba(3,1,10,0.88)] backdrop-blur-xl"
          style={{ paddingBottom: 'var(--safe-bottom)' }}
        >
          {/* Slim animated playback progress bar */}
          <div
            aria-hidden="true"
            className="h-[2px] w-full bg-white/[0.08]"
          >
            <div
              className="h-full bg-gradient-to-r from-[#7c3aed] via-[#a855f7] to-[#e879f9] transition-[width] duration-300"
              style={{ width: `${Math.min(100, Math.max(4, progress))}%` }}
            />
          </div>

          <div className="flex items-center gap-2.5 px-2.5 py-2">
            {/* Clickable thumbnail + title area to expand player */}
            <button
              type="button"
              onClick={onExpand}
              aria-label={`Mở trình phát cho ${video.title}`}
              className="flex min-w-0 flex-1 items-center gap-2.5 rounded-xl text-left transition-opacity hover:opacity-95"
            >
              <div className="relative h-[44px] w-[80px] shrink-0 overflow-hidden rounded-[9px] border border-white/[0.12] bg-[#1c1435]">
                <img
                  src={video.thumbnail}
                  alt={`Ảnh thu nhỏ ${video.title}`}
                  className="h-full w-full object-cover"
                />
                {isPlaying && (
                  <span
                    aria-hidden="true"
                    className="absolute right-1 bottom-1 flex h-3.5 items-end gap-[2px] rounded bg-black/55 px-1 py-0.5 backdrop-blur-sm"
                  >
                    <span className="eq-bar-1 h-2 w-[2px] origin-bottom rounded-full bg-purple-300" />
                    <span className="eq-bar-2 h-2.5 w-[2px] origin-bottom rounded-full bg-fuchsia-300" />
                    <span className="eq-bar-3 h-1.5 w-[2px] origin-bottom rounded-full bg-indigo-300" />
                  </span>
                )}
              </div>

              <div className="min-w-0 flex-1 pr-1">
                <p className="truncate text-[13px] font-semibold leading-snug text-white">
                  {video.title}
                </p>
                <p className="mt-0.5 truncate text-[11.5px] text-[#9b93b3]">
                  {video.channel}
                </p>
              </div>
            </button>

            {/* Controls: Play/Pause and Close */}
            <div className="flex shrink-0 items-center gap-0.5">
              <button
                type="button"
                onClick={onTogglePlay}
                aria-label={isPlaying ? 'Tạm dừng phát' : 'Tiếp tục phát'}
                aria-pressed={isPlaying}
                className="flex h-10 w-10 items-center justify-center rounded-full text-white transition-all hover:bg-white/10 active:scale-90"
              >
                {isPlaying ? (
                  <Pause className="h-[20px] w-[20px] fill-white" aria-hidden="true" />
                ) : (
                  <Play className="ml-0.5 h-[20px] w-[20px] fill-white" aria-hidden="true" />
                )}
              </button>

              <button
                type="button"
                onClick={onClose}
                aria-label="Đóng trình phát thu nhỏ"
                className="flex h-9 w-9 items-center justify-center rounded-full text-[#cbc4de] transition-all hover:bg-white/10 hover:text-white active:scale-90"
              >
                <X className="h-[20px] w-[20px]" strokeWidth={1.9} aria-hidden="true" />
              </button>
            </div>
          </div>
        </motion.aside>
      )}
    </AnimatePresence>
  );
};
