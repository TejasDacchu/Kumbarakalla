# Project Structure 📂

Kumbara-Kala follows the **MVVM (Model-View-ViewModel)** architectural pattern and uses **Clean Architecture** principles to ensure maintainability and scalability.

## Package Overview

```text
com.mindmatrix.kumbarakala
│
├── data/                   # Data Layer
│   ├── local/              # Local Storage (Room DB)
│   │   ├── dao/            # Data Access Objects
│   │   ├── entity/         # Room Entities
│   │   └── AppDatabase.kt  # Room Database Configuration
│   └── repository/         # Repository implementation (Single source of truth)
│
├── ui/                     # Presentation Layer
│   ├── activities/         # Android Activities (View)
│   ├── viewmodels/         # Logic for handling UI state (ViewModel)
│   ├── adapters/           # RecyclerView Adapters
│   └── theme/              # Material 3 Theme, Colors, and Typography
│
├── utils/                  # Domain-independent utility classes (Canvas, Image, etc.)
│
└── KumbaraKalaApplication.kt # Application class for Dependency Injection setup
```

## Layer Descriptions

### 1. Data Layer (`data/`)
-   **Local:** Contains the Room Database setup. Entities define the table structure, and DAOs define the SQL queries.
-   **Repository:** Orchestrates data flow between the local database and the UI layer.

### 2. UI Layer (`ui/`)
-   **Activities:** Responsible only for rendering the UI and responding to user interactions. They observe the ViewModel.
-   **ViewModels:** Expose data via `Flow` or `LiveData`. They are lifecycle-aware and handle business logic.
-   **Theme:** Centralized location for branding colors (Terracotta primary) and Material 3 design system configurations.

### 3. Utils Layer (`utils/`)
-   Contains logic for **Android Canvas API** to draw story cards and **FileProvider** logic for sharing images to WhatsApp.

## Best Practices Followed
-   **ViewBinding:** No more `findViewById`.
-   **Coroutines:** For non-blocking database operations.
-   **Flow:** For reactive data updates.
-   **Lifecycle-aware components:** Avoiding memory leaks and crashes.
