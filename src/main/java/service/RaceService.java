package service;

import domain.Race;
import domain.RaceStatus;
import domain.TipRata;
import domain.User;
import repository.RaceDbRepository;
import javafx.application.Platform;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RaceService {
    private RaceDbRepository repo;

    public RaceService(RaceDbRepository repo) {
        this.repo = repo;
    }

    public List<Race> getAllRaces() {
        List<Race> list = new ArrayList<>();
        repo.findAll().forEach(list::add);
        return list;
    }

    public void createRace(String name, TipRata type) { // Adăugăm al doilea parametru: type

        Long id = System.currentTimeMillis();

        Race newRace = new Race(id, name, RaceStatus.UPCOMING, java.time.LocalDateTime.now(), type);

        repo.save(newRace);
    }
    public void registerParticipant(Race race, User user) {
        repo.addParticipantToRace(race.getId(), user.getId());
        race.addParticipant(user);
    }

    public void updateRaceStatus(Race race, RaceStatus status) {
        repo.updateStatus(race.getId(), status);
        Platform.runLater(() -> race.setStatus(status));
    }

    public void runRace(Long raceId) {
        new Thread(() -> {
            repo.updateStatus(raceId, RaceStatus.RUNNING);
            try {
                Thread.sleep(3000);
                repo.updateStatus(raceId, RaceStatus.FINISHED);
                sendRaceNotifications(raceId);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    public void withdrawParticipant(Race race, User user) {
        if (race.getParticipants().contains(user)) {


            race.getParticipants().remove(user);

            repo.removeParticipant(race.getId(), user.getId());

            System.out.println("Userul " + user.getUsername() + " a fost șters din DB și memorie.");

        } else {
            throw new RuntimeException("Acest user nu este înscris la această cursă!");
        }
    }

    private void sendRaceNotifications(Long raceId) {
        System.out.println("Notificari trimise pentru cursa: " + raceId);
    }


    public void deleteRace(Long id) {
        repo.delete(id);
    }
}