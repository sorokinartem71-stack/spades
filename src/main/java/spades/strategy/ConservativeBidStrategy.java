package spades.strategy;

import spades.model.*;

public class ConservativeBidStrategy implements BidStrategy {
    @Override
    public int decideBid(Player player) {
        long spades = player.getHand().stream().filter(Card::isSpade).count();
        long aces = player.getHand().stream()
                .filter(c -> c.rank() == Rank.ACE).count();
        int estimate = (int) ((spades + aces) / 2);
        return Math.max(1, estimate);
    }
}