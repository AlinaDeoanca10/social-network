package service;

import domain.Card;
import domain.Duck;
import domain.TipRata;
import repository.Repository;

import java.util.List;
import java.util.Optional;

public class CardService {
    private final Repository<Long, Card> cardRepo;

    public CardService(Repository<Long, Card> cardRepo) {
        this.cardRepo = cardRepo;
    }

    public void addCard(Card c) {
        cardRepo.add(c);
    }

    public void addDuckToCard(Long cardId, Duck d) {
        Optional<Card> cardOpt = cardRepo.findById(cardId);

        if (cardOpt.isPresent()) {
            Card card = cardOpt.get();

            boolean esteCompatibila = false;

            if (d.getTip() == TipRata.FLYING_AND_SWIMMING) {
                esteCompatibila = true;
            }
            else if (card.getTip() == TipRata.SWIMMING && d.getTip() == TipRata.SWIMMING) {
                esteCompatibila = true;
            }
            else if (card.getTip() == TipRata.FLYING && d.getTip() == TipRata.FLYING) {
                esteCompatibila = true;
            }

            if (esteCompatibila) {
                card.adaugaRata(d);
                cardRepo.update(card);
                System.out.println("Succes: Rata a fost adaugata in card.");
            } else {
                System.out.println("Eroare: Rata de tip " + d.getTip() +
                        " nu poate intra intr-un card de tip " + card.getTip() + "!");
            }
        }
    }

    public void removeDuckFromCard(Long cardId, Duck d) {
        cardRepo.findById(cardId).ifPresent(card -> {
            card.eliminaRata(d);
            cardRepo.update(card);
        });
    }

    public List<Card> getAllCards() {
        return cardRepo.findAll();
    }

    public Optional<Card> findById(Long id) {
        return cardRepo.findById(id);
    }
}