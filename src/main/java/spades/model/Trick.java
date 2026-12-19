package spades.model;

import java.util.*;

public class Trick {
    private final List<Card> cards = new ArrayList<>();
    private final List<Player> players = new ArrayList<>();
    private Suit ledSuit;

    public void addPlay(Player player, Card card) {
        if (ledSuit == null) ledSuit = card.suit();
        cards.add(card);
        players.add(player);
    }

    public Player getWinner() {
        Card best = null;
        Player winner = null;
        for (int i = 0; i < cards.size(); i++) {
            Card c = cards.get(i);
            if (best == null) { best = c; winner = players.get(i); continue; }
            if (c.isSpade() && !best.isSpade()) { best = c; winner = players.get(i); }
            else if (c.isSpade() == best.isSpade()
                    && c.suit() == best.suit()
                    && c.rank().getValue() > best.rank().getValue()) {
                best = c; winner = players.get(i);
            }
        }
        return winner;
    }

    public Suit getLedSuit() { return ledSuit; }
    public List<Player> getPlayers() { return players; }
    public void clear() { cards.clear(); players.clear(); ledSuit = null; }
}