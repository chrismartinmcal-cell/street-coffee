# Customization notes

## Changes in this version

- Re-themed core app colors to Dark Espresso (espresso brown surfaces, cream text, caramel accent).
- Replaced the PalamiGo-branded launcher/splash art with a neutral coffee-cup icon so the original project's brand is not carried into the owner's shop identity.
- Changed visible app title to `Coffee Shop POS` pending the final business name.
- Added a Room `expenses` table, DAO, and Expenses screen. Add expenses by name, category, amount, and optional note. Long-press an expense to delete it.
- Added all-time sales / expenses / estimated-profit summary to Reports.
- Extended orders with an optional GCash reference field and database migration 4 -> 5.
- Added the Expenses destination to the main menu.

## Notes / limitations

- GCash is recorded as a tender type only. This app does not initiate, receive, or automatically verify GCash payments. Cashier must confirm payment independently before completing the order.
- Estimated profit = recorded sales - recorded expenses. Ingredient-level recipe costing and stock deduction per drink are not yet implemented, so this is not full net profit.
- The app remains local/offline. Data is stored on the device; arrange regular backups before live use.
- APK build and device testing remain to be completed in Android Studio.

## Build APK using GitHub Actions (can be started from an Android phone)

1. Create a GitHub repository and upload/push the contents of this project to the repository's `main` branch.
2. Open the repository in a browser, then open **Actions**.
3. Select **Build Android APK** and tap **Run workflow** (or wait for the first push build).
4. Open the completed workflow run and download the `coffee-shop-pos-debug-apk` artifact.
5. Extract the downloaded artifact ZIP and install `app-debug.apk` on the Android device. Android may ask you to allow installation from that browser/files app.

This workflow produces a debug APK for testing, not a signed release APK for Play Store distribution. A successful cloud build and real-device test are still required before using it for live sales.
