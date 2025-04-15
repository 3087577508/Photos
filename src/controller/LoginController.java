package controller;

import app.Main;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import model.User;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML 
    private PasswordField passwordField;

    @FXML 
    private TextField visiblePasswordField;

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.isVisible() 
            ? passwordField.getText().trim() 
            : visiblePasswordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Username and password are required.");
            return;
        }

        Stage stage = (Stage) usernameField.getScene().getWindow();

        // 管理员特殊处理（不检查密码）
        if (username.equalsIgnoreCase("admin")) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/admin.fxml"));
                Parent root = loader.load();
                stage.setScene(new Scene(root));
                stage.setTitle("Admin Panel");
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Failed to load admin view.");
            }
            return;
        }

        try {
            User user = Main.appData.getUser(username);
            if (user == null || !user.getPassword().equals(password)) {
                showAlert("Invalid username or password.");
                return;
            }

            Main.setCurrentUser(user);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/dashboard.fxml"));
            Parent root = loader.load();
            DashboardController controller = loader.getController();
            controller.loadUser(user);

            stage.setScene(new Scene(root));
            stage.setTitle("User Dashboard");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to load user view.");
        }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    @FXML
    private void togglePasswordVisibility() {
        if (visiblePasswordField.isVisible()) {
        
            passwordField.setText(visiblePasswordField.getText());
            passwordField.setVisible(true);
            passwordField.setManaged(true);

            visiblePasswordField.setVisible(false);
            visiblePasswordField.setManaged(false);
        } else {
        
            visiblePasswordField.setText(passwordField.getText());
            visiblePasswordField.setVisible(true);
            visiblePasswordField.setManaged(true);

            passwordField.setVisible(false);
            passwordField.setManaged(false);
        }
    }

}
