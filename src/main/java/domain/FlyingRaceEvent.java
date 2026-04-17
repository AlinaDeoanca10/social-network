package domain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class FlyingRaceEvent extends RaceEvent {

    public FlyingRaceEvent(Long id, String nume, List<Duck> candidati, double[] distanteCheckpoints) {
        super(id, nume, candidati, distanteCheckpoints);
    }

    @Override
    public void ruleazaCursa() {
        System.out.println("Filtrare candidati pentru Cursa de ZBOR");
        List<Duck> zburatori = new ArrayList<>();

        for (Duck d : candidati) {
            if (d.getTip() == TipRata.FLYING || d.getTip() == TipRata.FLYING_AND_SWIMMING) {
                zburatori.add(d);
            } else {
                System.out.println(" -> Rata " + d.getUsername() + " (" + d.getTip() + ") a fost RESPINSA (nu stie sa zboare).");
            }
        }

        zburatori.sort(Comparator.comparingDouble(Duck::getViteza).reversed());

        Arrays.sort(distanteBalize);

        int M = distanteBalize.length;
        if (zburatori.size() < M) {
            System.out.println("Eroare: Nu sunt suficiente rate zburatoare pentru cursa!");
            return;
        }

        this.participantiSelectati = zburatori.subList(0, M);

        System.out.println("START CURSA ZBOR: " + getNume() + " ===");
        System.out.println("Participanți calificați: " + participantiSelectati.size());

        double timpMaximCursa = 0;

        for (int i = 0; i < M; i++) {
            Duck d = participantiSelectati.get(i);
            double distanta = distanteBalize[i];

            double timp = (2 * distanta) / d.getViteza();

            System.out.printf("Traseu %d: %s (Tip: %s) - Viteza: %.1f - Timp: %.3fs%n",
                    (i + 1), d.getUsername(), d.getTip(), d.getViteza(), timp);

            if (timp > timpMaximCursa) {
                timpMaximCursa = timp;
            }
        }

        System.out.printf("--- Timp total cursa: %.3fs ---%n", timpMaximCursa);
        notifySubscribers("Cursa de Zbor '" + getNume() + "' s-a incheiat!");
    }
}