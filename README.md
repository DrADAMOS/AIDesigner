# AI Designer 👗✨

AI Designer is a state-of-the-art Android application that allows fashion enthusiasts and designers to visualize their creative ideas using Generative AI. By simply providing a fabric description and specifying body criteria, users can generate high-quality, professional fashion editorial designs in seconds.

## 🚀 Features

- **Fabric-Driven Design**: Upload a fabric image and describe its texture (e.g., "silk with gold floral embroidery") to influence the AI's creative output.
- **Model Personalization**:
    - **Gender**: Select between Male, Female, or Unisex models.
    - **Body Shapes**: Choose from various body types including Slim, Athletic, Curvy, Plus Size, and Muscular.
    - **Custom Sizing**: Specify approximate weight or size (e.g., "70kg", "Size L") for realistic visualizations.
- **Incremental Generation**: The app generates 4 unique design variations sequentially, providing real-time feedback and progress.
- **Professional Aesthetics**: Uses advanced prompt engineering to ensure a "Vogue-style" high-fashion editorial look with cinematic lighting and hyper-realistic textures.
- **Save & Share**: Save your favorite designs directly to a dedicated `Pictures/AI_Designer` folder in your device gallery.

## 🛠 Tech Stack

- **Language**: Kotlin
- **Architecture**: MVVM (Model-View-ViewModel)
- **UI Framework**: Android XML / Material 3
- **Image Loading & Caching**: [Glide](https://github.com/bumptech/glide)
- **AI Engine**: [Pollinations AI](https://pollinations.ai/) (Flux Model)
- **Networking**: OkHttp & Retrofit
- **Concurrency**: Kotlin Coroutines & Flow

## 📸 Screenshots

*(Add your screenshots here to make the README pop!)*

## 📦 Getting Started

1. **Clone the repository**:
   ```bash
   git clone https://github.com/DrADAMOS/AIDesigner.git
   ```
2. **Open in Android Studio**:
   - Ensure you have the latest version of Android Studio.
   - Sync the project with Gradle files.
3. **Run the App**:
   - Deploy to a physical device or emulator (API 26+).
   - No API keys are required as the app uses the free tier of Pollinations AI.

## 🤝 Contributing

Contributions are welcome! If you have ideas for new features or improvements, feel free to open an issue or submit a pull request.

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---
*Created by [DrADAMOS](https://github.com/DrADAMOS)*
