# MVVM Architecture File Structure Reorganization Plan

This plan outlines the restructuring of the project files into a clean MVVM (Model-View-ViewModel) architecture package structure without altering any core business logic, UI implementations, or functional code.

## User Review Required

> [!IMPORTANT]
> - **No Code Logic Changes**: The internal logic, Composable functions, database queries, and repository methods will remain 100% identical.
> - **Package and Import Updates**: Package statements and corresponding imports in Kotlin files will be updated to reflect the new directory structure.

## Proposed Package & Directory Structure

```
com.miravolabs.noteapp/
├── MainActivity.kt                  # Entry point / View container
├── data/                            # Model Layer
│   ├── local/
│   │   ├── database/
│   │   │   ├── AppDatabase.kt
│   │   │   ├── dao/
│   │   │   │   ├── NoteDao.kt
│   │   │   │   └── TaskDao.kt
│   │   │   └── entity/
│   │   │       ├── NoteEntity.kt
│   │   │       └── TaskEntity.kt
│   │   └── datastore/
│   │       └── AppDataStore.kt
│   └── repository/
│       ├── NoteRepository.kt
│       ├── SettingsRepository.kt
│       └── TaskRepository.kt
├── viewmodel/                       # ViewModel Layer
│   ├── NoteViewModel.kt
│   ├── SettingsViewModel.kt
│   └── TaskViewModel.kt
└── ui/                              # View Layer
    ├── App.kt
    ├── AppTopBar.kt
    ├── components/
    │   └── LoadingIndicator.kt
    ├── navigation/
    │   ├── AppBottomBar.kt
    │   ├── AppNavHost.kt
    │   ├── AppRoute.kt
    │   ├── NotesType.kt
    │   └── TopLevelDestination.kt
    ├── screens/
    │   ├── AppInfoScreen.kt
    │   ├── ChangeLogScreen.kt
    │   ├── NoteDetailsScreen.kt
    │   ├── NotesScreen.kt
    │   ├── PrivacyPolicyScreen.kt
    │   ├── SettingsScreen.kt
    │   └── TasksScreen.kt
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

## Proposed Changes

### [ViewModel Layer Restructuring]
- Move `viewmodels/` package files (`NoteViewModel.kt`, `SettingsViewModel.kt`, `TaskViewModel.kt`) to `viewmodel/` package (`com.miravolabs.noteapp.viewmodel`).
- Update package declarations and imports accordingly.

### [Data Layer Verification]
- Confirm `com.miravolabs.noteapp.data` structure (`local`, `repository`) is properly aligned with Model layer responsibilities.

### [UI Layer Verification]
- Confirm `com.miravolabs.noteapp.ui` contains all View components, screens, navigation, theme, and app root composables.

## Verification Plan

### Automated Tests
- Run Gradle build (`gradle_build("app:assembleDebug")`) to ensure all compilation succeeds and all imports/packages resolve correctly.

### Manual Verification
- Deploy app to emulator/device or run unit/instrumented tests to verify correct runtime behavior.
