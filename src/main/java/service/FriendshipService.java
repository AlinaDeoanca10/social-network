package service;

import domain.FriendRequest;
import domain.Friendship;
import domain.RequestStatus;
import domain.User;
import exceptions.ValidationException;
import repository.Repository;
import util.Validator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class FriendshipService {
    private final Repository<Long, Friendship> friendshipRepo;
    private final Repository<Long, FriendRequest> requestRepo;
    private final Validator<Friendship> friendshipValidator;

    public FriendshipService(Repository<Long, Friendship> friendshipRepo,
                             Repository<Long, FriendRequest> requestRepo,
                             Validator<Friendship> friendshipValidator) {
        this.friendshipRepo = friendshipRepo;
        this.requestRepo = requestRepo;
        this.friendshipValidator = friendshipValidator;
    }

    // --- METODE NOI PENTRU COMPATIBILITATE CU CONTROLLERUL ---

    /**
     * Acceptă o cerere de prietenie.
     * Aceasta este metoda pe care o caută DuckController.
     */
    public void acceptRequest(FriendRequest request) {
        respondToRequest(request, true);
    }

    /**
     * Respinge o cerere de prietenie.
     */
    public void rejectRequest(FriendRequest request) {
        respondToRequest(request, false);
    }

    /**
     * Șterge o prietenie (Alias pentru removeFriendship)
     */
    public void deleteFriendship(Long id) {
        removeFriendship(id);
    }

    // ---------------------------------------------------------

    public void sendRequest(User from, User to) {
        if (from.getId().equals(to.getId())) {
            throw new ValidationException("Nu îți poți trimite cerere ție însuți!");
        }

        // Verificăm dacă sunt deja prieteni
        boolean areFriends = friendshipRepo.findAll().stream().anyMatch(f ->
                (f.getUser1().getId().equals(from.getId()) && f.getUser2().getId().equals(to.getId())) ||
                        (f.getUser1().getId().equals(to.getId()) && f.getUser2().getId().equals(from.getId()))
        );
        if (areFriends) throw new ValidationException("Sunteți deja prieteni!");

        // Verificăm dacă există deja o cerere PENDING (indiferent de direcție)
        boolean pendingExists = requestRepo.findAll().stream().anyMatch(r ->
                r.getStatus() == RequestStatus.PENDING &&
                        ((r.getFromUser().getId().equals(from.getId()) && r.getToUser().getId().equals(to.getId())) ||
                                (r.getFromUser().getId().equals(to.getId()) && r.getToUser().getId().equals(from.getId())))
        );
        if (pendingExists) throw new ValidationException("Există deja o cerere în așteptare!");

        // Generăm ID nou
        Long newId = 1L;
        for (FriendRequest req : requestRepo.findAll()) {
            if (req.getId() >= newId) newId = req.getId() + 1;
        }

        // Salvăm cererea
        FriendRequest req = new FriendRequest(newId, from, to, RequestStatus.PENDING, LocalDateTime.now());
        requestRepo.add(req);
    }

    /**
     * Logica principală de răspuns (folosită de acceptRequest și rejectRequest)
     */
    public void respondToRequest(FriendRequest request, boolean accept) {
        if (accept) {
            // 1. Schimbăm statusul în APPROVED
            request.setStatus(RequestStatus.APPROVED);
            requestRepo.update(request);

            // 2. Creăm prietenia oficială
            Long fId = 1L;
            for (Friendship f : friendshipRepo.findAll()) {
                if (f.getId() >= fId) fId = f.getId() + 1;
            }

            Friendship f = new Friendship(fId, request.getFromUser(), request.getToUser());

            // Folosim metoda addFriendship pentru a beneficia de validări
            try {
                addFriendship(f);
            } catch (ValidationException e) {
                // Dacă prietenia exista deja (caz rar), doar ignorăm eroarea
                System.out.println("Prietenia exista deja, dar cererea a fost aprobată.");
            }
        } else {
            // Respingem cererea
            request.setStatus(RequestStatus.REJECTED);
            requestRepo.update(request);
        }
    }

    public List<User> getFriendsOfUser(Long userId) {
        return StreamSupport.stream(friendshipRepo.findAll().spliterator(), false)
                .filter(f -> f.getUser1().getId().equals(userId) || f.getUser2().getId().equals(userId))
                .map(f -> f.getUser1().getId().equals(userId) ? f.getUser2() : f.getUser1())
                .collect(Collectors.toList());
    }

    public List<FriendRequest> getPendingRequests(Long userId) {
        // Returnăm cererile unde destinatarul este userId și statusul e PENDING
        return requestRepo.findAll().stream()
                .filter(r -> r.getToUser().getId().equals(userId) && r.getStatus() == RequestStatus.PENDING)
                .collect(Collectors.toList());
    }

    public void addFriendship(Friendship f) throws ValidationException {
        if (f.getUser1().getId().equals(f.getUser2().getId())) {
            throw new ValidationException("Un utilizator nu poate fi prieten cu el însuși!");
        }
        if (friendshipValidator != null) {
            friendshipValidator.validate(f);
        }

        boolean exists = friendshipRepo.findAll().stream()
                .anyMatch(existing ->
                        (existing.getUser1().getId().equals(f.getUser1().getId()) && existing.getUser2().getId().equals(f.getUser2().getId())) ||
                                (existing.getUser1().getId().equals(f.getUser2().getId()) && existing.getUser2().getId().equals(f.getUser1().getId()))
                );

        if (exists) {
            throw new ValidationException("Această prietenie există deja.");
        }

        friendshipRepo.add(f);
    }

    public void removeFriendship(Long id) {
        friendshipRepo.delete(id);
    }

    public List<Friendship> getAllFriendships() {
        return friendshipRepo.findAll();
    }

    public Optional<Friendship> findById(Long id) {
        return friendshipRepo.findById(id);
    }
}