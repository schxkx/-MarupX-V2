# Original plugin engine port — staging only

Source: https://github.com/entinyGram/android/tree/c3fb65ef65012d08a30e1074d5eaea7b81137a81
Original engine: https://github.com/teidesu/inugram
Telegram base: 4a0740dc2a41e53bbb563eee9dafdcf3999bb8d7

The VibeGram master at 37aace9146f5b0d930f423a002c49fc7e0bf8c94 was verified by GitHub compare to be 7 commits ahead and 0 behind this same Telegram base. This does not imply the patches apply independently.

The files in this directory are verbatim upstream patch inputs with their upstream license. They are NOT applied to Telegram or compiled into the APK. This branch is an isolated source-port staging area. Do not copy upstream branding. Preserve Inugram and entinyGram credits and all applicable licenses.

Scope: original QuickJS/Rust runtime, PluginManager, original .inu.js manifests and SDK contract, installation and consent, native plugin settings, marketplace/repositories, updates, logs and safe mode. Keep inu API names internally for compatibility; visible branding VibeGram. Do not substitute the existing data-only JSON demo for the original engine. Remove the demo only when a verified replacement is ready.

Prerequisites: upstream ordered patch manifest, Kotlin/InuCore and generated sources, Rust/JNI/NDK build, native vendoring/security patches, plugin-specific dependencies, resources and lifecycle hooks. Original build support introduces unrelated app changes; review each hunk rather than applying the entire fork. Exclude unrelated features and branding. Review unsafe JVM, Xposed, DEX, private data, network and send hooks; do not enable unrestricted access. Require explicit permission, deny unsupported grants and do not auto-execute downloaded files.

Run the included preflight tool from a clean disposable checkout to report whether individual patches apply (without modifying it). A failure is an expected dependency/conflict signal, not a test of the runtime. The original source tree and all transitive dependencies still need integration. Do not claim original plugin compatibility until Android compilation, import, grant enforcement, lifecycle, persistence and device tests pass.
