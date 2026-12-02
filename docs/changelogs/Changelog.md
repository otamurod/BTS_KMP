# Changelog

## Unreleased

**Features**

- Added an offline order list backed by Room, including 20 Uzbek sample orders from locations across Uzbekistan.
- Added order number search, typed list/new/detail navigation, an unknown-order state, and list UI states.
- Added native foreground location providers for Android and iOS, with permission and settings handling on the order list.

**Technical**

- Split order persistence, domain contracts, UI, and native location into dedicated KMP modules.
- Ranked orders by distance from the device to pickup, while showing the saved pickup-to-delivery distance on cards.
- Reused core coordinates directly, moved ranking into a shared domain policy, and replaced custom permission prompts with moko permissions.
- Replaced hand-drawn and text glyphs with shared drawable resources for the order and tab controls.
- Added a focused ranking test and Android/iOS compile checks.

**In progress**

- Replace the new-order and detail placeholders with Yandex MapKit, routing, geocoding, and order creation.
- Verify page 3 layouts against device screenshots and record Android/iOS walkthroughs.
