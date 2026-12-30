import React from 'react';
import { motion } from 'framer-motion';
import { ArrowRight, Play, Sparkles } from 'lucide-react';
import { VideoItem } from '../data/mockData';
import { BroadcastWavesIcon, FlameSectionIcon, VerifiedBadge } from './Icons';

interface ForYouSectionProps {
  videos: VideoItem[];
  onPlayVideo: (video: VideoItem) => void;
  onSeeMore: () => void;
}

export const ForYouSection: React.FC<ForYouSectionProps> = ({
  videos,
  onPlayVideo,
  onSeeMore,
}) => {
  if (videos.length === 0) return null;

  return (
    <section aria-labelledby="for-you-heading" className="mt-3.5">
      <div className="mb-2.5 flex items-center justify-between">
        <div className="flex items-center gap-2">
          <span
            aria-hidden="true"
            className="flex h-6 w-6 items-center justify-center rounded-full bg-gradient-to-br from-[#8b5cf6] to-[#6366f1] shadow-[0_2px_14px_rgba(124,58,237,0.65)]"
          >
            <Play className="ml-0.5 h-3 w-3 fill-white text-white" />
          </span>
          <h2 id="for-you-heading" className="text-[16px] font-bold tracking-[-0.015em] text-white">
            Dành cho bạn
          </h2>
        </div>

        <button
          type="button"
          onClick={onSeeMore}
          aria-label="Xem thêm video Dành cho bạn"
          className="flex h-7 w-7 items-center justify-center rounded-full border border-white/[0.09] bg-white/[0.06] text-[#dbd4ed] transition-all hover:bg-white/[0.12] hover:text-white active:scale-95"
        >
          <ArrowRight className="h-3.5 w-3.5" strokeWidth={1.85} aria-hidden="true" />
        </button>
      </div>

      {/* 2-column horizontal video card grid */}
      <div className="grid grid-cols-2 gap-2.5">
        {videos.map((video, index) => (
          <motion.article
            key={video.id}
            layout
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.28, delay: index * 0.05 }}
            className="group flex flex-col"
          >
            <button
              type="button"
              onClick={() => onPlayVideo(video)}
              className="flex flex-col text-left focus-visible:rounded-2xl"
            >
              <div className="relative aspect-[16/10] w-full overflow-hidden rounded-[15px] border border-white/[0.1] bg-[#161029] shadow-[0_10px_24px_-10px_rgba(4,2,14,0.85)]">
                <img
                  src={video.thumbnail}
                  alt={video.title}
                  className="h-full w-full object-cover transition-transform duration-300 group-hover:scale-[1.05]"
                />
                <span
                  aria-hidden="true"
                  className="pointer-events-none absolute inset-0 bg-gradient-to-t from-black/35 via-transparent to-transparent opacity-80"
                />

                {video.isLive ? (
                  <span className="absolute right-1.5 bottom-1.5 inline-flex items-center gap-1 rounded-md bg-[#e11d48] px-1.5 py-[3px] text-[8.5px] font-bold tracking-[0.02em] text-white shadow-[0_2px_10px_rgba(225,29,72,0.7)]">
                    <BroadcastWavesIcon className="h-2.5 w-2.5 text-white" />
                    <span>TRỰC TIẾP</span>
                  </span>
                ) : (
                  video.duration && (
                    <span className="absolute right-1.5 bottom-1.5 rounded-md border border-white/10 bg-[#0b0716]/82 px-1.5 py-[2px] text-[9.5px] font-semibold tracking-tight text-white backdrop-blur-md">
                      {video.duration}
                    </span>
                  )
                )}
              </div>

              <h3 className="mt-1.5 line-clamp-2 text-[11.5px] font-semibold leading-[1.32] text-white transition-colors group-hover:text-purple-200">
                {video.title}
              </h3>

              <div className="mt-1 flex items-center gap-1.5 text-[10.5px] text-[#b4acc8]">
                <img
                  src={video.channelAvatar}
                  alt=""
                  className="h-3.5 w-3.5 shrink-0 rounded-full object-cover ring-1 ring-white/20"
                />
                <span className="truncate">{video.channel}</span>
                {video.verified && <VerifiedBadge className="h-3 w-3" />}
              </div>

              <p className="mt-0.5 flex items-center gap-1 text-[9.5px] text-[#8d85a6]">
                {index === 0 && (
                  <Sparkles className="h-2.5 w-2.5 shrink-0 text-purple-300/80" aria-hidden="true" />
                )}
                <span className="truncate">
                  {video.views} • {video.publishedAt}
                </span>
              </p>
            </button>
          </motion.article>
        ))}
      </div>
    </section>
  );
};

interface TrendingSectionProps {
  videos: VideoItem[];
  onPlayVideo: (video: VideoItem) => void;
  onSeeMore: () => void;
}

export const TrendingSection: React.FC<TrendingSectionProps> = ({
  videos,
  onPlayVideo,
  onSeeMore,
}) => {
  if (videos.length === 0) return null;

  return (
    <section aria-labelledby="trending-heading" className="mt-4 pb-3">
      <div className="mb-2.5 flex items-center justify-between">
        <div className="flex items-center gap-2">
          <FlameSectionIcon className="h-5 w-5 drop-shadow-[0_2px_10px_rgba(255,107,43,0.5)]" />
          <h2 id="trending-heading" className="text-[16px] font-bold tracking-[-0.015em] text-white">
            Thịnh hành
          </h2>
        </div>

        <button
          type="button"
          onClick={onSeeMore}
          aria-label="Xem thêm video Thịnh hành"
          className="flex h-7 w-7 items-center justify-center rounded-full border border-white/[0.09] bg-white/[0.06] text-[#dbd4ed] transition-all hover:bg-white/[0.12] hover:text-white active:scale-95"
        >
          <ArrowRight className="h-3.5 w-3.5" strokeWidth={1.85} aria-hidden="true" />
        </button>
      </div>

      {/* 3-column compact vertical cards */}
      <div className="grid grid-cols-3 gap-2.5">
        {videos.map((video, index) => (
          <motion.article
            key={video.id}
            layout
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.28, delay: index * 0.05 }}
            className="group flex flex-col"
          >
            <button
              type="button"
              onClick={() => onPlayVideo(video)}
              className="flex flex-col text-left focus-visible:rounded-2xl"
            >
              <div className="relative aspect-[4/4.5] w-full overflow-hidden rounded-[16px] border border-white/[0.1] bg-[#161029] shadow-[0_10px_22px_-10px_rgba(4,2,14,0.85)]">
                <img
                  src={video.thumbnail}
                  alt={video.title}
                  className="h-full w-full object-cover object-top transition-transform duration-300 group-hover:scale-[1.06]"
                />
                <span
                  aria-hidden="true"
                  className="pointer-events-none absolute inset-0 bg-gradient-to-t from-black/40 via-transparent to-transparent"
                />
                {video.duration && (
                  <span className="absolute right-1.5 bottom-1.5 rounded-md border border-white/10 bg-[#0b0716]/82 px-1.5 py-[2px] text-[9.5px] font-semibold leading-none text-white backdrop-blur-md">
                    {video.duration}
                  </span>
                )}
              </div>

              <h3 className="mt-1.5 line-clamp-2 text-[11px] font-semibold leading-[1.3] text-white transition-colors group-hover:text-purple-200">
                {video.title}
              </h3>

              <p className="mt-1 flex items-center gap-1 text-[10px] text-[#b4acc8]">
                <span className="truncate">{video.channel}</span>
                {video.verified && <VerifiedBadge className="h-3 w-3" />}
              </p>

              <p className="mt-0.5 line-clamp-1 text-[9.5px] text-[#8a82a1]">
                {video.views} • {video.publishedAt}
              </p>
            </button>
          </motion.article>
        ))}
      </div>
    </section>
  );
};
