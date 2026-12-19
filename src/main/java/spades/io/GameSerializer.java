package spades.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import spades.model.*;

import java.io.*;
import java.util.*;

public class GameSerializer {
    private final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public void save(GameState state, Team[] teams, Player[] players, File file) throws IOException {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("events", state.getLog());

        List<Map<String, Object>> teamData = new ArrayList<>();
        for (Team t : teams) {
            Map<String, Object> td = new LinkedHashMap<>();
            td.put("id", t.getId());
            td.put("score", t.getTotalScore());
            td.put("bags", t.getBags());
            teamData.add(td);
        }
        snapshot.put("teams", teamData);
        mapper.writeValue(file, snapshot);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> load(File file) throws IOException {
        return mapper.readValue(file, Map.class);
    }
}