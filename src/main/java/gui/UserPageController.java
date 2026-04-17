package gui;

import domain.*;
import domain.Event;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import service.NetworkSingleton;
import service.UserService;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.scene.image.Image;

public class UserPageController {

    @FXML private Label nameLabel;
    @FXML private ListView<User> friendsList;
    @FXML private ListView<Message> messagesList;
    @FXML private ListView<Event> eventsList;
    @FXML private ListView<FriendRequest> requestsList;
    @FXML private Button btnLogout;
    @FXML private Button btnDuckManager;
    @FXML private Circle profileCircle;

    private UserService userService;

    // Cel care s a autentificat în aplicatie
    private User loggedUser;

    // Userul al carui profil il vezi ACUM (Poate fi al tau sau al unui prieten)
    private User displayedUser;

    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    @FXML
    public void initialize() {
        if (profileCircle != null) {
            profileCircle.setFill(Color.LIGHTGRAY);
        }
        setupRequestsListVisuals();
        setupFriendsListVisuals();
        setupMessageListVisuals();
        setupEventListVisuals();

        // Thread de fundal pentru notificari
        Thread notificationThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(5000);

                    if (loggedUser != null && userService != null) {
                        // Preluam doar daca suntem pe profilul nostru
                        if (displayedUser != null && displayedUser.getId().equals(loggedUser.getId())) {
                            UserPage updatedData = userService.getUserPageData(loggedUser.getId());

                            Platform.runLater(() -> {
                                if (updatedData != null && requestsList != null) {
                                    List<FriendRequest> newRequests = updatedData.getRequests();
                                    if (newRequests.size() != requestsList.getItems().size()) {
                                        requestsList.getItems().setAll(newRequests);
                                    }
                                }
                            });
                        }
                    }
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        notificationThread.setDaemon(true);
        notificationThread.start();
    }

    /**
     * Ruleaza interogarea bazei de date pe un thread separat
     * pentru a nu bloca interfata grafica
     */
    public void initData(Long userId) {
        if (userService == null) return;

        // Feedback vizual: cursor de asteptare
        if (nameLabel.getScene() != null) {
            nameLabel.getScene().setCursor(Cursor.WAIT);
        }

        Thread dataLoader = new Thread(() -> {
            try {
                UserPage data = userService.getUserPageData(userId);

                List<Event> allEvents = null;
                if (NetworkSingleton.getInstance().getEventService() != null) {
                    allEvents = NetworkSingleton.getInstance().getEventService().getAllEvents();
                }

                List<Event> finalAllEvents = allEvents;
                Platform.runLater(() -> {
                    updateUserInterface(data, finalAllEvents);

                    if (nameLabel.getScene() != null) {
                        nameLabel.getScene().setCursor(Cursor.DEFAULT);
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    if (nameLabel.getScene() != null) nameLabel.getScene().setCursor(Cursor.DEFAULT);
                });
            }
        });

        dataLoader.setDaemon(true);
        dataLoader.start();
    }

    /**
     * Metoda care pune datele efectiv pe ecran
     * Ruleaza doar in interiorul Platform.runLater
     */
    private void updateUserInterface(UserPage data, List<Event> allEvents) {
        if (data != null) {
            // Setam identitatea celui afisat
            this.displayedUser = data.getUser();

            // Actualizam loggedUser daca e prima rulare (la login)
            if (this.loggedUser == null) {
                this.loggedUser = data.getUser();
            }

            nameLabel.setText(this.displayedUser.getUsername());
            loadUserProfileImage(this.displayedUser.getId());

            if (friendsList != null) {
                friendsList.getItems().setAll(data.getFriends());
            }
            if (messagesList != null) {
                messagesList.getItems().setAll(data.getMessages());
            }

            if (requestsList != null) {
                List<FriendRequest> myRequests = new java.util.ArrayList<>();
                if (this.loggedUser != null && this.loggedUser.getId().equals(data.getUser().getId())) {
                    myRequests = data.getRequests();
                } else if (this.loggedUser != null) {
                }

                requestsList.getItems().setAll(myRequests);
                if (myRequests.isEmpty()) {
                    requestsList.setPlaceholder(new Label("Nu ai nicio cerere nouă."));
                }
            }

            if (eventsList != null && allEvents != null) {
                eventsList.setItems(FXCollections.observableArrayList(allEvents));
            }
        }
    }

    private void loadUserProfileImage(Long userId) {
        try {
            String pathToImage = "images/user_" + userId + ".jpg";
            File file = new File(pathToImage);

            if (file.exists()) {
                Image img = new Image(file.toURI().toString());
                profileCircle.setFill(new ImagePattern(img));
            } else {
                String url = "https://upload.wikimedia.org/wikipedia/commons/7/7c/Profile_avatar_placeholder_large.png";
                Image defaultImg = new Image(url, true);
                defaultImg.progressProperty().addListener((observable, oldValue, newValue) -> {
                    if (newValue.doubleValue() == 1.0 && !defaultImg.isError()) {
                        profileCircle.setFill(new ImagePattern(defaultImg));
                    }
                });
                profileCircle.setFill(Color.LIGHTGRAY);
            }
        } catch (Exception e) {
            System.err.println("Eroare la încărcarea imaginii: " + e.getMessage());
            profileCircle.setFill(Color.LIGHTGRAY);
        }
    }


    @FXML
    public void handleChangePhoto() {
        if (loggedUser != null && displayedUser != null && !loggedUser.getId().equals(displayedUser.getId())) {
            showAlert("Eroare", "Nu poți schimba poza altcuiva!");
            return;
        }

        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Alege poză de profil");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagini", "*.jpg", "*.png", "*.jpeg"));

            Stage stage = (Stage) profileCircle.getScene().getWindow();
            File selectedFile = fileChooser.showOpenDialog(stage);

            if (selectedFile != null) {
                File destFolder = new File("images");
                if (!destFolder.exists()) destFolder.mkdirs();

                String newFileName = "user_" + loggedUser.getId() + ".jpg";
                File destFile = new File(destFolder, newFileName);

                Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                Image image = new Image(destFile.toURI().toString());
                profileCircle.setFill(new ImagePattern(image));
            }
        } catch (IOException e) {
            showAlert("Eroare", "Nu s-a putut salva poza: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setupMessageListVisuals() {
        messagesList.setCellFactory(param -> new ListCell<Message>() {
            @Override
            protected void updateItem(Message item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                    String dateStr = "Unknown Date";

                    if (item.getTimestamp() != null) {
                        dateStr = item.getTimestamp().format(formatter);
                    }

                    String senderName = "Necunoscut";
                    if (item.getSender() != null) {
                        senderName = item.getSender().getUsername();
                    }

                    String msgContent = item.getContent();
                    setText("[" + dateStr + "] " + senderName + ": " + msgContent);

                    setStyle("-fx-text-fill: black; -fx-font-size: 13px;");
                }
            }
        });
    }

    @FXML
    private void handleGoBack() {
        if (loggedUser != null) {
            initData(loggedUser.getId());
            Stage stage = (Stage) nameLabel.getScene().getWindow();
            if (stage != null) stage.setTitle("User Page - " + loggedUser.getUsername());
        }
    }
    private void setupRequestsListVisuals() {
        requestsList.setCellFactory(param -> new ListCell<FriendRequest>() {
            @Override
            protected void updateItem(FriendRequest item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText("📩 De la: " + item.getFromUser().getUsername());
                    setStyle("-fx-text-fill: #333333; -fx-font-weight: bold; -fx-padding: 8px;");
                }
            }
        });
    }


    @FXML
    private void handleOpenManager() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/duckmanager.fxml"));
            Parent root = loader.load();

            DuckController controller = loader.getController();
            NetworkSingleton net = NetworkSingleton.getInstance();

            controller.setUserService(this.userService);
            controller.setEventService(net.getEventService());
            controller.setFriendshipService(net.getFriendshipService());

            if (this.loggedUser != null) {
                controller.setLoggedUser(this.loggedUser);
            }

            Stage stage = new Stage();
            stage.setTitle("Administrare - " + loggedUser.getUsername());
            stage.setScene(new Scene(root));

            stage.showAndWait();

            System.out.println("S-a închis administrarea. Reîmprospătez datele...");
            initData(loggedUser.getId());

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Eroare", "Nu s-a putut deschide Duck Manager: " + e.getMessage());
        }
    }

    @FXML
    private void handleSubscribe() {
        Event selectedEvent = eventsList.getSelectionModel().getSelectedItem();

        if (selectedEvent == null) {
            showAlert("Atenție", "Selectează un eveniment din listă mai întâi!");
            return;
        }

        if (loggedUser == null) {
            showAlert("Eroare", "Nu ești logat!");
            return;
        }

        try {
            NetworkSingleton net = NetworkSingleton.getInstance();

            boolean alreadySubscribed = selectedEvent.getSubscribers().stream()
                    .anyMatch(u -> u.getId().equals(loggedUser.getId()));

            if (alreadySubscribed) {
                showAlert("Info", "Ești deja înscris la acest eveniment!");
                return;
            }

            net.getEventService().subscribeUser(selectedEvent.getId(), loggedUser);
            showAlert("Succes", "Te-ai înscris cu succes la: " + selectedEvent.getNume());

            initData(displayedUser.getId());

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Eroare", "Nu te-ai putut înscrie: " + e.getMessage());
        }
    }

    /**
     * Configureaza lista de prieteni
     * Cerc mic cu poza si nume
     */
    private void setupFriendsListVisuals() {
        friendsList.setCellFactory(param -> new ListCell<User>() {
            @Override
            protected void updateItem(User item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    javafx.scene.layout.HBox container = new javafx.scene.layout.HBox(10);
                    container.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

                    Circle friendCircle = new Circle(20);
                    friendCircle.setStroke(Color.web("#c13584"));
                    friendCircle.setStrokeWidth(2);

                    try {
                        String path = "images/user_" + item.getId() + ".jpg";
                        File file = new File(path);
                        if (file.exists()) {
                            friendCircle.setFill(new ImagePattern(new Image(file.toURI().toString())));
                        } else {
                            Image defaultImg = new Image("https://upload.wikimedia.org/wikipedia/commons/7/7c/Profile_avatar_placeholder_large.png", true);
                            friendCircle.setFill(new ImagePattern(defaultImg));
                        }
                    } catch (Exception e) {
                        friendCircle.setFill(Color.LIGHTGRAY);
                    }

                    Label nameLbl = new Label(item.getUsername());
                    nameLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #333;");

                    container.getChildren().addAll(friendCircle, nameLbl);

                    // Adaugam eveniment de click direct pe randul din lista
                    container.setOnMouseClicked(event -> {
                        if (item != null) {
                            System.out.println("Navigare către profilul lui: " + item.getUsername());

                            // Reincarcam pagina cu datele prietenului
                            initData(item.getId());

                            // Optional: Schimbam titlul ferestrei
                            Stage stage = (Stage) getScene().getWindow();
                            if(stage != null) {
                                stage.setTitle("Profilul lui " + item.getUsername());
                            }
                        }
                    });

                    // Cursor tip manuta ca sa stie utilizatorul ca poate da click
                    container.setStyle("-fx-cursor: hand;");

                    setGraphic(container);
                    setText(null);
                }
            }
        });
    }


    @FXML
    private void handleLogout() {
        try {
            this.loggedUser = null;
            this.displayedUser = null;

            // Inchidem fereastra curenta (User Page)
            Stage currentStage = (Stage) nameLabel.getScene().getWindow();
            currentStage.close();

            // Deschidem fereastra de Login
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml")); // Asigură-te că drumul e corect
            Parent root = loader.load();

            Stage loginStage = new Stage();
            loginStage.setTitle("Login - Duck Social Network");
            loginStage.setScene(new Scene(root));
            loginStage.show();

            System.out.println("Logout reușit. S-a revenit la ecranul de Login.");
        } catch (IOException e) {
            showAlert("Eroare", "Nu s-a putut deschide fereastra de login: " + e.getMessage());
        }
    }

    private void setupEventListVisuals() {
        eventsList.setCellFactory(param -> new ListCell<Event>() {
            @Override
            protected void updateItem(Event item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    VBox container = new VBox(3);
                    Label titleLabel = new Label(item.getNume());
                    titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #2c3e50;");

                    String dateStr;
                    if (item.getDate() != null) {
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                        dateStr = item.getDate().format(formatter);
                    } else {
                        dateStr = "Data TBD";
                    }

                    String descStr = (item.getDescription() != null) ? item.getDescription() : "Fără descriere";
                    Label detailsLabel = new Label("📅 " + dateStr + " | 📍 " + descStr);
                    detailsLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");

                    container.getChildren().addAll(titleLabel, detailsLabel);
                    setGraphic(container);
                }
            }
        });
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}