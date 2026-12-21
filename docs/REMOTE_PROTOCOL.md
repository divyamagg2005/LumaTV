# Remote protocol 1 • LumaTV 1.1.1

Use the displayed private IPv4 address and port. No authentication or pairing endpoint. Same-subnet peers have full remote privileges. Exact Host required. When Origin is supplied it must match http://host:port. WebSocket requires that Origin. No CORS or proxying. Plaintext only.

GET /health returns protocol version. Static assets have allowlisted paths. GET /device, /status, /capabilities, /apps and /icon/{package} require X-Luma-Remote: 1. Old authorization headers alone do nothing. Reload pre-update clients. Upgrade /ws and wait for the server ready response with version 1, status ok and device capabilities. No client hello.

```json
{"version":1,"id":"cmd-001","type":"input.key","payload":{"key":"UP"}}
```

Use fresh 1–48 character ASCII alphanumeric, hyphen or underscore IDs. Duplicate protection remembers the last 256 admitted IDs process-wide. accepted means admitted. ok means adapter success. Errors include invalid, incompatible, duplicate, unsupported, limited, busy, expired and unavailable. Do not replay on reconnect. Debug adds timing values in milliseconds to completed commands. No display-time promise.

| Type | Payload |
|---|---|
| input.key | key UP, DOWN, LEFT, RIGHT, OK, BACK, HOME, MENU, ENTER or BACKSPACE |
| input.text | text as specified in REMOTE_INPUT_ENGINE.md |
| input.click | integer x and y |
| input.pointer | x, y, endX and endY for a completed swipe |
| audio.volume | action up, down or mute to toggle zero and restore |
| application.launch | id from the current unlocked catalog |
| television.source | target picker or original for the OEM launcher, watch, settings or wifi |
| device.status | empty object |

Ten messages per second per socket. Disconnect above twenty. Four clients maximum. Browser status heartbeat every eight seconds, server read timeout 45 seconds. Initial retry 750 ms, multiplier 1.8, cap ten seconds. Browser discards held state on disconnect. HTTP header bound 8192 bytes. Masked final UTF-8 text frames up to 2048 bytes and control frames. No arbitrary shell operations or client-supplied component names.
## Additions in 1.2.0

Protocol version remains 1. Check capabilities before showing actions.

- input.digits accepts exactly one digits string of 1�16 ASCII digits. Leading zeros and repetitions matter. Each digit becomes a separate numeric key down/up via a fixed KitKat invocation. Raw keycodes and extra properties fail. Debug completion adds numeric=true.
- television.menu accepts only action=open. The CVTE adapter opens video then sends Menu. The original input.key MENU is unchanged. An ok result reports adapter completion. No proof of digit consumption or visual menu state is implied.
- One browser serializes TV Menu, digit batches, keypad OK and Backspace. It gathers 85 ms of taps and sends subsequent buffered digits after completion. Up to 32 waiting actions, 16 digits per invocation, 10 s waiting limit. Overflow and expiry display feedback. Newer activity on another device can still affect focus. Closing the connection clears pending browser input. Commands already dispatched to the OS cannot be recalled. Never resend an ambiguous result.
