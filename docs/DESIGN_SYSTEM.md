# LumaTV · Twilight

The design uses the Apple Design skill's hierarchy, focus, motion and accessibility review lenses. The landscape, colors and proportions are original LumaTV choices. A quiet upper field leaves the sunset visible. The lower edge carries the interactive controls. The time is larger than the date and app names.

## Tokens at 1280 × 720 mdpi

| Role | Value |
|---|---|
| Safe edges | 64 dp horizontal on TV, 40 dp vertical |
| Type | System sans, clock 36 sp, library title 34 sp, wordmark 30 sp bold, section 25 sp, names and date 19 sp, editing hint 17 sp |
| Geometry | 152 dp dock, 18 dp corners, 16 dp section and library gaps, 5 dp default slot half-gap |
| Surface | #202D49 at 68% opacity above a static scrim, library background #10182B |
| Focus | 3 dp #BFFFF6 outline, #394E70 at 93%, home scale 105% in 135 ms |
| Press | Opaque #246273 with the same outline |
| Depth | Layered silhouettes, reflection and tonal lift. No shadow buffer, blur or elevation API |

Values live in res/values/luma.xml, qualified dimens resources, layout XML and the shared application_selector. TwilightView draws normalized 1280 × 720 coordinates scaled to the current view. Paths and shaders are retained. It schedules no redraws. System wallpaper and imported images remain available. The clock schedules the next minute boundary.

## Remote behavior

Left and Right traverse the dock. Up reaches Applications or Settings. Down returns to favorites. OK opens the selection. Menu or long OK on a favorite offers replacement and cyclic adjacent swaps. Empty slots open the picker. Existing grid, labels, lock, margins, IP, battery and transparency options remain. Reduce motion removes home focus scaling while preserving the ring. GridView uses native selection and scrolling.

## Review

The Phase 02 capture shows large empty targets and small library text. The revised TV captures show six labeled favorites, readable system status and a persistent outline independent of color. At default font scale the library uses six columns. Long names ellipsize. Test large fonts and custom wallpapers separately.

WCAG relative luminance calculations for solid source colors give white on night 17.68:1, white on lift 8.41:1, ice on lift 7.55:1 and white on press 6.84:1. Translucent colors vary with the underlying image. These figures do not certify arbitrary user wallpaper contrast or viewing distance.
