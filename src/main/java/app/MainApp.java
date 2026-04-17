package app;

import gui.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import service.NetworkSingleton;

public class MainApp extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            System.out.println("[DEBUG] 1. Pornire aplicație...");

            // Pasul critic: Această linie pornește tot motorul aplicației (DB + Servicii)
            NetworkSingleton network = NetworkSingleton.getInstance();
            System.out.println("[DEBUG] 2. NetworkSingleton s-a inițializat cu succes.");

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Login.fxml"));
            Scene scene = new Scene(loader.load());
            System.out.println("[DEBUG] 3. Login.fxml a fost încărcat.");

            LoginController loginController = loader.getController();
            loginController.setUserService(network.getUserService());
            System.out.println("[DEBUG] 4. UserService a fost injectat.");

            primaryStage.setTitle("Duck Social Network");
            primaryStage.setScene(scene);
            primaryStage.show();
            System.out.println("[DEBUG] 5. Fereastra a fost afișată!");

        } catch (Exception e) {
            System.err.println("[EROARE] Aplicația a crăpat la start:");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}