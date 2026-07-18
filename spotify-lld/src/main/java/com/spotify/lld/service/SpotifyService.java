package com.spotify.lld.service;

import com.spotify.lld.model.Playlist;
import com.spotify.lld.model.Song;
import com.spotify.lld.model.User;
import com.spotify.lld.pattern.proxy.SongPlaybackProxy;
import com.spotify.lld.pattern.proxy.SongPlaybackService;
import com.spotify.lld.repository.PlaylistRepository;
import com.spotify.lld.repository.SongRepository;
import com.spotify.lld.repository.UserRepository;

public class SpotifyService {
    private final UserRepository userRepository;
    private final SongRepository songRepository;
    private final PlaylistRepository playlistRepository;
    private final SongPlaybackService playbackService;

    public SpotifyService() {
        this.userRepository = new UserRepository();
        this.songRepository = new SongRepository();
        this.playlistRepository = new PlaylistRepository();
        this.playbackService = new SongPlaybackProxy(); // Using Proxy
    }

    public void registerUser(User user) {
        userRepository.save(user);
    }

    public void addSongToSystem(Song song) {
        songRepository.save(song);
    }

    public void createPlaylist(Playlist playlist) {
        playlistRepository.save(playlist);
    }

    public void addSongToPlaylist(String playlistId, String songId) {
        Playlist playlist = playlistRepository.findById(playlistId);
        Song song = songRepository.findById(songId);
        if (playlist != null && song != null) {
            playlist.addSong(song);
        }
    }

    public void followPlaylist(String userId, String playlistId) {
        User user = userRepository.findById(userId);
        Playlist playlist = playlistRepository.findById(playlistId);
        if (user != null && playlist != null) {
            playlist.addObserver(user);
        }
    }

    public void playSong(String userId, String songId) {
        User user = userRepository.findById(userId);
        Song song = songRepository.findById(songId);
        if (user != null && song != null) {
            playbackService.playSong(song, user);
        }
    }
}
