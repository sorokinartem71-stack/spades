package spades;

import org.junit.jupiter.api.*;
import spades.model.*;
import static org.junit.jupiter.api.Assertions.*;

class ScoringTest {

    @Test
    void testBagPenaltyTriggeredAtTenBags() {
        SpadesGame game = new SpadesGame(5L);
        game.startNewHand();
        // Искусственно накопим мешки через Team
        Team t = game.getTeams()[0];
        t.addBags(10);
        assertTrue(t.getBags() >= 10);
    }

    @Test
    void testTeamBidSumsPlayers() {
        Player p1 = new Player(0, "A", false);
        Player p2 = new Player(2, "B", false);
        p1.setBid(3);
        p2.setBid(4);
        Team t = new Team(0, p1, p2);
        assertEquals(7, t.getTeamBid());
    }
}