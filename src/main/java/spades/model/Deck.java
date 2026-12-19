package spades.model;

import java.util.*;
import spades.util.RandomSource;

public class Deck {
    private final List<Card> cards = new ArrayList<>();
    private final RandomSource rng;

    public Deck(RandomSource rng) {
        this.rng = rng;
        reset();
    }

    public void reset() {
        cards.clear();
        for (Suit s : Suit.values()) {
            for (Rank r : Rank.values()) {
                cards.add(new Card(s, r));
            }
        }
    }

    public void shuffle() { rng.shuffle(cards); }

    public Card deal() {
        if (cards.isEmpty()) throw new IllegalStateException("Deck empty");
        return cards.remove(cards.size() - 1);
    }
}