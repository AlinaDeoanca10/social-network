package gui;

import domain.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import service.UserService;
import java.util.Optional;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    private UserService userService;

    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        Optional<User> userOpt = userService.login(username, password);

        if (userOpt.isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Username sau parolă incorectă!").show();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/UserPage.fxml"));
            Parent root = loader.load();

            UserPageController userPageController = loader.getController();

            userPageController.setUserService(this.userService);

            userPageController.initData(userOpt.get().getId());

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Duck Social Network - " + userOpt.get().getUsername());
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Nu am putut încărca fișierul UserPage.fxml din resources!").show();
        }
    }
}