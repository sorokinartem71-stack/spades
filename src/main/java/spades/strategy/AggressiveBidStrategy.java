package spades.strategy;

import spades.model.*;

public class AggressiveBidStrategy implements BidStrategy {
    @Override
    public int decideBid(Player player) {
        long spades = player.getHand().stream().filter(Card::isSpade).count();
        long highCards = player.getHand().stream()
                .filter(c -> c.rank().getValue() >= 11).count();
        int estimate = (int) (spades + highCards / 2);
        return Math.min(13, Math.max(1, estimate));
    }
}