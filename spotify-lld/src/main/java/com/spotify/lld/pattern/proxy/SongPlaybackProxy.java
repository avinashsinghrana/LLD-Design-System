package com.spotify.lld.pattern.proxy;

import com.spotify.lld.model.Song;
import com.spotify.lld.model.SubscriptionType;
import com.spotify.lld.model.User;

public class SongPlaybackProxy implements SongPlaybackService {
    private RealSongPlaybackService realService;

    public SongPlaybackProxy() {
        this.realService = new RealSongPlaybackService();
    }

    @Override
    public void playSong(Song song, User user) {
        if (song.isPremiumOnly() && user.getSubscriptionType() == SubscriptionType.FREE) {
            System.out.println("Access Denied: User " + user.getName() + " must have PREMIUM to play " + song.getTitle());
        } else {
            if (user.getSubscriptionType() == SubscriptionType.FREE) {
                System.out.println("Playing Advertisement before the song...");
            }
            realService.playSong(song, user);
        }
    }
}
