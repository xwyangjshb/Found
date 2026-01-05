# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Found is a cross-platform home item management application for tracking and finding belongings. The project contains both Android (Kotlin + Jetpack Compose) and iOS (Swift + SwiftUI) implementations with parallel architectures.

**Purpose**: Track item storage locations with photos, descriptions, tags, and locations. Search items by name, location, or tags.

## Architecture

### Android (Primary Implementation)
- **Language**: Kotlin 1.9.20
- **UI Framework**: Jetpack Compose (Material 3)
- **Database**: Room (SQLite abstraction)
- **Architecture**: MVVM with ViewModels and Compose Navigation
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

**Package Structure**:
```
com.found.app/
├── data/
│   ├── database/      # Room database singleton
│   ├── dao/           # Data access objects
│   └── entity/        # Database entities and relations
├── ui/
│   ├── screen/        # Composable screens
│   ├── navigation/    # Navigation graph
│   └── theme/         # Material 3 theming
├── viewmodel/         # ViewModels for each screen
└── utils/             # Camera utilities
```

**Key Components**:
- `FoundDatabase`: Singleton Room database with 4 entities (Item, Location, Tag, ItemTagCrossRef)
- `FoundNavigation`: Navigation graph with routes: home, add_item, search, item_detail/{itemId}, tag_management, location_management
- ViewModels handle business logic and expose UI state via StateFlow

### iOS (Parallel Implementation)
- **Language**: Swift 5.9+
- **UI Framework**: SwiftUI
- **Database**: Core Data
- **Min iOS**: 17.0
- **Project**: Found.xcodeproj in `iOS/` directory

**Structure**:
```
Found/
├── FoundApp.swift        # App entry point
├── ContentView.swift     # Main view
├── Persistence.swift     # Core Data stack
├── DataModel.xcdatamodeld/  # Core Data model
├── Views/                # SwiftUI views (HomeView, AddItemView, etc.)
└── Utils/                # ImagePicker and utilities
```

## Data Model

**Core Entities** (consistent across platforms):

1. **Item**: Main entity for tracked belongings
   - id, name, description, photoPath/videoPath
   - locationId (foreign key)
   - addDate, isFavorite, isArchived
   - Many-to-many relationship with Tags

2. **Location**: Physical storage locations
   - id, name, description

3. **Tag**: Categorization labels (水电, 家电, 五金件, 电子零件, 电池, etc.)
   - id, name, color, icon, category

4. **ItemTagCrossRef** (Android) / Junction (iOS): Many-to-many relationship table

## Build Commands

### Android
```bash
# Build the app
./gradlew build

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run tests
./gradlew test

# Run instrumented tests
./gradlew connectedAndroidTest

# Clean build
./gradlew clean

# Install on connected device
./gradlew installDebug
```

### iOS
```bash
# Open project in Xcode
open iOS/Found.xcodeproj

# Build from command line (requires xcodebuild)
xcodebuild -project iOS/Found.xcodeproj -scheme Found -configuration Debug

# Build for simulator
xcodebuild -project iOS/Found.xcodeproj -scheme Found -sdk iphonesimulator

# Run tests
xcodebuild test -project iOS/Found.xcodeproj -scheme Found -destination 'platform=iOS Simulator,name=iPhone 15'
```

## Development Setup

### Android Prerequisites
- Android Studio Arctic Fox or later
- JDK 8+
- Android SDK with API level 34
- Gradle 8.2+

### iOS Prerequisites
- macOS with Xcode 15.0+
- iOS 17.0+ SDK
- Swift 5.9+

### Key Dependencies (Android)
- Room 2.6.1: Local database with coroutine support
- CameraX 1.4.0-alpha03: Camera integration for photo capture
- Jetpack Compose BOM 2024.02.00: UI framework
- Navigation Compose 2.7.6: Screen navigation
- Coil 2.5.0: Image loading library
- Accompanist Permissions 0.32.0: Runtime permissions

## Important Implementation Details

### Database Schema Migration
The Android database uses `fallbackToDestructiveMigration()` - data will be lost on schema changes. For production, implement proper Room migrations.

### Media Storage
- Android: Photos/videos stored in app's private storage, paths saved to database
- iOS: Images stored in app sandbox, paths saved to Core Data

### Navigation Pattern
Both platforms use type-safe navigation:
- Android: String-based routes with argument passing (e.g., "item_detail/{itemId}")
- iOS: NavigationView with NavigationLink

### Camera Integration
- Android: CameraX with Accompanist permissions for runtime camera access
- iOS: UIImagePickerController wrapped in SwiftUI (Utils/ImagePicker.swift)

### Search Implementation
Multi-dimensional search supported:
- By item name/description (LIKE queries)
- By location (location filter)
- By tags (junction table queries)
- Combined filters with AND/OR logic

### ViewModel State Management
Android ViewModels use Kotlin Flow:
- StateFlow for UI state exposure
- Launch coroutines in viewModelScope
- Database operations are suspend functions

### Known Limitations
1. No cloud sync between Android/iOS
2. Image data lost on app uninstall
3. iOS tag system not fully implemented
4. Edit item functionality uses add screen (TODO at FoundNavigation.kt:72)

## Testing

### Android
- Unit tests: `app/src/test/` (JUnit)
- UI tests: `app/src/androidTest/` (Espresso + Compose UI Testing)

### iOS
- Unit and UI tests in Xcode test navigator
- Use SwiftUI Previews for rapid UI iteration

## Common Tasks

### Adding a New Screen (Android)
1. Create Composable in `ui/screen/`
2. Create ViewModel in `viewmodel/`
3. Add route in `FoundNavigation.kt`
4. Add navigation callbacks from calling screens

### Adding a New Entity (Android)
1. Create entity class in `data/entity/` with @Entity
2. Create DAO interface in `data/dao/` with @Dao
3. Add entity and DAO to FoundDatabase
4. Increment database version and add migration
5. Update ViewModels to use new DAO

### Modifying Core Data Model (iOS)
1. Open DataModel.xcdatamodeld in Xcode
2. Add/modify entities and attributes
3. Create new model version for migrations
4. Update Persistence.swift if schema changes
5. Regenerate NSManagedObject subclasses if needed

## Git Configuration

Repository uses proxy: `http://localhost:10810`
Credentials: Stored in Windows Credential Manager (GCM)
Large binary files (*.hprof, build outputs) are gitignored
