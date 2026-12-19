package spades.strategy;

import spades.model.*;

public class NilBidStrategy implements BidStrategy {
    @Override
    public int decideBid(Player player) {
        long spades = player.getHand().stream().filter(Card::isSpade).count();
        long highCards = player.getHand().stream()
                .filter(c -> c.rank().getValue() >= 12).count();
        if (spades <= 1 && highCards == 0) return -1;
        return Math.max(1, (int) ((spades + highCards) / 2));
    }
}