# VibeGram plugin management — stage 1

This is an independently implemented native, data-only plugin manager inspired by the documented entinyGram/Inugram settings workflow. It does not contain their source code or branding.

Supported: manual local import, install confirmation, initially disabled manifests, persistent enable/disable, removal, safe mode, metadata, explicit permissions, bounded local diagnostic log, and an example that opens real Telegram privacy settings. All actions require a user tap. No JavaScript/Python execution or external network access.

Import a UTF-8 JSON document up to 16 KiB, with exactly these supported fields:

```json
{"api":1,"id":"vibegram.example.privacy","name":"Privacy shortcut","version":"1.0","author":"VibeGram","action":"privacy_settings"}
```

Allowed actions: chat_settings, privacy_settings, power_settings. Max 24 installed manifests. Duplicate IDs refused; remove first to replace. Safe mode suspends actions without deleting enabled state.

Not implemented: Inugram/entinyGram .inu.js compatibility, QuickJS, per-script settings, remote marketplace/repositories and update checks. No stub buttons for those features. These require audited integration of the upstream engine, native Rust/JNI build, dependency licensing and actual Android tests. Unrestricted JVM/Xposed access is outside the proposed restricted API.

Manual tests after APK build: install example, confirm disabled, enable, open settings, return, enable safe mode and verify action unavailable, restart and verify state, disable safe mode, remove, import valid and invalid files including oversized and duplicate IDs, inspect and clear logs. Android compile and device tests are not claimed by this commit.
