package controller;

import app.Main;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;
import model.Album;
import model.User;

public class DashboardController {

    @FXML
    private ListView<Album> albumList;

    private ObservableList<Album> albumNames;

    private User currentUser;

    @FXML
    public void initialize() {
        albumList.setCellFactory(param -> new ListCell<Album>() {
            @Override
            protected void updateItem(Album item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.getName());
            }
        });
    }

    public void loadUser(User user) {
        this.currentUser = user;
        Main.setCurrentUser(user);
        albumNames = FXCollections.observableArrayList(user.getAlbums());
        albumList.setItems(albumNames);
    }

    @FXML
    private void handleCreate(ActionEvent event) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Create Album");
        dialog.setHeaderText(null);
        dialog.setContentText("Enter album name:");

        dialog.showAndWait().ifPresent(name -> {
            if (name.trim().isEmpty()) {
                showAlert("Album name cannot be empty.");
            } else if (currentUser.getAlbum(name) != null) {
                showAlert("Album already exists.");
            } else {
                Album newAlbum = new Album(name.trim());
                currentUser.addAlbum(newAlbum);
                albumNames.add(newAlbum);
            }
        });
    }

    @FXML
    private void handleDelete(ActionEvent event) {
        Album selected = albumList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Please select an album to delete.");
            return;
        }

        currentUser.deleteAlbum(selected.getName());
        albumNames.remove(selected);
    }

    @FXML
    private void handleRename(ActionEvent event) {
        Album selected = albumList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Please select an album to rename.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selected.getName());
        dialog.setTitle("Rename Album");
        dialog.setHeaderText(null);
        dialog.setContentText("Enter new album name:");

        dialog.showAndWait().ifPresent(newName -> {
            if (newName.trim().isEmpty()) {
                showAlert("Album name cannot be empty.");
            } else if (currentUser.getAlbum(newName) != null) {
                showAlert("Album already exists.");
            } else {
                currentUser.renameAlbum(selected.getName(), newName.trim());
                selected.setName(newName.trim());
                albumList.refresh();
            }
        });
    }

    @FXML
    private void handleOpen(ActionEvent event) {
        Album selected = albumList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Please select an album to open.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/photo_view.fxml"));
            Parent root = loader.load();

            PhotoViewController controller = loader.getController();
            controller.loadAlbum(selected);

            Stage stage = (Stage) albumList.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Viewing Album: " + selected.getName());

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to open album view.");
        }
    }

    @FXML
    private void handleSearch() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/search.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) albumList.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Search Photos");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to open search view.");
        }
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) albumList.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Photo App - Login");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to return to login.");
        }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
