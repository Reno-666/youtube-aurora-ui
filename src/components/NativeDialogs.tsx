import React, { useEffect, useRef } from 'react';
import {
  Bell,
  Bookmark,
  Check,
  ChevronDown,
  Pause,
  Play,
  Share2,
  Sparkles,
  ThumbsUp,
  X,
} from 'lucide-react';
import { AI_SUGGESTIONS, NotificationItem, VideoItem } from '../data/mockData';
import { BroadcastWavesIcon, VerifiedBadge } from './Icons';

function useNativeModal(open: boolean, onClose: () => void) {
  const ref = useRef<HTMLDialogElement | null>(null);

  useEffect(() => {
    const dialog = ref.current;
    if (!dialog) return;

    if (open && !dialog.open) {
      dialog.showModal();
    } else if (!open && dialog.open) {
      dialog.close();
    }
  }, [open]);

  useEffect(() => {
    const dialog = ref.current;
    if (!dialog) return;

    const handleClose = () => {
      dialog.returnValue = '';
      onClose();
    };
    dialog.addEventListener('close', handleClose);

    // Light-dismiss fallback when `closedby="any"` is unsupported
    let pressedOutside = false;
    const isOutside = (e: PointerEvent) => {
      const r = dialog.getBoundingClientRect();
      return e.clientX < r.left || e.clientX > r.right || e.clientY < r.top || e.clientY > r.bottom;
    };
    const onPointerDown = (e: PointerEvent) => {
      pressedOutside = isOutside(e);
    };
    const onPointerUp = (e: PointerEvent) => {
      if (pressedOutside && isOutside(e) && !('closedBy' in HTMLDialogElement.prototype)) {
        dialog.close();
      }
      pressedOutside = false;
    };

    dialog.addEventListener('pointerdown', onPointerDown);
    dialog.addEventListener('pointerup', onPointerUp);

    return () => {
      dialog.removeEventListener('close', handleClose);
      dialog.removeEventListener('pointerdown', onPointerDown);
      dialog.removeEventListener('pointerup', onPointerUp);
    };
  }, [onClose]);

  return ref;
}

interface PlayerModalProps {
  video: VideoItem | null;
  open: boolean;
  isPlaying: boolean;
  progress: number;
  liked: boolean;
  subscribed: boolean;
  onSeek: (pct: number) => void;
  onTogglePlay: () => void;
  onToggleLike: () => void;
  onToggleSubscribe: () => void;
  onShare: () => void;
  onSave: () => void;
  onClose: () => void;
}

export const VideoPlayerDialog: React.FC<PlayerModalProps> = ({
  video,
  open,
  isPlaying,
  progress,
  liked,
  subscribed,
  onSeek,
  onTogglePlay,
  onToggleLike,
  onToggleSubscribe,
  onShare,
  onSave,
  onClose,
}) => {
  const dialogRef = useNativeModal(open && !!video, onClose);

  const formatTime = (sec: number) => {
    const m = Math.floor(sec / 60);
    const s = Math.floor(sec % 60);
    return `${m}:${s < 10 ? '0' : ''}${s}`;
  };

  return (
    <dialog
      ref={dialogRef}
      {...({ closedby: 'any' } as Record<string, string>)}
      aria-labelledby="player-dialog-title"
      className="m-auto w-[min(420px,calc(100%-1.5rem))] overflow-hidden rounded-[28px] border border-white/15 bg-[#120d24] p-0 text-white shadow-2xl"
    >
      {video && (
        <div className="flex flex-col">
          {/* Top dismiss bar */}
          <div className="flex items-center justify-between border-b border-white/[0.08] px-4 py-2.5">
            <button
              type="button"
              onClick={onClose}
              aria-label="Thu nhỏ trình phát"
              className="inline-flex items-center gap-1.5 rounded-full bg-white/[0.06] px-2.5 py-1 text-[11.5px] font-medium text-[#d7d0ea] hover:bg-white/[0.12]"
            >
              <ChevronDown className="h-4 w-4" aria-hidden="true" />
              Thu nhỏ
            </button>
            <span className="text-[11px] font-medium text-purple-300">
              {video.isLive ? 'Đang phát trực tiếp' : video.isPremiere ? 'Sắp công chiếu' : 'Đang phát'}
            </span>
            <button
              type="button"
              onClick={onClose}
              aria-label="Đóng trình phát"
              className="flex h-8 w-8 items-center justify-center rounded-full text-[#cbc4de] hover:bg-white/10"
            >
              <X className="h-4 w-4" aria-hidden="true" />
            </button>
          </div>

          {/* Video canvas preview */}
          <div className="relative aspect-video w-full overflow-hidden bg-black">
            <img
              src={video.thumbnail}
              alt={video.title}
              className={`h-full w-full object-cover transition-transform duration-700 ${
                isPlaying ? 'scale-[1.03]' : 'scale-100 opacity-85'
              }`}
            />
            <div className="absolute inset-0 flex items-center justify-center bg-black/25">
              <button
                type="button"
                onClick={onTogglePlay}
                autoFocus
                aria-label={isPlaying ? 'Tạm dừng video' : 'Phát video'}
                className="flex h-14 w-14 items-center justify-center rounded-full border border-white/25 bg-[#191133]/75 text-white shadow-aurora-glow backdrop-blur-md transition-transform hover:scale-105 active:scale-95"
              >
                {isPlaying ? (
                  <Pause className="h-6 w-6 fill-white" aria-hidden="true" />
                ) : (
                  <Play className="ml-0.5 h-6 w-6 fill-white" aria-hidden="true" />
                )}
              </button>
            </div>
            {video.isLive && (
              <span className="absolute top-2.5 left-2.5 inline-flex items-center gap-1 rounded-md bg-[#e11d48] px-2 py-0.5 text-[10px] font-bold text-white">
                <BroadcastWavesIcon className="h-3 w-3" />
                TRỰC TIẾP
              </span>
            )}
          </div>

          {/* Scrubber */}
          <div className="bg-[#16102b] px-4 pt-2.5 pb-1">
            <label htmlFor="video-seek" className="visually-hidden">
              Tiến độ phát video
            </label>
            <input
              id="video-seek"
              type="range"
              min={0}
              max={100}
              value={Math.round(progress)}
              onChange={(e) => onSeek(Number(e.target.value))}
              className="h-1.5 w-full cursor-pointer accent-purple-500"
            />
            <div className="mt-1 flex justify-between text-[10px] text-[#9f97b8]">
              <span>{formatTime((progress / 100) * video.durationSeconds)}</span>
              <span>{video.isLive ? 'LIVE' : formatTime(video.durationSeconds)}</span>
            </div>
          </div>

          {/* Details */}
          <div className="space-y-3.5 p-4">
            <div>
              <h1 id="player-dialog-title" className="text-[15px] font-bold leading-snug text-white">
                {video.title}
              </h1>
              <p className="mt-1 text-[11.5px] text-[#a79fc0]">
                {video.views} • {video.publishedAt}
              </p>
            </div>

            {/* Channel + Subscribe */}
            <div className="flex items-center justify-between gap-2 rounded-2xl border border-white/[0.08] bg-white/[0.04] p-2.5">
              <div className="flex min-w-0 items-center gap-2.5">
                <img
                  src={video.channelAvatar}
                  alt={video.channel}
                  className="h-9 w-9 rounded-full object-cover ring-1 ring-white/20"
                />
                <div className="min-w-0">
                  <p className="flex items-center gap-1 text-[12.5px] font-semibold text-white">
                    <span className="truncate">{video.channel}</span>
                    {video.verified && <VerifiedBadge className="h-3.5 w-3.5" />}
                  </p>
                  <p className="text-[10.5px] text-[#9e96b6]">{video.subscribers}</p>
                </div>
              </div>

              <button
                type="button"
                onClick={onToggleSubscribe}
                aria-pressed={subscribed}
                className={`shrink-0 rounded-full px-3.5 py-1.5 text-[11.5px] font-bold transition-all ${
                  subscribed
                    ? 'border border-purple-300/35 bg-white/10 text-purple-200'
                    : 'bg-[#d8b4fe] text-[#1a0f30] hover:bg-[#e5caff]'
                }`}
              >
                {subscribed ? 'Đã đăng ký' : 'Đăng ký'}
              </button>
            </div>

            {/* Action Pills */}
            <div className="grid grid-cols-3 gap-2">
              <button
                type="button"
                onClick={onToggleLike}
                aria-pressed={liked}
                className={`flex items-center justify-center gap-1.5 rounded-full border py-2 text-[11.5px] font-medium transition-colors ${
                  liked
                    ? 'border-purple-400/50 bg-purple-500/25 text-purple-100'
                    : 'border-white/10 bg-white/[0.05] text-[#dfd9f0] hover:bg-white/[0.1]'
                }`}
              >
                <ThumbsUp className="h-3.5 w-3.5" aria-hidden="true" />
                <span>{video.likes}</span>
              </button>
              <button
                type="button"
                onClick={onShare}
                className="flex items-center justify-center gap-1.5 rounded-full border border-white/10 bg-white/[0.05] py-2 text-[11.5px] font-medium text-[#dfd9f0] hover:bg-white/[0.1]"
              >
                <Share2 className="h-3.5 w-3.5" aria-hidden="true" />
                <span>Chia sẻ</span>
              </button>
              <button
                type="button"
                onClick={onSave}
                className="flex items-center justify-center gap-1.5 rounded-full border border-white/10 bg-white/[0.05] py-2 text-[11.5px] font-medium text-[#dfd9f0] hover:bg-white/[0.1]"
              >
                <Bookmark className="h-3.5 w-3.5" aria-hidden="true" />
                <span>Lưu</span>
              </button>
            </div>

            <p className="rounded-2xl bg-white/[0.035] p-3 text-[11.5px] leading-relaxed text-[#bdb5d3]">
              {video.description}
            </p>
          </div>
        </div>
      )}
    </dialog>
  );
};

interface AiModalProps {
  open: boolean;
  onClose: () => void;
  onPickVideo: (videoId: string) => void;
}

export const AiDiscoveryDialog: React.FC<AiModalProps> = ({ open, onClose, onPickVideo }) => {
  const dialogRef = useNativeModal(open, onClose);

  return (
    <dialog
      ref={dialogRef}
      {...({ closedby: 'any' } as Record<string, string>)}
      aria-labelledby="ai-dialog-title"
      className="m-auto w-[min(400px,calc(100%-1.5rem))] overflow-hidden rounded-[26px] border border-purple-400/25 bg-[#140e27] p-4 text-white shadow-2xl"
    >
      <div className="flex items-center justify-between pb-3">
        <div className="flex items-center gap-2">
          <span className="flex h-8 w-8 items-center justify-center rounded-full bg-purple-500/20 text-purple-300">
            <Sparkles className="h-4 w-4" aria-hidden="true" />
          </span>
          <h1 id="ai-dialog-title" className="text-[15px] font-bold text-white">
            Gợi ý AI cho tâm trạng bạn
          </h1>
        </div>
        <button
          type="button"
          onClick={onClose}
          autoFocus
          aria-label="Đóng gợi ý AI"
          className="flex h-8 w-8 items-center justify-center rounded-full text-[#cbc4de] hover:bg-white/10"
        >
          <X className="h-4 w-4" aria-hidden="true" />
        </button>
      </div>

      <p className="mb-3 text-[12px] text-[#b4acc9]">
        Chọn nhanh phong cách bạn muốn xem ngay bây giờ:
      </p>

      <div className="space-y-2">
        {AI_SUGGESTIONS.map((item) => (
          <button
            key={item.videoId}
            type="button"
            onClick={() => {
              onPickVideo(item.videoId);
              onClose();
            }}
            className="flex w-full items-center justify-between rounded-2xl border border-white/[0.08] bg-white/[0.05] px-3.5 py-2.5 text-left transition-colors hover:border-purple-400/35 hover:bg-purple-500/15"
          >
            <div>
              <p className="text-[12.5px] font-semibold text-white">{item.label}</p>
              <p className="text-[11px] text-[#a79fc0]">{item.subtitle}</p>
            </div>
            <Play className="h-4 w-4 shrink-0 text-purple-300" aria-hidden="true" />
          </button>
        ))}
      </div>
    </dialog>
  );
};

interface NotificationsModalProps {
  open: boolean;
  notifications: NotificationItem[];
  onMarkAllRead: () => void;
  onSelectNotification: (videoId: string) => void;
  onClose: () => void;
}

export const NotificationsDialog: React.FC<NotificationsModalProps> = ({
  open,
  notifications,
  onMarkAllRead,
  onSelectNotification,
  onClose,
}) => {
  const dialogRef = useNativeModal(open, onClose);

  return (
    <dialog
      ref={dialogRef}
      {...({ closedby: 'any' } as Record<string, string>)}
      aria-labelledby="notif-dialog-title"
      className="m-auto w-[min(410px,calc(100%-1.5rem))] overflow-hidden rounded-[26px] border border-white/15 bg-[#130e24] p-4 text-white shadow-2xl"
    >
      <div className="flex items-center justify-between pb-3">
        <div className="flex items-center gap-2">
          <Bell className="h-4 w-4 text-purple-300" aria-hidden="true" />
          <h1 id="notif-dialog-title" className="text-[15px] font-bold text-white">
            Thông báo
          </h1>
        </div>

        <div className="flex items-center gap-1.5">
          <button
            type="button"
            onClick={onMarkAllRead}
            className="inline-flex items-center gap-1 rounded-full bg-white/[0.06] px-2.5 py-1 text-[11px] font-medium text-purple-200 hover:bg-white/[0.12]"
          >
            <Check className="h-3 w-3" aria-hidden="true" />
            Đã đọc hết
          </button>
          <button
            type="button"
            onClick={onClose}
            autoFocus
            aria-label="Đóng thông báo"
            className="flex h-8 w-8 items-center justify-center rounded-full text-[#cbc4de] hover:bg-white/10"
          >
            <X className="h-4 w-4" aria-hidden="true" />
          </button>
        </div>
      </div>

      <ul className="space-y-2">
        {notifications.map((n) => (
          <li key={n.id}>
            <button
              type="button"
              onClick={() => {
                onSelectNotification(n.videoId);
                onClose();
              }}
              className={`flex w-full items-start gap-2.5 rounded-2xl border p-2.5 text-left transition-colors hover:bg-white/[0.09] ${
                n.unread
                  ? 'border-purple-400/25 bg-purple-500/[0.09]'
                  : 'border-white/[0.07] bg-white/[0.03]'
              }`}
            >
              <img
                src={n.avatar}
                alt=""
                className="mt-0.5 h-8 w-8 shrink-0 rounded-full object-cover ring-1 ring-white/20"
              />
              <div className="min-w-0 flex-1">
                <p className="text-[11.5px] leading-snug text-[#ece7f9]">
                  <span className="font-semibold text-white">{n.channel}</span> {n.message}
                </p>
                <p className="mt-1 text-[10px] text-[#9b92b5]">{n.time}</p>
              </div>
              <img
                src={n.thumbnail}
                alt=""
                className="h-10 w-16 shrink-0 rounded-lg object-cover border border-white/10"
              />
            </button>
          </li>
        ))}
      </ul>
    </dialog>
  );
};
