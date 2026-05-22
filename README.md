# Edge Downloader

![Edge Downloader Banner](https://via.placeholder.com/1200x400?text=Edge+Downloader)

Edge Downloader is a fully-featured, beautifully designed open-source video downloader application for Android. Built with Jetpack Compose and modern Android architecture, Edge Downloader empowers users to seamlessly extract and download high-quality media streams right from their mobile devices.

## ✨ Features

- **Modern UI/UX**: Built entirely using Jetpack Compose, offering a smooth, responsive, and dynamic user interface.
- **Advanced Theme Customization**: Featuring a dedicated **Look & Feel** screen with over 50+ curated color schemes. Includes full support for **Dynamic Color** (Android 12+) and seamless Light/Dark mode transitions.
- **Stream Extraction Engine**: Automatically grab and resolve real streaming URLs from supported links before downloading.
- **Smart Pager Navigation**: Fluid swipe-based navigation across Home, Downloads, Settings, and Customization panels.
- **In-App Media Player integration**: Smooth inline interactions to preview the stream.
- **Background Downloading**: Sturdy background tasks handling your downloads even when the app isn't active.

## 🚀 Getting Started

### Prerequisites

- [Android Studio](https://developer.android.com/studio) (Koala or newer recommended)
- Java 17+
- Android SDK 34+

### Build Instructions

You can build the application right from your command line using the Gradle Wrapper included in this repository. 

**Debug Build:**
```bash
./gradlew assembleUniversalDebug
```

**Release Builds:**
To build production-ready release APKs for specific architectures:

```bash
# Build for ARM64 architecture (Recommended for modern devices)
./gradlew assembleArm64Release

# Build a Universal APK (Compatible with all architectures)
./gradlew assembleUniversalRelease
```
The output APKs will be located in: `app/build/outputs/apk/`

## 👨‍💻 About the Developer

This application is proudly developed and maintained by **Dark**. 

Connect with me and see more of my work:

- 📱 **Telegram:** [t.me/songpy](https://t.me/songpy)
- 📸 **Instagram:** [@dark__336](https://instagram.com/dark__336)
- 🌐 **Website:** [darkboy.pro](https://darkboy.pro)

## 📦 Releases

Pre-compiled APKs are available on the [Releases page](../../releases). 
We provide both **ARM64** and **Universal** builds to ensure maximum compatibility across all Android devices.

## 📄 License

This project is open-source. Feel free to explore the code, learn, and contribute!
