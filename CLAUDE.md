# Magic: The Gathering Commander Stats Tracker

## Project Overview
An Android app designed to track detailed statistics for Magic: The Gathering Commander games. The app targets 10-11 inch Android tablets as the primary platform but should remain compatible with Android phones.

## Core Features

### Player Management
- Support for up to 100 player profiles
- Each profile includes:
  - Player name
- Players can use different commanders across different game sessions
- Color identity is linked to the specific commander being played

### Game Tracking
- Support for games with up to 6 players
- Per-game recording:
  - Each player's commander for that specific game
  - Color identity for each commander
  - Starting life totals (always 40 for Commander format)
  - Ending life totals
  - Elimination tracking with timestamps (who eliminated whom and when)
  - Cause of elimination logging

### Game History
- Persistent storage of all games played
- Historical data access and review
- Data export functionality (CSV or other easy-to-read formats)

## Technical Specifications

### Platform Requirements
- Primary target: 10-11 inch Android tablets
- Secondary target: Android phones
- Responsive design for different screen sizes

### Current State
- Basic Android app skeleton with Kotlin
- Hello-world template ready for development
- Uses Gradle build system
- Jetpack Compose UI framework (based on project structure)

## Development Notes
- Project uses modern Android development practices
- Kotlin as primary language
- Ready for feature implementation

## Data Model Overview

### Players
- Player profiles are reusable across games
- Each player has a name but can play different commanders in different games

### Games
- Game sessions track specific commander choices per player
- Fixed starting life total (40) per Commander format rules
- Timestamped elimination events
- Flexible commander selection per game

### Statistics
- Cross-game analytics possible due to player profile persistence
- Commander performance tracking across different players
- Color identity win rates and elimination patterns

## UI/UX Specifications

### App Name
- "Commander Tracker"

### Home Screen Layout
- App title "Commander Tracker" displayed at the top
- Four main navigation buttons:
  1. **Settings** button (top right corner) → opens settings page
  2. **New Game** button → opens player number selector page
  3. **Game History** button → opens database page with all game data
  4. **Manage Players** button → opens profile page

### Manage Players Screen
- Title: "Profiles"
- **Export** button in top right corner
- List of player cards showing:
  - Player name
  - Games played count
  - Wins count
- Orange/coral colored player cards on blue background
- Scrollable list to accommodate up to 100 players

## Next Steps
Ready for implementation details and UI/UX preferences.