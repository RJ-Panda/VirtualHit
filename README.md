# VirtualHit 🕹️📱

**VirtualHit** (v1.5.0) is a high-performance, ultra-low-latency Virtual Hitbox, Leverless Fightstick, Gamepad & Racing Controller system for **Linux and Windows**, using any Android device (**Android 7.1.1 Nougat and newer**) tethered via USB.

> 📐 **Looking for the deep technical architecture, protocol specification, or design system tokens?** Check out the [DESIGN.md](DESIGN.md) specification document.

---

## 🌟 Features in v1.5.0

- 🏎️ **Racing Controls & Analog Triggers (`v2` 26-byte Protocol)**:
  - **Steering Wheel (`LX` Axis)**: Configurable steering angle (`120°`, `180°`, `300°`, `360°`, or `Infinite` visual spin), top position indicator, and optional Auto-Reset.
  - **Analog Throttle (`RT`) & Brake (`LT`) Pedals**: Individual sliders or an optional **Combined (`LT`/`RT`) Slider** with configurable center deadzone. Supports **Vertical / Horizontal** orientation, **Invert**, **Maintain Power**, and **Detect Other Slider** (`Off` / `Decrease` / `Increase`).
- 🧭 **Gyroscope Support (`TYPE_GAME_ROTATION_VECTOR`)**:
  - Enable tilt control on the **Steering Wheel (`X`)**, **Combined Pedal (`Y`)**, or **Joysticks (`LS`/`RS` with independent `X`/`Y` axis toggles)**.
  - Includes a **`GYRO 0` Recalibration Button** with a live moving sensor dot and adjustable max tilt angle (`15°–60°`).
- 🎛️ **Orbital Halo Disc Pads (`DPad` & `ABXY Pad`)**:
  - **DPad Disc**: Pointer-locked single-touch 8-directional rose with Orbital Halo track, floating cardinal pods, and diagonal radial ticks. Supports SOCD cleaning.
  - **ABXY Pad**: Multi-touch 8-directional action disc allowing simultaneous opposing inputs.
- 🕹️ **Analog Joysticks (`LS` & `RS`)**:
  - Full 360° analog joystick control with dynamic thumbstick knob motion, crosshair rendering, and optional gyroscope axis mapping.
- ✏️ **Floating On-Canvas Editor & Sidebar Settings Menu**:
  - Left-sidebar categorized settings (`Connection`, `Appearance & Lights`, `Layout Editor`, `Gameplay & Haptics`) with a **Hue + Saturation Wheel + Brightness** color picker.
  - Draggable, expandable **Minimalist Pill** popup when selecting elements in Edit Mode (`Size`, `Normal`/`Pressed` colors, `Round`/`Square`, `Set Default`, `Exit Editor`, `Delete`, plus racing/gyro options).
  - **3 Default Layout Slots**: `Custom 1` (Default Hitbox), `Custom 2` (Gamepad), `Custom 3` (Racing).
- ⚡ **Rapid-Fire Turbo, SOCD Cleaning, RGB Edge Lighting & Haptics**:
  - Turbo (`1–20 Hz`), SOCD (`Neutral`, `Up Priority`, `Last Input Priority`), edge lighting, and adjustable vibration (`1–50ms`).
- 🖥️ **Cross-Platform Server**: Single `virtualhit_server.py` auto-detects the host OS (`evdev/uinput` on Linux or `ViGEmBus/vgamepad` on Windows) and supports both v1 (24B) and v2 (26B analog trigger) packets.

---

## 🚀 Quick Start — Linux

### 1. Linux Host Server Setup

1. Install Python dependencies:
   ```bash
   cd server
   pip install -r requirements.txt
   ```
2. Set up `/dev/uinput` permissions (one-time):
   ```bash
   ./setup_linux.sh
   ```
3. Run the server:
   ```bash
   python3 virtualhit_server.py
   ```
   *The server automatically detects connected Android devices via ADB and establishes `adb reverse tcp:8888 tcp:8888`.*

---

### 2. Android App Setup (Linux)

1. Enable **USB Debugging** on your Android device (*Settings → Developer Options → USB Debugging*).
2. Connect your Android device to your Linux PC via USB.
3. Build & install the APK:
   ```bash
   cd android
   gradle assembleDebug
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```
4. Launch **VirtualHit** on your phone.
   - The green dot on the top left confirms connection.

> **📡 Wireless option:** A USB cable is recommended for minimum latency, but Wi-Fi also works. Open the app's **Settings → Connection** and change the Host IP to the IP address of the PC running the server (e.g., `192.168.1.x`). No ADB tunnel is needed in this mode — just make sure both devices are on the same network and the server is reachable on port `8888`.

---

## 🪟 Quick Start — Windows

### 1. Windows Host Server Requirements

| Requirement | How to get it |
|---|---|
| **Python 3.10+** | [python.org/downloads](https://www.python.org/downloads/) |
| **ViGEmBus Driver** | [github.com/ViGEm/ViGEmBus/releases](https://github.com/ViGEm/ViGEmBus/releases/latest) — install `ViGEmBus_Setup_x64.msi` |
| **ADB (Platform Tools)** | [developer.android.com/tools/releases/platform-tools](https://developer.android.com/tools/releases/platform-tools) — extract and add to PATH |

### 2. Windows Host Server Setup

1. Install the **ViGEmBus** driver (required before running the server — it's a kernel-level virtual controller bus):
   - Download `ViGEmBus_Setup_x64.msi` from the link above and run it.
   - Reboot if prompted.

2. Install Python dependencies:
   ```cmd
   cd server
   pip install -r requirements_windows.txt
   ```

3. Run the server (no admin rights needed after ViGEmBus is installed):
   ```cmd
   python virtualhit_server.py
   ```
   The server will print `Detected OS: Windows — using ViGEmBus/vgamepad backend.` and begin listening.

---

### 3. Android App Setup (Windows)

> **Note:** On Windows, you need ADB Platform Tools installed and on your system PATH to use the USB tunnel. The server calls `adb reverse` automatically on startup.

1. Install **ADB Platform Tools**:
   - Download from the link in the requirements table above.
   - Extract the zip somewhere (e.g., `C:\adb\`).
   - Add that folder to your Windows **PATH** environment variable:
     - Search → *Edit the system environment variables* → *Environment Variables* → select *Path* → *Edit* → *New* → paste `C:\adb\`.

2. Enable **USB Debugging** on your Android device (*Settings → Developer Options → USB Debugging*).

3. Connect your Android device via USB. Open a terminal (`cmd` or PowerShell) and verify:
   ```cmd
   adb devices
   ```
   Your device should appear as `<serial>    device`.

4. Install the VirtualHit APK onto your device.

   **Option A — If you have the pre-built APK file:**
   ```cmd
   adb install VirtualHit.apk
   ```

   **Option B — Build from source (requires Android SDK / Gradle):**
   ```cmd
   cd android
   gradle assembleDebug
   adb install app\build\outputs\apk\debug\app-debug.apk
   ```

5. Launch **VirtualHit** on your phone. The server will automatically set up `adb reverse tcp:8888 tcp:8888`, so the app connects to `127.0.0.1:8888` over the USB cable.
   - The green dot confirms connection.

> **📡 Wireless option:** A USB cable is recommended for minimum latency, but Wi-Fi also works. Open the app's **Settings → Connection** and change the Host IP to the IP address of the PC running the server (e.g., `192.168.1.x`). No ADB tunnel is needed in this mode — just make sure both devices are on the same network and the server is reachable on port `8888`.

---

## 🎨 Controls & Customization

- **Settings Gear (Top Right)**: Tap the top-right corner to open the sidebar settings panel.
  - **Connection**: Host IP and Port (default `127.0.0.1:8888` for USB).
  - **Appearance & Lights**: Background **Custom Color** (Hue Wheel + Brightness), Edge Glow, speed, and **Default / Custom Color** light modes.
  - **Layout Editor**: 3 layout slots (`Default Hitbox`, `Gamepad`, `Racing`), Interactive Edit Mode with floating **Minimalist Pill** popup, and Add Element modal (including `Steering Wheel`, `Throttle/Brake/Combined Pedals`, `Gyro Reset`, `DPad/ABXY Rose`, `LS/RS`).
  - **Gameplay & Haptics**: SOCD rules, Turbo settings (`1–20 Hz`), Vibration intensity (`1–50ms`), and Gyroscope max tilt angle (`15°–60°`) + Reset to 0.

---

## 🏗️ Architecture Overview

```
+-------------------------------------------------------------+
|                     Android 7.1.1+ Phone                    |
|   +-----------------------------------------------------+   |
|   | HitboxView (Multi-touch Canvas, Disc Pads, Sticks)  |   |
|   +-----------------------------------------------------+   |
|   | SOCDCleaner (Neutral / Up Priority / Last Win)      |   |
|   +-----------------------------------------------------+   |
|   | SocketClient (TCP_NODELAY, 26-byte v2 Binary Framing) |   |
+------------------------------|------------------------------+
                               | USB Cable (ADB TCP Tunnel)
+------------------------------v------------------------------+
|              Linux PC  /  Windows PC                        |
|   +-----------------------------------------------------+   |
|   | ADB Reverse Tunnel Manager (adb reverse tcp:8888)   |   |
|   +-----------------------------------------------------+   |
|   | virtualhit_server.py — OS auto-detect               |   |
|   +-----------------------------------------------------+   |
|   | Linux:   /dev/uinput (evdev virtual gamepad)        |   |
|   | Windows: ViGEmBus (virtual Xbox 360 controller)     |   |
+-------------------------------------------------------------+
```

---
---

# 🌐 Español

**VirtualHit** (v1.5.0) es un sistema de control virtual tipo Hitbox / Leverless / Gamepad / Volante de alto rendimiento y latencia ultra baja para juegos en **Linux y Windows**, usando cualquier dispositivo Android (**Android 7.1.1 Nougat o superior**) conectado por USB.

> 📐 **¿Buscas la arquitectura técnica completa, especificación de protocolos o tokens de diseño?** Consulta el documento [DESIGN.md](DESIGN.md).

---

## 🌟 Características en v1.5.0

- 🏎️ **Controles de Carreras y Gatillos Analógicos (Protocolo `v2` de 26 bytes)**:
  - **Volante (Eje `LX`)**: Ángulo configurable (`120°`, `180°`, `300°`, `360°` o giro visual `Infinito`), indicador superior de posición y opción de Auto-Centrado.
  - **Pedales Analógicos de Acelerador (`RT`) y Freno (`LT`)**: Sliders individuales o **Slider Combinado (`LT`/`RT`)** opcional con zona muerta central configurable. Soporta orientación **Vertical / Horizontal**, **Invertir**, **Mantener potencia** y **Detectar otro slider** (`Off` / `Decrease` / `Increase`).
- 🧭 **Modo Giroscopio (`TYPE_GAME_ROTATION_VECTOR`)**:
  - Activa el control por inclinación en el **Volante (Eje `X`)**, **Slider Combinado (Eje `Y`)** o **Joysticks (`LS`/`RS` con toggles independientes para Eje `X` y Eje `Y`)**.
  - Incluye botón **`GYRO 0`** con puntito móvil en vivo para recalibrar el centro a `0` y rango de inclinación ajustable (`15°–60°`).
- 🎛️ **Elementos Disc Pad Orbital Halo (`DPad` y `ABXY Pad`)**:
  - **DPad Disc**: Un solo dedo, bloqueado al disco, 8 direcciones con aro orbital, pods cardinales y marcas diagonales. Pasa por limpieza SOCD.
  - **ABXY Pad**: Multi-táctil para combinaciones simultáneas independientes. Sin limpieza SOCD.
- 🕹️ **Joysticks Analógicos (`LS` y `RS`)**:
  - Control analógico de 360° con retícula visual, física de regreso al centro y mapeo opcional al giroscopio.
- ✏️ **Editor Flotante y Menú con Barra Lateral**:
  - Menú organizado en barra lateral izquierda (`Connection`, `Appearance & Lights`, `Layout Editor`, `Gameplay & Haptics`) con selector de color **Rueda de Tono (Hue) + Brillo**.
  - Popup flotante arrastrable y expandible (**Minimalist Pill + Drawer**) al seleccionar un botón en modo edición (`Size`, colores `Normal`/`Pressed`, `Round`/`Square`, `Set Default`, `Exit Editor`, `Delete` y opciones de carreras/giroscopio).
  - **3 Ranuras de Layout por defecto**: `Custom 1` (Hitbox), `Custom 2` (Gamepad), `Custom 3` (Racing).
- ⚡ **Turbo, Limpieza SOCD, Iluminación RGB e Hápticos**:
  - Turbo (`1–20 Hz`), SOCD (`Neutral`, `Prioridad Arriba`, `Última Entrada`), iluminación de bordes y vibración ajustable (`1–50ms`).
- 🖥️ **Servidor Multi-Plataforma**: `virtualhit_server.py` detecta el sistema operativo (`evdev/uinput` en Linux o `ViGEmBus/vgamepad` en Windows) y soporta paquetes v1 (24B) y v2 (26B con gatillos analógicos).

---

## 🚀 Inicio Rápido — Linux

### 1. Configuración del Servidor en Linux

1. Instala las dependencias de Python:
   ```bash
   cd server
   pip install -r requirements.txt
   ```
2. Configura los permisos de `/dev/uinput` (una sola vez):
   ```bash
   ./setup_linux.sh
   ```
3. Ejecuta el servidor:
   ```bash
   python3 virtualhit_server.py
   ```
   *El servidor detecta automáticamente dispositivos Android conectados via ADB y establece `adb reverse tcp:8888 tcp:8888`.*

---

### 2. Instalación de la App en Android (Linux)

1. Activa **Depuración USB** en tu dispositivo (*Ajustes → Opciones de desarrollador → Depuración USB*).
2. Conecta tu dispositivo Android a tu PC Linux via USB.
3. Compila e instala el APK:
   ```bash
   cd android
   gradle assembleDebug
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```
4. Abre **VirtualHit** en tu teléfono.
   - El punto verde en la esquina superior izquierda confirma la conexión.

> **📡 Opción inalámbrica:** Se recomienda el cable USB para latencia mínima, pero también funciona por Wi-Fi. Abre **Ajustes → Conexión** en la app y cambia la IP del servidor a la IP del PC donde corre el servidor (por ejemplo, `192.168.1.x`). En este modo no se necesita el túnel ADB — solo asegúrate de que ambos dispositivos estén en la misma red y el puerto `8888` sea accesible.

---

## 🪟 Inicio Rápido — Windows

### 1. Requisitos del Servidor en Windows

| Requisito | Cómo obtenerlo |
|---|---|
| **Python 3.10+** | [python.org/downloads](https://www.python.org/downloads/) |
| **Driver ViGEmBus** | [github.com/ViGEm/ViGEmBus/releases](https://github.com/ViGEm/ViGEmBus/releases/latest) — instala `ViGEmBus_Setup_x64.msi` |
| **ADB (Platform Tools)** | [developer.android.com/tools/releases/platform-tools](https://developer.android.com/tools/releases/platform-tools) — extrae el ZIP y agrégalo al PATH |

### 2. Configuración del Servidor en Windows

1. Instala el driver **ViGEmBus** (es el bus virtual de controladores a nivel de kernel, necesario antes de correr el servidor):
   - Descarga `ViGEmBus_Setup_x64.msi` desde el enlace de arriba y ejecútalo.
   - Reinicia si se te pide.

2. Instala las dependencias de Python:
   ```cmd
   cd server
   pip install -r requirements_windows.txt
   ```

3. Ejecuta el servidor (sin necesidad de administrador tras instalar ViGEmBus):
   ```cmd
   python virtualhit_server.py
   ```
   El servidor mostrará `Detected OS: Windows — using ViGEmBus/vgamepad backend.` y comenzará a escuchar.

---

### 3. Instalación de la App en Android (Windows)

> **Nota:** En Windows necesitas ADB Platform Tools instalado y en el PATH del sistema para usar el túnel USB. El servidor llama a `adb reverse` automáticamente al iniciar.

1. Instala **ADB Platform Tools**:
   - Descarga el ZIP desde el enlace en la tabla de requisitos.
   - Extráelo en algún lugar (por ejemplo, `C:\adb\`).
   - Agrega esa carpeta al PATH de Windows:
     - Busca → *Editar las variables de entorno del sistema* → *Variables de entorno* → selecciona *Path* → *Editar* → *Nuevo* → pega `C:\adb\`.

2. Activa **Depuración USB** en tu dispositivo (*Ajustes → Opciones de desarrollador → Depuración USB*).

3. Conecta tu dispositivo Android via USB. Abre una terminal (`cmd` o PowerShell) y verifica:
   ```cmd
   adb devices
   ```
   Tu dispositivo debe aparecer como `<serial>    device`.

4. Instala el APK de VirtualHit en tu dispositivo.

   **Opción A — Si ya tienes el archivo APK pre-compilado:**
   ```cmd
   adb install VirtualHit.apk
   ```

   **Opción B — Compilar desde el código fuente (requiere Android SDK / Gradle):**
   ```cmd
   cd android
   gradle assembleDebug
   adb install app\build\outputs\apk\debug\app-debug.apk
   ```

5. Abre **VirtualHit** en tu teléfono. El servidor configurará automáticamente `adb reverse tcp:8888 tcp:8888`, por lo que la app se conectará a `127.0.0.1:8888` por el cable USB.
   - El punto verde confirma la conexión.

> **📡 Opción inalámbrica:** Se recomienda el cable USB para latencia mínima, pero también funciona por Wi-Fi. Abre **Ajustes → Conexión** en la app y cambia la IP del servidor a la IP del PC donde corre el servidor (por ejemplo, `192.168.1.x`). En este modo no se necesita el túnel ADB — solo asegúrate de que ambos dispositivos estén en la misma red y el puerto `8888` sea accesible.

---

## 🎨 Controles y Personalización

- **Engrane de Configuración (Esquina Superior Derecha)**: Toca la esquina superior derecha para abrir el menú lateral.
  - **Connection**: IP del servidor y puerto (predeterminado `127.0.0.1:8888` para USB).
  - **Appearance & Lights**: **Custom Color** de fondo (Rueda Hue + Brillo), Edge Glow, velocidad y modos **Default / Custom Color**.
  - **Layout Editor**: 3 ranuras (`Default Hitbox`, `Gamepad`, `Racing`), modo edición con popup flotante (**Minimalist Pill**), y modal para agregar elementos (`Steering Wheel`, `Pedals`, `Gyro Reset`, `DPad/ABXY Rose`, `LS/RS`).
  - **Gameplay & Haptics**: Reglas SOCD, Turbo (`1–20 Hz`), intensidad de vibración (`1–50ms`) y ángulo máximo de giroscopio (`15°–60°`) + Reiniciar a 0.

---

## 🏗️ Arquitectura General

```
+-------------------------------------------------------------+
|                   Teléfono Android 7.1.1+                   |
|   +-----------------------------------------------------+   |
|   | HitboxView (Lienzo multi-táctil, Disc Pads, Sticks) |   |
|   +-----------------------------------------------------+   |
|   | SOCDCleaner (Neutral / Prioridad Arriba / Último)   |   |
|   +-----------------------------------------------------+   |
|   | SocketClient (TCP_NODELAY, tramas binarias 26 bytes v2)|  |
+------------------------------|------------------------------+
                               | Cable USB (Túnel ADB TCP)
+------------------------------v------------------------------+
|              PC Linux  /  PC Windows                        |
|   +-----------------------------------------------------+   |
|   | Gestor de Túnel ADB (adb reverse tcp:8888)          |   |
|   +-----------------------------------------------------+   |
|   | virtualhit_server.py — detección automática de OS   |   |
|   +-----------------------------------------------------+   |
|   | Linux:   /dev/uinput (gamepad virtual evdev)        |   |
|   | Windows: ViGEmBus (control Xbox 360 virtual)        |   |
+-------------------------------------------------------------+
```
