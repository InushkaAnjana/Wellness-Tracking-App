# Wellness Buddy

A comprehensive Android wellness tracking app built with Kotlin, Material 3, and modern Android architecture components.

## Overview

Wellness Buddy helps users track their daily habits, monitor their mood, and stay hydrated with personalized reminders. The app provides a complete wellness tracking solution with data visualization, notifications, sensor integration, and a beautiful onboarding experience.

## Features

### Core Features

1. **Daily Habit Tracker**
   - Add, edit, and delete habits
   - Support for both boolean (yes/no) and countable habits
   - Real-time completion percentage calculation
   - Swipe-to-delete and reordering support
   - **Live Step Counter Integration** - Automatic daily step tracking with progress visualization

2. **Mood Journal**
   - Emoji-based mood selection with 80+ emojis
   - Optional notes for mood entries
   - Date filtering and calendar picker
   - Weekly mood trend visualization with MPAndroidChart
   - **Shake Detection** - Quick mood entry by shaking the device

3. **Hydration Reminders**
   - Configurable reminder intervals (60, 90, 120, 180 minutes)
   - WorkManager-based background notifications
   - Quick action to mark water intake
   - Automatic "Drink Water" habit creation

4. **Habit Reminders**
   - Smart habit reminder notifications
   - Configurable reminder times
   - Dynamic notification content based on pending habits
   - Quick action to open habits screen

### Advanced Features

5. **Beautiful Onboarding Experience**
   - **3 Interactive Screens** with modern Material 3 design
   - **Welcome Screen** - App introduction and feature highlights
   - **Preferences Screen** - Interest selection and wellness level
   - **Goals Screen** - Interactive sliders for daily targets
   - **Smooth Animations** and transitions
   - **User Preference Storage** - Saves interests, goals, and wellness level

6. **Sensor Integration**
   - **Accelerometer-based Step Counting** - Automatic daily step tracking
   - **Shake Detection** - Quick mood entry by device shake
   - **Foreground Service** - Continuous sensor monitoring
   - **Real-time Data Updates** - Live step count display on habits page
   - **Progress Visualization** - Step progress bars and motivational messages

7. **Home Screen Widget**
   - Displays today's habit completion percentage
   - Deep-link navigation to habits screen
   - Automatic updates on data changes
   - Periodic refresh every 15 minutes

8. **Mood Trend Chart**
   - 7-day mood trend visualization
   - Emoji-to-score mapping (1-5 scale)
   - Smooth line charts with MPAndroidChart
   - Empty state handling

9. **Modern Settings Page**
   - **Redesigned UI** with calm, modern color scheme
   - **Notifications & Reminders** - Hydration and habit reminders
   - **Appearance & Theme** - Dark/light mode, accent colors, font size
   - **Privacy & Security** - Biometric lock, data sharing preferences
   - **Backup & Sync** - Auto backup, cloud sync options
   - **Data Management** - Storage info, cache clearing, data reset
   - **About & Support** - Help, feedback, app info
   - **Sensor Features** - Step counting and shake detection settings

10. **Data Management**
    - Offline-first architecture with SharedPreferences
    - JSON serialization for complex data types
    - Complete data reset functionality
    - Privacy-focused (no external data transmission)

## Technical Architecture

### Architecture Pattern
- **Single Activity + Fragments** with Jetpack Navigation
- **MVVM (Model-View-ViewModel)** pattern
- **Repository pattern** for data access
- **LiveData** for reactive UI updates

### Key Components

#### Data Layer
- `PrefsManager`: SharedPreferences wrapper with JSON serialization
- `HabitsRepository`: CRUD operations for habits
- `CompletionRepository`: Daily completion tracking
- `MoodRepository`: Mood entries and analytics
- `SensorRepository`: Sensor data persistence and management

#### UI Layer
- `MainActivity`: Single activity with BottomNavigationView
- `HabitsFragment`: Habit management, tracking, and step counter display
- `MoodFragment`: Mood journaling and chart visualization
- `SettingsFragment`: Modern settings with comprehensive options
- `AboutFragment`: App information and acknowledgments
- `OnboardingActivity`: Beautiful 3-screen onboarding experience
- `OnboardingFragments`: Welcome, Preferences, and Goals screens

#### Background Processing
- `HydrationWorker`: WorkManager for periodic notifications
- `HabitReminderWorker`: WorkManager for habit reminder notifications
- `WellnessWidgetProvider`: AppWidget for home screen
- `HydrationActionReceiver`: BroadcastReceiver for notification actions
- `HabitActionReceiver`: BroadcastReceiver for habit notification actions
- `SensorService`: Foreground service for continuous sensor monitoring

#### Sensor Integration
- `SensorManager`: Accelerometer data processing and step counting
- `SensorData`: Data models for sensor readings and daily summaries
- `SensorRepository`: Sensor data persistence and retrieval

### Dependencies

```kotlin
// Core Android
implementation 'androidx.core:core-ktx:1.17.0'
implementation 'androidx.appcompat:appcompat:1.7.1'
implementation 'com.google.android.material:material:1.12.0'
implementation 'androidx.constraintlayout:constraintlayout:2.2.1'

// Navigation
implementation 'androidx.navigation:navigation-fragment-ktx:2.8.5'
implementation 'androidx.navigation:navigation-ui-ktx:2.8.5'

// WorkManager
implementation 'androidx.work:work-runtime-ktx:2.10.0'

// Lifecycle
implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7'
implementation 'androidx.lifecycle:lifecycle-livedata-ktx:2.8.7'

// Charts
implementation 'com.github.PhilJay:MPAndroidChart:3.1.0'

// Serialization
implementation 'org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3'

// ViewPager2 for Onboarding
implementation 'androidx.viewpager2:viewpager2:1.1.0'
```

## Data Persistence

### SharedPreferences Keys
- `PREF_HABITS`: JSON array of Habit objects
- `PREF_COMPLETIONS_BY_DATE`: JSON map of date → habit completions
- `PREF_MOOD_ENTRIES`: JSON array of MoodEntry objects
- `PREF_HYDRATION_ENABLED`: Boolean for reminder toggle
- `PREF_HYDRATION_INTERVAL_MINUTES`: Integer for reminder interval
- `onboarding_completed`: Boolean for onboarding completion status
- `user_interests`: Comma-separated string of selected interests
- `wellness_level`: String for user's wellness level (beginner/intermediate/advanced)
- `daily_habits_goal`: Integer for daily habits target
- `daily_steps_goal`: Integer for daily steps target
- `daily_mood_goal`: Integer for daily mood check-ins target
- `sensor_features_enabled`: Boolean for sensor features toggle

### Data Models
```kotlin
@Serializable
data class Habit(
    val id: String,
    val title: String,
    val targetPerDay: Int? = null,
    val sortOrder: Int = 0
)

@Serializable
data class MoodEntry(
    val id: String,
    val timestamp: Long,
    val emoji: String,
    val note: String? = null
)

@Serializable
data class SensorData(
    val timestamp: Long,
    val steps: Int,
    val acceleration: Float,
    val shakeDetected: Boolean
)

@Serializable
data class DailySensorSummary(
    val date: String,
    val totalSteps: Int,
    val shakeCount: Int,
    val lastUpdated: Long
)
```

## WorkManager & Notifications

### Hydration Reminders
- **PeriodicWorkRequest** with configurable intervals
- **NotificationChannel** for Android 8.0+ compatibility
- **Notification actions** for quick water intake tracking
- **Background processing** with proper constraints

### Habit Reminders
- **PeriodicWorkRequest** for daily habit reminders
- **Dynamic notification content** based on pending habits
- **Quick action buttons** to open habits screen
- **Smart scheduling** based on user preferences

### Notification Features
- Rich notifications with big text style
- Quick action buttons
- Auto-cancel and proper intent handling
- Channel management and user preferences

## Sensor Integration

### Step Counting
- **Accelerometer-based** step detection
- **Foreground Service** for continuous monitoring
- **Real-time Updates** every 5 seconds
- **Progress Visualization** with progress bars and percentages
- **Motivational Messages** based on step progress

### Shake Detection
- **Acceleration threshold** for shake detection
- **Quick mood entry** trigger
- **Debouncing** to prevent multiple triggers
- **User-configurable** sensitivity

### Sensor Permissions
```xml
<uses-permission android:name="android.permission.ACTIVITY_RECOGNITION" />
<uses-permission android:name="android.permission.BODY_SENSORS" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />
```

## Onboarding Experience

### Screen 1: Welcome
- **App Introduction** with feature highlights
- **Beautiful Icons** and gradients
- **Feature Overview** - Habits, Mood, Smart Tracking
- **Motivational Message** to start wellness journey

### Screen 2: Preferences
- **Interest Selection** with interactive chips
- **Wellness Areas** - Fitness, Mental Health, Nutrition, etc.
- **Wellness Level** - Beginner, Intermediate, Advanced
- **User-friendly** "change anytime" message

### Screen 3: Goals
- **Interactive Sliders** for goal setting
- **Daily Habits** (1-10 per day)
- **Daily Steps** (3K-25K per day)
- **Mood Check-ins** (1-5 per day)
- **Real-time Updates** as sliders move

### Onboarding Features
- **ViewPager2** with smooth transitions
- **Tab Indicators** for progress
- **Smart Navigation** - Next, Skip, Get Started buttons
- **Data Persistence** - All preferences saved
- **One-time Experience** - Never shows again after completion

## AppWidget Implementation

### Widget Features
- **RemoteViews** for home screen display
- **PendingIntent** for deep-link navigation
- **Periodic updates** every 15 minutes
- **Data binding** with completion percentage

### Widget Configuration
```xml
<appwidget-provider
    android:minWidth="250dp"
    android:minHeight="110dp"
    android:updatePeriodMillis="900000"
    android:resizeMode="horizontal|vertical" />
```

## Chart Integration

### MPAndroidChart Setup
- **LineChart** for mood trend visualization
- **Custom value formatters** for emoji display
- **Smooth animations** and touch interactions
- **Empty state handling** with placeholder text

### Chart Features
- 7-day mood trend with emoji indicators
- Y-axis emoji mapping (😢=1, 😔=2, 😐=3, 🙂=4, 😀=5)
- X-axis date formatting
- Responsive design for different screen sizes

## UI/UX Design

### Material 3 Implementation
- **Dynamic color theming** with Material 3 colors
- **Card-based layouts** with proper elevation
- **FloatingActionButton** for primary actions
- **BottomNavigationView** for main navigation
- **Modern Settings Page** with calm color scheme

### Responsive Design
- **ConstraintLayout** for flexible layouts
- **Tablet support** with adaptive UI
- **Portrait and landscape** orientation support
- **Accessibility** with proper content descriptions

### Color Scheme
- **Calm Gradients** - Subtle grays and soft colors
- **Primary Colors** - Purple and wellness-themed
- **Accent Colors** - Health, fitness, and mood colors
- **High Contrast** - Excellent readability

## Permissions

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.VIBRATE" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
<uses-permission android:name="android.permission.ACTIVITY_RECOGNITION" />
<uses-permission android:name="android.permission.BODY_SENSORS" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />
```

## Building and Running

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK 24+ (Android 7.0)
- Kotlin 1.8.0+

### Build Steps
1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Build and run on device/emulator

### Testing
- **Unit tests** for ViewModels and repositories
- **UI tests** for critical user flows
- **Widget tests** for AppWidget functionality
- **Sensor tests** for step counting and shake detection

## Viva Talking Points

### Architecture Decisions
1. **Single Activity Pattern**: Simplified navigation and state management
2. **Repository Pattern**: Clean separation of data access logic
3. **SharedPreferences**: Offline-first approach with JSON serialization
4. **WorkManager**: Reliable background processing for notifications
5. **Foreground Service**: Continuous sensor monitoring
6. **Onboarding Flow**: User preference collection and goal setting

### Technical Highlights
1. **Material 3 Design**: Modern UI with dynamic theming
2. **MPAndroidChart Integration**: Professional data visualization
3. **AppWidget Implementation**: Home screen integration
4. **Notification System**: Rich notifications with actions
5. **Sensor Integration**: Accelerometer-based step counting and shake detection
6. **Onboarding Experience**: Beautiful 3-screen user introduction

### Data Management
1. **JSON Serialization**: Complex data types in SharedPreferences
2. **Offline Architecture**: No network dependencies
3. **Privacy Focus**: All data stored locally
4. **Data Migration**: Future-proof data structure
5. **Sensor Data**: Real-time step counting and mood triggers

### Performance Considerations
1. **Lazy Loading**: Efficient data loading patterns
2. **Memory Management**: Proper lifecycle handling
3. **Background Processing**: Optimized WorkManager usage
4. **UI Responsiveness**: Smooth animations and transitions
5. **Sensor Optimization**: Efficient accelerometer processing
6. **Onboarding Performance**: Smooth ViewPager2 transitions

## Future Enhancements

### Potential Features
1. **Data Export/Import**: Backup and restore functionality
2. **Cloud Sync**: Optional cloud storage integration
3. **Advanced Analytics**: Detailed insights and trends
4. **Social Features**: Sharing and community aspects
5. **Wear OS Support**: Smartwatch companion app
6. **AI Insights**: Personalized wellness recommendations
7. **Gamification**: Achievements and streaks
8. **Health Integration**: Google Fit and Apple Health sync

### Technical Improvements
1. **Room Database**: Migration from SharedPreferences
2. **Dependency Injection**: Hilt integration
3. **Compose UI**: Migration to Jetpack Compose
4. **Testing Coverage**: Comprehensive test suite
5. **Performance Monitoring**: Firebase Performance
6. **Crash Reporting**: Firebase Crashlytics

## License

This project is created for educational purposes as part of an Android development examination.

## Acknowledgments

- **Material Design 3** for UI components and theming
- **MPAndroidChart** for chart visualization
- **Jetpack Navigation** for fragment navigation
- **WorkManager** for background processing
- **Kotlinx Serialization** for JSON handling
- **Android Sensor Framework** for step counting and shake detection
- **ViewPager2** for smooth onboarding transitions