PRODUCT PHOTO FEATURE

Implemented in this source project:
- Inventory > Add Product/Edit Product has a Choose Product Photo button.
- The Android document picker opens the device photo picker/gallery.
- The selected image URI is saved in the Room products table.
- Existing product records are preserved with Room migration 5 -> 6.
- POS product cards display the saved photo, with the coffee icon as fallback.

To build on GitHub Actions:
1. Upload/extract this project so the repository root contains settings.gradle.kts,
   build.gradle.kts, gradlew, and the app/ folder.
2. Commit to main or run Actions > Build Android APK > Run workflow.
3. Download the coffee-shop-pos-debug-apk artifact and extract app-debug.apk.

Build command: ./gradlew --no-daemon assembleDebug
