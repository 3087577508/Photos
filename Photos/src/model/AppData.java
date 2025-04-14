package model;

import java.io.*;
import java.util.*;

import app.Main;

public class AppData implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<User> users;
    private List<Photo> allPhotos = new ArrayList<>();

    public AppData() {
        this.users = new ArrayList<>();
        this.allPhotos = new ArrayList<>();
    }

    public List<User> getUsers() {
        return users;
    }

    public void addUser(User user) {
        users.add(user);
    }

    public void deleteUser(String username) {
        users.removeIf(user -> user.getUsername().equalsIgnoreCase(username));
    }

    public void removeUser(String username) {
        users.removeIf(u -> u.getUsername().equals(username));
    }

    public void updateUser(User updatedUser) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUsername().equals(updatedUser.getUsername())) {
                users.set(i, updatedUser);
                return;
            }
        }
    }

    public User getUser(String username) {
        for (User u : users) {
            if (u.getUsername().equals(username)) {
                return u;
            }
        }
        return null;
    }

    public boolean hasUser(String username) {
        return users.stream().anyMatch(u -> u.getUsername().equals(username));
    }

    public static void save(AppData data, String filepath) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filepath))) {
            oos.writeObject(data);
        }
    }

    public static AppData load(String filepath) throws IOException, ClassNotFoundException {
        File file = new File(filepath);
        if (!file.exists()) {
            return new AppData();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filepath))) {
            return (AppData) ois.readObject();
        }
    }

    public List<Photo> getAllPhotos() {
        return allPhotos;
    }

    public Photo getPhotoByPath(String filePath) {
        for (Photo p : allPhotos) {
            if (p.getFilePath().equals(filePath)) {
                return p;
            }
        }
        return null;
    }

    public Photo addOrGetPhoto(String filePath, Date date) {
        Photo existing = getPhotoByPath(filePath);
        if (existing != null) {
            return existing;
        }
        Photo newPhoto = new Photo(filePath, date);
        allPhotos.add(newPhoto); // 仅添加到全局集合
        return newPhoto;
    }
}
