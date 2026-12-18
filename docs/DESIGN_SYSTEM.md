# LumaTV · Twilight

Phase 04 retains the Phase 03 layout and focus vocabulary. See [glass implementation](GLASS_ENGINE.md) for budgets and fallbacks.

The design uses the Apple Design skill's hierarchy, focus, motion and accessibility review lenses. The landscape, colors and proportions are original LumaTV choices. A quiet upper field leaves the sunset visible. The lower edge carries the interactive controls. The time is larger than the date and app names.

## Tokens at 1280 × 720 mdpi

| Role | Value |
|---|---|
| Safe edges | 64 dp horizontal on TV, 40 dp vertical |
| Type | System sans, clock 36 sp, library title 34 sp, wordmark 30 sp bold, section 25 sp, names and date 19 sp, editing hint 17 sp |
| Geometry | 176 dp dock with 12 dp insets, 18 dp corners, 16 dp section and library gaps, 5 dp default slot half-gap |
| Surface | #202D49 at 54% opacity above a static scrim, library background #10182B |
| Focus | 3 dp #BFFFF6 outline, #416281 at 93%, home scale 105% in 135 ms |
| Press | Opaque #246273 with the same outline |
| Depth | Layered silhouettes, reflection and tonal lift. No shadow buffer, blur or elevation API |

Values live in res/values/luma.xml, qualified dimens resources, layout XML and the shared application_selector. TwilightView draws normalized 1280 × 720 coordinates scaled to the current view. Paths and shaders are retained. It schedules no redraws. System wallpaper and imported images remain available. The clock schedules the next minute boundary.

## Remote behavior

Left and Right traverse the dock. Up reaches Applications or Settings. Down returns to favorites. OK opens the selection. Menu or long OK on a favorite offers replacement and cyclic adjacent swaps. Empty slots open the picker. Existing grid, labels, lock, margins, IP, battery and transparency options remain. Reduce motion removes home focus scaling while preserving the ring. GridView uses native selection and scrolling.

## Review

The Phase 02 capture shows large empty targets and small library text. The revised TV captures show six labeled favorites, readable system status and a persistent outline independent of color. At default font scale the library uses six columns. Long names ellipsize. Test large fonts and custom wallpapers separately.

WCAG relative luminance calculations for solid source colors give white on night 17.68:1, white on the Phase 04 lift 6.39:1, ice on that lift 5.73:1 and white on press 6.84:1. Translucent colors vary with the underlying image. These figures do not certify arbitrary user wallpaper contrast or viewing distance.

## Phase 04 materials

The Apple Design skill’s materials and focus guidance informed the grouping of navigation controls and the persistent outline. A common rounded dock separates favorites from the scene. Its upper tint is #A849627E, fading to #D0101930. The status group uses a darker #B523324C top so that time and network information remain readable. Settings and edit menus use a nearly opaque blue-black gradient for denser text. The dock radius is 28 dp, panel radius 20 dp and material edge 1 dp. Only the focused item receives the 3 dp ice ring. Enhanced adds a thin upper highlight. Performance uses #EC19263C and immediate selection. The 145 ms panel slide and 135 ms focus scale respect Reduce motion. No continuous animation is scheduled.

## Phase 05 · Controls and discovery

The control row sits above favorites. Up from the first tile still opens the path to Applications. Move left for Controls, Recent and Search. Each action uses the same 52 dp height, 19 sp type and focus ring. The search keyboard uses three rows with 50 dp keys and 4 dp half-gaps. Down leads into matching app tiles. DEL edits the query, and Back leaves the search screen. Recent explicitly says “through LumaTV”.

Control Centre uses the existing panel material with a 5:7 split. The left panel shows the clock, transport, diagnostics, optional weather and personalization. The right panel houses volume and TV actions. Up and Down select a row. Left and Right on media volume adjust the level. Move down before moving left to the other panel. The clock screensaver uses a black field and a muted 50 sp time readout, repositioned at minute boundaries. No wallpaper animation or additional blur is used.