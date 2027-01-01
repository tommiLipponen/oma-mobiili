# Oma Mobiili

Native Android exercise diary created for the Oulu University of Applied Sciences
mobile programming assignment.

## Features

- Fetches exercise records from an ASP.NET Core REST API hosted in Azure App Service.
- Shows duration, distance, energy, notes, heart rate, date, and exercise location.
- Filters the local list by sport and location.
- Supports refresh, initial loading, network/server errors, and empty results.
- Provides exercise detail, application information, and Android system sharing.
- Uses a custom blue Material 3 theme and Finnish string resources.

## Technology

- Kotlin
- Jetpack Compose with Material 3
- MVVM with `ViewModel` and `StateFlow`
- Retrofit and Kotlin serialization
- Navigation Compose
- JUnit and Compose UI tests

## Structure

```text
data/api          HTTP interface and Retrofit client
data/model        API and application models
data/repository   Data loading and error mapping
ui/home           Main screen, filters, cards, and ViewModel
ui/detail         Exercise detail screen and system sharing
ui/info           Application information screen
ui/theme          Custom colors and typography
```

Navigation keys and screen wiring are in `Navigation.kt` and
`NavigationKeys.kt` in the package root.

## API

The app loads exercises from:

```text
GET https://exercisediarytomppa.azurewebsites.net/api/harjoitteet
```

## Build

The project requires JDK 17 and a configured Android SDK.

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

The debug APK is generated under `app\build\outputs\apk\debug`.

## Video walkthrough outline

1. Start on the home screen and wait for the API data.
2. Explain filtering, result count, refresh, and error states.
3. Open an exercise and demonstrate the Android share action.
4. Open the information screen.
5. Explain `data`, `repository`, `HomeViewModel`, Compose screens, resources,
   navigation, and the MVVM data flow.
