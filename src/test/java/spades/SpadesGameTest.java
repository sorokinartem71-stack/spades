package spades;

import org.junit.jupiter.api.*;
import spades.model.*;
import static org.junit.jupiter.api.Assertions.*;

class SpadesGameTest {

    @Test
    void testCannotLeadSpadesBeforeBroken() {
        SpadesGame game = new SpadesGame(1L);
        game.startNewHand();
        Player p0 = game.getPlayers()[0];
        boolean hasNonSpade = p0.getHand().stream().anyMatch(c -> !c.isSpade());
        Card spade = p0.getHand().stream().filter(Card::isSpade).findFirst().orElse(null);
        if (hasNonSpade && spade != null) {
            assertThrows(IllegalArgumentException.class, () -> game.playCard(0, spade));
        }
    }

    @Test
    void testMustFollowSuit() {
        SpadesGame game = new SpadesGame(2L);
        game.startNewHand();
        Player p0 = game.getPlayers()[0];
        Card lead = p0.getHand().get(0);
        game.playCard(0, lead);

        Player p1 = game.getPlayers()[1];
        if (p1.hasSuit(lead.suit())) {
            Card wrong = p1.getHand().stream()
                    .filter(c -> c.suit() != lead.suit()).findFirst().orElse(null);
            if (wrong != null) {
                assertThrows(IllegalArgumentException.class, () -> game.playCard(1, wrong));
            }
        }
    }

    @Test
    void testSameSeedSameDeal() {
        SpadesGame g1 = new SpadesGame(123L);
        SpadesGame g2 = new SpadesGame(123L);
        g1.startNewHand();
        g2.startNewHand();
        for (int i = 0; i < 4; i++) {
            assertEquals(g1.getPlayers()[i].getHand(), g2.getPlayers()[i].getHand());
        }
    }

    @Test
    void testInvalidBidThrows() {
        SpadesGame game = new SpadesGame(1L);
        assertThrows(IllegalArgumentException.class, () -> game.placeBid(0, 14));
        assertThrows(IllegalArgumentException.class, () -> game.placeBid(0, -2));
    }

    @Test
    void testWrongPlayerTurnThrows() {
        SpadesGame game = new SpadesGame(1L);
        game.startNewHand();
        Player p1 = game.getPlayers()[1];
        Card card = p1.getHand().get(0);
        assertThrows(IllegalStateException.class, () -> game.playCard(1, card));
    }

    @Test
    void testPlayCardNotInHandThrows() {
        SpadesGame game = new SpadesGame(1L);
        game.startNewHand();
        Card fake = new Card(Suit.SPADES, Rank.ACE);
        Player p0 = game.getPlayers()[0];
        if (!p0.getHand().contains(fake)) {
            assertThrows(IllegalArgumentException.class, () -> game.playCard(0, fake));
        }
    }

    @Test
    void testCanDiscardAnySuitWhenVoid() {
        SpadesGame game = new SpadesGame(7L);
        game.startNewHand();
        Player p0 = game.getPlayers()[0];
        Card lead = p0.getHand().get(0);
        game.playCard(0, lead);
        Player p1 = game.getPlayers()[1];
        if (!p1.hasSuit(lead.suit())) {
            Card any = p1.getHand().get(0);
            assertDoesNotThrow(() -> game.playCard(1, any));
        }
    }

    @Test
    void testSpadesBrokenFlagInitiallyFalse() {
        SpadesGame game = new SpadesGame(1L);
        game.startNewHand();
        assertFalse(game.isSpadesBroken());
    }

    @Test
    void testTwoDifferentSeedsGiveDifferentDeals() {
        SpadesGame g1 = new SpadesGame(1L);
        SpadesGame g2 = new SpadesGame(2L);
        g1.startNewHand();
        g2.startNewHand();
        assertNotEquals(g1.getPlayers()[0].getHand(), g2.getPlayers()[0].getHand());
    }

    @Test
    void testHandNumberIncrements() {
        SpadesGame game = new SpadesGame(1L);
        game.startNewHand();
        int first = game.getHandNumber();
        game.startNewHand();
        assertEquals(first + 1, game.getHandNumber());
    }

    @Test
    void testGameNotOverAtStart() {
        SpadesGame game = new SpadesGame(1L);
        assertFalse(game.isGameOver());
    }

    @Test
    void testBidNilAllowed() {
        SpadesGame game = new SpadesGame(1L);
        game.startNewHand();
        assertDoesNotThrow(() -> game.placeBid(0, -1));
        assertEquals(-1, game.getPlayers()[0].getBid());
    }

    @Test
    void testBidZeroAllowed() {
        SpadesGame game = new SpadesGame(1L);
        game.startNewHand();
        assertDoesNotThrow(() -> game.placeBid(0, 0));
        assertEquals(0, game.getPlayers()[0].getBid());
    }

    @Test
    void testBidThirteenAllowed() {
        SpadesGame game = new SpadesGame(1L);
        game.startNewHand();
        assertDoesNotThrow(() -> game.placeBid(0, 13));
        assertEquals(13, game.getPlayers()[0].getBid());
    }
}