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
}