# LumaTV glass renderer

## Ownership

Launcher owns GlassRenderer. ApplicationFragment attaches the favorites container and status group, then detaches both at view destruction. The renderer subscribes to decor layout changes. On resume, wallpaper changes and successful HomeImage loading it checks the source identity, fit mode, Twilight visibility, dimensions and effective quality. Ordinary focus changes never request a bitmap.

WallpaperCache is a serial AsyncTask with a weak reference to the renderer. The input is a separate deterministic TwilightView.Scene or the existing decoded photo. An imported image is scaled into the sample using the home fit/crop policy. Android system wallpaper and disabled wallpaper use tint only. No wallpaper permission or screenshot is needed. Pending jobs are canceled on invalidation and checked by identity before publication. Unpublished buffers become collectible. Published images are never recycled under a hardware display list.

## Budget at 1280 × 720

| Mode | Texture | ARGB bytes | Scratch arrays | Filter |
|---|---|---:|---:|---|
| Performance | None | 0 | 0 | Tint |
| Balanced | 160 × 90 | 57,600 | 115,200 | Two separable radius 3 passes |
| Enhanced | 256 × 144 | 147,456 | 294,912 | Two separable radius 5 passes |

The longer side is capped at 160 or 256 pixels. One texture is shared between two BitmapShaders. The figures cover pixel storage and two worker int arrays only. They exclude Java objects, paths, driver copies, the source photo and buffers awaiting collection. The sliding box filter extends edge pixels. The worker does no View access. GlassSurface retains its Paint, bounds, transform and coordinate arrays. It offsets sampling by the window position, then draws a tint, soft edge and optional upper catchlight. Panels and menus use a denser gradient without sampling another window.

## Adaptation and timing

Balanced is the preference default. Enhanced requires a memory class of at least 40 MiB. Running-low, running-critical, background-or-worse trim notifications, low memory and a failed sample switch the home renderer to Performance. Three consecutive Enhanced focus probes averaging over 40 ms also switch it to Performance. This temporary override clears on a different quality choice or activity recreation. It never rewrites the preference. The system UI-hidden signal alone does not invalidate the sample.

On API 16 and newer FrameProbe requests Choreographer callbacks for roughly 125 ms or 12 intervals during a focused transition. It skips overlapping samples. Divide elapsedUs by intervals for mean UI callback spacing. This excludes time before the first callback and does not measure GPU completion, presentation, or sustained FPS. Reduced motion and Performance skip focus probes and scaling. Android controls its own window transitions.

Inspect LumaTV.ps1 Logs for quality (0, 1, 2), sample dimensions, focus intervals and debug catalog native allocation snapshots. Debug native measurements bracket package queries and combined icon/label loading. They are allocator readings, independent of dumpsys process PSS.
