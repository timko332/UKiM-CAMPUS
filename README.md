# 📍 UKiM Campus Navigation App

An Android application designed for students and visitors of the "Ss. Cyril and Methodius" University (UKiM). The app facilitates easy navigation across the campus, provides details about faculties, and allows users to save their favorite locations.

## 📱 Features

* **Interactive Map:** Campus visualization using the Google Maps SDK.
* **Smart Navigation:**
    * Manual location selection on the map.
    * Navigation to specific faculties directly from the list.
    * Integration with Google Maps for turn-by-turn directions.
* **Location Directory:** A comprehensive list of faculties and facilities with detailed descriptions.
* **Favorites:** Save frequently visited locations (powered by Firebase Realtime Database).
* **Security:** API keys are secured and hidden from the public codebase using best practices.

## 🛠 Tech Stack

This project is built using:

* **Language:** Java
* **IDE:** Android Studio (Gradle)
* **Maps:** Google Maps SDK for Android
* **Database:** Firebase Realtime Database
* **Architecture & UI:** Fragments, ViewBinding, Material Design

## 🚀 How to Run (Setup Guide)

For security reasons, the API keys are not included in this repository. To build and run the project locally, please follow these steps:

1.  **Clone the repository:**
    ```bash
    git clone [https://github.com/timko332/UKiM-CAMPUS.git](https://github.com/timko332/UKiM-CAMPUS.git)
    ```

2.  **Create the `local.properties` file:**
    In the root directory of the project, create a file named `local.properties` (if it doesn't already exist).

3.  **Add your API Keys:**
    Paste the following lines into the file, replacing the values with your own valid keys from Google Cloud and Firebase:

    ```properties
    sdk.dir=C\:\\Users\\YourName\\AppData\\Local\\Android\\Sdk
    MAPS_API_KEY=Your_Google_Maps_API_Key
    FIREBASE_DB_URL=Your_Firebase_Database_Url
    ```

4.  **Build & Run:**
    Open the project in Android Studio, sync Gradle, and click **Run**.

## 🔒 Security

This project adheres to security best practices:
* `google-services.json` and API keys are excluded from the Git history.
* `BuildConfig` and `ManifestPlaceholders` are used to inject secrets at build time, keeping the source code clean and secure.

## 👤 Author

Developed by **[Your Name]**
* GitHub: [timko332](https://github.com/timko332)
* Email: [Your email - optional]

---
*This project was created for educational purposes.*
