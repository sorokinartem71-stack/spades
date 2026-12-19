package spades.io;

import spades.model.*;
import spades.strategy.*;

import java.util.*;
import java.util.stream.*;

public class TournamentRunner {

    public record TournamentResult(
            int gamesPlayed,
            Map<String, Integer> winsByTeam,
            int totalBagPenalties,
            double avgBagsPerGame
    ) {}

    public TournamentResult run(int games, long baseSeed) {
        Map<String, Integer> wins = new HashMap<>();
        int totalBags = 0;

        BidStrategy[] strategies = {
                new AggressiveBidStrategy(),
                new ConservativeBidStrategy(),
                new NilBidStrategy()
        };

        for (int g = 0; g < games; g++) {
            SpadesGame game = new SpadesGame(baseSeed + g);

            for (int i = 0; i < 4; i++) {
                game.getPlayers()[i].setBot(true);
                game.getPlayers()[i].setStrategy(strategies[(g + i) % strategies.length]);
            }

            int hands = 0;
            while (!game.isGameOver() && hands < 200) {
                game.startNewHand();
                for (Player p : game.getPlayers()) {
                    game.placeBid(p.getId(), p.getStrategy().decideBid(p));
                }
                while (game.getPlayers()[0].getHand().size() > 0) {
                    int cur = game.getCurrentPlayerIndex();
                    Player p = game.getPlayers()[cur];
                    Card card = chooseCard(game, p);
                    game.playCard(cur, card);
                }
                game.scoreHand();
                hands++;
            }

            Team winner = game.getTeams()[0].getTotalScore() > game.getTeams()[1].getTotalScore()
                    ? game.getTeams()[0] : game.getTeams()[1];
            wins.merge("Team" + winner.getId(), 1, Integer::sum);

            totalBags += Arrays.stream(game.getTeams()).mapToInt(Team::getBags).sum();
        }

        return new TournamentResult(games, wins, 0, (double) totalBags / games);
    }

    private Card chooseCard(SpadesGame game, Player p) {
        Suit led = game.getCurrentTrick().getLedSuit();
        if (led != null && p.hasSuit(led)) {
            return p.getCardsOfSuit(led).stream()
                    .min(Comparator.naturalOrder()).orElseThrow();
        }
        boolean hasNonSpade = p.getHand().stream().anyMatch(c -> !c.isSpade());
        Stream<Card> candidates = p.getHand().stream();
        if (!game.isSpadesBroken() && hasNonSpade) {
            candidates = candidates.filter(c -> !c.isSpade());
        }
        return candidates.min(Comparator.naturalOrder()).orElseThrow();
    }
}