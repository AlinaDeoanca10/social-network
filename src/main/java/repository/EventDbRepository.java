package repository;

import domain.*;
import domain.Page;
import domain.Pageable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class EventDbRepository implements Repository<Long, Event> {
    private final String url;
    private final String username;
    private final String password;
    private final Repository<Long, User> userRepo;
    private static final Logger logger = LoggerFactory.getLogger(EventDbRepository.class);

    public EventDbRepository(String url, String username, String password, Repository<Long, User> userRepo) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.userRepo = userRepo;
    }

    private void loadSubscribers(Event event) {
        String sql = "SELECT id_user FROM event_subscribers WHERE id_event = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, event.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Long userId = rs.getLong("id_user");
                    userRepo.findById(userId).ifPresent(event::subscribe);
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la citirea abonatilor: {}", e.getMessage());
        }
    }

    private Event extractEvent(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("id");
        String nume = resultSet.getString("nume");
        String type = resultSet.getString("type");

        // --- MODIFICARE: Citim noile câmpuri ---
        String description = resultSet.getString("description");
        Timestamp timestamp = resultSet.getTimestamp("date");
        LocalDateTime date = (timestamp != null) ? timestamp.toLocalDateTime() : null;
        // ---------------------------------------

        String candidatiIdsCSV = resultSet.getString("candidati_ids");
        String distanteCSV = resultSet.getString("distante");

        List<Duck> candidati = new ArrayList<>();
        if (candidatiIdsCSV != null && !candidatiIdsCSV.isEmpty()) {
            List<Long> ids = Arrays.stream(candidatiIdsCSV.split(","))
                    .map(Long::parseLong)
                    .toList();
            for (Long uid : ids) {
                userRepo.findById(uid).ifPresent(u -> {
                    if (u instanceof Duck d) candidati.add(d);
                });
            }
        }

        double[] distante = new double[0];
        if (distanteCSV != null && !distanteCSV.isEmpty()) {
            distante = Arrays.stream(distanteCSV.split(","))
                    .mapToDouble(Double::parseDouble)
                    .toArray();
        }

        Event event = switch (type) {
            // Nota: Dacă și constructorii de la Race au fost modificați, trebuie actualizați și aici.
            // Momentan presupunem că doar Event-ul generic a fost schimbat.
            case "SWIMMING_RACE" -> new SwimmingRaceEvent(id, nume, candidati, distante);
            case "FLYING_RACE" -> new FlyingRaceEvent(id, nume, candidati, distante);

            // --- MODIFICARE: Constructorul cu 4 parametri ---
            case "EVENT" -> new Event(id, nume, description, date);

            default -> throw new IllegalArgumentException("Tip eveniment necunoscut: " + type);
        };

        loadSubscribers(event);
        return event;
    }

    @Override
    public void add(Event entity) {
        // --- MODIFICARE: SQL Insert cu description si date ---
        String sql = "INSERT INTO events (id, nume, description, date, type, candidati_ids, distante) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, entity.getId());
            ps.setString(2, entity.getNume());

            // Setăm descrierea
            ps.setString(3, entity.getDescription());

            // Setăm data (convertim din LocalDateTime în SQL Timestamp)
            if (entity.getDate() != null) {
                ps.setTimestamp(4, Timestamp.valueOf(entity.getDate()));
            } else {
                ps.setNull(4, Types.TIMESTAMP);
            }

            String type;
            String candidatiIds = null;
            String distanteCSV = null;

            if (entity instanceof RaceEvent raceEvent) {
                if (raceEvent instanceof SwimmingRaceEvent) type = "SWIMMING_RACE";
                else if (raceEvent instanceof FlyingRaceEvent) type = "FLYING_RACE";
                else type = "RACE_EVENT";

                candidatiIds = raceEvent.getCandidati().stream()
                        .map(Duck::getId)
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));

                distanteCSV = Arrays.stream(raceEvent.getDistanteBalize())
                        .mapToObj(String::valueOf)
                        .collect(Collectors.joining(","));

                // Parametrii 6 și 7
                ps.setString(6, candidatiIds);
                ps.setString(7, distanteCSV);

            } else {
                type = "EVENT";
                ps.setNull(6, Types.LONGVARCHAR);
                ps.setNull(7, Types.LONGVARCHAR);
            }

            // Parametrul 5 este tipul
            ps.setString(5, type);

            ps.executeUpdate();
            logger.info("Eveniment adaugat in DB: {}", entity.getNume());

        } catch (SQLException e) {
            throw new RuntimeException("Eroare la adaugarea evenimentului: " + e.getMessage());
        }
    }

    @Override
    public Optional<Event> findById(Long id) {
        String sql = "SELECT * FROM events WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(extractEvent(rs));
            }

        } catch (SQLException e) {
            logger.error("Eroare la cautarea evenimentului: {}", e.getMessage());
        }

        return Optional.empty();
    }

    @Override
    public List<Event> findAll() {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                events.add(extractEvent(rs));
            }

        } catch (SQLException e) {
            logger.error("Eroare la citirea evenimentelor: {}", e.getMessage());
        }

        return events;
    }

    @Override
    public Page<Event> findAll(Pageable pageable) {
        throw new UnsupportedOperationException("Paginarea nu este implementată pentru EventDbRepository.");
    }

    @Override
    public void update(Event entity) {
        // --- MODIFICARE: Update SQL cu description si date ---
        String sqlEvent = "UPDATE events SET nume = ?, description = ?, date = ?, type = ?, candidati_ids = ?, distante = ? WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sqlEvent)) {

            ps.setString(1, entity.getNume());

            // Descriere și Data
            ps.setString(2, entity.getDescription());
            if (entity.getDate() != null) {
                ps.setTimestamp(3, Timestamp.valueOf(entity.getDate()));
            } else {
                ps.setNull(3, Types.TIMESTAMP);
            }

            String type;
            String candidatiIds = null;
            String distanteCSV = null;

            if (entity instanceof RaceEvent raceEvent) {
                if (raceEvent instanceof SwimmingRaceEvent) type = "SWIMMING_RACE";
                else if (raceEvent instanceof FlyingRaceEvent) type = "FLYING_RACE";
                else type = "RACE_EVENT";

                candidatiIds = raceEvent.getCandidati().stream()
                        .map(Duck::getId)
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));

                distanteCSV = Arrays.stream(raceEvent.getDistanteBalize())
                        .mapToObj(String::valueOf)
                        .collect(Collectors.joining(","));

                ps.setString(5, candidatiIds);
                ps.setString(6, distanteCSV);
            } else {
                type = "EVENT";
                ps.setNull(5, Types.LONGVARCHAR);
                ps.setNull(6, Types.LONGVARCHAR);
            }

            ps.setString(4, type);
            ps.setLong(7, entity.getId()); // ID-ul e ultimul parametru (7)

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea evenimentului: " + e.getMessage());
        }

        // Partea cu subscriberi rămâne neschimbată
        String delSQL = "DELETE FROM event_subscribers WHERE id_event = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(delSQL)) {
            ps.setLong(1, entity.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Eroare la stergerea abonatilor: {}", e.getMessage());
        }

        String insertSQL = "INSERT INTO event_subscribers (id_event, id_user) VALUES (?, ?)";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(insertSQL)) {

            for (User user : entity.getSubscribers()) {
                ps.setLong(1, entity.getId());
                ps.setLong(2, user.getId());
                ps.addBatch();
            }
            ps.executeBatch();

        } catch (SQLException e) {
            logger.error("Eroare la adaugarea abonatilor: {}", e.getMessage());
        }
    }

    // DOAR DACĂ AI EROARE DE SQL, modifică în EventDbRepository:
    @Override
    public void delete(Long id) {
        // 1. Ștergem mai întâi legăturile din tabela de abonați
        String sqlSubs = "DELETE FROM event_subscribers WHERE id_event = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sqlSubs)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            // Ignorăm sau logăm eroarea
        }

        // 2. Acum ștergem evenimentul propriu-zis
        String sql = "DELETE FROM events WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}