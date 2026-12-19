package spades.model;

import java.util.*;
import spades.util.RandomSource;

public class SpadesGame {
    private final RandomSource rng;
    private final Player[] players = new Player[4];
    private final Team[] teams = new Team[2];
    private final Deck deck;
    private final Trick currentTrick = new Trick();
    private final GameState state = new GameState();

    private int currentPlayerIndex;
    private boolean spadesBroken;
    private int handNumber;
    private static final int WINNING_SCORE = 500;
    private static final int BAG_PENALTY_THRESHOLD = 10;
    private static final int BAG_PENALTY = 100;

    public SpadesGame(long seed) {
        this.rng = new RandomSource(seed);
        this.deck = new Deck(rng);
        for (int i = 0; i < 4; i++) {
            players[i] = new Player(i, "P" + i, false);
        }
        teams[0] = new Team(0, players[0], players[2]);
        teams[1] = new Team(1, players[1], players[3]);
    }

    public void startNewHand() {
        handNumber++;
        state.clear();
        spadesBroken = false;
        currentTrick.clear();
        deck.reset();
        deck.shuffle();

        for (Player p : players) p.clearHand();
        for (int i = 0; i < 52; i++) {
            players[i % 4].addCard(deck.deal());
        }
        for (Player p : players) {
            p.sortHand();
        }
        state.record(GameEvent.HAND_DEALT, "Hand " + handNumber);
        currentPlayerIndex = 0;
    }

    public void placeBid(int playerId, int bid) {
        if (bid < -1 || bid > 13) throw new IllegalArgumentException("Invalid bid");
        players[playerId].setBid(bid);
        state.record(GameEvent.BID_PLACED,
                players[playerId].getName() + " bid " + (bid == -1 ? "NIL" : bid));
    }

    public void playCard(int playerId, Card card) {
        Player player = players[playerId];
        if (playerId != currentPlayerIndex)
            throw new IllegalStateException("Not this player's turn");

        validatePlay(player, card);
        player.playCard(card);

        if (card.isSpade() && !spadesBroken) {
            spadesBroken = true;
            state.record(GameEvent.SPADES_BROKEN, "Spades broken by " + player.getName());
        }

        currentTrick.addPlay(player, card);
        state.record(GameEvent.CARD_PLAYED, player.getName() + " played " + card);

        if (currentTrick.getPlayers().size() == 4) {
            Player winner = currentTrick.getWinner();
            winner.incrementTricks();
            state.record(GameEvent.TRICK_WON, winner.getName() + " wins trick");
            currentPlayerIndex = winner.getId();
            currentTrick.clear();
        } else {
            currentPlayerIndex = (currentPlayerIndex + 1) % 4;
        }
    }

    private void validatePlay(Player player, Card card) {
        if (!player.getHand().contains(card))
            throw new IllegalArgumentException("Card not in hand");

        Suit led = currentTrick.getLedSuit();
        if (led != null && player.hasSuit(led) && card.suit() != led) {
            throw new IllegalArgumentException("Must follow suit: " + led);
        }

        if (led == null && card.isSpade() && !spadesBroken) {
            boolean hasNonSpade = player.getHand().stream().anyMatch(c -> !c.isSpade());
            if (hasNonSpade) {
                throw new IllegalArgumentException("Cannot lead spades before broken");
            }
        }
    }

    public void scoreHand() {
        for (Team team : teams) {
            int tricks = team.getTeamTricks();
            int scoreDelta = 0;

            for (Player p : team.getPlayers()) {
                if (p.getBid() == -1) {
                    scoreDelta += (p.getTricksWon() == 0) ? 100 : -100;
                }
            }

            int nonNilBid = 0;
            for (Player p : team.getPlayers()) {
                if (p.getBid() > 0) nonNilBid += p.getBid();
            }

            if (nonNilBid > 0) {
                if (tricks >= nonNilBid) {
                    scoreDelta += nonNilBid * 10;
                    int bagsThisHand = tricks - nonNilBid;
                    scoreDelta += bagsThisHand;
                    team.addBags(bagsThisHand);
                } else {
                    scoreDelta -= nonNilBid * 10;
                }
            }

            if (team.getBags() >= BAG_PENALTY_THRESHOLD) {
                scoreDelta -= BAG_PENALTY;
                team.resetBags();
                state.record(GameEvent.BAG_PENALTY, "Team " + team.getId() + " penalized -100");
            }

            team.addScore(scoreDelta);
            state.record(GameEvent.HAND_SCORED,
                    "Team " + team.getId() + ": tricks=" + tricks + " delta=" + scoreDelta);
        }

        if (isGameOver()) {
            state.record(GameEvent.GAME_OVER, "Game ended");
        }
    }

    public boolean isGameOver() {
        return teams[0].getTotalScore() >= WINNING_SCORE
                || teams[1].getTotalScore() >= WINNING_SCORE;
    }

    public Player[] getPlayers() { return players; }
    public Team[] getTeams() { return teams; }
    public GameState getState() { return state; }
    public int getCurrentPlayerIndex() { return currentPlayerIndex; }
    public boolean isSpadesBroken() { return spadesBroken; }
    public int getHandNumber() { return handNumber; }
    public Trick getCurrentTrick() { return currentTrick; }
}