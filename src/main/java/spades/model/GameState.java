package spades.model;

import java.util.*;

public class GameState {
    private final List<GameEvent> events = new ArrayList<>();
    private final List<String> log = new ArrayList<>();

    public void record(GameEvent event, String detail) {
        events.add(event);
        log.add(event + ": " + detail);
    }

    public List<GameEvent> getEvents() { return events; }
    public List<String> getLog() { return log; }
    public void clear() { events.clear(); log.clear(); }
}