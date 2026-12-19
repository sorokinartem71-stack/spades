package spades.model;

public class Team {
    private final int id;
    private final Player[] players = new Player[2];
    private int totalScore;
    private int bags;

    public Team(int id, Player p1, Player p2) {
        this.id = id;
        players[0] = p1;
        players[1] = p2;
    }

    public int getTeamBid() {
        return players[0].getBid() + players[1].getBid();
    }

    public int getTeamTricks() {
        return players[0].getTricksWon() + players[1].getTricksWon();
    }

    public void addScore(int delta) { totalScore += delta; }
    public void addBags(int count) { bags += count; }
    public void resetBags() { bags = 0; }

    public int getId() { return id; }
    public int getTotalScore() { return totalScore; }
    public int getBags() { return bags; }
    public Player[] getPlayers() { return players; }
}