package model;

import java.io.Serializable;
import java.util.*;

public class Photo implements Serializable {
    private String filePath;
    private String caption;
    private Date date;
    private Set<Tag> tags;

    public Photo(String filePath, Date date) {
        this.filePath = filePath;
        this.date = date;
        this.tags = new HashSet<>();
        this.caption = "";
    }

    // ✅ 新增构造函数（用于快速创建 Photo 判断是否重复）
    public Photo(String fileName) {
        this.filePath = fileName;
        this.date = new Date();
        this.tags = new HashSet<>();
        this.caption = "";
    }

    // ✅ 新增构造函数（用于 controller 添加新照片）
    public Photo(String fileName, Date date, String path) {
        this.filePath = path;
        this.date = date;
        this.tags = new HashSet<>();
        this.caption = "";
    }

    public String getFilePath() {
        return filePath;
    }

    // ✅ 新增：用于 UI 中显示
    public String getFileName() {
        if (filePath == null) return "";
        int sep = filePath.lastIndexOf("\\");
        return sep >= 0 ? filePath.substring(sep + 1) : filePath;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public Date getDate() {
        return date;
    }

    public Set<Tag> getTags() {
        return tags;
    }

    public void addTag(Tag tag) {
        tags.add(tag);
    }

    public void removeTag(Tag tag) {
        tags.remove(tag);
    }

    @Override
    public String toString() {
        return "Photo: " + getFileName() + " (" + caption + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Photo photo = (Photo) o;
        return Objects.equals(filePath, photo.filePath);
    }

    @Override
    public int hashCode() {
        return Objects.hash(filePath);
    }
}
