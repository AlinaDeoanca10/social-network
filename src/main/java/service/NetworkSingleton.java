package service;

import domain.*;
import repository.*;
import util.FriendshipValidator;
import util.UserValidator;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class NetworkSingleton {

    private static final NetworkSingleton instance = new NetworkSingleton();

    private static final String DB_URL = "jdbc:postgresql://localhost:5432/duck_social_network";
    private static final String DB_USER = "postgres";
    private static final String DB_PASS = "password";

    private final UserService userService;
    private final FriendshipService friendshipService;
    private final EventService eventService;
    private final CardService cardService;
    private final NetworkAnalysisService analysisService;
    private final MessageService messageService;
    private final RaceService raceService;

    private final Repository<Long, User> userRepo;
    private final Repository<Long, Friendship> friendshipRepo;
    private final Repository<Long, FriendRequest> requestRepo;
    private final Repository<Long, Message> messageRepo;
    private final Repository<Long, Event> eventRepo;
    private final RaceDbRepository raceRepo;

    private NetworkSingleton() {
        UserValidator userValidator = new UserValidator();
        FriendshipValidator friendshipValidator = new FriendshipValidator();

        this.userRepo = new UserDbRepository(DB_URL, DB_USER, DB_PASS);
        this.requestRepo = new FriendRequestDbRepository(DB_URL, DB_USER, DB_PASS, userRepo);
        this.friendshipRepo = new FriendshipDbRepository(DB_URL, DB_USER, DB_PASS, userRepo);

        Repository<Long, domain.Card> cardRepo = new CardDbRepository(DB_URL, DB_USER, DB_PASS, userRepo);
        this.eventRepo = new EventDbRepository(DB_URL, DB_USER, DB_PASS, userRepo);
        this.messageRepo = new MessageDbRepository(DB_URL, DB_USER, DB_PASS, userRepo);
        this.raceRepo = new RaceDbRepository(DB_URL, DB_USER, DB_PASS, userRepo);


        this.userService = new UserService(userRepo, friendshipRepo, userValidator);
        this.friendshipService = new FriendshipService(friendshipRepo, requestRepo, friendshipValidator);
        this.eventService = new EventService(eventRepo);
        this.cardService = new CardService(cardRepo);
        this.raceService = new RaceService(raceRepo);
        this.analysisService = new NetworkAnalysisService();
        this.messageService = new MessageService(messageRepo, userRepo);
    }

    public static NetworkSingleton getInstance() {
        return instance;
    }

    public UserService getUserService() { return userService; }
    public FriendshipService getFriendshipService() { return friendshipService; }
    public EventService getEventService() { return eventService; }
    public CardService getCardService() { return cardService; }
    public RaceService getRaceService() { return raceService; }
    public NetworkAnalysisService getAnalysisService() { return analysisService; }
    public MessageService getMessageService() { return messageService; }
}