# CVTE_MSD338_1G

The verified target has a dual-core Cortex-A7, armeabi-v7a, Mali-400 MP with OpenGL ES 2.0 and 1,000,764 KiB RAM. ADB target is 192.168.1.5:5555.

Phase 02 first-window diagnostics confirmed Android 4.4.4 (API 19), 1280 × 720 at 160 dpi, 48 MiB memory class and an accelerated decor view. The memory class is a heap planning limit, not free RAM. A full-screen ARGB_8888 buffer costs about 3.52 MiB. Avoid duplicate full-screen buffers and sample image imports. Use native focusable views and test with the TV remote.

Build host is Windows PowerShell on i5-1235U with 8 GB RAM. SDK root is C:\Android. The active JAVA_HOME pointed to JDK 24.0.2 during verification. JDK 25 was not tested.