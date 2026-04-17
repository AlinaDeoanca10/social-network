package service;

import domain.*;
import exceptions.ValidationException;
import repository.Repository;
import repository.UserDbRepository;
import util.Validator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class UserService {

    private final Repository<Long, User> userRepo;
    private final Repository<Long, Friendship> friendshipRepo;
    private final Validator<User> userValidator;

    public UserService(Repository<Long, User> userRepo,
                       Repository<Long, Friendship> friendshipRepo,
                       Validator<User> userValidator) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
        this.userValidator = userValidator;
    }

    public void addUser(User user) {
        String encrypted = PasswordEncryptor.encrypt(user.getPassword());
        user.setPassword(encrypted);
        userRepo.add(user);
    }


    public void updateUser(User user) throws ValidationException {
        userValidator.validate(user);
        userRepo.update(user);
    }

    public void deleteUser(Long id) {
        List<Long> friendshipIdsToDelete = friendshipRepo.findAll().stream()
                .filter(f -> f.getUser1().getId().equals(id) || f.getUser2().getId().equals(id))
                .map(Friendship::getId)
                .toList();

        for (Long friendshipId : friendshipIdsToDelete) {
            friendshipRepo.delete(friendshipId);
        }
        userRepo.delete(id);
    }

    public Optional<User> findUser(Long id) {
        return userRepo.findById(id);
    }

    public List<User> getAllUsers() {
        return (List<User>) userRepo.findAll();
    }

    public Optional<User> login(String username, String rawPassword) {
        if (username == null || rawPassword == null) return Optional.empty();
        String encryptedInput = PasswordEncryptor.encrypt(rawPassword);

        return StreamSupport.stream(userRepo.findAll().spliterator(), false)
                .filter(u -> u.getUsername().trim().equalsIgnoreCase(username.trim()))
                .filter(u -> u.getPassword().equals(encryptedInput))
                .findFirst();
    }



    public UserPage getUserPageData(Long userId) {
        User user = userRepo.findById(userId).orElse(null);
        if (user == null) return null;

        NetworkSingleton network = NetworkSingleton.getInstance();
        MessageService msgService = network.getMessageService();
        EventService evService = network.getEventService();
        FriendshipService frService = network.getFriendshipService();

        List<User> friends = frService.getFriendsOfUser(userId);

        List<Message> messages = msgService.getUserMessages(userId);

        List<Event> events = evService.getAllEvents().stream()
                .filter(e -> e.getSubscribers().stream().anyMatch(u -> u.getId().equals(userId)))
                .collect(Collectors.toList());

        List<FriendRequest> requests = frService.getPendingRequests(userId);

        return new UserPage(user, friends, messages, events, requests);
    }
}