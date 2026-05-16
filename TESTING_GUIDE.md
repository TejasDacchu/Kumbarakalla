# Testing Guide 🧪

This guide outlines how to test the **Kumbara-Kala** application to ensure reliability and a crash-free experience for artisans.

## 1. Manual Testing Checklist

### Onboarding & Profile
- [ ] **Login:** Ensure fields are mandatory. Try clicking "Enter App" with empty fields.
- [ ] **Data Persistence:** Close the app and reopen. Ensure it skips Login and goes to Home if already registered.
- [ ] **Sign Out:** Verify that signing out clears data and requires re-login.

### Product Management
- [ ] **Add Product:** Add a product with and without an image.
- [ ] **Edit Product:** Change the price and category of an existing product and verify the change in the catalog.
- [ ] **Delete Product:** Delete a product and ensure it is removed from the list immediately.

### Story Card Generation
- [ ] **Image Loading:** Test generation with high-resolution and low-resolution photos.
- [ ] **Theming:** Toggle between Health, Eco, and Cultural themes. Verify text changes.
- [ ] **Permissions:** Deny gallery permission and verify that the app shows a fallback placeholder instead of crashing.
- [ ] **Sharing:** Verify that "Share on WhatsApp" opens the WhatsApp contact picker.

## 2. Automated Testing

### Unit Tests (`app/src/test`)
Focus on testing the Repository and logic without Android dependencies.
- `ProductRepositoryTest`: Mock the DAO and verify CRUD operations.
- `PriceValidationTest`: Ensure string to double conversion handles edge cases (like commas or invalid symbols).

### Instrumentation Tests (`app/src/androidTest`)
- `DatabaseMigrationTest`: Verify that Room migrations don't lose data.
- `UiFlowTest`: Use Espresso to automate the process of adding a product.

## 3. Performance Testing
- Use **Android Studio Profiler** to monitor memory usage during Canvas drawing.
- Ensure large images are sampled/resized before being loaded into memory to prevent `OutOfMemoryError`.
