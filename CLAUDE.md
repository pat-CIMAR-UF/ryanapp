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
- ✅ Complete Android app with Kotlin and Jetpack Compose
- ✅ Navigation system implemented with Navigation Compose
- ✅ Material Design 3 styling throughout the app
- ✅ Home screen with all 4 main navigation buttons
- ✅ Player management system with add/view functionality
- ✅ In-memory state management for players list
- ✅ Complete New Game flow with player count selection
- ✅ Game setup screen with player and commander selection
- ✅ Fully functional life tracker for 2-6 players
- ✅ Commander damage tracking system
- ✅ Alternative win condition handling
- ✅ Game timer and turn counter
- ⏳ Database persistence (pending implementation)
- ⏳ Game history and statistics (pending implementation)
- ⏳ Export functionality (pending implementation)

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
- **Export** button in top right corner (implemented but not functional yet)
- **Floating Action Button** (+) for adding new players
- List of player cards showing:
  - Player name
  - Games played count
  - Wins count
- ✅ Material Design cards with proper theming
- ✅ Scrollable list to accommodate up to 100 players
- ✅ Clickable cards that show player details dialog

### Add Player Screen
- ✅ Simple form with player name input field
- ✅ Validation (button disabled until name is entered)
- ✅ Back navigation and save functionality
- ✅ Material Design text field and button styling

### Player Details Dialog
- ✅ Shows comprehensive player statistics:
  - Player name with close button
  - Games played, wins, win percentage (calculated)
  - Favorite commander and favorite colors
  - List of commanders played (with fallback message)
- ✅ Material Design dialog with card layout
- ✅ Dismissible by close button or outside tap

## Implementation Status

### ✅ Completed Features
1. **App Infrastructure**
   - Jetpack Compose UI framework
   - Navigation Compose for screen navigation
   - Material Design 3 theming and components
   - Proper project structure and build configuration

2. **Home Screen**
   - Commander Tracker title and branding
   - Four main navigation buttons (New Game, Game History, Manage Players, Settings)
   - Settings icon in top-right corner
   - Material Design elevated buttons

3. **Player Management System**
   - Manage Players screen with player list
   - Add Player screen with form validation
   - Player details dialog with comprehensive stats
   - In-memory state management for players
   - Floating Action Button for adding players
   - Clickable player cards for viewing details

4. **Data Models**
   - Player data class with extended fields (favorite commander, colors, commanders list)
   - Commander data class with name and color combinations
   - Game state management with elimination tracking
   - Win percentage calculation
   - Sample data for testing and development

5. **Complete New Game Flow**
   - Player count selection screen (2-6 players)
   - Game setup screen with scrollable player/commander selection
   - Inline player and commander creation
   - Existing player/commander selection with search functionality
   - Color identity selection with visual color dots (including colorless)
   - Form validation and navigation flow

6. **Full Game Tracking System**
   - Life tracker optimized for tablet use with large, touch-friendly cards
   - Real-time life tracking with tap (+/-1) and hold (+/-5 per second) buttons
   - Commander damage tracking with number display and quick +/- controls
   - Detailed commander damage dialog for player-specific tracking
   - Automatic elimination when life < 1 or commander damage ≥ 21
   - Visual elimination state (grayed out cards)
   - Turn counter with Next Turn button
   - Dual game timer displays (top rotated 180° for multi-directional play)
   - Alternative win dialog with winner selection and win reason input
   - Complete game end flow returning to home screen

7. **Responsive Layout System**
   - Adaptive layouts for 2, 3, 4, 5, and 6 players
   - Strategic player positioning around screen edges
   - Card rotation for multi-directional tablet gameplay
   - Tablet-optimized sizing (cards from 320dp-420dp depending on player count)
   - Touch-friendly button heights (48dp-56dp) and large text (20sp-48sp)

### ⏳ Pending Implementation
1. **Database Persistence**
   - Room database setup
   - Player repository and data access objects
   - Data migration and versioning
   - Game history storage

2. **Game History and Statistics**
   - Game history screen with list of past games
   - Game details view with replay information
   - Player statistics and analytics
   - Win/loss tracking across games
   - Commander performance statistics
   - Search and filtering functionality

3. **Export Functionality**
   - CSV export implementation for games and statistics
   - File sharing capabilities
   - Data formatting for export

4. **Settings**
   - Settings screen and preferences
   - Game timer toggle (can be disabled)
   - App configuration options

## Technical Implementation Details

### Game Flow
1. **Home Screen** → **New Game** → **Player Count Selection** (2-6)
2. **Game Setup** → Select players and commanders for each slot
3. **Game Screen** → Full life tracking with elimination and win conditions
4. **Game End** → Return to home screen

### Key Features Implemented
- **Tablet-First Design**: Optimized for 10-11 inch tablets with large touch targets
- **Multi-Player Support**: Handles 2-6 players with adaptive layouts
- **MTG Rules Compliance**: 40 starting life, 21 commander damage elimination
- **Flexible Commander System**: Any color combination including colorless
- **Real-time Game State**: Live updates, eliminations, and win conditions
- **Professional UI**: Material Design 3 with consistent theming

### Data Models
- `Player`: Name, games played, wins, commanders used
- `Commander`: Name, color identity (White, Blue, Black, Red, Green, Colorless)
- `GamePlayerState`: Player, commander, life, elimination status, commander damage
- `GameState`: All players, turn counter, game timer, active status

## Next Steps
Ready to implement database persistence, game history tracking, or any additional features.