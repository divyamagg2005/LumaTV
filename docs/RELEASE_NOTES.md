# LumaTV 1.0.0 • build 203

First production package com.lumatv.launcher. Android 4.4.4 is the validated target. Minimum SDK 14. Dedicated release identity, JAR v1 and APK v2 signing, non-debuggable. Release alone handles HOME. Its singleTask activity reuses the launcher task. The independent debug variant remains available. The production library omits the matching debug package to avoid confusing the two.

Twilight, the six-slot dock, Search, Recent, Controls, glass quality choices, reduced motion, optional idle clock, local images and manufacturer shortcuts are retained. Balanced is the default. Developer trim and offline keys and timing logs are gated. Enhanced retains short frame samples for adaptive fallback. No new runtime dependency. Upstream Simple TV Launcher remains under Apache 2.0. See LICENSE, NOTICE and source headers.

Weather is off. The target previously failed the provider's TLS handshake. No validation bypass was added. Recent is launcher history only. Hardware Home behavior may differ from Android's standard HOME intent. Sustained FPS and long-term memory stability are unverified. Backup is disabled. Use [manual migration](INSTALLATION.md) before removal. The debug and production packages use separate data and keys.

## 1.2.0 (208)
Added the 123 pad, dedicated CVTE TV Menu and vertical volume rocker. Preserved the existing source card and app Menu. See [release report](V1_2_0_RELEASE_REPORT.md).
