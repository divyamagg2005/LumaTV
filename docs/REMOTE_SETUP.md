# Luma Remote 1.2.0

Tap 123 to switch to digits, then D-pad to restore arrows. TV Menu opens video before requesting the original Picture and Sound menu. Allow about seven seconds. Use the existing three-line Menu for apps. A held vertical volume button repeats until released. The firmware may ignore numeric events. See [menu limitations](MANUFACTURER_MENU_INTEGRATION.md).

On the TV home screen, open the sliders icon and choose Luma Remote. Enable the server only on a trusted LAN. The service remembers whether it is enabled. After upgrading an enabled 1.1.0 installation, **every device on your subnet can control the television immediately**. There is no login, identity check or per-device revocation. Disable server stops access and automatic startup. No router, ADB or certificate changes are required. Do not forward this port.

Scan the QR code or open the displayed address on Wi-Fi. Production defaults to http://192.168.1.5:8080 on the tested network. Debug defaults to port 8081. A changed IP or port requires opening the new URL. Relaunch old shortcuts or reload the page once after upgrade to replace 1.1.0 client code. Safari can use Share → Add to Home Screen. See [browser limitations](REMOTE_PWA_COMPATIBILITY.md). No cloud or external hosting is involved.

Connected counts live WebSockets, not people. Background tabs usually release their socket and resume immediately on foreground. The browser retries after loss. If the TV is still starting when a fresh page is opened, retry once Ready appears. A page that never loaded has no JavaScript to run.

Native navigation operates in focused LumaTV screens. External keys and gestures require the existing local KitKat transport. Disconnect competing desktop ADB clients during use. No daemon reconfiguration. For Sources select the manufacturer Source card, then the desired input. Use Watch current input to return to video.

HTTP is plaintext. Do not send passwords. Another LAN device can read the unlocked app list, send keys and open apps. Origin checks restrict cross-site browser requests but cannot authenticate a local client.