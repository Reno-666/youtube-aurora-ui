import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.reno666.youtubeaurora',
  appName: 'YouTube Aurora',
  webDir: 'dist',
  backgroundColor: '#090712',
  android: {
    backgroundColor: '#090712',
    allowMixedContent: false,
    webContentsDebuggingEnabled: false,
  },
  plugins: {
    StatusBar: {
      overlaysWebView: false,
      style: 'DARK',
      backgroundColor: '#090712',
    },
  },
};

export default config;
