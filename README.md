# Kumbara-Kala (ಕುಂಬಾರ ಕಲೆ) 🏺

[![MindMatrix VTU Internship](https://img.shields.io/badge/Internship-MindMatrix%20VTU-orange?style=for-the-badge)](https://vtu.ac.in/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-blue?style=for-the-badge&logo=kotlin)](https://kotlinlang.org/)
[![Platform](https://img.shields.io/badge/Platform-Android-green?style=for-the-badge&logo=android)](https://developer.android.com/)

**Kumbara-Kala** is a dedicated digital storytelling and business empowerment tool designed for the traditional pottery artisans of Karnataka. Developed as part of the MindMatrix VTU Internship Program, this application bridges the gap between ancient craftsmanship and modern digital marketing.

---

## 📖 Problem Statement
Traditional pottery artisans (Kumbaras) produce exquisite, eco-friendly products but lack the digital tools to market them effectively. In the age of social media, they find it difficult to create high-quality, informative content that highlights the **health benefits** and **cultural significance** of their work.

## ✅ Solution: Kumbara-Kala
This app empowers artisans to:
1.  **Digitize Inventory:** Maintain a local catalog of their pottery items.
2.  **Tell a Story:** Use the Android Canvas API to generate "Digital Story Cards" that automatically include product details, artisan biography, and health benefits (like pH balance, chemical-free cooking).
3.  **Direct Sharing:** Share these professionally designed cards instantly on WhatsApp to reach customers directly.

---

## ✨ Features
- **Artisan Identity:** Create a professional profile with village details and personal bio.
- **Product Management:** Add, edit, and delete pottery products with images.
- **Story Card Engine:** Custom Canvas-based image generator with three themes:
    - 🌿 **Eco-Friendly:** Highlights nature-positive aspects.
    - 🏥 **Health Benefits:** Focuses on the science of clay cooking.
    - 🏺 **Cultural Heritage:** Emphasizes the traditional craftsmanship of Karnataka.
- **Smart Sharing:** Integrated sharing to WhatsApp and saving to local gallery.
- **Offline First:** Works completely offline using Room Database.

---

## 🛠 Tech Stack
- **Language:** Kotlin (Modern, Concise)
- **Architecture:** MVVM (Model-View-ViewModel) for clean separation of concerns.
- **Local DB:** Room Database (Persistent local storage).
- **UI Components:** ViewBinding, Material 3 Design, CardView, RecyclerView.
- **Graphics:** Android Canvas API (Custom image generation).
- **Image Loading:** Glide (Optimized image handling).
- **Asynchronous:** Kotlin Coroutines & Flow.

---

## 📂 Project Structure
```text
com.mindmatrix.kumbarakala
├── data
│   ├── local         # Room Database, DAOs, and Entities
│   └── repository    # Single source of truth for data logic
├── ui
│   ├── activities    # View layer (Login, Home, Catalog, Story)
│   ├── viewmodels    # State management and business logic
│   └── adapters      # RecyclerView logic
└── utils             # Custom Canvas drawing and Image helpers
```

---

## 🚀 Installation & Build
1.  **Clone the Repo:**
    ```bash
    git clone https://github.com/your-username/KumbaraKala.git
    ```
2.  **Open in Android Studio:**
    - Use Android Studio Ladybug or newer.
3.  **Sync Gradle:**
    - Ensure you are using Java 17+ and Kotlin 2.0.
4.  **Run:**
    - Deploy on an emulator or physical device (Min SDK: 26).

---

## 📸 Screenshots
| Login | Home Screen | Product Catalog | Story Card Generator |
| :---: | :---: | :---: | :---: |
| ![Login](screenshot/login.png) | ![Home](screenshot/home.png) | ![Catalog](screenshot/catalog.png) | ![Card](screenshot/card.jpg) |

---

## 🤝 Social Impact
This project aims to preserve the dying art of pottery by providing artisans with free digital branding tools. By highlighting "Handmade in Karnataka," we help artisans get a fair price for their skill and tradition.

---

## 👨‍💻 Developer Information
- **Name:** Your Name
- **Program:** VTU MindMatrix Internship
- **Contact:** [Your Email/LinkedIn]

## 📜 License
Licensed under the [MIT License](LICENSE).
