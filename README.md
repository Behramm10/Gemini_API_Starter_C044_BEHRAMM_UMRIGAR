

# Gemini API Starter App

A mobile application built with **Android (Java, XML, Room, SharedPreferences)** that integrates **Google Gemini API** to provide AI-powered chat responses. The app includes modern UI/UX features like **RecyclerView, Dark Mode, Voice Input (Speech-to-Text), and Personalized Experience**.

---

## 🚀 Features

* **Gemini API Integration**: Interact with Google’s Gemini AI.
* **RecyclerView with Material Design**: Smooth scrollable chat interface.
* **Responsive Layouts**: Works seamlessly across different screen sizes and orientations.
* **Dark Mode Support**: Auto-adapts to system theme for better usability.
* **Voice Input (Speech-to-Text)**: Users can send queries via microphone.
* **Personalized Experience**:

  * **SharedPreferences**: Stores basic user preferences (e.g., username).
  * **Room Database**: Saves past interactions for continuity.
* **Error Handling**: Basic validations and graceful fallbacks.

---

## 📂 Project Structure

```
app/src/main/java/com/fahim/geminiapistarter/
│
├── adapters/
│   └── MessagesAdapter.java        # Adapter for RecyclerView
│
├── models/
│   └── Message.java                # Data model for chat messages
│
├── room/
│   ├── AppDatabase.java            # Room database setup
│   ├── MessageDao.java             # Data Access Object
│   └── MessageEntity.java          # Room entity for messages
│
└── MainActivity.java               # Core activity with Gemini + UI logic
```

---

## ⚙️ Setup Instructions

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/gemini-api-starter.git
cd gemini-api-starter
```

### 2. Obtain Gemini API Key

1. Go to [Google AI Studio](https://aistudio.google.com/).
2. Generate an API key.
3. Add it to your `local.properties` file (not version-controlled):

   ```properties
   GEMINI_API_KEY=your_real_api_key_here
   ```

### 3. Gradle Configuration

In `app/build.gradle.kts`, add inside `defaultConfig`:

```kotlin
buildConfigField("String", "API_KEY", "\"${project.findProperty("GEMINI_API_KEY") ?: ""}\"")
```

This exposes the API key as `BuildConfig.API_KEY`.

### 4. Run the App

```bash
./gradlew installDebug
```

Launch on an emulator or physical device.

---

## 🛠️ Tech Stack

* **Language**: Java (with a bit of Kotlin interop for Gemini SDK)
* **UI**: XML (Material Design Components, RecyclerView, CardView)
* **AI**: Google Gemini API
* **Persistence**: SharedPreferences & Room Database
* **Voice Input**: Android SpeechRecognizer API
* **Gradle**: Kotlin DSL (`build.gradle.kts`)

---

## 🧪 Testing

* Run the app on Android Emulator or device with **Internet access**.
* Test text input and speech input.
* Validate that past conversations persist after restart.
* Toggle system dark mode to test theme support.

---

## 🙌 Acknowledgements

* [Google AI Studio](https://aistudio.google.com/) for Gemini API.
* [Android Jetpack](https://developer.android.com/jetpack) libraries (Room, RecyclerView, Material).
* Speech-to-Text powered by Android `RecognizerIntent`.
