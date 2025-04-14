package model;

import java.io.Serializable;
import java.util.Objects;

public class Tag implements Serializable {
    private String key;
    private String value;

    public Tag(String key, String value) {
        this.key = key.trim().toLowerCase();
        this.value = value.trim().toLowerCase();
    }

    public String getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tag)) return false;
        Tag tag = (Tag) o;
        return key.equals(tag.key) && value.equals(tag.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(key, value);
    }

    @Override
    public String toString() {
        return key + ": " + value;
    }
}
