package model;

import java.io.Serializable;
import java.util.*;

public class Album implements Serializable {
    private String name;
    private List<Photo> photos;

    public Album(String name) {
        this.name = name;
        this.photos = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Photo> getPhotos() {
        return photos;
    }

    public void addPhoto(Photo photo) {
        if (!photos.contains(photo)) {
            photos.add(photo);
        }
    }

    public void removePhoto(Photo photo) {
        photos.remove(photo);
    }

    public boolean containsPhoto(Photo photo) {
        return photos.contains(photo);
    }

    public int getPhotoCount() {
        return photos.size();
    }

    public Date getEarliestDate() {
        return photos.stream()
                .map(Photo::getDate)
                .min(Date::compareTo)
                .orElse(null);
    }

    public Date getLatestDate() {
        return photos.stream()
                .map(Photo::getDate)
                .max(Date::compareTo)
                .orElse(null);
    }

    @Override
    public String toString() {
        return name + " (" + getPhotoCount() + " photos)";
    }
} 
