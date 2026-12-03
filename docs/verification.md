# Verification

## Walkthrough

1. Launch the app and check the nearest-first order list.
2. Search for **F15002** and open its detail. Start simulated GPS near Qatartol ko‘chasi 5 in Tashkent, then drive toward Mirishkor ko‘chasi 60. Move to a different road to check rerouting and the traveled portion of the line.
3. Return to the list and open **Yangi buyurtma**. Verify GPS autofill in **Qayerdan**. Type a destination such as **Mirishkor 60, Tashkent**. Long-press and drag each pin to verify the corresponding field updates.
4. Confirm the order, find it in the list, then relaunch and reopen it. Use an emulator or simulator so the test stays in its local database.

## Results

| Area | Evidence |
| --- | --- |
| Order list | Android and iPhone 17 on iOS 26.5 displayed Room-backed cards. Device checks covered search, detail navigation, and reopening a created order after relaunch. |
| Order detail | Both platforms showed live Yandex tiles, endpoints, the live marker, and route progress. The F15002 replay verified pickup first, rerouting, camera recentering, and adding a waypoint. Android retained the route through a forced offline failure. |
| New Order | Both platforms verified GPS autofill, typed address resolution, pin dragging, route preview, and a saved order after relaunch. Android verified empty-address validation and editable fields with location permission denied. |
| Shared logic | Regression tests cover stale location and geocoding results, permission recovery, route retry, preserving traveled road on reroute, and one insert per confirmation. |
| Native lifecycle | Foreground lifecycle controls location updates and map work. Simulator replays exercised repeated screen entry and exit. Dedicated memory profiling remains outstanding. |
| Builds and CI | Android debug, Android host tests, shared iOS compilation and tests, Spotless, and the native Xcode Simulator build ran locally. The new GitHub Actions workflow awaits its first hosted run. |

## Visual review

The assignment mockups were checked against simulator captures with the corresponding layouts. The shared XML pickup, delivery, and live marker shapes use the same artwork on both platforms. Waypoints reuse the delivery pin.

The remaining visual pass spans three screens. It includes card and bottom-tab styling on the list, map and details-sheet proportions on order detail, and external field labels, spacing, and button styling on New Order. Map tiles and system chrome vary by platform and location.
