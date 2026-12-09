# FireTV Remapper Manager

<p align="center">
  <strong>Android companion app (Kotlin) to configure, deploy, and control <code>firetv-remapper.sh</code> on Amazon Fire TV</strong>
</p>

<p align="center">
  <a href="#screenshots">Screenshots</a> • <a href="#english">English</a> • <a href="#português-pt-br">Português (PT-BR)</a>
</p>

<a name="screenshots"></a>
## 📱 Screenshots

<p align="center">
  <img src="screenshots/conexao.jpg" width="220" alt="Connect Tab" />
  &nbsp;&nbsp;
  <img src="screenshots/pacotes.jpg" width="220" alt="Packages Tab" />
  &nbsp;&nbsp;
  <img src="screenshots/editor.jpg" width="220" alt="Editor Tab" />
  &nbsp;&nbsp;
  <img src="screenshots/controle.jpg" width="220" alt="Control Tab" />

</p>

---

<a name="english"></a>
## 🇺🇸 English

latest apk link: https://drive.google.com/file/d/156qfevbX2Tl_KEZvAlofnKRwjRctREJ_/view?usp=sharing

### Overview

**FireTV Remapper Manager** is a native Android application written in Kotlin that connects directly to your Amazon Fire TV over your local Wi-Fi network using a pure-Kotlin ADB client ([`dadb`](https://github.com/mobile-dev-inc/dadb)). It allows you to remap the dedicated streaming shortcut buttons on your Fire TV remote (Prime Video, Netflix, Disney+, Hulu, and Live TV) to any installed application without needing a computer or Termux.

### Features

- **Wireless ADB Connection:** Connects directly to your Fire TV over TCP/IP (`IP:5555`) with automatic RSA key-pair generation and persistence (`adbkey` / `adbkey.pub`), so you only need to approve the debugging prompt once on your TV.
- **One-Click Script Installation:** Pushes the bundled `firetv-remapper.sh` script to `/sdcard/firetv-remapper.sh`, applies your configured package mappings, and starts the background daemon in a single tap.
- **Custom Button & Package Mapping:** Configure target package names and raw Linux input event hex codes (`getevent` codes such as `02e9`, `02e8`, `02ea`, `02eb`) for all 4 app buttons plus the Live TV button (`LIVETV_PACKAGE` and `LIVETV_TARGET` activity).
- **Built-in Script Editor:** Inspect, customize, restore the default `firetv-remapper.sh` template, automatically inject your saved packages/event codes into the shell variables, save locally, or push (`adb push`) to any custom path on the Fire TV.
- **Remote Process Control & Logs:** Start, stop (`pkill`), check live daemon status, and read the last 100 lines of `/sdcard/firetv-remapper.log` directly from your phone.

### Requirements

- **Android Phone/Tablet:** Android 7.0 (API 24) or higher.
- **Amazon Fire TV:** Fire TV Stick / Cube / Smart TV with **ADB Debugging** enabled.
- **Network:** Both your Android device and Fire TV must be connected to the same Wi-Fi/LAN network.

### Preparing Your Fire TV

1. On your Fire TV, go to **Settings** > **My Fire TV** (or **Device & Software**) > **Developer Options**.
   *(If Developer Options is hidden, go to **About**, highlight your Fire TV device name, and press the **Select** button 7 times).*
2. Turn **ADB Debugging** **ON**.
3. Note your Fire TV's local IP address under **Settings** > **My Fire TV** > **About** > **Network**.

### How to Build & Install

#### Option 1: Build with Android Studio
1. Clone this repository:
   ```bash
   git clone [https://github.com/kevinmadson026/FireTVRemapperManager.git](https://github.com/kevinmadson026/FireTVRemapperManager.git)
