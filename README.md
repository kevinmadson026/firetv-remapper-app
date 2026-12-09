# FireTV Remapper Manager

<p align="center">
  <strong>Android companion app (Kotlin) to configure, deploy, and control <code>firetv-remapper.sh</code> on Amazon Fire TV</strong>
</p>

<p align="center">
  <a href="#screenshots">Screenshots</a> •
  <a href="#english">English</a> •
  <a href="#português-pt-br">Português (PT-BR)</a> •
  <a href="https://drive.google.com/file/d/156qfevbX2Tl_KEZvAlofnKRwjRctREJ_/view?usp=sharing">Download APK</a>
</p>

---

<a name="screenshots"></a>
## 📱 Screenshots

<p align="center">
  <img src="screenshots/conexao.jpg" width="170" alt="Connect Tab" />
  &nbsp;&nbsp;
  <img src="screenshots/pacotes.jpg" width="170" alt="Packages Tab" />
  &nbsp;&nbsp;
  <img src="screenshots/editor.jpg" width="170" alt="Editor Tab" />
  &nbsp;&nbsp;
  <img src="screenshots/controle.jpg" width="170" alt="Control Tab" />
</p>

---

<a name="english"></a>
## 🇺🇸 English

> **📥 Latest APK:** [Download from Google Drive](https://drive.google.com/file/d/156qfevbX2Tl_KEZvAlofnKRwjRctREJ_/view?usp=sharing)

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
   git clone https://github.com/kevinmadson026/FireTVRemapperManager.git
   ```
2. Open the `FireTVRemapperManager` folder in Android Studio (Ladybug / Koala or newer, JDK 17+).
3. Allow Gradle to sync and download dependencies (`dev.mobile:dadb`, AndroidX, Material Components).
4. Connect your Android phone via USB (with USB Debugging enabled) and click **Run (`▶`)**, or generate an APK via **Build** > **Build Bundle(s) / APK(s)** > **Build APK(s)**.

#### Option 2: Build via Command Line (Gradle)
```bash
cd FireTVRemapperManager
./gradlew assembleDebug
```
The generated APK will be located at `app/build/outputs/apk/debug/app-debug.apk`.

### Usage Guide

1. **Connection Tab (`Conexão`):**
   - Enter your Fire TV's IP address and port (default: `5555`), then tap **Connect (`Conectar`)**.
   - On the first connection, check your TV screen and approve the *"Allow USB debugging?"* prompt (check *"Always allow from this computer"*), then tap **Connect** again if needed.
   - Once connected, tap **Install script (`Instalar script`)** to deploy and start the remapper immediately.
2. **Packages Tab (`Pacotes`):**
   - Set the target Android package names (e.g., `org.smarttube.stable`) and hex key codes for `APP01` through `APP04`, as well as the Live TV package and target activity, then tap **Save (`Salvar`)**.
3. **Editor Tab (`Editor`):**
   - Tap **Apply packages to code (`Aplicar pacotes no código`)** to update the shell variables in the script with your saved settings.
   - Tap **Push to Fire TV (`Enviar para o Fire TV`)** to upload the updated script to `/sdcard/firetv-remapper.sh`.
4. **Control Tab (`Controle`):**
   - Use **Start (`Iniciar`)**, **Stop (`Parar`)**, **Status**, and **View Log (`Ver log`)** to manage the background watcher on your Fire TV.

### Project Structure

```text
FireTVRemapperManager/
├── app/
│   └── src/main/
│       ├── assets/
│       │   └── firetv-remapper-default.sh      # Default self-healing Fire TV remapper script
│       ├── java/com/kevin/firetvmanager/
│       │   ├── AdbManager.kt                   # Pure-Kotlin ADB client wrapper (dadb)
│       │   ├── MainActivity.kt                 # Main ViewPager2 + TabLayout host activity
│       │   ├── Prefs.kt                        # SharedPreferences persistence for IP, ports & packages
│       │   ├── ScriptStore.kt                  # Local script storage & regex variable injector
│       │   └── ui/
│       │       ├── ConnectionFragment.kt       # ADB connection & 1-click script installer UI
│       │       ├── ControlFragment.kt          # Start/stop/status/log execution UI
│       │       ├── EditorFragment.kt           # Script editor & adb push UI
│       │       ├── PackagesFragment.kt         # App package & keycode configuration UI
│       │       └── PagerAdapter.kt             # Tab navigation adapter
│       └── res/                                # XML layouts, themes, strings, and vector icons
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

---

<a name="português-pt-br"></a>
## 🇧🇷 Português (PT-BR)

> **📥 Último APK:** [Baixar pelo Google Drive](https://drive.google.com/file/d/156qfevbX2Tl_KEZvAlofnKRwjRctREJ_/view?usp=sharing)

### Visão Geral

O **FireTV Remapper Manager** é um aplicativo Android nativo desenvolvido em Kotlin que se conecta diretamente ao seu Amazon Fire TV pela rede Wi-Fi local utilizando um cliente ADB escrito em Kotlin puro ([`dadb`](https://github.com/mobile-dev-inc/dadb)). Com ele, você pode remapear os botões dedicados de streaming do controle remoto do Fire TV (Prime Video, Netflix, Disney+, Hulu e Live TV) para abrir qualquer aplicativo instalado, sem precisar de um computador ou do Termux.

### Funcionalidades

- **Conexão ADB sem Fio:** Conecta diretamente ao Fire TV via TCP/IP (`IP:5555`) com geração e armazenamento automático de chaves RSA (`adbkey` / `adbkey.pub`), exigindo a confirmação de depuração na TV apenas na primeira conexão.
- **Instalação em Um Clique:** Envia o script `firetv-remapper.sh` embutido para `/sdcard/firetv-remapper.sh`, aplica os pacotes configurados e inicia o serviço em segundo plano com um único toque.
- **Mapeamento Personalizado de Botões e Pacotes:** Configure os nomes de pacotes (`package name`) e os códigos hexadecimais de eventos de entrada (`getevent`, como `02e9`, `02e8`, `02ea`, `02eb`) para os 4 botões de aplicativos e para o botão Live TV (`LIVETV_PACKAGE` e `LIVETV_TARGET`).
- **Editor de Script Integrado:** Visualize, edite manualmente, restaure o script padrão `firetv-remapper.sh`, injete automaticamente os pacotes/códigos salvos nas variáveis do script, salve localmente ou envie (`adb push`) para o Fire TV.
- **Controle de Processos e Logs:** Inicie, pare (`pkill`), verifique o status em tempo real e leia as últimas 100 linhas do arquivo `/sdcard/firetv-remapper.log` direto pelo celular.

### Pré-requisitos

- **Celular ou Tablet Android:** Android 7.0 (API 24) ou superior.
- **Amazon Fire TV:** Fire TV Stick / Cube / Smart TV com a **Depuração ADB** ativada.
- **Rede:** O celular Android e o Fire TV devem estar conectados na mesma rede Wi-Fi.

### Preparando o Fire TV

1. No Fire TV, acesse **Configurações** > **Meu Fire TV** (ou **Dispositivo e Software**) > **Opções do desenvolvedor**.  
   *(Caso "Opções do desenvolvedor" não apareça, entre em **Informações**, selecione o nome do seu Fire TV e pressione o botão **Selecionar** do controle 7 vezes).*
2. Ative a opção **Depuração ADB**.
3. Anote o endereço IP local do seu Fire TV em **Configurações** > **Meu Fire TV** > **Informações** > **Rede**.

### Como Compilar e Instalar

#### Opção 1: Compilar pelo Android Studio
1. Clone este repositório:
   ```bash
   git clone https://github.com/kevinmadson026/FireTVRemapperManager.git
   ```
2. Abra a pasta `FireTVRemapperManager` no Android Studio (Ladybug / Koala ou superior, JDK 17+).
3. Aguarde a sincronização do Gradle e o download das dependências (`dev.mobile:dadb`, AndroidX, Material Components).
4. Conecte seu celular Android via USB (com a Depuração USB ativada) e clique em **Run (`▶`)**, ou gere o APK em **Build** > **Build Bundle(s) / APK(s)** > **Build APK(s)**.

#### Opção 2: Compilar via Linha de Comando (Gradle)
```bash
cd FireTVRemapperManager
./gradlew assembleDebug
```
O APK gerado ficará disponível em `app/build/outputs/apk/debug/app-debug.apk`.

### Guia de Uso

1. **Aba Conexão:**
   - Digite o IP e a porta do Fire TV (padrão: `5555`) e toque em **Conectar**.
   - Na primeira conexão, olhe para a tela da TV e aceite o aviso *"Permitir depuração USB?"* (marque *"Sempre permitir a partir deste computador"*), tocando em **Conectar** novamente em seguida, se necessário.
   - Após conectar, toque em **Instalar script** para enviar e iniciar o remapeador automaticamente.
2. **Aba Pacotes:**
   - Preencha os pacotes de destino (ex.: `org.smarttube.stable`) e os códigos hexadecimais dos botões `APP01` a `APP04`, além do pacote e da activity do Live TV, e toque em **Salvar**.
3. **Aba Editor:**
   - Toque em **Aplicar pacotes no código** para substituir automaticamente as variáveis no script pelos valores salvos.
   - Toque em **Enviar para o Fire TV** para transferir o script atualizado para `/sdcard/firetv-remapper.sh`.
4. **Aba Controle:**
   - Utilize os botões **Iniciar**, **Parar**, **Status** e **Ver log** para gerenciar a execução em segundo plano no Fire TV.

### Estrutura do Projeto

```text
FireTVRemapperManager/
├── app/
│   └── src/main/
│       ├── assets/
│       │   └── firetv-remapper-default.sh      # Script padrão do remapeador para Fire TV
│       ├── java/com/kevin/firetvmanager/
│       │   ├── AdbManager.kt                   # Cliente ADB em Kotlin puro (dadb)
│       │   ├── MainActivity.kt                 # Activity principal (ViewPager2 + TabLayout)
│       │   ├── Prefs.kt                        # Persistência de IP, porta e pacotes (SharedPreferences)
│       │   ├── ScriptStore.kt                  # Armazenamento local do script e injeção de variáveis
│       │   └── ui/
│       │       ├── ConnectionFragment.kt       # Tela de conexão ADB e instalação rápida
│       │       ├── ControlFragment.kt          # Tela de iniciar/parar/status/logs
│       │       ├── EditorFragment.kt           # Tela de edição do script e envio (adb push)
│       │       ├── PackagesFragment.kt         # Tela de configuração dos pacotes e códigos de botões
│       │       └── PagerAdapter.kt             # Adaptador das abas
│       └── res/                                # Layouts XML, temas, strings e ícones
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

---

## 📄 License / Licença

This project is open-source and available under the **MIT License**.  
Este projeto é de código aberto e está disponível sob a **Licença MIT**.
