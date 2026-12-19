package spades;

import org.junit.jupiter.api.*;
import spades.io.TournamentRunner;
import static org.junit.jupiter.api.Assertions.*;

class TournamentTest {

    @Test
    void tournamentRunsMultipleGames() {
        TournamentRunner runner = new TournamentRunner();
        TournamentRunner.TournamentResult result = runner.run(5, 100L);
        assertEquals(5, result.gamesPlayed());
        assertNotNull(result.winsByTeam());
        assertTrue(result.avgBagsPerGame() >= 0);
    }
}