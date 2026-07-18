package com.spotify.lld.model;

import com.spotify.lld.pattern.observer.Subject;
import com.spotify.lld.pattern.observer.Observer;
import java.util.ArrayList;
import java.util.List;

public class Playlist implements Subject {
    private String id;
    private String name;
    private String ownerId;
    private List<Song> songs;
    private List<Observer> followers;

    public Playlist(String id, String name, String ownerId) {
        this.id = id;
        this.name = name;
        this.ownerId = ownerId;
        this.songs = new ArrayList<>();
        this.followers = new ArrayList<>();
    }

    public void addSong(Song song) {
        songs.add(song);
        notifyObservers("New song '" + song.getTitle() + "' added to playlist '" + name + "'.");
    }

    public List<Song> getSongs() { return songs; }
    public String getId() { return id; }
    public String getName() { return name; }

    @Override
    public void addObserver(Observer observer) {
        followers.add(observer);
    }

    @Override
    public void removeObserver(Observer observer) {
        followers.remove(observer);
    }

    @Override
    public void notifyObservers(String message) {
        for (Observer observer : followers) {
            observer.update(message);
        }
    }
}
