package controller;

import app.Main;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.util.Pair;
import model.Album;
import model.Photo;
import model.Tag;
import model.User;

import java.io.File;
import java.io.FileInputStream;
import java.util.Date;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;


public class PhotoViewController {

    @FXML
    private Label albumTitle;

    @FXML
    private ListView<Photo> photoList;

    private Album currentAlbum;
    private ObservableList<Photo> photoItems;

    public void loadAlbum(Album album) {
        User currentUser = Main.getCurrentUser();
        this.currentAlbum = currentUser.getAlbum(album.getName());

        albumTitle.setText("Album: " + currentAlbum.getName());

        photoItems = FXCollections.observableArrayList(currentAlbum.getPhotos());
        photoList.setItems(photoItems);

        photoList.setCellFactory(param -> new ListCell<Photo>() {
            @Override
            protected void updateItem(Photo photo, boolean empty) {
                super.updateItem(photo, empty);
                if (empty || photo == null) {
                    setText(null);
                    setTooltip(null);
                } else {
                    String fileName = new File(photo.getFilePath()).getName();
                    String label = photo.getCaption().isEmpty()
                            ? fileName
                            : photo.getCaption() + " - " + fileName;
                    setText(label);

                    if (!photo.getTags().isEmpty()) {
                        StringBuilder tooltipText = new StringBuilder();
                        for (Tag tag : photo.getTags()) {
                            tooltipText.append(tag.toString()).append("\n");
                        }
                        Tooltip tooltip = new Tooltip(tooltipText.toString().trim());
                        tooltip.setStyle("-fx-font-size: 14px;");
                        setTooltip(tooltip);
                    } else {
                        setTooltip(null);
                    }
                }
            }
        });
    }

    @FXML
    private void handleAdd() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Photo to Add");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.jpg", "*.jpeg", "*.png")
        );
        File selectedFile = fileChooser.showOpenDialog(photoList.getScene().getWindow());

        if (selectedFile != null) {
            try {
            
                File photosDir = new File("data/photos");
                if (!photosDir.exists()) {
                    photosDir.mkdirs();
                }

                String fileName = selectedFile.getName();
                File destFile = new File(photosDir, fileName);

                if (!destFile.exists()) {
                    java.nio.file.Files.copy(
                        selectedFile.toPath(),
                        destFile.toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING
                    );
                }

                String relativePath = "data/photos/" + fileName;
                Photo newPhoto = new Photo(relativePath, new Date());

                if (currentAlbum.containsPhoto(newPhoto)) {
                    showAlert("Photo already exists.");
                    return;
                }

                currentAlbum.addPhoto(newPhoto);
                photoItems.add(newPhoto);
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Failed to copy and add photo.");
            }   
        }
    }


    @FXML
    private void handleDelete() {
        Photo selected = photoList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Please select a photo to delete.");
            return;
        }

        currentAlbum.removePhoto(selected);
        photoItems.remove(selected);
    }

    @FXML
    private void handleEditCaption() {
        Photo selected = photoList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Please select a photo to edit caption.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selected.getCaption());
        dialog.setTitle("Edit Caption");
        dialog.setHeaderText(null);
        dialog.setContentText("Enter new caption:");

        dialog.showAndWait().ifPresent(newCaption -> {
            selected.setCaption(newCaption.trim());
            photoList.refresh();
        });
    }

    @FXML
    private void handleAddTag() {
        Photo selected = photoList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Please select a photo to add tag.");
            return;
        }

        Dialog<Pair<String, String>> dialog = new Dialog<>();
        dialog.setTitle("Add Tag");

        Label keyLabel = new Label("Key:");
        Label valueLabel = new Label("Value:");
        TextField keyField = new TextField();
        TextField valueField = new TextField();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(keyLabel, 0, 0);
        grid.add(keyField, 1, 0);
        grid.add(valueLabel, 0, 1);
        grid.add(valueField, 1, 1);

        dialog.getDialogPane().setContent(grid);
        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                return new Pair<>(keyField.getText().trim(), valueField.getText().trim());
            }
            return null;
        });

        dialog.showAndWait().ifPresent(pair -> {
            String key = pair.getKey();
            String value = pair.getValue();
            if (key.isEmpty() || value.isEmpty()) {
                showAlert("Key and Value cannot be empty.");
                return;
            }

            Tag newTag = new Tag(key, value);
            if (selected.getTags().contains(newTag)) {
                showAlert("Tag already exists.");
            } else {
                selected.addTag(newTag);
                photoList.refresh();
            }
        });
    }

    @FXML
    private void handleDeleteTag() {
        Photo selected = photoList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Please select a photo to delete tag.");
            return;
        }

        if (selected.getTags().isEmpty()) {
            showAlert("This photo has no tags.");
            return;
        }

        ChoiceDialog<Tag> dialog = new ChoiceDialog<>();
        dialog.setTitle("Delete Tag");
        dialog.setHeaderText("Select a tag to delete");
        dialog.getItems().addAll(selected.getTags());

        dialog.showAndWait().ifPresent(tag -> {
            selected.removeTag(tag);
            photoList.refresh();
        });
    }

    @FXML
    private void handleBack() {
        try {
            Main.appData.save(Main.appData, Main.DATA_PATH);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/dashboard.fxml"));
            Parent root = loader.load();
            DashboardController dashboardController = loader.getController();
            dashboardController.loadUser(Main.getCurrentUser());

            Stage stage = (Stage) albumTitle.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Photo App - Dashboard");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to return to dashboard.");
        }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    @FXML
    private void handleView() {
        Photo selected = photoList.getSelectionModel().getSelectedItem();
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

                double screenWidth = javafx.stage.Screen.getPrimary().getVisualBounds().getWidth();
                double screenHeight = javafx.stage.Screen.getPrimary().getVisualBounds().getHeight();
        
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



}
