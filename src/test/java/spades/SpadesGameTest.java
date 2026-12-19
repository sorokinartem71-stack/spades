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
}