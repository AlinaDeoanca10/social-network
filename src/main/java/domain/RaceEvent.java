package domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Devine o clasa abstracta de baza pentru orice tip de cursa.
 */
public abstract class RaceEvent extends Event {
    protected List<Duck> candidati;
    protected List<Duck> participantiSelectati;
    protected double[] distanteBalize; // Le putem numi "puncte de control"

    public RaceEvent(Long id, String nume, List<Duck> candidati, double[] distanteBalize) {
        super(id, nume, "Cursă (Fără descriere)", null);
        this.candidati = candidati;
        this.distanteBalize = distanteBalize;
        this.participantiSelectati = new ArrayList<>();
    }



    // NOU: Getter adăugat pentru a permite Repository-ului să citească candidații
    public List<Duck> getCandidati() {
        return candidati;
    }

    // NOU: Getter adăugat pentru a permite Repository-ului să citească distanțele
    public double[] getDistanteBalize() {
        return distanteBalize;
    }

    /**
     * Aceasta metoda devine abstracta.
     * Fiecare tip de cursa (inot, zbor) o va implementa diferit.
     */
    public abstract void ruleazaCursa();
}