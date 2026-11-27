export interface FaqItem {
  q: string;
  a: string;
}

export const faqs: FaqItem[] = [
  {
    q: "Does Voco need an active internet connection for Azan to play?",
    a: "No. Voco caches 60 days (the current and next month) of prayer schedules locally in Room and serves Azan MP3s from an embedded Ktor CIO server over your local Wi-Fi. As long as your home router is on, Azan continues uninterrupted even if your ISP goes down.",
  },
  {
    q: "Which smart speakers are supported?",
    a: "Any speaker or speaker group that supports Google Cast—including Google Nest Mini, Nest Audio, Nest Hub, Google Home, and Chromecast-enabled audio receivers—on the same Wi-Fi LAN.",
  },
  {
    q: "Can I use my own Azan MP3 recordings?",
    a: "Yes. You can pick separate custom local MP3 files for Regular Azan (Dzuhur, Ashar, Maghrib, Isya) and Subuh / Fajr Azan directly from Voco Settings using Android's Storage Access Framework, or bundle them into res/raw before building.",
  },
  {
    q: "What happens if my Android device restarts or enters Doze mode?",
    a: "Voco schedules alarms using AlarmManager.setExactAndAllowWhileIdle() to bypass Doze, and listens to BOOT_COMPLETED, MY_PACKAGE_REPLACED, TIME_SET, and TIMEZONE_CHANGED broadcasts to automatically reschedule alarms after reboots or clock changes.",
  },
  {
    q: "Does Voco work outside Indonesia?",
    a: "Yes. Voco defaults to MyQuran API v2 (Kemenag RI) with full Indonesian city and kabupaten search, and automatically falls back to the Aladhan API for global coordinates.",
  },
];
