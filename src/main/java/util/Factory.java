package util;

import domain.*;

public class Factory {

    public static User createPerson(Long id, String username, String email, String password,
                                    String nume, String prenume, String ocupatie, double empatie) {
        return new Person(id, username, email, password, nume, prenume, ocupatie, empatie);
    }
    public static User createDuck(Long id, String username, String email, String password,
                                  TipRata tip, double viteza, double rezistenta) {
        return new Duck(id, username, email, password, tip, viteza, rezistenta);
    }

    public static Event createEvent(Long id, String nume) {
        // Folosim constructorul nou, dar punem valori "dummy" pentru ce nu avem
        return new Event(id, nume, "Event creat din Factory", null);
    }

    public static Event createSwimmingRaceEvent(Long id, String nume, java.util.List<Duck> candidati, double[] distante) {
        return new SwimmingRaceEvent(id, nume, candidati, distante);
    }

    public static Event createFlyingRaceEvent(Long id, String nume, java.util.List<Duck> candidati, double[] distante) {
        return new FlyingRaceEvent(id, nume, candidati, distante);
    }

}