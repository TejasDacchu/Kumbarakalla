# API Documentation 🛠️

Kumbara-Kala uses **Room Database** for local data persistence. Below is the documentation for the internal data layer and UI logic.

## 🗄️ Database Schema

### Product Entity (`Product`)
Defines a pottery item in the catalog.
-   `id`: `Int` (Primary Key, Auto-generate)
-   `name`: `String` - Name of the product (e.g., "Clay Water Pot").
-   `description`: `String` - Details about the craftsmanship.
-   `price`: `Double` - Product price in INR.
-   `category`: `String` - Cookware, Decor, Religious, etc.
-   `imagePath`: `String` - Internal file path to the product image.
-   `artisanName`: `String` - Name of the maker.
-   `village`: `String` - Origin village.

### Artisan Entity (`Artisan`)
Defines the artisan's profile.
-   `id`: `Int` (Primary Key)
-   `name`: `String`
-   `phoneNumber`: `String`
-   `villageName`: `String`
-   `bio`: `String`

---

## 🏗️ Repository Layer

### `ProductRepository`
-   `allProducts: Flow<List<Product>>`: Reactive stream of all products.
-   `insert(product: Product)`: Saves a new product.
-   `update(product: Product)`: Updates existing product details.
-   `delete(product: Product)`: Removes a product from the DB.

---

## 🎨 Story Card Engine (`drawOnBitmap`)
Located in `StoryCardActivity.kt`, this logic uses the **Android Canvas API**.

| Method | Description |
| :--- | :--- |
| `generateCard(product)` | Loads product image and triggers drawing logic. |
| `drawOnBitmap(original, product)` | Overlays text, transparency layers, and branding on the image. |
| `drawMultilineText(...)` | Helper to wrap long benefit descriptions within the card bounds. |

---

## 📤 Sharing Logic
Utilizes `androidx.core.content.FileProvider`.
-   **Authority:** `com.mindmatrix.kumbarakala.fileprovider`
-   **Path:** `external-cache-path` (Internal cache to avoid requiring user storage permissions for sharing).
