# Release checklist

Use this checklist before sharing an Android or iOS build.

1. Confirm the intended branch and working tree contents.
2. Verify Android and iOS build configuration values.
3. Run `./gradlew :androidApp:assembleDebug`.
4. Run `./gradlew :shared:compileKotlinIosSimulatorArm64`.
5. Verify the shared order flow on Android and iOS.
6. Confirm Room data survives relaunch and does not duplicate seeded orders.
7. Review `Changelog.md` and update the relevant version section.
8. Keep credentials and local configuration files out of commits.

