package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.AppData;
import model.User;

public class Main extends Application {
    public static AppData appData;
    public static final String DATA_PATH = "data/save.dat";

    // ✅ 添加当前登录用户支持
    private static User currentUser;

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load saved user data
        try {
            appData = AppData.load(DATA_PATH);
        } catch (Exception e) {
            appData = new AppData();
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/login.fxml"));
        primaryStage.setScene(new Scene(loader.load()));
        primaryStage.setTitle("Photo App - Login");
        primaryStage.show();
    }

    @Override
    public void stop() throws Exception {
        // Save user data on exit
        AppData.save(appData, DATA_PATH);
    }

    public static void main(String[] args) {
        launch(args);
    }

}
