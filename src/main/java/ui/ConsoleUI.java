package ui;

import domain.*;
import gui.DuckController;
import service.*;
import util.Factory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

public class ConsoleUI {

    private final Scanner scanner = new Scanner(System.in);

    private final UserService userService;
    private final FriendshipService friendshipService;
    private final EventService eventService;
    private final CardService cardService;
    private final RaceService raceService;
    private final NetworkAnalysisService analysisService;
    private final MessageService messageService;

    private long nextUserId = 1;
    private long nextFriendshipId = 1;
    private long nextEventId = 1;
    private long nextCardId = 1;
    private long nextMessageId = 1;

    public ConsoleUI() {
        NetworkSingleton network = NetworkSingleton.getInstance();
        this.userService = network.getUserService();
        this.friendshipService = network.getFriendshipService();
        this.eventService = network.getEventService();
        this.cardService = network.getCardService();
        this.raceService = network.getRaceService();
        this.analysisService = network.getAnalysisService();
        this.messageService = network.getMessageService();
        initializeNextIds();
    }

    private void initializeNextIds() {
        try {
            nextUserId = userService.getAllUsers().stream()
                    .mapToLong(User::getId)
                    .max()
                    .orElse(0L) + 1;

            nextFriendshipId = friendshipService.getAllFriendships().stream()
                    .mapToLong(Friendship::getId)
                    .max()
                    .orElse(0L) + 1;

            nextEventId = eventService.getAllEvents().stream()
                    .mapToLong(Event::getId)
                    .max()
                    .orElse(0L) + 1;

            nextCardId = cardService.getAllCards().stream()
                    .mapToLong(Card::getId)
                    .max()
                    .orElse(0L) + 1;

            nextMessageId = messageService.getAllMessages().stream()
                    .mapToLong(Message::getId)
                    .max()
                    .orElse(0L) + 1;

            System.out.println("ID-uri sincronizate cu DB. Urmatorul ID User: " + nextUserId);

        } catch (Exception e) {
            System.err.println("Avertisment: Nu s-au putut sincroniza ID-urile cu baza de date. Se foloseste 1. Eroare: " + e.getMessage());
        }
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            String cmd = scanner.nextLine().trim();
            switch (cmd) {
                case "1" -> addUser();
                case "2" -> removeUser();
                case "3" -> listUsers();
                case "4" -> addFriendship();
                case "5" -> removeFriendship();
                case "6" -> listFriendships();
                case "7" -> createEvent();
                case "8" -> simulateRace();
                case "9" -> subscribeUserToEvent();
                case "10" -> notifyEventSubscribers();
                case "11" -> showCommunityCount();
                case "12" -> showMostSocialCommunity();
                case "13" -> createCard();
                case "14" -> addDuckToCard();
                case "15" -> listCards();
                case "16" -> removeDuckFromCard();
                case "17" -> sendMessage();
                case "18" -> listMessages();
                case "0" -> running = false;
                default -> System.out.println("Unknown command!");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== DuckSocialNetwork ===");
        System.out.println("1. Add user");
        System.out.println("2. Remove user");
        System.out.println("3. List users");
        System.out.println("4. Add friendship");
        System.out.println("5. Remove friendship");
        System.out.println("6. List friendships");
        System.out.println("7. Create event");
        System.out.println("8. Simulate race");
        System.out.println("9. Subscribe user to event");
        System.out.println("10. Notify event subscribers");
        System.out.println("11. Show community count");
        System.out.println("12. Show most social community");
        System.out.println("13. Create new Card");
        System.out.println("14. Add Duck to Card");
        System.out.println("15. List all Cards (and avg performance)");
        System.out.println("16. Remove Duck from Card");
        System.out.println("17. Send message");
        System.out.println("18. List all messages");
        System.out.println("0. Exit");
        System.out.print("Choose: ");
    }

    private void sendMessage() {
        try {
            Long newId = nextMessageId++;

            System.out.print("Sender ID: ");
            Long senderId = Long.parseLong(scanner.nextLine());
            System.out.print("Receiver ID: ");
            Long receiverId = Long.parseLong(scanner.nextLine());
            System.out.print("Content: ");
            String content = scanner.nextLine();

            messageService.sendMessage(newId, senderId, receiverId, content);
            System.out.println("Message sent successfully with ID: " + (newId));

        } catch (Exception e) {
            nextMessageId--;
            System.out.println("Error sending message: " + e.getMessage());
        }
    }

    private void listMessages() {
        System.out.println("\nAll Messages:");
        messageService.getAllMessages().forEach(System.out::println);
    }

    private void addUser() {
        try {
            System.out.println("1. Person  |  2. Duck");
            String type = scanner.nextLine();
            System.out.print("Username: ");
            String username = scanner.nextLine();
            System.out.print("Email: ");
            String email = scanner.nextLine();
            System.out.print("Password: ");
            String password = scanner.nextLine();
            User user = null;
            Long id = nextUserId++;

            if (type.equals("1")) {
                System.out.print("First name: ");
                String nume = scanner.nextLine();
                System.out.print("Last name: ");
                String prenume = scanner.nextLine();
                System.out.print("Occupation: ");
                String ocupatie = scanner.nextLine();
                System.out.print("Empathy (0-100): ");
                double emp = Double.parseDouble(scanner.nextLine());
                user = Factory.createPerson(id, username, email, password, nume, prenume, ocupatie, emp);
            } else if (type.equals("2")) {
                System.out.print("Type (1=FLYING, 2=SWIMMING, 3=BOTH): ");
                int t = Integer.parseInt(scanner.nextLine());
                TipRata tip = switch (t) {
                    case 1 -> TipRata.FLYING;
                    case 2 -> TipRata.SWIMMING;
                    default -> TipRata.FLYING_AND_SWIMMING;
                };
                System.out.print("Speed (0-100): ");
                double v = Double.parseDouble(scanner.nextLine());
                System.out.print("Resistance (0-100): ");
                double r = Double.parseDouble(scanner.nextLine());
                user = Factory.createDuck(id, username, email, password, tip, v, r);
            }

            userService.addUser(user);
            System.out.println("User added successfully.");
        } catch (Exception e) {
            nextUserId--;
            System.out.println("Error adding user: " + e.getMessage());
        }
    }

    private void removeUser() {
        System.out.print("User ID to remove: ");
        try {
            Long id = Long.parseLong(scanner.nextLine());
            userService.deleteUser(id);
            System.out.println("User (and related friendships) removed.");
        } catch (Exception e) {
            System.out.println("Error removing user: " + e.getMessage());
        }
    }

    private void listUsers() {
        System.out.println("\nUsers:");
        userService.getAllUsers().forEach(System.out::println);
    }

    private void addFriendship() {
        try {
            System.out.print("User 1 ID: ");
            Long id1 = Long.parseLong(scanner.nextLine());
            System.out.print("User 2 ID: ");
            Long id2 = Long.parseLong(scanner.nextLine());
            Optional<User> u1 = userService.findUser(id1);
            Optional<User> u2 = userService.findUser(id2);

            if (u1.isPresent() && u2.isPresent()) {
                Friendship f = new Friendship(nextFriendshipId++, u1.get(), u2.get());
                friendshipService.addFriendship(f);
                System.out.println("Friendship created.");
            } else {
                System.out.println("Invalid user IDs.");
            }
        } catch (Exception e) {
            nextFriendshipId--;
            System.out.println("Error adding friendship: " + e.getMessage());
        }
    }

    private void removeFriendship() {
        System.out.println("\nCurrent friendships:");
        friendshipService.getAllFriendships().forEach(f -> {
            System.out.println("ID: " + f.getId() + " -> " + f);
        });
        System.out.print("Enter Friendship ID to remove: ");
        try {
            Long id = Long.parseLong(scanner.nextLine());
            friendshipService.removeFriendship(id);
            System.out.println("Friendship removed.");
        } catch (Exception e) {
            System.out.println("Error removing friendship: " + e.getMessage());
        }
    }

    private void listFriendships() {
        System.out.println("\nFriendships:");
        friendshipService.getAllFriendships().forEach(System.out::println);
    }

    private void createEvent() {
        System.out.print("Event name: ");
        String name = scanner.nextLine();
        Event e = Factory.createEvent(nextEventId++, name);
        eventService.createEvent(e);
        System.out.println("Event created: " + name);
    }

    private void simulateRace() {
        List<Duck> ducks = new ArrayList<>();
        for (User u : userService.getAllUsers()) {
            if (u instanceof Duck d) ducks.add(d);
        }
        if (ducks.isEmpty()) {
            System.out.println("Nu exista rate disponibile pentru cursa");
            return;
        }

        System.out.println("Ce tip de cursa? (1 = Inot, 2 = Zbor)");
        String tip = scanner.nextLine();

        System.out.println("Cate rate sa participe? (Numar culoare): ");
        int m;
        try {
            m = Integer.parseInt(scanner.nextLine());
            if (m < 2) {
                System.out.println("Trebuie sa fie minim 2 participanti.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Numar invalid.");
            return;
        }

        double[] dist = new double[m];
        for (int i = 0; i < m; i++) {
            dist[i] = (i + 1) * 10.0;
        }

        Event raceEvent = null;
        if (tip.equals("1")) {
            raceEvent = Factory.createSwimmingRaceEvent(nextEventId++, "Swimming Race", ducks, dist);
            System.out.println("SwimmingRaceEvent creat cu ID: " + raceEvent.getId());
        } else if (tip.equals("2")) {
            raceEvent = Factory.createFlyingRaceEvent(nextEventId++, "Flying Race", ducks, dist);
            System.out.println("FlyingRaceEvent creat cu ID: " + raceEvent.getId());
        } else {
            return;
        }

        eventService.createEvent(raceEvent);
        raceService.runRace(raceEvent.getId());
    }

    private void subscribeUserToEvent() {
        try {
            System.out.print("User ID: ");
            Long uid = Long.parseLong(scanner.nextLine());
            System.out.print("Event ID: ");
            Long eid = Long.parseLong(scanner.nextLine());
            Optional<User> u = userService.findUser(uid);
            if (u.isPresent()) {
                eventService.subscribeUser(eid, u.get());
                System.out.println("User subscribed to event.");
            } else {
                System.out.println("User not found.");
            }
        } catch (Exception e) {
            System.out.println("Error subscribing: " + e.getMessage());
        }
    }

    private void notifyEventSubscribers() {
        try {
            System.out.print("Event ID: ");
            Long eid = Long.parseLong(scanner.nextLine());
            System.out.print("Message: ");
            String msg = scanner.nextLine();
            eventService.notifyEvent(eid, msg);
            System.out.println("Notification sent to all subscribers!");
        } catch (Exception e) {
            System.out.println("Error notifying: " + e.getMessage());
        }
    }

    private void showCommunityCount() {
        analysisService.buildGraph(userService.getAllUsers(), friendshipService.getAllFriendships());
        int count = analysisService.getCommunityCount();
        System.out.println("Total number of communities: " + count);
    }

    private void showMostSocialCommunity() {
        analysisService.buildGraph(userService.getAllUsers(), friendshipService.getAllFriendships());
        List<Long> componentIds = analysisService.getMostSocialCommunity();
        if (componentIds.isEmpty()) {
            System.out.println("No communities found.");
            return;
        }
        int diameter = analysisService.getDiameter(componentIds);
        String users = componentIds.stream()
                .map(id -> userService.findUser(id).get().getUsername())
                .collect(Collectors.joining(", "));
        System.out.println("Most social community (diameter=" + diameter + "):");
        System.out.println(users);
    }

    private void createCard() {
        try {
            System.out.print("Enter Card name: ");
            String name = scanner.nextLine();

            System.out.println("Card Type? (1 = FLYING, 2 = SWIMMING)");
            String typeInput = scanner.nextLine();

            TipRata tipCard;
            if (typeInput.equals("1")) {
                tipCard = TipRata.FLYING;
            } else if (typeInput.equals("2")) {
                tipCard = TipRata.SWIMMING;
            } else {
                System.out.println("Tip invalid. Cardul nu a fost creat.");
                return;
            }

            Card card = new Card(nextCardId++, name, tipCard);

            cardService.addCard(card);
            System.out.println("Card " + tipCard + " created successfully with ID: " + card.getId());
        } catch (Exception e) {
            System.out.println("Error creating card: " + e.getMessage());
        }
    }

    private void addDuckToCard() {
        try {
            System.out.print("Enter Card ID: ");
            Long cardId = Long.parseLong(scanner.nextLine());
            System.out.print("Enter Duck ID: ");
            Long duckId = Long.parseLong(scanner.nextLine());

            Optional<User> user = userService.findUser(duckId);
            if (user.isEmpty() || !(user.get() instanceof Duck)) {
                System.out.println("Duck not found with this ID.");
                return;
            }
            Duck duck = (Duck) user.get();

            cardService.addDuckToCard(cardId, duck);
            System.out.println("Duck " + duck.getUsername() + " added to card.");

        } catch (Exception e) {
            System.out.println("Error adding duck to card: " + e.getMessage());
        }
    }

    private void listCards() {
        System.out.println("\nAll Cards:");
        cardService.getAllCards().forEach(System.out::println);
    }

    private void removeDuckFromCard() {
        try {
            System.out.print("Enter Card ID: ");
            Long cardId = Long.parseLong(scanner.nextLine());
            System.out.print("Enter Duck ID to remove: ");
            Long duckId = Long.parseLong(scanner.nextLine());

            Optional<User> user = userService.findUser(duckId);
            if (user.isEmpty() || !(user.get() instanceof Duck)) {
                System.out.println("Duck not found with this ID.");
                return;
            }
            Duck duck = (Duck) user.get();

            cardService.removeDuckFromCard(cardId, duck);
            System.out.println("Duck " + duck.getUsername() + " removed from card.");

        } catch (Exception e) {
            System.out.println("Error removing duck from card: " + e.getMessage());
        }
    }


}
