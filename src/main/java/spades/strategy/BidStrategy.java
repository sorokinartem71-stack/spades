package spades.strategy;

import spades.model.Player;

public interface BidStrategy {
    int decideBid(Player player);
}