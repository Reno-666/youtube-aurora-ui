import { useEffect, useMemo, useState } from 'react';
import { Capacitor } from '@capacitor/core';
import { StatusBar, Style } from '@capacitor/status-bar';
import { Maximize2, Minimize2, Wifi, Signal } from 'lucide-react';
import { AnimatePresence, motion } from 'framer-motion';
import {
  ALL_VIDEOS,
  CategoryId,
  DEFAULT_MINI_PLAYER_VIDEO,
  FOR_YOU_VIDEOS,
  HERO_VIDEO,
  NavTabId,
  NOTIFICATIONS,
  NotificationItem,
  TRENDING_VIDEOS,
  VideoItem,
} from './data/mockData';
import { Header } from './components/Header';
import { LeftNavRail } from './components/LeftNavRail';
import { CategoryChips } from './components/CategoryChips';
import { HeroPremiereCard } from './components/HeroPremiereCard';
import { ForYouSection, TrendingSection } from './components/VideoSections';
import { ShortsTabView, SubscriptionsTabView, YouTabView } from './components/SecondaryTabs';
import { MiniPlayer } from './components/MiniPlayer';
import {
  AiDiscoveryDialog,
  NotificationsDialog,
  VideoPlayerDialog,
} from './components/NativeDialogs';

export function App() {
  const isNative = Capacitor.isNativePlatform();
  const [fullWidthDesktop, setFullWidthDesktop] = useState(false);

  const [activeTab, setActiveTab] = useState<NavTabId>('home');
  const [activeCategory, setActiveCategory] = useState<CategoryId>('all');
  const [reminded, setReminded] = useState(false);

  // Mini-player & video player modal state
  const [currentVideo, setCurrentVideo] = useState<VideoItem | null>(DEFAULT_MINI_PLAYER_VIDEO);
  const [isPlaying, setIsPlaying] = useState(true);
  const [progress, setProgress] = useState(34);
  const [playerModalOpen, setPlayerModalOpen] = useState(false);

  // User interactions
  const [likedIds, setLikedIds] = useState<string[]>([]);
  const [subscribedChannels, setSubscribedChannels] = useState<string[]>(['Rikka Music', 'Lofi Girl']);
  const [notifications, setNotifications] = useState<NotificationItem[]>(NOTIFICATIONS);
  const [unreadBadgeCount, setUnreadBadgeCount] = useState(9);

  // Dialogs & accessible live toast
  const [aiOpen, setAiOpen] = useState(false);
  const [notifOpen, setNotifOpen] = useState(false);
  const [toastMessage, setToastMessage] = useState<string | null>(null);

  // Configure native Android status bar cleanly when running inside Capacitor APK
  useEffect(() => {
    if (isNative) {
      StatusBar.setStyle({ style: Style.Dark }).catch(() => {});
      StatusBar.setBackgroundColor({ color: '#090712' }).catch(() => {});
    }
  }, [isNative]);

  // Simulate smooth playback progress while mini-player/player is active
  useEffect(() => {
    if (!currentVideo || !isPlaying) return;
    const timer = window.setInterval(() => {
      setProgress((prev) => (prev >= 100 ? 0 : prev + 0.5));
    }, 600);
    return () => window.clearInterval(timer);
  }, [currentVideo, isPlaying]);

  const showToast = (msg: string) => {
    setToastMessage(msg);
  };

  useEffect(() => {
    if (!toastMessage) return;
    const t = window.setTimeout(() => setToastMessage(null), 2600);
    return () => window.clearTimeout(t);
  }, [toastMessage]);

  const filteredForYou = useMemo(() => {
    if (activeCategory === 'all') return FOR_YOU_VIDEOS;
    const matches = FOR_YOU_VIDEOS.filter((v) => v.categories.includes(activeCategory));
    return matches.length > 0 ? matches : FOR_YOU_VIDEOS;
  }, [activeCategory]);

  const filteredTrending = useMemo(() => {
    if (activeCategory === 'all') return TRENDING_VIDEOS;
    const matches = TRENDING_VIDEOS.filter((v) => v.categories.includes(activeCategory));
    return matches.length > 0 ? matches : TRENDING_VIDEOS;
  }, [activeCategory]);

  const showHero =
    activeCategory === 'all' ||
    HERO_VIDEO.categories.includes(activeCategory);

  const handlePlayVideo = (video: VideoItem, openModal = true) => {
    setCurrentVideo(video);
    setIsPlaying(true);
    setProgress(12);
    if (openModal) {
      setPlayerModalOpen(true);
    }
  };

  const handlePickVideoById = (videoId: string) => {
    const found = ALL_VIDEOS.find((v) => v.id === videoId);
    if (found) {
      handlePlayVideo(found, true);
    }
  };

  const handleToggleRemind = () => {
    setReminded((prev) => {
      const next = !prev;
      showToast(
        next
          ? 'Đã đặt lời nhắc cho 【MV】春を待つ (Waiting for Spring)'
          : 'Đã hủy lời nhắc công chiếu'
      );
      return next;
    });
  };

  const handleMarkAllRead = () => {
    setNotifications((prev) => prev.map((n) => ({ ...n, unread: false })));
    setUnreadBadgeCount(0);
    showToast('Đã đánh dấu tất cả thông báo là đã đọc');
  };

  const showPhoneFrame = !isNative && !fullWidthDesktop;

  return (
    <div
      className={`min-h-[100dvh] w-full ${
        showPhoneFrame
          ? 'desktop-backdrop flex items-center justify-center sm:p-4 md:p-6'
          : 'aurora-surface'
      }`}
    >
      {/* Desktop viewport frame toggle (only visible on wide desktop screens) */}
      {!isNative && (
        <button
          type="button"
          onClick={() => setFullWidthDesktop((prev) => !prev)}
          aria-label={fullWidthDesktop ? 'Chuyển sang khung màn hình đứng' : 'Mở rộng toàn màn hình'}
          className="fixed right-4 bottom-4 z-50 hidden items-center gap-2 rounded-full border border-white/15 bg-[#16102b]/90 px-3.5 py-2 text-[12px] font-medium text-[#e4dff5] shadow-xl backdrop-blur-md transition-colors hover:bg-[#231942] lg:inline-flex"
        >
          {fullWidthDesktop ? (
            <>
              <Minimize2 className="h-3.5 w-3.5 text-purple-300" aria-hidden="true" />
              <span>Khung di động</span>
            </>
          ) : (
            <>
              <Maximize2 className="h-3.5 w-3.5 text-purple-300" aria-hidden="true" />
              <span>Toàn màn hình</span>
            </>
          )}
        </button>
      )}

      {/* Main Application Shell */}
      <div
        className={`aurora-surface relative flex flex-col overflow-hidden ${
          showPhoneFrame
            ? 'h-[100dvh] w-full sm:h-[min(912px,94dvh)] sm:w-[436px] sm:rounded-[38px] sm:border sm:border-white/[0.12] sm:shadow-[0_30px_90px_-15px_rgba(0,0,0,0.9),0_0_60px_-20px_rgba(124,58,237,0.35)]'
            : 'mx-auto h-[100dvh] w-full max-w-[960px]'
        }`}
        style={{ paddingTop: isNative ? 'var(--safe-top)' : undefined }}
      >
        {/* Decorative Aurora Silk Ribbons & Ambient Blobs */}
        <div aria-hidden="true" className="pointer-events-none absolute inset-0 overflow-hidden">
          <div className="absolute -top-24 -right-20 h-72 w-72 rounded-full bg-purple-600/20 blur-[88px]" />
          <div className="absolute top-[42%] -left-24 h-72 w-72 rounded-full bg-violet-500/20 blur-[92px]" />
          <div className="absolute bottom-14 right-0 h-60 w-60 rounded-full bg-indigo-600/18 blur-[84px]" />
          <svg
            viewBox="0 0 440 900"
            fill="none"
            preserveAspectRatio="none"
            className="absolute inset-0 h-full w-full opacity-55"
          >
            <defs>
              <linearGradient id="ribbon-1" x1="0" y1="0" x2="440" y2="300" gradientUnits="userSpaceOnUse">
                <stop offset="0%" stopColor="#6d28d9" stopOpacity="0" />
                <stop offset="50%" stopColor="#a855f7" stopOpacity="0.22" />
                <stop offset="100%" stopColor="#4c1d95" stopOpacity="0" />
              </linearGradient>
              <linearGradient id="ribbon-2" x1="0" y1="450" x2="440" y2="700" gradientUnits="userSpaceOnUse">
                <stop offset="0%" stopColor="#c084fc" stopOpacity="0.26" />
                <stop offset="55%" stopColor="#6d28d9" stopOpacity="0.12" />
                <stop offset="100%" stopColor="#312e81" stopOpacity="0" />
              </linearGradient>
            </defs>
            <path
              d="M-30 140C95 90 190 10 315 5C395 2 455 55 470 95"
              stroke="url(#ribbon-1)"
              strokeWidth="44"
              strokeLinecap="round"
            />
            <path
              d="M-40 480C80 540 185 385 335 420C405 436 455 460 475 495"
              stroke="url(#ribbon-2)"
              strokeWidth="36"
              strokeLinecap="round"
            />
            <path
              d="M-20 695C110 645 240 615 460 660"
              stroke="url(#ribbon-1)"
              strokeWidth="26"
              strokeLinecap="round"
            />
          </svg>
        </div>

        {/* Subtle Simulated Status Bar (desktop preview frame only, hidden on real Android APK & narrow mobile) */}
        {showPhoneFrame && (
          <div
            aria-hidden="true"
            className="relative z-20 hidden items-center justify-between px-6 pt-3 pb-0.5 text-[13px] font-semibold tracking-tight text-white/95 sm:flex"
          >
            <span>16:47</span>
            <div className="flex items-center gap-1.5 text-white/90">
              <Signal className="h-3.5 w-3.5" strokeWidth={2.3} />
              <Wifi className="h-3.5 w-3.5" strokeWidth={2.3} />
              <span className="ml-0.5 inline-flex items-center gap-1 text-[12px]">
                <span className="relative inline-flex h-[11px] w-[20px] items-center rounded-[3px] border border-white/60 p-[1.5px]">
                  <span className="h-full w-[80%] rounded-[1.5px] bg-white" />
                </span>
                <span>84</span>
              </span>
            </div>
          </div>
        )}

        {/* Top Header */}
        <Header
          unreadCount={unreadBadgeCount}
          onLogoClick={() => {
            setActiveTab('home');
            setActiveCategory('all');
          }}
          onOpenAi={() => setAiOpen(true)}
          onOpenNotifications={() => setNotifOpen(true)}
          onOpenProfile={() => setActiveTab('you')}
        />

        {/* Body: Left Navigation Rail + Right Scrollable Main Area */}
        <div className="relative z-10 flex min-h-0 flex-1 overflow-hidden">
          <LeftNavRail activeTab={activeTab} onSelectTab={setActiveTab} />

          <main className="no-scrollbar flex-1 overflow-y-auto pr-3 pl-1.5 pb-4">
            <h1 className="visually-hidden">YouTube Aurora Dark Mode Tiếng Việt</h1>

            {activeTab === 'home' && (
              <>
                <CategoryChips
                  activeCategory={activeCategory}
                  onSelectCategory={(cat) => {
                    setActiveCategory(cat);
                  }}
                />

                {showHero && (
                  <HeroPremiereCard
                    video={HERO_VIDEO}
                    reminded={reminded}
                    onToggleRemind={handleToggleRemind}
                    onPlayVideo={(v) => handlePlayVideo(v, true)}
                    onActionNotice={showToast}
                  />
                )}

                <ForYouSection
                  videos={filteredForYou}
                  onPlayVideo={(v) => handlePlayVideo(v, true)}
                  onSeeMore={() => {
                    setActiveCategory('all');
                    showToast('Đang hiển thị tất cả gợi ý Dành cho bạn');
                  }}
                />

                <TrendingSection
                  videos={filteredTrending}
                  onPlayVideo={(v) => handlePlayVideo(v, true)}
                  onSeeMore={() => setActiveTab('shorts')}
                />
              </>
            )}

            {activeTab === 'shorts' && (
              <ShortsTabView
                onPlayVideo={(v) => handlePlayVideo(v, true)}
                likedIds={likedIds}
                onActionNotice={showToast}
              />
            )}

            {activeTab === 'subscriptions' && (
              <SubscriptionsTabView
                onPlayVideo={(v) => handlePlayVideo(v, true)}
                likedIds={likedIds}
                onActionNotice={showToast}
              />
            )}

            {activeTab === 'you' && (
              <YouTabView
                onPlayVideo={(v) => handlePlayVideo(v, true)}
                likedIds={likedIds}
                onActionNotice={showToast}
              />
            )}
          </main>
        </div>

        {/* Sticky Floating Bottom Mini-Player */}
        <MiniPlayer
          video={currentVideo}
          isPlaying={isPlaying}
          progress={progress}
          onTogglePlay={() => setIsPlaying((prev) => !prev)}
          onClose={() => {
            setCurrentVideo(null);
            setIsPlaying(false);
            showToast('Đã đóng trình phát thu nhỏ — bấm video bất kỳ để phát lại');
          }}
          onExpand={() => setPlayerModalOpen(true)}
        />

        {/* Accessible Toast Announcer */}
        <div
          aria-live="polite"
          aria-atomic="true"
          className="pointer-events-none absolute inset-x-4 bottom-20 z-40 flex justify-center"
        >
          <AnimatePresence>
            {toastMessage && (
              <motion.div
                initial={{ opacity: 0, y: 12, scale: 0.96 }}
                animate={{ opacity: 1, y: 0, scale: 1 }}
                exit={{ opacity: 0, y: 8, scale: 0.96 }}
                className="rounded-full border border-purple-300/30 bg-[#1e1438]/95 px-4 py-2 text-center text-[12px] font-medium text-purple-100 shadow-xl backdrop-blur-lg"
              >
                {toastMessage}
              </motion.div>
            )}
          </AnimatePresence>
        </div>
      </div>

      {/* Native <dialog> Modals */}
      <VideoPlayerDialog
        video={currentVideo}
        open={playerModalOpen}
        isPlaying={isPlaying}
        progress={progress}
        liked={!!currentVideo && likedIds.includes(currentVideo.id)}
        subscribed={!!currentVideo && subscribedChannels.includes(currentVideo.channel)}
        onSeek={(pct) => setProgress(pct)}
        onTogglePlay={() => setIsPlaying((p) => !p)}
        onToggleLike={() => {
          if (!currentVideo) return;
          setLikedIds((prev) =>
            prev.includes(currentVideo.id)
              ? prev.filter((id) => id !== currentVideo.id)
              : [...prev, currentVideo.id]
          );
        }}
        onToggleSubscribe={() => {
          if (!currentVideo) return;
          setSubscribedChannels((prev) => {
            const exists = prev.includes(currentVideo.channel);
            showToast(
              exists
                ? `Đã hủy đăng ký ${currentVideo.channel}`
                : `Đã đăng ký kênh ${currentVideo.channel}`
            );
            return exists
              ? prev.filter((c) => c !== currentVideo.channel)
              : [...prev, currentVideo.channel];
          });
        }}
        onShare={() => showToast('Đã sao chép liên kết video')}
        onSave={() => showToast('Đã lưu vào danh sách Xem sau')}
        onClose={() => setPlayerModalOpen(false)}
      />

      <AiDiscoveryDialog
        open={aiOpen}
        onClose={() => setAiOpen(false)}
        onPickVideo={handlePickVideoById}
      />

      <NotificationsDialog
        open={notifOpen}
        notifications={notifications}
        onMarkAllRead={handleMarkAllRead}
        onSelectNotification={handlePickVideoById}
        onClose={() => setNotifOpen(false)}
      />
    </div>
  );
}

export default App;
