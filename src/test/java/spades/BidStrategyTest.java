package spades;

import org.junit.jupiter.api.*;
import spades.model.*;
import spades.strategy.*;
import static org.junit.jupiter.api.Assertions.*;

class BidStrategyTest {

    @Test
    void aggressiveStrategyBidsHigherWithStrongHand() {
        Player p = new Player(0, "Test", true);
        for (int i = 0; i < 5; i++) p.addCard(new Card(Suit.SPADES, Rank.ACE));
        p.addCard(new Card(Suit.HEARTS, Rank.KING));
        p.addCard(new Card(Suit.DIAMONDS, Rank.QUEEN));
        int bid = new AggressiveBidStrategy().decideBid(p);
        assertTrue(bid >= 3);
    }

    @Test
    void nilStrategyBidsNilWithWeakHand() {
        Player p = new Player(0, "Test", true);
        p.addCard(new Card(Suit.CLUBS, Rank.TWO));
        p.addCard(new Card(Suit.DIAMONDS, Rank.THREE));
        p.addCard(new Card(Suit.HEARTS, Rank.FOUR));
        int bid = new NilBidStrategy().decideBid(p);
        assertEquals(-1, bid);
    }

    @Test
    void conservativeStrategyBidsLow() {
        Player p = new Player(0, "Test", true);
        p.addCard(new Card(Suit.SPADES, Rank.TWO));
        p.addCard(new Card(Suit.CLUBS, Rank.THREE));
        int bid = new ConservativeBidStrategy().decideBid(p);
        assertTrue(bid >= 1 && bid <= 3);
    }

    @Test
    void aggressiveOnEmptyHandReturnsAtLeastOne() {
        Player p = new Player(0, "Empty", true);
        int bid = new AggressiveBidStrategy().decideBid(p);
        assertTrue(bid >= 1 && bid <= 13);
    }

    @Test
    void conservativeOnStrongHandDoesNotOverbid() {
        Player p = new Player(0, "Strong", true);
        for (int i = 0; i < 5; i++) p.addCard(new Card(Suit.SPADES, Rank.ACE));
        int bid = new ConservativeBidStrategy().decideBid(p);
        assertTrue(bid >= 1 && bid <= 13);
    }

    @Test
    void nilStrategyDoesNotBidNilWithTwoSpades() {
        Player p = new Player(0, "TwoSpades", true);
        p.addCard(new Card(Suit.SPADES, Rank.TWO));
        p.addCard(new Card(Suit.SPADES, Rank.THREE));
        int bid = new NilBidStrategy().decideBid(p);
        assertNotEquals(-1, bid);
    }

    @Test
    void aggressiveBidNeverExceedsThirteen() {
        Player p = new Player(0, "Max", true);
        for (int i = 0; i < 13; i++) p.addCard(new Card(Suit.SPADES, Rank.ACE));
        int bid = new AggressiveBidStrategy().decideBid(p);
        assertTrue(bid <= 13);
    }
}