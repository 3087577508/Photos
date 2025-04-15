package model;

import java.io.Serializable;
import java.util.*;

public class User implements Serializable {
    private String username;
    private List<Album> albums;

    public User(String username) {
        this.username = username;
        this.albums = new ArrayList<>();
    }

    public String getUsername() {
        return username;
    }

    public List<Album> getAlbums() {
        return albums;
    }

    public void addAlbum(Album album) {
        albums.add(album);
    }

    public void deleteAlbum(String name) {
        albums.removeIf(a -> a.getName().equalsIgnoreCase(name));
    }

    public Album getAlbum(String name) {
        for (Album a : albums) {
            if (a.getName().equalsIgnoreCase(name)) {
                return a;
            }
        }
        return null;
    }

    public boolean hasAlbum(String name) {
        return albums.stream().anyMatch(a -> a.getName().equalsIgnoreCase(name));
    }

    public void renameAlbum(String oldName, String newName) {
        Album a = getAlbum(oldName);
        if (a != null) {
            a.setName(newName);
        }
    }

    @Override
    public String toString() {
        return username;
    }

    private String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.albums = new ArrayList<>();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
