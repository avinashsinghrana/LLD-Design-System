package com.spotify.lld.repository;

import com.spotify.lld.model.Song;
import java.util.HashMap;
import java.util.Map;

public class SongRepository {
    private final Map<String, Song> songStore = new HashMap<>();

    public void save(Song song) {
        songStore.put(song.getId(), song);
    }

    public Song findById(String id) {
        return songStore.get(id);
    }
}
