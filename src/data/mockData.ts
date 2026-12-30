export type NavTabId = 'home' | 'shorts' | 'subscriptions' | 'you';

export type CategoryId = 'all' | 'live' | 'music' | 'gaming' | 'latest';

export interface VideoItem {
  id: string;
  title: string;
  channel: string;
  channelAvatar: string;
  verified?: boolean;
  thumbnail: string;
  duration?: string;
  isLive?: boolean;
  isPremiere?: boolean;
  premiereNotice?: string;
  views: string;
  publishedAt: string;
  categories: CategoryId[];
  section: 'hero' | 'for-you' | 'trending' | 'mini';
  description: string;
  likes: string;
  subscribers: string;
  durationSeconds: number;
  accentColor: string;
}

export interface NotificationItem {
  id: string;
  channel: string;
  avatar: string;
  message: string;
  time: string;
  thumbnail: string;
  unread: boolean;
  videoId: string;
}

export const CATEGORIES: { id: CategoryId; label: string; hasSparkle?: boolean }[] = [
  { id: 'all', label: 'Tất cả', hasSparkle: true },
  { id: 'live', label: 'Trực tiếp' },
  { id: 'music', label: 'Âm nhạc' },
  { id: 'gaming', label: 'Trò chơi' },
  { id: 'latest', label: 'Mới nhất' },
];

export const USER_PROFILE = {
  name: 'Minh Anh',
  handle: '@minhanh.aurora',
  avatar: './assets/avatar-user.jpg',
};

export const HERO_VIDEO: VideoItem = {
  id: 'waiting-for-spring',
  title: '【MV】春を待つ (Waiting for Spring)',
  channel: 'Rikka Music',
  channelAvatar: './assets/avatar-rikka.jpg',
  verified: true,
  thumbnail: './assets/hero-waiting-for-spring.jpg',
  isPremiere: true,
  premiereNotice: 'Video sẽ phát sau 12 giờ',
  views: '42 N người đang chờ',
  publishedAt: 'Công chiếu hôm nay',
  categories: ['all', 'music', 'latest'],
  section: 'hero',
  description:
    'MV hoạt họa đặc biệt từ Rikka Music — giai điệu piano nhẹ nhàng hòa quyện cùng bầu trời hoàng hôn mùa xuân tím biếc. Bấm đặt lời nhắc để không bỏ lỡ giờ công chiếu!',
  likes: '86 N',
  subscribers: '1,42 Tr người đăng ký',
  durationSeconds: 254,
  accentColor: '#a855f7',
};

export const FOR_YOU_VIDEOS: VideoItem[] = [
  {
    id: 'minecraft-121',
    title: '[Minecraft] Sinh Tồn 1.21 - Xây Dựng Căn Nhà Đầu Tiên',
    channel: 'Oopz Zeros',
    channelAvatar: './assets/thumb-minecraft.jpg',
    verified: true,
    thumbnail: './assets/thumb-minecraft.jpg',
    duration: '24:12',
    views: '2,7 Tr lượt xem',
    publishedAt: '1 năm trước',
    categories: ['all', 'gaming', 'latest'],
    section: 'for-you',
    description:
      'Tập mở đầu hành trình sinh tồn Minecraft 1.21! Hôm nay mình sẽ tìm một ngọn đồi hoa thật đẹp và dựng căn nhà gỗ ấm áp kèm shader hoàng hôn cực chill.',
    likes: '142 N',
    subscribers: '3,18 Tr người đăng ký',
    durationSeconds: 1452,
    accentColor: '#f59e0b',
  },
  {
    id: 'lofi-girl-radio',
    title: 'lofi hip hop radio - chill beats, study',
    channel: 'Lofi Girl',
    channelAvatar: './assets/thumb-lofi.jpg',
    verified: true,
    thumbnail: './assets/thumb-lofi.jpg',
    isLive: true,
    views: '75 Tr lượt xem',
    publishedAt: '5 năm trước',
    categories: ['all', 'live', 'music'],
    section: 'for-you',
    description:
      'Nhạc lofi hip hop phát trực tiếp 24/7 giúp bạn tập trung học tập, lập trình hoặc thư giãn bên khung cửa sổ thành phố đêm mưa tím dịu mắt.',
    likes: '4,8 Tr',
    subscribers: '14,6 Tr người đăng ký',
    durationSeconds: 3600,
    accentColor: '#8b5cf6',
  },
];

export const TRENDING_VIDEOS: VideoItem[] = [
  {
    id: 'fufu-selfie',
    title: 'Xinh quá trời luôn á~💗',
    channel: 'Fufu Channel',
    channelAvatar: './assets/thumb-fufu.jpg',
    verified: false,
    thumbnail: './assets/thumb-fufu.jpg',
    duration: '0:31',
    views: '12 Tr lượt xem',
    publishedAt: '2 năm trước',
    categories: ['all', 'latest'],
    section: 'trending',
    description: 'Khoảnh khắc dễ thương cuối ngày cùng ánh đèn vàng ấm áp ~ Đừng quên thả tim nếu bạn thích nhé 💗',
    likes: '980 N',
    subscribers: '845 N người đăng ký',
    durationSeconds: 31,
    accentColor: '#ec4899',
  },
  {
    id: 'ganyu-cute',
    title: 'Ganyu cute 💙',
    channel: 'Z Zénith',
    channelAvatar: './assets/thumb-ganyu-chibi.jpg',
    verified: false,
    thumbnail: './assets/thumb-ganyu-chibi.jpg',
    duration: '1:05',
    views: '8,9 Tr lượt xem',
    publishedAt: '1 năm trước',
    categories: ['all', 'gaming', 'latest'],
    section: 'trending',
    description: 'Hoạt ảnh chibi Ganyu siêu đáng yêu :3 Âm nhạc nhẹ nhàng và biểu cảm cực cưng dành cho fan Genshin!',
    likes: '612 N',
    subscribers: '520 N người đăng ký',
    durationSeconds: 65,
    accentColor: '#60a5fa',
  },
  {
    id: 'natlan-trailer',
    title: 'Genshin Impact - Natlan Trailer',
    channel: 'Genshin Impact',
    channelAvatar: './assets/thumb-natlan.jpg',
    verified: true,
    thumbnail: './assets/thumb-natlan.jpg',
    duration: '0:32',
    views: '6,3 Tr lượt xem',
    publishedAt: '1 năm trước',
    categories: ['all', 'gaming', 'latest'],
    section: 'trending',
    description:
      'Khám phá vùng đất rực lửa Natlan — nơi các chiến binh hội tụ dưới bầu trời hoàng hôn rực sáng cùng những trận chiến bùng nổ.',
    likes: '534 N',
    subscribers: '7,9 Tr người đăng ký',
    durationSeconds: 32,
    accentColor: '#ef4444',
  },
];

export const DEFAULT_MINI_PLAYER_VIDEO: VideoItem = {
  id: 'amv-anime-mix',
  title: '【AMV】Anime Mix - Feel...',
  channel: 'Muii',
  channelAvatar: './assets/thumb-amv-eye.jpg',
  verified: false,
  thumbnail: './assets/thumb-amv-eye.jpg',
  duration: '3:48',
  views: '4,1 Tr lượt xem',
  publishedAt: '8 tháng trước',
  categories: ['all', 'music'],
  section: 'mini',
  description:
    'Tuyển tập Anime Mix (AMV) với giai điệu cảm xúc bùng nổ, chuyển cảnh mượt mà cùng hiệu ứng ánh sáng xanh tím huyền ảo.',
  likes: '215 N',
  subscribers: '412 N người đăng ký',
  durationSeconds: 228,
  accentColor: '#6366f1',
};

export const ALL_VIDEOS: VideoItem[] = [
  HERO_VIDEO,
  ...FOR_YOU_VIDEOS,
  ...TRENDING_VIDEOS,
  DEFAULT_MINI_PLAYER_VIDEO,
];

export const NOTIFICATIONS: NotificationItem[] = [
  {
    id: 'notif-1',
    channel: 'Rikka Music',
    avatar: './assets/avatar-rikka.jpg',
    message: 'sắp công chiếu: 【MV】春を待つ (Waiting for Spring) sau 12 giờ nữa',
    time: '15 phút trước',
    thumbnail: './assets/hero-waiting-for-spring.jpg',
    unread: true,
    videoId: 'waiting-for-spring',
  },
  {
    id: 'notif-2',
    channel: 'Lofi Girl',
    avatar: './assets/thumb-lofi.jpg',
    message: 'đang phát trực tiếp: lofi hip hop radio - chill beats, study',
    time: '1 giờ trước',
    thumbnail: './assets/thumb-lofi.jpg',
    unread: true,
    videoId: 'lofi-girl-radio',
  },
  {
    id: 'notif-3',
    channel: 'Oopz Zeros',
    avatar: './assets/thumb-minecraft.jpg',
    message: 'đã tải lên: [Minecraft] Sinh Tồn 1.21 - Xây Dựng Căn Nhà Đầu Tiên',
    time: '3 giờ trước',
    thumbnail: './assets/thumb-minecraft.jpg',
    unread: true,
    videoId: 'minecraft-121',
  },
  {
    id: 'notif-4',
    channel: 'Genshin Impact',
    avatar: './assets/thumb-natlan.jpg',
    message: 'vừa ra mắt trailer mới: Genshin Impact - Natlan Trailer',
    time: '5 giờ trước',
    thumbnail: './assets/thumb-natlan.jpg',
    unread: false,
    videoId: 'natlan-trailer',
  },
];

export const AI_SUGGESTIONS = [
  {
    label: 'Nhạc chill học bài ban đêm',
    subtitle: 'Lofi Girl • Đang phát trực tiếp',
    videoId: 'lofi-girl-radio',
  },
  {
    label: 'Anime MV sắp công chiếu',
    subtitle: 'Rikka Music • Sau 12 giờ nữa',
    videoId: 'waiting-for-spring',
  },
  {
    label: 'Sinh tồn Minecraft thư giãn',
    subtitle: 'Oopz Zeros • 24:12',
    videoId: 'minecraft-121',
  },
  {
    label: 'AMV nhạc anime giàu cảm xúc',
    subtitle: 'Muii • Đang phát ở Mini-Player',
    videoId: 'amv-anime-mix',
  },
];
