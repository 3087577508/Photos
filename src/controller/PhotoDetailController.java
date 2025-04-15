package controller;

import app.Main;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.scene.control.*;
import javafx.scene.image.*;
import model.Photo;
import model.Tag;

import java.io.File;
import java.util.Set;
import java.util.stream.Collectors;

public class PhotoDetailController {

    @FXML
    private Label fileNameLabel;

    @FXML
    private Label dateLabel;

    @FXML
    private Label captionLabel;

    @FXML
    private ImageView photoImage;

    @FXML
    private ListView<String> tagList;

    @FXML
    private TextField tagKeyField;

    @FXML
    private TextField tagValueField;

    private Photo currentPhoto;

    public void loadPhoto(Photo photo) {
        this.currentPhoto = photo;

        fileNameLabel.setText("File: " + photo.getFileName());
        dateLabel.setText("Date: " + photo.getDate());
        captionLabel.setText("Caption: " + photo.getCaption());

        // 加载图像（如果路径有效）
        try {
            File file = new File(photo.getFilePath());
            if (file.exists()) {
                photoImage.setImage(new Image(file.toURI().toString()));
            } else {
                photoImage.setImage(null);
            }
        } catch (Exception e) {
            photoImage.setImage(null);
        }

        refreshTagList();
    }

    private void refreshTagList() {
        Set<Tag> tags = currentPhoto.getTags();
        tagList.getItems().setAll(
            tags.stream()
                .map(tag -> tag.getKey() + ": " + tag.getValue())
                .collect(Collectors.toList())
        );
    }

    @FXML
    private void handleAddTag() {
        String key = tagKeyField.getText().trim();
        String value = tagValueField.getText().trim();

        if (key.isEmpty() || value.isEmpty()) {
            showAlert("Both tag key and value are required.");
            return;
        }

        Tag newTag = new Tag(key, value);
        if (currentPhoto.getTags().contains(newTag)) {
            showAlert("Duplicate tag.");
            return;
        }

        currentPhoto.addTag(newTag);
        refreshTagList();
        tagKeyField.clear();
        tagValueField.clear();
    }

    @FXML
    private void handleDeleteTag() {
        String selected = tagList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select a tag to delete.");
            return;
        }

        String[] parts = selected.split(": ", 2);
        if (parts.length == 2) {
            Tag tag = new Tag(parts[0], parts[1]);
            currentPhoto.removeTag(tag);
            refreshTagList();
        }
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/photo_view.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) fileNameLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Photo App - Album View");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to return to album view.");
        }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
