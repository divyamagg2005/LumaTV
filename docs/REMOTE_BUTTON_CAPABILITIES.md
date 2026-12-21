# CVTE button audit · 1.2.0

Before implementation the launcher inventory comprised Twilight, system and photo wallpapers, dimming, glass qualities and motion, the dock, favorite editing, folders, protection, shortcuts, discovery, search, history, external launch, Control Centre, audio, widgets, diagnostics, clock saver, source card, original launcher and Android shortcuts. Remote inventory included five tabs, D-pad and OK, Home, Back, app Menu, volume/restore, sources, gesture and absolute touch, English keyboard, catalog icons/search/favorites, system shortcuts, preferences and active connection diagnostics. Protocol 1, non-paired private subnet access, origin/host checks, bounded workers, reconnect, multiple clients, QR, port choice and opt-in startup are retained.

Physical target CVTE_MSD338_1G. dumpsys input identified MStar keypad, MCE IR keyboard/mouse and MStar Smart TV IR Receiver. The active IR layout is /config/krl/ir/keylayout/Vendor_3697_Product_0001.kl. The following are configured Linux codes, not live IR captures. Android input, input_method, CursorService and MStar tv services were listed. No private TV service calls.

| Control | IR layout | Software path and status |
|---|---|---|
| 0, 1–9 | 11, 2–10 | Android digit keys 7–16 via bounded external bridge |
| TV Menu | 139 MENU | CVTE TvSettingActivity plus Android 82 opened TV Setting |
| App Menu | 139 MENU | existing contextual key 82 |
| Volume + / − / mute | 115 / 114 / 113 | AudioManager media volume and zero/restore |
| Channel + / − | 402 / 403 | CHANNEL_UP/DOWN mapped. No verified tuner or set-top box control. Omitted |
| Source | 79 TV_INPUT | existing verified Inspire Source card. HDMI-specific layout entries 778/779 unused |
| Arrows and OK | 103/108/105/106 and 28 | native focused view or external 19–23 |
| Back and Home | 158 and 102 | key 4 or default Android HOME intent |
| Power | 116 WAKE | no software operation enabled or tested |
| Other | 398–401 color, 138 guide, 358 info, 167 DVR, 249 settings | mappings only. Not advertised |

A mapped key does not guarantee the firmware accepts a synthetic event. External input needs the TV's existing loopback connection free. No automatic service sequences or power operations.