# Spotify Low-Level Design (LLD)

This is a Spring Boot Maven project demonstrating the Low-Level Design (LLD) for a Music Streaming Service like Spotify.

## Architecture & Code Structure

The code is strictly partitioned by responsibilities:
*   `model`: Contains the basic domain models (`User`, `Song`, `Playlist`, `SubscriptionType`).
*   `repository`: Implements in-memory database storage using `HashMap`s for the models (`UserRepository`, `SongRepository`, `PlaylistRepository`).
*   `service`: Contains business logic orchestrating the models and patterns (`SpotifyService`).
*   `pattern`: Houses design pattern interfaces and implementations.

## Design Patterns Used

### 1. Observer Pattern
*   **Why**: A core feature in modern streaming applications is following a playlist and getting notified when it changes (like a new track being added).
*   **Where**: 
    *   `Observer` (Interface) implemented by the `User` model.
    *   `Subject` (Interface) implemented by the `Playlist` model.
    *   When a new song is added to the `Playlist` (`addSong`), it loops over its `followers` (Users) and triggers their `update(String message)` method.

### 2. Proxy Pattern
*   **Why**: We need to control access to song playback. Specifically, we might want to:
    1. Restrict PREMIUM-only songs from being played by FREE tier users.
    2. Inject advertisements before a song plays if the user is on the FREE tier.
*   **Where**:
    *   `SongPlaybackService` (Interface).
    *   `RealSongPlaybackService` (Core Implementation) responsible for actually streaming the bytes (mocked here).
    *   `SongPlaybackProxy` wraps the `RealSongPlaybackService` and intercepts the `playSong` request to perform access control checks (validating `SubscriptionType` and whether the song `isPremiumOnly`).

## Walkthrough of the Code

1.  **System Initialization**: The `SpotifyService` spins up the repositories and instantiates the `SongPlaybackProxy`.
2.  **Adding Entities**: Users, Songs, and Playlists can be added via the service layer to populate the "in-memory databases".
3.  **Observer Flow**: 
    *   A User calls `followPlaylist(userId, playlistId)`.
    *   Later, when a new song is added via `addSongToPlaylist`, the `Playlist` internally calls `notifyObservers`.
    *   The `User` prints out the notification message.
4.  **Proxy Flow**:
    *   A User attempts to play a song via `playSong(userId, songId)`.
    *   The `SpotifyService` calls `playbackService.playSong(...)` which routes through `SongPlaybackProxy`.
    *   If a FREE user tries to play a PREMIUM song, it denies access.
    *   If a FREE user tries to play a free song, it injects an ad message, then plays it.
    *   If a PREMIUM user plays any song, it skips the ad and directly plays.

This architecture handles separation of concerns properly and is open for extension via standard design patterns.
