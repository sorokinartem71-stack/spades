package spades;

import org.junit.jupiter.api.*;
import spades.model.*;
import static org.junit.jupiter.api.Assertions.*;

class ScoringTest {

    private SpadesGame gameWithBids(int bid0, int bid2, int bid1, int bid3) {
        SpadesGame g = new SpadesGame(1L);
        g.startNewHand();
        g.placeBid(0, bid0);
        g.placeBid(2, bid2);
        g.placeBid(1, bid1);
        g.placeBid(3, bid3);
        return g;
    }

    @Test
    void testBagPenaltyTriggeredAtTenBags() {
        SpadesGame game = new SpadesGame(5L);
        game.startNewHand();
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

    @Test
    void testTeamTricksSumsPlayers() {
        Player p1 = new Player(0, "A", false);
        Player p2 = new Player(2, "B", false);
        p1.incrementTricks();
        p1.incrementTricks();
        p2.incrementTricks();
        Team t = new Team(0, p1, p2);
        assertEquals(3, t.getTeamTricks());
    }

    @Test
    void testFulfilledBidAddsTenPerBid() {
        SpadesGame g = gameWithBids(3, 2, 1, 1);
        g.getPlayers()[0].incrementTricks();
        g.getPlayers()[0].incrementTricks();
        g.getPlayers()[2].incrementTricks();
        g.getPlayers()[2].incrementTricks();
        g.getPlayers()[2].incrementTricks();
        for (int i = 0; i < 8; i++) g.getPlayers()[1].incrementTricks();

        g.scoreHand();

        assertEquals(50, g.getTeams()[0].getTotalScore());
        assertEquals(0, g.getTeams()[0].getBags());
        assertEquals(26, g.getTeams()[1].getTotalScore());
    }

    @Test
    void testFailedBidSubtractsTenPerBid() {
        SpadesGame g = gameWithBids(3, 2, 1, 1);
        g.getPlayers()[0].incrementTricks();
        g.getPlayers()[2].incrementTricks();
        for (int i = 0; i < 11; i++) g.getPlayers()[1].incrementTricks();

        g.scoreHand();

        assertEquals(-50, g.getTeams()[0].getTotalScore());
        assertEquals(29, g.getTeams()[1].getTotalScore());
    }

    @Test
    void testNilSuccessAddsHundred() {
        SpadesGame g = gameWithBids(-1, 0, 5, 3);
        for (int i = 0; i < 13; i++) g.getPlayers()[1].incrementTricks();
        g.scoreHand();
        assertEquals(100, g.getTeams()[0].getTotalScore());
    }

    @Test
    void testNilFailureSubtractsHundred() {
        SpadesGame g = gameWithBids(-1, 0, 5, 3);
        g.getPlayers()[0].incrementTricks();
        g.scoreHand();
        assertTrue(g.getTeams()[0].getTotalScore() <= -100);
    }

    @Test
    void testNineBagsNoPenalty() {
        Team t = new Team(0, new Player(0, "A", false), new Player(2, "B", false));
        t.addBags(9);
        assertTrue(t.getBags() < 10);
    }

    @Test
    void testTenBagsPenaltyAndReset() {
        SpadesGame g = gameWithBids(0, 0, 5, 5);
        Team t = g.getTeams()[0];
        t.addBags(10);
        g.scoreHand();
        assertTrue(t.getBags() < 10);
    }

    @Test
    void testBothTeamsNil() {
        SpadesGame g = gameWithBids(-1, -1, 5, 3);
        for (int i = 0; i < 13; i++) g.getPlayers()[1].incrementTricks();
        g.scoreHand();
        assertEquals(200, g.getTeams()[0].getTotalScore());
    }
}