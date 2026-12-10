# VibeGram port: conflict resolution candidates

Pinned source: `c3fb65ef65012d08a30e1074d5eaea7b81137a81` (entinyGram/android), available through the new Git submodule. Initialize it explicitly on a disposable port checkout. The original source includes Kotlin, Rust/QuickJS, core, PluginGuard, marketplace, grants and SDK; these are source inputs, not linked to the Android application yet.

Adaptations (all in this directory, NOT applied to stock Java/Gradle):
- app-build.patch: adapted all 7 upstream app-module hunks against VibeGram. Kept APP_PACKAGE, the existing conditional beta suffix and single packaging block. Other upstream changes, including signing configuration, build type removal, NDK and versioning, still need end-to-end review.
- plugin-notification.patch: inserted the original non-exported alias immediately before the existing PopupNotificationActivity, after LaunchActivity.
- plugin-rpc.patch: rebased 4 original network hook hunks against stock ConnectionsManager without depending on an absent TranslationProviderHelper. Not approved for activation: audit RPC scope, callbacks, cancellation and authorization boundaries first.

Verification: exact unique line anchors and sequential replacements on GitHub-fetched VibeGram source, 12 candidate hunks; no local git apply or compilation. No changes to master. The original patches remain intact for attribution. These candidate patches replace only their corresponding sections of the original patch set, never apply both. The custom unified hunks must undergo git apply --check before use.

Build dependencies in dependencies.json are read from upstream source, not guessed. Kotlin source generation, root Gradle configuration, native vendoring/security, toolchain installation, scanner module, resources and all remaining dependency/hook conflicts still need integration. Do not copy upstream branding, credentials, update/install behavior or unrestricted JVM/Xposed capabilities. The original marketplace and grant enforcement must be tested before any remote plugin can be installed or executed. Do not start a build of this staging branch expecting functional plugins.

The candidate patches were subsequently consolidated into standard contextual unified hunks and their original 12 preimages rechecked against the pinned VibeGram base. Use `python3 Tools/upstream-plugin-port/check_patches.py /path/to/clean-checkout --adapted` for the actual Git applicability check. This check is not yet executed in this environment.
