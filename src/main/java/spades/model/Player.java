package spades.model;

import java.util.*;
import spades.strategy.BidStrategy;

public class Player {
    private final int id;
    private final String name;
    private final List<Card> hand = new ArrayList<>();
    private int bid;
    private int tricksWon;
    private boolean isBot;
    private BidStrategy strategy;

    public Player(int id, String name, boolean isBot) {
        this.id = id;
        this.name = name;
        this.isBot = isBot;
    }

    public void addCard(Card c) { hand.add(c); }
    public void clearHand() { hand.clear(); tricksWon = 0; }
    public List<Card> getHand() { return Collections.unmodifiableList(hand); }
    public void sortHand() {
        hand.sort(Comparator.naturalOrder());
    }

    public Card playCard(Card card) {
        if (!hand.contains(card)) throw new IllegalArgumentException("Card not in hand");
        hand.remove(card);
        return card;
    }

    public boolean hasSuit(Suit suit) {
        return hand.stream().anyMatch(c -> c.suit() == suit);
    }

    public List<Card> getCardsOfSuit(Suit suit) {
        return hand.stream().filter(c -> c.suit() == suit).toList();
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getBid() { return bid; }
    public void setBid(int bid) { this.bid = bid; }
    public int getTricksWon() { return tricksWon; }
    public void incrementTricks() { tricksWon++; }
    public boolean isBot() { return isBot; }
    public void setBot(boolean bot) { isBot = bot; }
    public BidStrategy getStrategy() { return strategy; }
    public void setStrategy(BidStrategy strategy) { this.strategy = strategy; }
}