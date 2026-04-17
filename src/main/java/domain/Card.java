package domain;

import java.util.ArrayList;
import java.util.List;

public class Card implements HasId<Long> {
    private Long id;
    private String numeCard;
    private TipRata tip;
    private List<Duck> membri = new ArrayList<>();

    public Card(Long id, String numeCard, TipRata tip) {
        this.id = id;
        this.numeCard = numeCard;
        this.tip = tip;
    }

    @Override
    public Long getId() { return id; }

    public String getNumeCard() { return numeCard; }

    public TipRata getTip() { return tip; }

    public List<Duck> getMembri() {
        return new ArrayList<>(membri);
    }

    public void adaugaRata(Duck d) {
        membri.add(d);
    }

    public void eliminaRata(Duck d) {
        membri.remove(d);
    }

    public double getPerformantaMedie() {
        if (membri.isEmpty()) return 0;
        return membri.stream()
                .mapToDouble(d -> (d.getViteza() + d.getRezistenta()) / 2)
                .average()
                .orElse(0);
    }

    @Override
    public String toString() {
        return "Card{id=" + id +
                ", nume='" + numeCard + '\'' +
                ", tip=" + tip +
                ", membri=" + membri.size() +
                ", perf_medie=" + String.format("%.2f", getPerformantaMedie()) +
                '}';
    }
}