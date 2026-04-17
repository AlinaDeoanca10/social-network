package gui;

import domain.*;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import service.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class DuckController {

    // Servicii
    private UserService userService;
    private FriendshipService friendshipService;
    private MessageService messageService;
    private RaceService raceService;
    private NetworkAnalysisService analysisService;

    // Userul logat
    private User loggedUser;
    private EventService eventService;

    private ObservableList<Duck> originalDuckList = FXCollections.observableArrayList();

    public void setEventService(EventService service) {
        this.eventService = service;

        if (this.eventService != null) {
            loadEvents();
        }
    }
    public void setFriendshipService(FriendshipService friendshipService) {
        this.friendshipService = friendshipService;
    }

    // --- TAB REQUESTS ---
    @FXML private TableView<FriendRequest> requestsTable;
    @FXML private TableColumn<FriendRequest, String> reqFromCol, reqDateCol;
    @FXML private TableColumn<FriendRequest, RequestStatus> reqStatusCol;
    @FXML private TextField targetUserField;

    // --- TAB RACES ---
    @FXML private ListView<Race> racesList;
    @FXML private ListView<User> raceParticipantsList;
    @FXML private VBox raceTrackContainer;
    @FXML private TextField raceNameField;
    @FXML private TextArea raceLogArea;
    @FXML private ComboBox<TipRata> raceTypeCombo;
    @FXML private ComboBox<User> availableDucksCombo;
    @FXML private Button startRaceBtn;

    // --- TAB DUCKS & USERS ---
    @FXML private TableView<Duck> rateTable;
    @FXML private TableColumn<Duck, String> rateUsernameCol;
    @FXML private TableColumn<Duck, TipRata> rateTipCol;
    @FXML private TableColumn<Duck, Double> rateSpeedCol, rateResistanceCol;

    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, Long> userIdCol;
    @FXML private TableColumn<User, String> userUsernameCol, userTypeCol;

    @FXML private TextField usernameField, emailField, passwordField, numeField, prenumeField, ocupatieField, empatieField, vitezaField, rezistentaField;
    @FXML private ComboBox<String> userTypeCombo;
    @FXML private ComboBox<TipRata> tipRataCombo;
    @FXML private ComboBox<String> rateFilterCombo; // fx:id="filterComboBox" (sau cum l-ai numit)

    // --- TAB FRIENDSHIPS & ANALYSIS ---
    @FXML private TableView<Friendship> friendshipTable;
    @FXML private TableColumn<Friendship, Long> friendshipIdCol;
    @FXML private TableColumn<Friendship, String> friend1Col, friend2Col;
    @FXML private TextField friendId1Field, friendId2Field;
    @FXML private Label analysisResultLabel;

    // --- TAB CHAT  ---
    @FXML private ListView<String> chatList;
    @FXML private TextField messageField;
    @FXML private ComboBox<User> user1Box, user2Box;

    @FXML private TextField eventNameField;
    @FXML private ListView<Event> adminEventsList;
    @FXML private TextField eventDescField;
    @FXML private DatePicker eventDatePicker;

    private ObservableList<Race> racesModel = FXCollections.observableArrayList();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @FXML
    public void initialize() {
        NetworkSingleton net = NetworkSingleton.getInstance();
        if (userService == null) userService = net.getUserService();
        if (friendshipService == null) friendshipService = net.getFriendshipService();
        if (messageService == null) messageService = net.getMessageService();
        if (raceService == null) raceService = net.getRaceService();
        if (analysisService == null) analysisService = net.getAnalysisService();
        this.analysisService = net.getAnalysisService();
        setupTableColumns();
        setupRaceList();
        setupComboBoxes();

        refreshAllData();

        setupTimelines();
    }

    public void setUserService(UserService userService) {
        this.userService = userService;
        refreshAllData();
    }

    public void setLoggedUser(User u) {
        this.loggedUser = u;

        // Incarcam cererile imediat ce stim cine este userul
        if (u != null) {
            System.out.println("User setat: " + u.getUsername() + ". Încarc cererile...");
            loadRequests();
        }
    }

    private void refreshAllData() {
        loadUsers();
        loadRates();
        loadRaces();
        loadAvailableDucks();
        loadFriendships();
        loadRequests();

        if (user1Box != null && user2Box != null) {
            List<User> users = new ArrayList<>();
            userService.getAllUsers().forEach(users::add);
            user1Box.getItems().setAll(users);
            user2Box.getItems().setAll(users);
        }

        List<Duck> toateRatele = new ArrayList<>();
        for (User u : userService.getAllUsers()) {
            if (u instanceof Duck) {
                toateRatele.add((Duck) u);
            }
        }
        this.originalDuckList = FXCollections.observableArrayList(toateRatele);

        if (rateTable != null) {
            rateTable.setItems(this.originalDuckList);
        }
    }

    private void setupTableColumns() {
        userIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        userUsernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        userTypeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getClass().getSimpleName()));

        rateUsernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        rateTipCol.setCellValueFactory(new PropertyValueFactory<>("tip"));
        rateSpeedCol.setCellValueFactory(new PropertyValueFactory<>("viteza"));
        rateResistanceCol.setCellValueFactory(new PropertyValueFactory<>("rezistenta"));

        if (reqFromCol != null) {
            // Afisam numele celui care a trimis cererea
            reqFromCol.setCellValueFactory(cell ->
                    new SimpleStringProperty(cell.getValue().getFromUser().getUsername()));
        }

        if (reqDateCol != null) {
            // Afisam data
            reqDateCol.setCellValueFactory(cell ->
                    new SimpleStringProperty(cell.getValue().getDate().format(dateFormatter)));
        }

        if (reqStatusCol != null) {
            // Afisam statusul (PENDING)
            reqStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        }

        // Friendships
        if (friendshipTable != null) {
            friendshipIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));

            friend1Col.setCellValueFactory(cellData -> {
                Friendship f = cellData.getValue();
                return new SimpleStringProperty(f.getUser1() != null ? f.getUser1().getUsername() : "Unknown");
            });

            friend2Col.setCellValueFactory(cellData -> {
                Friendship f = cellData.getValue();
                return new SimpleStringProperty(f.getUser2() != null ? f.getUser2().getUsername() : "Unknown");
            });
        }

        // Requests
        if (requestsTable != null) {
            reqFromCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getFromUser().getUsername()));
            reqDateCol.setCellValueFactory(cell -> new SimpleStringProperty(
                    cell.getValue().getDate() != null ? cell.getValue().getDate().format(dateFormatter) : ""
            ));
            reqStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        }
    }

    private void setupRaceList() {
        racesList.setItems(racesModel);
        racesList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Race item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(item.getName() + " [" + item.getStatus() + "] - " + item.getType());
            }
        });

        // Listener: Cand dai click pe o cursa, arata participantii
        racesList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && raceParticipantsList != null) {
                raceParticipantsList.getItems().setAll(newVal.getParticipants());
            }
        });
    }


    private void setupComboBoxes() {
        if (raceTypeCombo != null) raceTypeCombo.getItems().setAll(TipRata.values());
        if (tipRataCombo != null) tipRataCombo.getItems().setAll(TipRata.values());
        if (userTypeCombo != null) userTypeCombo.getItems().setAll("PERSON", "DUCK");

        ObservableList<String> tipuri = FXCollections.observableArrayList(
                "ALL", "FLYING", "SWIMMING", "FLYING_AND_SWIMMING"
        );

        if (rateFilterCombo != null) {
            rateFilterCombo.setItems(tipuri);
            rateFilterCombo.getSelectionModel().select("ALL");

            rateFilterCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
                filterDucksOnly(newVal);
            });
        }
    }

    private void filterDucksOnly(String tipSelectat) {
        if (originalDuckList.isEmpty() && rateTable != null) {
            originalDuckList = FXCollections.observableArrayList(rateTable.getItems());
        }

        if (tipSelectat == null || tipSelectat.equals("ALL")) {
            if (rateTable != null) rateTable.setItems(originalDuckList);
        } else {
            List<Duck> filtered = originalDuckList.stream()
                    .filter(d -> d.getTip().toString().equals(tipSelectat))
                    .collect(Collectors.toList());

            if (rateTable != null) {
                rateTable.setItems(FXCollections.observableArrayList(filtered));
            }
        }
    }

    private void loadFriendships() {
        if (friendshipTable != null) {
            List<Friendship> list = new ArrayList<>();
            friendshipService.getAllFriendships().forEach(list::add);
            friendshipTable.setItems(FXCollections.observableArrayList(list));
        }
    }

    @FXML
    public void handleAddFriendship() {
        try {
            Long id1 = Long.parseLong(friendId1Field.getText());
            Long id2 = Long.parseLong(friendId2Field.getText());

            Optional<User> u1 = userService.findUser(id1);
            Optional<User> u2 = userService.findUser(id2);

            if (u1.isPresent() && u2.isPresent()) {
                long newId = 1;
                for (Friendship f : friendshipService.getAllFriendships()) {
                    if (f.getId() >= newId) newId = f.getId() + 1;
                }
                friendshipService.addFriendship(new Friendship(newId, u1.get(), u2.get()));
                loadFriendships();
                showAlert("Succes", "Prietenie creată!");
            } else {
                showAlert("Eroare", "Userii nu există!");
            }
        } catch (Exception e) {
            showAlert("Eroare", "Date invalide: " + e.getMessage());
        }
    }

    @FXML
    public void handleDeleteFriendship() {
        Friendship sel = friendshipTable.getSelectionModel().getSelectedItem();
        if (sel != null) {
            friendshipService.removeFriendship(sel.getId());
            loadFriendships();
        }
    }

    @FXML
    public void handleAddUser() {
        try {
            long newId = userService.getAllUsers().stream().mapToLong(User::getId).max().orElse(0L) + 1;
            String type = userTypeCombo.getValue();

            if ("PERSON".equals(type)) {
                userService.addUser(new Person(newId, usernameField.getText(), emailField.getText(), passwordField.getText(),
                        numeField.getText(), prenumeField.getText(), ocupatieField.getText(), Double.parseDouble(empatieField.getText())));
            } else {
                userService.addUser(new Duck(newId, usernameField.getText(), emailField.getText(), passwordField.getText(),
                        tipRataCombo.getValue(), Double.parseDouble(vitezaField.getText()), Double.parseDouble(rezistentaField.getText())));
            }
            refreshAllData();
        } catch (Exception e) {
            showAlert("Eroare", "Verificați câmpurile!");
        }
    }

    @FXML
    public void handleDeleteUser() {
        User u = userTable.getSelectionModel().getSelectedItem();
        if (u != null) {
            userService.deleteUser(u.getId());
            refreshAllData();
        }
    }

    @FXML
    public void handleSendMessage() {
        User sender = user1Box.getValue();
        User receiver = user2Box.getValue();
        String txt = messageField.getText();

        if (sender != null && receiver != null && !txt.isEmpty()) {
            long newId = messageService.getAllMessages().size() + 1L; // Simplificat
            messageService.sendMessage(newId, sender.getId(), receiver.getId(), txt);
            messageField.clear();
            refreshChat();
        }
    }

    @FXML
    public void refreshChat() {
        User u1 = user1Box.getValue();
        User u2 = user2Box.getValue();

        if (u1 != null && u2 != null && chatList != null) {

            // Luam conversatia din service
            List<Message> convo = messageService.getConversation(u1.getId(), u2.getId());

            // Convertim mesajele in text pentru a le afisa
            List<String> displayStrings = convo.stream()
                    .map(m -> {
                        return m.getSender().getUsername() + ": " + m.getContent();
                    })
                    .collect(Collectors.toList());

            chatList.getItems().setAll(displayStrings);
        }
    }

    private void loadRequests() {
        if (requestsTable == null) return;

        if (loggedUser == null) {
            System.out.println("DEBUG: Nu pot încărca cereri pentru că loggedUser e null");
            return;
        }

        List<FriendRequest> myRequests = friendshipService.getPendingRequests(loggedUser.getId());

        requestsTable.setItems(FXCollections.observableArrayList(myRequests));

        System.out.println("DEBUG: Am încărcat " + myRequests.size() + " cereri pentru " + loggedUser.getUsername());
    }
    @FXML
    public void prevRatePage() {
        System.out.println("Pagina anterioară...");
        loadRates();
    }

    @FXML
    public void nextRatePage() {
        System.out.println("Pagina următoare...");
        loadRates();
    }

    @FXML
    public void handleSendRequest() {
        if (loggedUser == null) {
            showAlert("Eroare", "Nu ești logat!");
            return;
        }

        String text = targetUserField.getText();
        if (text.isEmpty()) {
            showAlert("Eroare", "Introdu ID-ul destinatarului!");
            return;
        }

        try {
            Long targetId = Long.parseLong(text);

            User targetUser = userService.findUser(targetId).orElse(null);

            if (targetUser == null) {
                showAlert("Eroare", "Utilizatorul cu ID-ul " + targetId + " nu există!");
                return;
            }

            friendshipService.sendRequest(loggedUser, targetUser);

            showAlert("Succes", "Cerere trimisă către " + targetUser.getUsername());
            targetUserField.clear();

        } catch (NumberFormatException e) {
            showAlert("Eroare", "ID-ul trebuie să fie un număr!");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Eroare", "Nu s-a putut trimite cererea: " + e.getMessage());
        }
    }


    // --- RACES ---
    @FXML
    public void handleCreateRace() {
        if (raceNameField.getText() != null && raceTypeCombo.getValue() != null) {
            raceService.createRace(raceNameField.getText(), raceTypeCombo.getValue());
            loadRaces();
        }
    }

    @FXML
    public void handleStartRace() {
        Race selected = racesList.getSelectionModel().getSelectedItem();
        if (selected == null || selected.getParticipants().size() < 2) {
            showAlert("Start Ratat", "Selectați o cursă cu minim 2 participanți!");
            return;
        }

        raceTrackContainer.getChildren().clear();
        raceLogArea.clear();
        raceLogArea.appendText("=== START CURSA: " + selected.getName() + " ===\n");
        // Filtram doar ratele si le sortam dupa rezistenta (Descrescator)
        // Presupunem ca userii sunt de tip Duck
        List<Duck> ducks = selected.getParticipants().stream()
                .filter(u -> u instanceof Duck)
                .map(u -> (Duck) u)
                .sorted(Comparator.comparingDouble(Duck::getRezistenta).reversed())
                .collect(Collectors.toList());

        if (ducks.isEmpty()) {
            raceLogArea.appendText("Eroare: Niciun participant nu este Rață!\n");
            return;
        }

        Random rand = new Random();
        AtomicInteger finishedCount = new AtomicInteger(0);
        int totalDucks = ducks.size();

        final Duck[] winner = {null};
        final double[] bestTime = {Double.MAX_VALUE};

        for (Duck d : ducks) {
            int distanta = 100 + rand.nextInt(51);

            // Formula: Timp = 2 * distanta / viteza
            double timpCalculat = (2.0 * distanta) / d.getViteza();

            if (timpCalculat < bestTime[0]) {
                bestTime[0] = timpCalculat;
                winner[0] = d;
            }

            ProgressBar pb = new ProgressBar(0);
            pb.setPrefWidth(250);
            pb.setStyle("-fx-accent: " + generateColor(d.getUsername()) + ";"); // Culoare dinamică

            Label lblName = new Label(String.format("%-10s (r=%.1f, v=%.1f)", d.getUsername(), d.getRezistenta(), d.getViteza()));
            lblName.setPrefWidth(180);

            raceTrackContainer.getChildren().add(new HBox(10, lblName, pb));

            new Thread(() -> {
                double currentProgress = 0;

                double simulationSpeed = timpCalculat / 10.0;
                long sleepTime = (long) (simulationSpeed * 1000) / 100; // pași de 1%

                for (int i = 0; i <= 100; i++) {
                    try {
                        Thread.sleep(sleepTime);
                    } catch (InterruptedException e) { break; }

                    final double progress = i / 100.0;
                    Platform.runLater(() -> pb.setProgress(progress));
                }

                Platform.runLater(() -> {
                    String logMessage = String.format(
                            "🏁 Rata %s a terminat!\n    -> Distanță: %dm | Viteză: %.1f\n    -> TIMP OFICIAL: %.2f secunde\n",
                            d.getUsername(), distanta, d.getViteza(), timpCalculat
                    );
                    raceLogArea.appendText(logMessage);

                    if (finishedCount.incrementAndGet() == totalDucks) {
                        raceLogArea.appendText("\n==================================\n");
                        raceLogArea.appendText("🏆 CÂȘTIGĂTORUL ESTE: " + winner[0].getUsername().toUpperCase() + "\n");
                        raceLogArea.appendText("Timp record: " + String.format("%.2f", bestTime[0]) + " secunde\n");
                        raceLogArea.appendText("==================================\n");
                        startRaceBtn.setDisable(false); // Reactivăm butonul
                    }
                });

            }).start();
        }

        startRaceBtn.setDisable(true);
    }

    private String generateColor(String name) {
        int hash = name.hashCode();
        int r = (hash & 0xFF0000) >> 16;
        int g = (hash & 0x00FF00) >> 8;
        int b = hash & 0x0000FF;
        return String.format("#%02x%02x%02x", Math.abs(r), Math.abs(g), Math.abs(b));
    }

    @FXML
    public void handleAddEvent() {
        String name = eventNameField.getText();
        String description = eventDescField.getText();
        LocalDate localDate = eventDatePicker.getValue();

        if (name == null || name.trim().isEmpty() ||
                description == null || description.trim().isEmpty() ||
                localDate == null) {
            showAlert("Eroare", "Te rog completează toate câmpurile (Nume, Descriere, Dată)!");
            return;
        }

        try {
            Long maxId = 0L;

            if (this.eventService != null) {
                for (Event e : this.eventService.getAllEvents()) {
                    if (e.getId() != null && e.getId() > maxId) {
                        maxId = e.getId();
                    }
                }
            }

            Long newId = maxId + 1;

            LocalDateTime date = localDate.atStartOfDay();

            Event newEvent = new Event(newId, name, description, date);

            if (this.eventService != null) {
                this.eventService.createEvent(newEvent);

                showAlert("Succes", "Evenimentul '" + name + "' a fost creat cu ID-ul " + newId + "!");

                eventNameField.clear();
                eventDescField.clear();
                eventDatePicker.setValue(null);

                loadEvents();
            } else {
                showAlert("Eroare", "EventService nu este conectat!");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Eroare", "Nu s-a putut salva: " + e.getMessage());
        }
    }

    @FXML
    public void handleDeleteEvent() {
        Event selected = adminEventsList.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("Atenție", "Selectează mai întâi un eveniment din listă pentru a-l șterge!");
            return;
        }

        try {
            if (this.eventService != null) {
                this.eventService.deleteEvent(selected.getId());

                showAlert("Succes", "Evenimentul a fost șters!");

                loadEvents();
            }

        } catch (Exception e) {
            e.printStackTrace();

            showAlert("Eroare", "Nu s-a putut șterge: " + e.getMessage());
        }
    }

    private void loadEvents() {
        if (adminEventsList != null) {
            adminEventsList.getItems().setAll(eventService.getAllEvents());
        }
    }

    @FXML
    public void handleAcceptRequest() {
        FriendRequest selected = requestsTable.getSelectionModel().getSelectedItem();

        if (selected != null) {
            try {
                friendshipService.acceptRequest(selected);

                showAlert("Succes", "Ai acceptat cererea de la " + selected.getFromUser().getUsername() + "!");

                loadRequests();
                loadFriendships();

            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Eroare", "Nu s-a putut accepta: " + e.getMessage());
            }
        } else {
            showAlert("Atenție", "Selectează o cerere din tabel mai întâi!");
        }
    }


    @FXML
    public void showCommunityCount() {
        analysisService.buildGraph(userService.getAllUsers(), friendshipService.getAllFriendships());

        int count = analysisService.getCommunityCount();
        analysisResultLabel.setText("Comunități: " + count);
    }

    @FXML
    public void showMostSocialCommunity() {
        analysisService.buildGraph(userService.getAllUsers(), friendshipService.getAllFriendships());

        List<Long> list = analysisService.getMostSocialCommunity();

        if (list.isEmpty()) {
            analysisResultLabel.setText("Nu există comunități.");
        } else {
            int diam = analysisService.getDiameter(list);
            analysisResultLabel.setText("Cea mai sociabilă (ID-uri): " + list.toString() + " | Diametru: " + diam);
        }
    }

    @FXML
    public void handleRejectRequest() {
        FriendRequest selected = requestsTable.getSelectionModel().getSelectedItem();

        if (selected != null) {
            try {
                friendshipService.rejectRequest(selected);

                showAlert("Succes", "Cererea de la " + selected.getFromUser().getUsername() + " a fost respinsă.");

                loadRequests();

            } catch (Exception e) {
                showAlert("Eroare", "Nu s-a putut procesa respingerea: " + e.getMessage());
            }
        } else {
            showAlert("Atenție", "Te rugăm să selectezi o cerere din tabel mai întâi!");
        }
    }
    @FXML
    public void handleDeleteRace() {
        Race selected = racesList.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("Atenție", "Te rog selectează o cursă din listă pentru a o șterge!");
            return;
        }

        try {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Sigur vrei să ștergi cursa " + selected.getName() + "?", ButtonType.YES, ButtonType.NO);
            confirm.showAndWait();

            if (confirm.getResult() == ButtonType.YES) {
                raceService.deleteRace(selected.getId());

                loadRaces();
                raceLogArea.appendText("🗑️ Cursa '" + selected.getName() + "' a fost ștearsă.\n");

                if (raceParticipantsList != null) {
                    raceParticipantsList.getItems().clear();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Eroare la ștergere", "Nu s-a putut șterge cursa.\nMotiv posibil: Există rațe înscrise în această cursă.\n\nEroare tehnică: " + e.getMessage());
        }
    }
    @FXML
    public void handleRegisterRace() {
        Race r = racesList.getSelectionModel().getSelectedItem();
        User selectedUser = availableDucksCombo.getValue();

        if (r != null && selectedUser != null) {

            if (selectedUser instanceof Duck) {
                Duck d = (Duck) selectedUser;
                TipRata raceType = r.getType();
                TipRata duckType = d.getTip();

                boolean compatibil = false;

                if (duckType == TipRata.FLYING_AND_SWIMMING) {
                    compatibil = true;
                }
                else if (duckType == raceType) {
                    compatibil = true;
                }

                if (!compatibil) {
                    showAlert("Eroare Înscriere",
                            "Logică greșită: O rață de tip " + duckType +
                                    " NU poate participa la o cursă de tip " + raceType + "!");
                    return;
                }
            }
            try {
                raceService.registerParticipant(r, selectedUser);

                loadRaces();

                showAlert("Succes", "Rața " + selectedUser.getUsername() + " a fost înscrisă!");

            } catch (Exception e) {
                showAlert("Eroare", e.getMessage());
            }
        } else {
            showAlert("Atenție", "Selectează o cursă și o rață din listă!");
        }
    }

    @FXML
    public void handleWithdrawRace() {
        Race selectedRace = racesList.getSelectionModel().getSelectedItem();
        User selectedDuck = raceParticipantsList.getSelectionModel().getSelectedItem(); // Din lista de înscriși

        if (selectedRace != null && selectedDuck != null) {
            try {
                raceService.withdrawParticipant(selectedRace, selectedDuck);

                showAlert("Succes", "Rața s-a retras.");

                loadRaces();

                raceParticipantsList.getItems().remove(selectedDuck);

            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Eroare", "Eșec la retragere: " + e.getMessage());
            }
        } else {
            showAlert("Atenție", "Selectează o cursă și o rață din lista de participanți!");
        }
    }

    private void setupTimelines() {
        Timeline chatTimer = new Timeline(new KeyFrame(Duration.seconds(1), e -> refreshChat()));
        chatTimer.setCycleCount(Timeline.INDEFINITE);
        chatTimer.play();
    }

    private void loadUsers() { userTable.setItems(FXCollections.observableArrayList(userService.getAllUsers())); }
    private void loadRates() { rateTable.setItems(FXCollections.observableArrayList(userService.getAllUsers().stream().filter(u -> u instanceof Duck).map(u -> (Duck)u).toList())); }
    private void loadAvailableDucks() { availableDucksCombo.setItems(FXCollections.observableArrayList(userService.getAllUsers().stream().filter(u -> u instanceof Duck).toList())); }
    private void loadRaces() { racesModel.setAll(raceService.getAllRaces()); }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.show();
    }
}