# Phase 09B • TV backend validation

Built and installed the debug variant only. The DUMP-protected developer fixture temporarily opens pairing for automated tests. It is absent from production. The service listens only when enabled. Browser tests in tools/remote-test.cjs ran in installed Chrome against the physical TV, not a localhost mock.

Passed health, random pairing and one-use rejection, guest and bad-token denial, two concurrent authenticated WebSockets, invalid key, malformed JSON, protocol mismatch, unsupported power, duplicate command rejection, audio down and restored to 18, session revocation, 27 app records and icon delivery. Foreign Host and Origin requests returned invalid request. The listener disappeared on stop, rebound on restart and served health again, then was stopped. No LumaTV crash or ANR in the sampled event buffer.

Debug service PID 7822 PSS 3,366 KiB initially, 24,071 after the first app-list and icon sample, 5,080 settled. Native allocation fell from 9,010 to 1,706 KiB. Dalvik allocation settled at 3,044 KiB. This is consistent with the cold label spike in Phase 06. It includes no visible launcher in this process.

Release lint now 0 errors and 13 warnings. Replaced Socket-to-Closeable conversions for min 14. The additional SecureRandom warning concerns API 18 and older. The service is restricted to API 19 and no earlier platform should open pairing. More lifecycle tests follow after integration.
