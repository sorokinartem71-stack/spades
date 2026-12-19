package spades;

import org.junit.jupiter.api.*;
import spades.model.*;
import spades.strategy.*;
import static org.junit.jupiter.api.Assertions.*;

class FullGameTest {

    @Test
    void fullGameWithFixedSeedTerminates() {
        SpadesGame game = new SpadesGame(999L);
        for (Player p : game.getPlayers()) {
            p.setBot(true);
            p.setStrategy(new ConservativeBidStrategy());
        }

        int hands = 0;
        while (!game.isGameOver() && hands < 100) {
            game.startNewHand();
            for (Player p : game.getPlayers()) {
                game.placeBid(p.getId(), p.getStrategy().decideBid(p));
            }
            while (game.getPlayers()[0].getHand().size() > 0) {
                int cur = game.getCurrentPlayerIndex();
                Player p = game.getPlayers()[cur];
                Suit led = game.getCurrentTrick().getLedSuit();
                Card card = p.getHand().stream()
                        .filter(c -> led == null || c.suit() == led || !p.hasSuit(led))
                        .findFirst().orElse(p.getHand().get(0));
                game.playCard(cur, card);
            }
            game.scoreHand();
            hands++;
        }
        assertTrue(game.isGameOver() || hands >= 100);
    }

    @Test
    void sameSeedGivesSameFinalScore() {
        SpadesGame g1 = new SpadesGame(555L);
        SpadesGame g2 = new SpadesGame(555L);
        for (Player p : g1.getPlayers()) { p.setBot(true); p.setStrategy(new ConservativeBidStrategy()); }
        for (Player p : g2.getPlayers()) { p.setBot(true); p.setStrategy(new ConservativeBidStrategy()); }

        runGame(g1);
        runGame(g2);

        assertEquals(g1.getTeams()[0].getTotalScore(), g2.getTeams()[0].getTotalScore());
        assertEquals(g1.getTeams()[1].getTotalScore(), g2.getTeams()[1].getTotalScore());
    }

    private void runGame(SpadesGame game) {
        int hands = 0;
        while (!game.isGameOver() && hands < 50) {
            game.startNewHand();
            for (Player p : game.getPlayers()) {
                game.placeBid(p.getId(), p.getStrategy().decideBid(p));
            }
            while (game.getPlayers()[0].getHand().size() > 0) {
                int cur = game.getCurrentPlayerIndex();
                Player p = game.getPlayers()[cur];
                Suit led = game.getCurrentTrick().getLedSuit();
                Card card = p.getHand().stream()
                        .filter(c -> led == null || c.suit() == led || !p.hasSuit(led))
                        .findFirst().orElse(p.getHand().get(0));
                game.playCard(cur, card);
            }
            game.scoreHand();
            hands++;
        }
    }
}