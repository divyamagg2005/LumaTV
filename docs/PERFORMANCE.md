# Phase 06 · Discovery, rendering and memory

## Why the catalog changed

On this TV the old AppInfo constructor loaded the icon before reading the label for every resolved package. Phase 04's combined measurements could not separate those costs. The first Phase 06 diagnostic run measured native allocator use at 3,357 KiB before queries, 3,358 KiB after queries and 10,334 KiB while resolving labels alone. Lazy icons had not been bound at that point. This shows label/resource access alone can cause a cold spike. It does not identify an individual APK, decoder or leak. Process proportional set size (PSS) includes private pages and a share of shared pages. It cannot be added to Dalvik or native allocation.

## Catalog lifetime

- CatalogStore is the application object. The first normal library visit resolves HOME, LAUNCHER, LEANBACK_LAUNCHER and fallback homes in the original order. AppInfo keeps the selected ResolveInfo and localized label. Snapshots copy the entry references. User-specific shortcuts, folders, visibility and sorting are composed again. Search reuses the loaded rows.
- The application receiver lives exactly as long as the process. It holds no Activity. Add, remove, change and replacement evict that package. The next snapshot queries only dirty packages. Locale, storage, configuration and memory changes invalidate the whole snapshot. Binder queries run outside the cache lock. A generation check discards a result racing invalidation. The active list has a weak observer and unregisters on stop.
- CatalogIcon defers work until the row attaches. It requests only bound rows, checks the byte LRU first and uses a serial worker with a weak target. A changed binding, detachment or stopped list cancels outstanding work. Both task identity and metadata identity protect against late delivery. The adapter reuses convertView. The package icon cache owns bitmaps only, never host drawables. Each ImageView wraps the cached pixels for its own state.
- A 68 × 68 mdpi ARGB image consumes 18,496 bytes. A 1 MiB LRU accommodates 56 such images, excluding Java bookkeeping. A 48 dp list can reuse these icons. The long-side bound on higher densities is 192 px. Eviction drops references without recycling bitmaps that hardware display lists may still read. Source drawables can temporarily use additional memory. The cache excludes custom shortcuts and folders.
- Home favorites retain their own higher-resolution image and name while ID and package update time match. Return from external apps still checks the six visible packages and refreshes protection state. It does not enumerate the catalog. A package missing on resume shows the unavailable state.
- Metadata is proportional to installed packages. It is not a persistent on-disk database. Initial label lookups can still be expensive. The existing folder and protection settings callers are synchronous on a cold cache. No forced collection, large heap, service or dedicated polling thread was introduced.

## Rendering and lifecycle review

GlassSurface reuses Paint, RectF, Matrix, gradients and location arrays. It now writes the shader transform only when the sample or window offset changes. Static wallpaper geometry is retained. WallpaperCache shares one bounded sample between the dock and status area, rejects stale workers and releases shaders on pressure or detachment. Balanced's 160 × 90 pixel buffer uses 57,600 bytes plus two transient arrays. Enhanced's 256 × 144 sample uses 147,456 bytes plus two arrays. System wallpaper uses tint only. HomeImage releases the decoded source when disabled or destroyed.

The home focus animator reuses its interpolator. Scale properties affect the old and new targets without rebuilding the dock. The battery indicator lost a redundant container. Network icons no longer rebind on unchanged transport. When connectivity broadcasts are available, the five-second address refresh runs only for the optional IP display. Grid mode clears the window background beneath its opaque night surface. No GPU overdraw counters were measured. Short Choreographer callbacks are not sustained display FPS.

The screensaver uses an opaque black TextView, minute-boundary ticks and four cached gravity positions. Home clock updates pause under the overlay. Window focus loss removes the idle request. Pause removes the overlay and callbacks. The weather job uses a weak panel owner, timeouts, bounded input and cancellation on pause. Wallpaper reset, PIN save and PIN verification now use static tasks and weak owners. PIN buffers are cleared on completion or cancellation. The edit menu and quality dialog are dismissed on teardown. User-initiated writes may finish in the background without retaining a destroyed Activity.

## Diagnostics

This KitKat am tool does not advertise send-trim-memory. On a debuggable build only, F8 (ADB key 138) routes a running-low notification through the application and launcher trim callbacks. F9 (139) toggles the in-process offline simulation. It never changes Android network configuration. Use the keys on the home screen only. The simulated state resets on process restart. The log identifies simulated results. Weather diagnostics record HTTP status or exception class and a short reason category without raw URLs, response bodies or credentials.

See [endurance data](ENDURANCE_TESTS.md) and the [phase report](PHASE_06_REPORT.md) for TV measurements and limitations.


## Hardware comparison

| Metric | Phase 05 | Phase 06 endurance build | Phase 06 final |
|---|---:|---:|---:|
| Idle PSS KiB | 7,490 | 7,160 | 7,350 |
| Three visits, library peak KiB | 21,643 | 10,542 | 18,347 |
| Settled after three KiB | 10,204 | 9,921 | 9,936 |
| ADB startup ms | 808 | 762 | 882 |
| Creation to focus ms | 404 | 360 | 419 |
| APK MiB | 4.13 | 4.14 | 4.14 |

Measured on the same target with Balanced for Phase 06. Final post-install idle Dalvik/native allocations were 3,331/3,446 KiB. An additional pre-navigation sample was 7,435 KiB PSS. The library peak fell by 3,296 KiB (15.2%) against Phase 05 and was only 85 KiB below 18 MiB. Startup and first focus regressed by 74 and 15 ms on the final trial. Process launch measurements are single trials, not percentiles. The earlier 30-cycle test and the final trial captured different parts of cold label resolution. No guarantee of repeatable margins or sustained FPS follows from these samples.

The endurance build's simulated running-low event at 18:41:51 dropped 443,904 cached icon bytes to zero, selected Performance and allowed library re-entry (14,166 KiB PSS, Dalvik 4,271 and native 4,563 KiB). This tests the actual handlers with a synthetic notification. Android did not kill the process. The next launch restored Balanced. There was no induced system-wide pressure.
