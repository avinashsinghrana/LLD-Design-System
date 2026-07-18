package com.spotify.lld.pattern.proxy;

import com.spotify.lld.model.Song;
import com.spotify.lld.model.User;

public class RealSongPlaybackService implements SongPlaybackService {
    @Override
    public void playSong(Song song, User user) {
        System.out.println("Streaming song: " + song.getTitle() + " by " + song.getArtist() + " for user " + user.getName());
    }
}
