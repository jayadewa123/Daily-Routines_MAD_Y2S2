# Wellness Tracker Android App

A comprehensive Android application for tracking daily wellness habits, mood journaling, and hydration reminders.

## Features

### 🏠 Daily Healthy Routines Page
- **Hydration**: Track water intake with reminders
- **Physical Activity**: Monitor daily steps and exercise
- **Stress Management**: Meditation and mindfulness tracking
- **Balanced Diet**: Meal planning and nutrition tracking
- **Sleep & Digital Detox**: Sleep quality monitoring

### 📋 Habit Tracker
- Add, edit, and delete daily wellness habits
- Mark habits as complete/incomplete
- Progress tracking with visual indicators
- Daily habit completion statistics

### 😊 Mood Journal
- 24 different mood emoji options
- Date and time logging for mood entries
- Mood history tracking
- Mood trend charts using MPAndroidChart
- Share mood summaries

### 💧 Hydration Reminder
- Customizable water intake goals
- Push notifications using WorkManager
- Snooze functionality
- Daily water intake tracking

### ⚙️ Settings
- User profile management
- Water goal customization
- Notification preferences
- Data management options
- System notification settings integration

## Technical Features

### Architecture
- **MVVM Pattern**: Clean separation of concerns
- **Fragments**: Modular UI components
- **ViewBinding**: Type-safe view binding
- **Navigation**: Bottom navigation with fragment management

### Data Persistence
- **SharedPreferences**: User settings and preferences
- **Gson**: JSON serialization for complex data
- **Data Classes**: Parcelable data models

### Advanced Features
- **WorkManager**: Background task scheduling for reminders
- **Notifications**: Rich notifications with actions
- **Charts**: Mood trend visualization with MPAndroidChart
- **Responsive Design**: Adapts to different screen sizes

### UI/UX Design
- **Color Scheme**: 
  - Primary Dark: #0A1E54 (30%)
  - Accent Brown: #C8B39B (10%)
  - Background Light: #F8EFE5 (60%)
- **Material Design**: Modern Material 3 components
- **Accessibility**: Proper contrast ratios and touch targets

## Requirements

- **Android Studio**: Arctic Fox or later
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **Kotlin**: 1.8+

## Dependencies

```gradle
implementation 'androidx.core:core-ktx:1.12.0'
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.11.0'
implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
implementation 'androidx.navigation:navigation-fragment-ktx:2.7.6'
implementation 'androidx.navigation:navigation-ui-ktx:2.7.6'
implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0'
implementation 'androidx.work:work-runtime-ktx:2.9.0'
implementation 'com.github.PhilJay:MPAndroidChart:3.1.0'
implementation 'com.google.code.gson:gson:2.10.1'
```

## Installation

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Run on device or emulator

## Usage

### Setting Up Water Reminders
1. Go to Settings tab
2. Enable notifications
3. Set your daily water goal
4. Configure reminder interval
5. Grant notification permissions

### Tracking Habits
1. Go to Habits tab
2. Tap the + button to add new habits
3. Set habit name and daily goal
4. Mark habits complete by tapping them
5. Edit or delete habits using the action buttons

### Logging Mood
1. Go to Mood Journal tab
2. Select your current mood from the emoji grid
3. Optionally add a note
4. Choose date and time
5. Tap "Add Entry" to save
6. View mood trends in the chart

## Permissions

- **POST_NOTIFICATIONS**: For water reminder notifications
- **VIBRATE**: For notification vibrations
- **WAKE_LOCK**: For background reminder scheduling

## Project Structure

```
app/src/main/java/com/madlab/wellnessapp/
├── MainActivity.kt
├── WaterReminderService.kt
├── WaterReminderReceiver.kt
├── WaterReminderWorker.kt
├── ui/
│   ├── dailyroutines/
│   │   ├── DailyRoutinesFragment.kt
│   │   ├── RoutinesAdapter.kt
│   │   └── RoutineItem.kt
│   ├── habits/
│   │   ├── HabitsFragment.kt
│   │   ├── HabitsAdapter.kt
│   │   └── Habit.kt
│   ├── mood/
│   │   ├── MoodJournalFragment.kt
│   │   ├── MoodChartFragment.kt
│   │   ├── MoodAdapter.kt
│   │   ├── MoodEmojiAdapter.kt
│   │   └── MoodEntry.kt
│   └── settings/
│       └── SettingsFragment.kt
└── utils/
    └── SharedPreferencesHelper.kt
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## License

This project is for educational purposes only.

## Screenshots

The app includes:
- Daily routines with 15+ UI elements
- Interactive habit tracker
- Mood journal with emoji selector
- Water reminder notifications
- Settings with customization options
- Mood trend charts
- Responsive design for phones and tablets

## Future Enhancements

- Home screen widget for habit completion
- Sensor integration for step counting
- Cloud backup and sync
- Social sharing features
- Advanced analytics and insights
