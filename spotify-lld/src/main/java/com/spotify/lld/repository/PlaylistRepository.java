package com.spotify.lld.repository;

import com.spotify.lld.model.Playlist;
import java.util.HashMap;
import java.util.Map;

public class PlaylistRepository {
    private final Map<String, Playlist> playlistStore = new HashMap<>();

    public void save(Playlist playlist) {
        playlistStore.put(playlist.getId(), playlist);
    }

    public Playlist findById(String id) {
        return playlistStore.get(id);
    }
}
