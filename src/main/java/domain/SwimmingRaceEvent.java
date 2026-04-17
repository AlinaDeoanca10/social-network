package domain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class SwimmingRaceEvent extends RaceEvent {

    public SwimmingRaceEvent(Long id, String nume, List<Duck> candidati, double[] distanteBalize) {
        super(id, nume, candidati, distanteBalize);
    }

    @Override
    public void ruleazaCursa() {
        System.out.println("--- Filtrare candidati pentru Cursa de INOT ---");
        List<Duck> inotatori = new ArrayList<>();

        // Trecem prin toti candidatii si alegem doar pe cei compatibili
        for (Duck d : candidati) {
            if (d.getTip() == TipRata.SWIMMING || d.getTip() == TipRata.FLYING_AND_SWIMMING) {
                inotatori.add(d); // E acceptata (Swimmer sau Both)
            } else {
                System.out.println(" -> Rata " + d.getUsername() + " (" + d.getTip() + ") a fost RESPINSA (nu stie sa inoate).");
            }
        }

        // Logica de sortare (dupa REZISTENTA)
        inotatori.sort(Comparator.comparingDouble(Duck::getRezistenta).reversed());

        Arrays.sort(distanteBalize);

        int M = distanteBalize.length;
        if (inotatori.size() < M) {
            System.out.println("Eroare: Nu sunt suficiente rațe înotătoare pentru a umple cele " + M + " culoare!");
            return;
        }

        this.participantiSelectati = inotatori.subList(0, M);

        System.out.println("=== START CURSA INOT: " + getNume() + " ===");
        System.out.println("Participanți calificați: " + participantiSelectati.size());

        double timpMaximCursa = 0;

        for (int i = 0; i < M; i++) {
            Duck d = participantiSelectati.get(i);
            double distanta = distanteBalize[i];

            // Formula Natație: conteaza REZISTENTA la calificare, dar VITEZA la timp
            double timp = (2 * distanta) / d.getViteza();

            System.out.printf("Culoar %d: %s (Tip: %s) - Rezistenta: %.1f - Timp: %.3fs%n",
                    (i + 1), d.getUsername(), d.getTip(), d.getRezistenta(), timp);

            if (timp > timpMaximCursa) {
                timpMaximCursa = timp;
            }
        }

        System.out.printf("--- Timp total cursa: %.3fs ---%n", timpMaximCursa);
        notifySubscribers("Cursa de Inot '" + getNume() + "' s-a încheiat!");
    }
}