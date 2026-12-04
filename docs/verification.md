# Verification

## Walkthrough

Run on a disposable Android emulator with Google Play services and on an iPhone simulator. Configure the MapKit key, allow location and use simulated positions around Tashkent. The coordinates below are latitude, longitude.

1. Set the fix to **41.2858, 69.2045**. On a seeded install, **F15002** should be first because its pickup is at that point. Its card should still show **18.70 KM**, the stored trip distance. Search for part of its number, then a value with no matches. Clear the search and open the order.
2. Check the back button, number, three markers, green road route and bottom details. Move from near pickup toward delivery at **41.3279, 69.3475**, then divert onto a different road. The live marker should move, the driven segment should change colour, and the replacement route should retain the path already travelled.
3. Open **Yangi buyurtma** with a delayed first fix. The pickup field should show loading, then the address and pin. Type **Mirishkor 60, Tashkent** as the destination. Long-press and drag each pin separately. Each edit should update its corresponding field or marker and refresh the route. Try confirming an empty field, then supply two valid stops.
4. Tap **Tasdiqlash**. The list should return with its search cleared. Note the new number, relaunch without clearing app data and search for it. Open the order offline and check both stored addresses and the distance.
5. Deny the app permission, then grant it through Settings. Separately turn off device-wide location services with the app permission granted. Verify that each notice describes the right setting and that returning to the app restores GPS without a restart. Follow the lifecycle and stale-fix checks below before signing off.

## Earlier device observations

These observations predate the list GPS lifecycle change. See the current device results below.

| Area | Evidence |
| --- | --- |
| Order list | Android and iPhone 17 on iOS 26.5 displayed Room-backed cards. Device checks covered search, detail navigation, and reopening a created order after relaunch. |
| Order detail | Both platforms showed live Yandex tiles, endpoints, the live marker, and route progress. The F15002 replay verified pickup first, rerouting, camera recentering, and adding a waypoint. Android retained the route through a forced offline failure. |
| New Order | Both platforms verified GPS autofill, typed address resolution, pin dragging, route preview, and a saved order after relaunch. Android verified empty-address validation and editable fields with location permission denied. |
| Shared logic | Regression tests cover stale location and geocoding results, permission recovery, route retry, preserving traveled road on reroute, and one insert per confirmation. |
| Native lifecycle | Simulator replays exercised repeated screen entry and exit. Background subscription counts and retained native objects still need measurement. |
| Builds and CI | Android debug, shared iOS compilation and tests, Spotless, and the native Xcode Simulator build ran locally. The reviewed development branch contains no GitHub Actions workflow. |

## Visual review

The assignment mockups were checked against simulator captures with the corresponding layouts. The shared XML pickup, delivery, and live marker shapes use the same artwork on both platforms. Waypoints reuse the delivery pin.

The UI has since been refactored. Repeat the visual pass across all three screens. It includes card and bottom-tab styling on the list, map and details-sheet proportions on order detail, and external field labels, spacing, and button styling on New Order. Map tiles and system chrome vary by platform and location.

## Review findings and implementation plan

Reviewed revision `3f15e6d` on 4 December 2026. Android debug assembly, shared iOS Simulator compilation and the native Xcode Simulator build passed. Automated tests and fresh device runs were outside this pass. The currently configured MapKit key had zero exact matches in blobs reachable from local Git refs, and Git ignores `local.properties`.

The shared domain contracts keep SDK types out of order ranking and storage. Both platforms also use the same validation and transactional number allocation. The main maintenance risk is in the detail ViewModel, where route requests and GPS callbacks can both change which stop is next. Keep that decision in one place when fixing the delayed-response case below.

| Priority | Finding and proposed change | Manual acceptance check |
| --- | --- | --- |
| High · pickup accuracy | Android emits the last known fix without checking its age or accuracy. New Order consumes the first available fix and ends observation, so a cached address can become the saved pickup. Reject stale or inaccurate samples before publishing them for autofill. Apply the same freshness rule to iOS samples and preserve manual pickup edits. [Android provider](../core/data/src/androidMain/kotlin/uz/otamurod/bts/core/data/location/AndroidLocationInteractor.kt) · [NewOrderViewModel](../feature/orders/ui/src/commonMain/kotlin/uz/otamurod/bts/orders/ui/screen/create/NewOrderViewModel.kt) · [Android location guidance](https://developer.android.com/develop/sensors-and-location/location/retrieve-current) | Prime location at A, then open New Order with a stale A and delayed fresh fix B. The field should stay pending until B, then resolve B. Repeat while typing a pickup before B arrives. The manual entry should survive. |
| High · iOS GPS-off recovery | Core Location can report denied authorization when the device-wide switch is off. The adapter checks the switch only in the authorized branch and opens app Settings for every status. Distinguish the global switch from per-app denial, give the appropriate Settings instructions, and refresh status on return. [iOS provider](../core/data/src/iosMain/kotlin/uz/otamurod/bts/core/data/location/IosLocationInteractor.kt) · [Apple authorization semantics](https://developer.apple.com/documentation/corelocation/clauthorizationstatus/denied) | With app permission granted, turn Location Services off globally. Expect the services-disabled message. Turn it back on, deny only the app and expect the permission message. Restore access and confirm that the live marker returns. |
| Medium · delayed route response | A route request snapshots pending stops. While it is in flight, a GPS fix can advance the pickup index. The completion guard does not compare that index, so the displayed route can visit a completed stop again. Version the pending-stop sequence and replace obsolete requests from the latest fix. [OrderDetailViewModel](../feature/orders/ui/src/commonMain/kotlin/uz/otamurod/bts/orders/ui/screen/detail/OrderDetailViewModel.kt) | Delay a route response while approaching pickup, cross pickup, then release the response. The remaining path should continue to delivery. Repeat with a waypoint and confirm that the travelled segment is preserved. |
| Medium · database upgrades | Both builders enable destructive fallback. Version 1 persists across relaunch, but a later schema upgrade with a missing migration can erase user-created orders and leave only the reseeded examples. Remove the fallback for user data and supply a migration with the next schema change. [Android builder](../data/database/src/androidMain/kotlin/uz/otamurod/bts/database/DatabaseBuilder.kt) · [iOS builder](../data/database/src/iosMain/kotlin/uz/otamurod/bts/database/DatabaseBuilder.kt) · [Room migrations](https://developer.android.com/training/data-storage/room/migrating-db-versions) | Before shipping a schema change, create an order on v1, upgrade in place on each platform, and reopen it offline. Its ID, number, addresses, coordinates and distance should survive. |
| Medium · iOS distribution | The Simulator build warns about the underscore in the bundle identifier and a bundled ICU object targeting Simulator 18.5 while the project targets 18.2. Choose a valid identifier before distribution, align signing and any key restrictions, and establish the supported minimum with a matching runtime or dependency. [Xcode configuration](../iosApp/Configuration/Config.xcconfig) · [Project settings](../iosApp/iosApp.xcodeproj/project.pbxproj) | Rebuild without those warnings, install the signed build on the minimum supported iOS version, and open the live map and address search. |

### Submission sign-off

- **Native resources.** On Android use the profiler or a heap dump, and on iOS use Instruments Allocations and Leaks. Cycle list → detail → create → background → foreground repeatedly. Check that exited map views, delegates and listeners are released, subscription counts return to baseline and retained instances do not grow with every cycle.
- **Visual comparison.** Compare the list card hierarchy and tab selection, the detail sheet height and visible route, and the create form with the keyboard open against page 3. Verify that both address fields and the confirmation action remain reachable on a small display.
- **Recordings.** The README links both walkthroughs and shows all six screen captures.
- **Optional CI.** If claiming the CI bonus, add an Android build job and a macOS iOS build job, run them on a clean checkout without a private MapKit key, and link the successful run.

## Current device verification

The list uses a Compose lifecycle effect to stop its location collector when the screen stops. A permission result arriving while the list is stopped cannot restart the collector. On resume the screen rechecks permission and clears its previous fix if access has been revoked.

| Device | Installation and manual checks |
| --- | --- |
| Android 15 · Pixel 4 emulator | Installed the debug APK and cleared app data on a read-only AVD session. Across five Home background/resume cycles, Android reported one active high-accuracy request for the app in the foreground and zero in the background after settling. Verified the permission prompt, list search, live route movement with a simulated detour, empty delivery validation, forward lookup, pin drag and reverse lookup, saving, and reopening **F15021** after relaunch. |
| iOS 26.5 · iPhone 17 simulator | Installed to a newly created simulator. Verified the same flows, including a delivery address change after dragging and finding **F15021** after relaunch. Simulator logs showed location delivery in the foreground and client disconnect after backgrounding. |

On both platforms, revoking location permission showed the denied notice. Restoring it removed the notice and the list ranked against the simulated Tashkent fix again.

The recordings show simulated drives on live maps. The emulator and simulator supply location fixes at different intervals, so the marker moves in steps on Android. Native memory profiling and real-device road testing remain open.
