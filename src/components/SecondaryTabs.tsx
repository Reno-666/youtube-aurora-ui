import React from 'react';
import { motion } from 'framer-motion';
import { Clock, Heart, ListVideo, Play, Sparkles, UserCheck } from 'lucide-react';
import {
  ALL_VIDEOS,
  FOR_YOU_VIDEOS,
  HERO_VIDEO,
  TRENDING_VIDEOS,
  USER_PROFILE,
  VideoItem,
} from '../data/mockData';
import { ShortsNavIcon, VerifiedBadge } from './Icons';

interface SecondaryTabProps {
  onPlayVideo: (video: VideoItem) => void;
  likedIds: string[];
  onActionNotice: (msg: string) => void;
}

export const ShortsTabView: React.FC<SecondaryTabProps> = ({ onPlayVideo }) => {
  return (
    <motion.section
      initial={{ opacity: 0, y: 8 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.25 }}
      aria-labelledby="shorts-heading"
      className="pb-4"
    >
      <div className="mb-3 flex items-center gap-2">
        <span className="flex h-7 w-7 items-center justify-center rounded-full bg-gradient-to-br from-[#ff1744] to-[#a855f7] text-white shadow-aurora-glow">
          <ShortsNavIcon active className="h-4 w-4" />
        </span>
        <h2 id="shorts-heading" className="text-[17px] font-bold text-white">
          Shorts nổi bật
        </h2>
      </div>

      <div className="grid grid-cols-2 gap-3">
        {TRENDING_VIDEOS.map((short) => (
          <button
            key={short.id}
            type="button"
            onClick={() => onPlayVideo(short)}
            className="group relative aspect-[9/15] overflow-hidden rounded-[22px] border border-white/15 bg-[#150f28] text-left shadow-glass-card"
          >
            <img
              src={short.thumbnail}
              alt={short.title}
              className="h-full w-full object-cover transition-transform duration-500 group-hover:scale-105"
            />
            <span
              aria-hidden="true"
              className="absolute inset-0 bg-gradient-to-t from-[#090612] via-[#090612]/25 to-transparent"
            />
            <span className="absolute top-2.5 right-2.5 rounded-full border border-white/15 bg-black/55 px-2 py-0.5 text-[10px] font-semibold text-white backdrop-blur-md">
              {short.duration}
            </span>
            <div className="absolute inset-x-0 bottom-0 p-3">
              <p className="line-clamp-2 text-[12.5px] font-semibold leading-snug text-white">
                {short.title}
              </p>
              <p className="mt-1 flex items-center gap-1 text-[10.5px] text-purple-200/85">
                <span className="truncate">{short.channel}</span>
                {short.verified && <VerifiedBadge className="h-3 w-3" />}
              </p>
              <p className="mt-0.5 text-[10px] text-[#afa6c7]">{short.views}</p>
            </div>
          </button>
        ))}
      </div>
    </motion.section>
  );
};

export const SubscriptionsTabView: React.FC<SecondaryTabProps> = ({
  onPlayVideo,
  onActionNotice,
}) => {
  const channels = [HERO_VIDEO, ...FOR_YOU_VIDEOS, ...TRENDING_VIDEOS];

  return (
    <motion.section
      initial={{ opacity: 0, y: 8 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.25 }}
      aria-labelledby="subs-heading"
      className="space-y-4 pb-4"
    >
      <div className="flex items-center justify-between">
        <h2 id="subs-heading" className="text-[17px] font-bold text-white">
          Kênh đăng ký
        </h2>
        <button
          type="button"
          onClick={() => onActionNotice('Tất cả 6 kênh đã được đồng bộ')}
          className="rounded-full border border-white/10 bg-white/[0.06] px-3 py-1 text-[11px] font-medium text-purple-200 hover:bg-white/[0.12]"
        >
          Tất cả
        </button>
      </div>

      {/* Horizontal subscribed avatars */}
      <div className="flex items-center gap-3 overflow-x-auto no-scrollbar pb-1">
        {channels.map((ch) => (
          <button
            key={ch.id}
            type="button"
            onClick={() => onPlayVideo(ch)}
            className="flex w-14 shrink-0 flex-col items-center gap-1.5 text-center"
          >
            <span className="relative flex h-12 w-12 items-center justify-center rounded-full bg-gradient-to-tr from-[#7c3aed] to-[#ec4899] p-[2px]">
              <img
                src={ch.channelAvatar}
                alt={ch.channel}
                className="h-full w-full rounded-full object-cover ring-2 ring-[#0c0819]"
              />
              {ch.isLive && (
                <span className="absolute -bottom-0.5 rounded-full bg-[#e11d48] px-1 text-[7px] font-bold text-white">
                  LIVE
                </span>
              )}
            </span>
            <span className="w-full truncate text-[10px] text-[#cfc8e2]">{ch.channel}</span>
          </button>
        ))}
      </div>

      {/* Latest uploads list */}
      <div className="space-y-2.5">
        {channels.map((video) => (
          <button
            key={`feed-${video.id}`}
            type="button"
            onClick={() => onPlayVideo(video)}
            className="group flex w-full items-center gap-3 rounded-2xl border border-white/[0.08] bg-white/[0.04] p-2 text-left transition-colors hover:bg-white/[0.08]"
          >
            <div className="relative h-16 w-28 shrink-0 overflow-hidden rounded-xl bg-[#161029]">
              <img
                src={video.thumbnail}
                alt={video.title}
                className="h-full w-full object-cover transition-transform duration-300 group-hover:scale-105"
              />
              <span className="absolute right-1 bottom-1 rounded bg-black/75 px-1 py-0.5 text-[9px] font-semibold text-white">
                {video.isLive ? 'TRỰC TIẾP' : video.isPremiere ? 'CÔNG CHIẾU' : video.duration}
              </span>
            </div>
            <div className="min-w-0 flex-1">
              <p className="line-clamp-2 text-[12px] font-semibold leading-snug text-white">
                {video.title}
              </p>
              <p className="mt-1 flex items-center gap-1 text-[10.5px] text-[#b4acc8]">
                <span className="truncate">{video.channel}</span>
                {video.verified && <VerifiedBadge className="h-3 w-3" />}
              </p>
              <p className="text-[10px] text-[#8d85a6]">
                {video.views} • {video.publishedAt}
              </p>
            </div>
          </button>
        ))}
      </div>
    </motion.section>
  );
};

export const YouTabView: React.FC<SecondaryTabProps> = ({
  onPlayVideo,
  likedIds,
  onActionNotice,
}) => {
  return (
    <motion.section
      initial={{ opacity: 0, y: 8 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.25 }}
      aria-labelledby="you-heading"
      className="space-y-4 pb-4"
    >
      {/* Profile card */}
      <div className="flex items-center gap-3.5 rounded-3xl border border-white/[0.11] bg-gradient-to-br from-[#231542]/80 to-[#120c24]/90 p-3.5 shadow-glass-card">
        <img
          src={USER_PROFILE.avatar}
          alt={`Ảnh đại diện ${USER_PROFILE.name}`}
          className="h-14 w-14 rounded-full object-cover ring-2 ring-purple-400/60"
        />
        <div className="min-w-0 flex-1">
          <h2 id="you-heading" className="truncate text-[16px] font-bold text-white">
            {USER_PROFILE.name}
          </h2>
          <p className="text-[11.5px] text-purple-200/80">{USER_PROFILE.handle}</p>
          <div className="mt-1.5 flex items-center gap-2">
            <span className="inline-flex items-center gap-1 rounded-full bg-purple-500/20 px-2 py-0.5 text-[10px] font-medium text-purple-200 border border-purple-400/30">
              <Sparkles className="h-2.5 w-2.5" aria-hidden="true" />
              Aurora Dark
            </span>
          </div>
        </div>
      </div>

      {/* Quick Stats */}
      <div className="grid grid-cols-3 gap-2">
        <button
          type="button"
          onClick={() => onActionNotice('Lịch sử xem gần đây')}
          className="flex flex-col items-center gap-1 rounded-2xl border border-white/[0.08] bg-white/[0.04] py-3 hover:bg-white/[0.08]"
        >
          <Clock className="h-4 w-4 text-purple-300" aria-hidden="true" />
          <span className="text-[12px] font-semibold text-white">Gần đây</span>
          <span className="text-[10px] text-[#9b93b3]">{ALL_VIDEOS.length} video</span>
        </button>
        <button
          type="button"
          onClick={() => onActionNotice(`Bạn đã thích ${likedIds.length + 24} video`)}
          className="flex flex-col items-center gap-1 rounded-2xl border border-white/[0.08] bg-white/[0.04] py-3 hover:bg-white/[0.08]"
        >
          <Heart className="h-4 w-4 text-pink-400" aria-hidden="true" />
          <span className="text-[12px] font-semibold text-white">Đã thích</span>
          <span className="text-[10px] text-[#9b93b3]">{likedIds.length + 24} video</span>
        </button>
        <button
          type="button"
          onClick={() => onActionNotice('Danh sách phát Anime & Chill')}
          className="flex flex-col items-center gap-1 rounded-2xl border border-white/[0.08] bg-white/[0.04] py-3 hover:bg-white/[0.08]"
        >
          <ListVideo className="h-4 w-4 text-indigo-300" aria-hidden="true" />
          <span className="text-[12px] font-semibold text-white">Playlist</span>
          <span className="text-[10px] text-[#9b93b3]">4 danh sách</span>
        </button>
      </div>

      {/* Watch history */}
      <div>
        <div className="mb-2.5 flex items-center justify-between">
          <h3 className="text-[14px] font-bold text-white">Tiếp tục xem</h3>
          <span className="inline-flex items-center gap-1 text-[11px] text-purple-300">
            <UserCheck className="h-3.5 w-3.5" aria-hidden="true" />
            Đã đồng bộ
          </span>
        </div>
        <div className="space-y-2">
          {ALL_VIDEOS.slice(0, 4).map((video) => (
            <button
              key={`hist-${video.id}`}
              type="button"
              onClick={() => onPlayVideo(video)}
              className="group flex w-full items-center gap-2.5 rounded-2xl border border-white/[0.07] bg-white/[0.035] p-2 text-left hover:bg-white/[0.08]"
            >
              <div className="relative h-12 w-20 shrink-0 overflow-hidden rounded-lg">
                <img src={video.thumbnail} alt="" className="h-full w-full object-cover" />
                <span className="absolute inset-0 flex items-center justify-center bg-black/25 opacity-0 transition-opacity group-hover:opacity-100">
                  <Play className="h-4 w-4 fill-white text-white" />
                </span>
              </div>
              <div className="min-w-0 flex-1">
                <p className="truncate text-[12px] font-medium text-white">{video.title}</p>
                <p className="truncate text-[10.5px] text-[#9e96b4]">{video.channel}</p>
              </div>
            </button>
          ))}
        </div>
      </div>
    </motion.section>
  );
};
