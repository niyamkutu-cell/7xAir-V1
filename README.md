# 7xair Client — Monochrome Glass Gel Minecraft Ecosystem

Complete source repository for **7xair Client** containing:
1. `launcher/` — Electron + React desktop launcher with Monochrome Black & White Glass Gel UI, Modrinth integration, Instance Manager, and automatic 7xair In-Game Client injection for **1.21.11** and **26.2**.
2. `ingame-client/` — Fabric multi-version Java mod (**1.21.11** & **26.2**) with Feather-inspired non-overlapping ClickGUI, right-click advanced module settings, draggable HUD Editor, custom Main Menu, Rendering & Memory optimizations, Gemini AI Command Parser & Chat Moderation, GPU 120 FPS / 4K Recorder + one-time FFmpeg auto-downloader + Montage Editor, and Music + Synced Lyrics HUD (12 fonts, 6 motion effects).
3. `website/` — Monochrome Glass Gel landing website.
4. `.github/workflows/build-release.yml` — Automated GitHub Actions workflow that compiles `7xair-Client-Setup.exe` (Windows NSIS installer) and both `7xair-ingame-1.21.11.jar` & `7xair-ingame-26.2.jar`.

## Quick Build Commands

### 1. Build In-Game Fabric Mods (1.21.11 & 26.2)
```bash
cd ingame-client
./gradlew buildAllVersions
# Outputs:
#   build/libs/7xair-ingame-1.21.11.jar
#   build/libs/7xair-ingame-26.2.jar
```

### 2. Build Windows Desktop Launcher (.exe)
```bash
cd launcher
npm install
npm run dist:win
# Output:
#   release/7xair-Client-Setup.exe
```

### 3. Automated Cloud Build on GitHub
Push this repository to GitHub and tag a release (`git tag v2.0.0 && git push --tags`). GitHub Actions automatically compiles the Windows `.exe` installer and Fabric `.jar` files and attaches them to your GitHub Release.
