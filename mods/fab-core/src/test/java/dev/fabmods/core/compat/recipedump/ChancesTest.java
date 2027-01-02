package dev.fabmods.core.compat.recipedump;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class ChancesTest {
    private static List<String> chances(String recipe, String... ids) {
        JsonArray outputs = new JsonArray();
        for (String id : ids) {
            outputs.add(JsonParser.parseString("{\"id\": \"" + id + "\", \"chance\": 1}"));
        }
        Chances.apply(outputs, JsonParser.parseString(recipe));
        return Stream.iterate(0, i -> i + 1).limit(outputs.size())
                .map(i -> outputs.get(i).getAsJsonObject().get("chance").getAsString()).toList();
    }

    @Test
    void besideTheItem() {
        assertEquals(List.of("1", "0.25", "0.5"), chances("""
                {"ingredients": [{"item": "a:ore", "chance": 0.1}],
                 "results": [{"id": "a:dust"}, {"id": "a:dust", "chance": 0.25}, {"id": "a:gravel", "chance": 0.5}]}
                """, "a:dust", "a:dust", "a:gravel"));
    }

    @Test
    void aroundTheItem() {
        assertEquals(List.of("0.3"), chances("""
                {"results": [{"chance": 0.3, "output": {"id": "a:dust", "count": 2}}]}
                """, "a:dust"));
    }

    @Test
    void sawmill() {
        assertEquals(List.of("1", "0.25"), chances("""
                {"main_output": {"id": "a:plank"}, "secondary_output": {"id": "a:sawdust"}, "secondary_chance": 0.25}
                """, "a:plank", "a:sawdust"));
    }

    @Test
    void certain() {
        assertEquals(List.of("1"), chances("""
                {"input": {"id": "a:ore", "chance": 0.5}, "result": {"id": "a:dust"}}
                """, "a:dust"));
    }
}
