package com.spotify.lld.model;

public class Song {
    private String id;
    private String title;
    private String artist;
    private int durationInSeconds;
    private boolean isPremiumOnly;

    public Song(String id, String title, String artist, int durationInSeconds, boolean isPremiumOnly) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.durationInSeconds = durationInSeconds;
        this.isPremiumOnly = isPremiumOnly;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public int getDurationInSeconds() { return durationInSeconds; }
    public boolean isPremiumOnly() { return isPremiumOnly; }
}
