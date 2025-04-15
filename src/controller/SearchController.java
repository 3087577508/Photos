package controller;

import app.Main;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import javafx.stage.Screen;
import model.Album;
import model.Photo;
import model.Tag;
import model.User;

import java.io.File;
import java.io.FileInputStream;
import java.time.LocalDate;
import java.util.*;

public class SearchController {

    @FXML
    private TextField tagKeyField;

    @FXML
    private TextField tagValueField;

    @FXML
    private TextField captionField;

    @FXML
    private DatePicker startDatePicker;

    @FXML
    private DatePicker endDatePicker;

    @FXML
    private ListView<Photo> resultList;

    private ObservableList<Photo> results;

    @FXML
    private void handleSearch() {
        results = FXCollections.observableArrayList();
        resultList.setItems(results);

        String key = tagKeyField.getText().trim().toLowerCase();
        String value = tagValueField.getText().trim().toLowerCase();
        String caption = captionField.getText().trim().toLowerCase();
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();

        if (key.isEmpty() && value.isEmpty() && caption.isEmpty() && start == null && end == null) {
            showAlert("Please enter at least one search condition.");
            return;
        }

        User user = Main.getCurrentUser();
        List<Photo> matchedPhotos = new ArrayList<>();

        for (Album album : user.getAlbums()) {
            for (Photo photo : album.getPhotos()) {
                boolean matchesTag = true;
                boolean matchesDate = true;
                boolean matchesCaption = true;

                // Tag filter
                if (!key.isEmpty() || !value.isEmpty()) {
                    matchesTag = false;
                    for (Tag tag : photo.getTags()) {
                        if (tag.getKey().toLowerCase().contains(key) &&
                            tag.getValue().toLowerCase().contains(value)) {
                            matchesTag = true;
                            break;
                        }
                    }
                }

                // Caption filter
                if (!caption.isEmpty()) {
                    String photoCaption = photo.getCaption() != null ? photo.getCaption().toLowerCase() : "";
                    matchesCaption = photoCaption.contains(caption);
                }

                // Date filter
                if (start != null || end != null) {
                    Date photoDate = photo.getDate();
                    LocalDate photoLocalDate = new java.sql.Date(photoDate.getTime()).toLocalDate();

                    if (start != null && photoLocalDate.isBefore(start)) {
                        matchesDate = false;
                    }
                    if (end != null && photoLocalDate.isAfter(end)) {
                        matchesDate = false;
                    }
                }

                if (matchesTag && matchesDate && matchesCaption && !matchedPhotos.contains(photo)) {
                    matchedPhotos.add(photo);
                }
            }
        }

        if (matchedPhotos.isEmpty()) {
            showAlert("No matching photos found.");
        } else {
            results.addAll(matchedPhotos);
            resultList.setCellFactory(param -> new ListCell<>() {
                @Override
                protected void updateItem(Photo photo, boolean empty) {
                    super.updateItem(photo, empty);
                    if (empty || photo == null) {
                        setText(null);
                    } else {
                        String fileName = new File(photo.getFilePath()).getName();
                        String display = photo.getCaption().isEmpty()
                                ? fileName
                                : photo.getCaption() + " - " + fileName;
                        setText(display);
                    }
                }
            });
        }
    }

    @FXML
    private void handleView() {
        Photo selected = resultList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Please select a photo to view.");
            return;
        }

        try {
            Image image = new Image(new FileInputStream(selected.getFilePath()));
            ImageView imageView = new ImageView(image);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);

            double imgWidth = image.getWidth();
            double imgHeight = image.getHeight();

            double screenWidth = Screen.getPrimary().getVisualBounds().getWidth();
            double screenHeight = Screen.getPrimary().getVisualBounds().getHeight();

            double maxWindowSize = Math.min(screenWidth, screenHeight) * 0.8;

            double scaleX = maxWindowSize / imgWidth;
            double scaleY = maxWindowSize / imgHeight;
            double scale = Math.min(scaleX, scaleY);

            double displayWidth = imgWidth * scale;
            double displayHeight = imgHeight * scale;

            imageView.setFitWidth(displayWidth);

            ScrollPane scrollPane = new ScrollPane(imageView);
            scrollPane.setPannable(true);
            scrollPane.setFitToWidth(false);
            scrollPane.setFitToHeight(false);

            Scene scene = new Scene(scrollPane);
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Photo Preview");

            stage.setWidth(displayWidth + 30);
            stage.setHeight(displayHeight + 50);

            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to load image.");
        }
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/dashboard.fxml"));
            Parent root = loader.load();
            DashboardController controller = loader.getController();
            controller.loadUser(Main.getCurrentUser());

            Stage stage = (Stage) resultList.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Photo App - Dashboard");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to return to dashboard.");
        }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
