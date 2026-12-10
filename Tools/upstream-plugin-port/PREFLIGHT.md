# Port network preflight

The existing manual Actions workflow path is used on the **vibegram-plugin-port** branch for diagnostics only. The master workflow remains unchanged. Select the port branch in Run workflow. No APK is built, no Telegram or Firebase secrets are passed to the job, and no upstream code is executed.

The job fetches the pinned upstream submodule, verifies its identity and original patch bytes, checks required source paths and runs git apply --check on adapted patches. The former APK workflow is archived here for later restoration after integration. The job reports real errors rather than silently proceeding. It is not a Rust or Android build, a marketplace test, or a full engine integration.
