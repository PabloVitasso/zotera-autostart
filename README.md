# zotera-autostart

An Android fork of Zotiera focused on reliable VPN startup.

## What this fork improves

- **Boots before Wi-Fi is ready.** Zotiera waits for an eligible network instead of giving up. The foreground service keeps the wait alive.
- **Supports both boot options.** Android Always-on and Zotiera’s in-app boot switch work independently. Overlapping start requests share one wait. Stop cancels it.
- **Recovers after tunnel rebuilds.** The new tunnel gets a new packet reader. If Android refuses socket protection, startup stops instead of leaving a service running without a tunnel.
- **Makes Android settings easier to find.** Zotiera links to VPN settings and shows Android’s reported battery optimization state. It does not change those settings or request an exemption.

Tested on Android 14 ARM64, including a five-minute offline boot with no battery exemption.

![Zotiera Settings showing the Android VPN settings link and battery optimization status](assets/images/settings-android-links.png)

[Original Zotiera (English)](https://github.com/576576/zotiera/blob/main/docs/en/README.md) · [This fork](https://github.com/PabloVitasso/zotera-autostart)

Zotiera is licensed under AGPL-3.0-or-later. See `LICENSE`. The bundled ZeroTier core has its own MPL-2.0 license. This fork is not affiliated with ZeroTier, Inc.
