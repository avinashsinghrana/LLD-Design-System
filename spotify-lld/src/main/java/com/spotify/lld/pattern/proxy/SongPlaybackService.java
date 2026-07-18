package com.spotify.lld.pattern.proxy;

import com.spotify.lld.model.Song;
import com.spotify.lld.model.User;

public interface SongPlaybackService {
    void playSong(Song song, User user);
}
