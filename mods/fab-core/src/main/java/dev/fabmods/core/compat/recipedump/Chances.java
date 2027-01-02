package dev.fabmods.core.compat.recipedump;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Finds the chances of outputs in the JSON of their recipe, for a viewer that does not know them. Most mods write
 * {@code "chance"} next to the item, or around it; Mekanism's sawmill has a {@code "secondary_chance"}. Pure Gson code.
 */
final class Chances {
    private static final Set<String> INPUTS = Set.of("ingredient", "ingredients", "input", "inputs", "catalyst", "catalysts");

    private record Result(String id, BigDecimal chance) {
    }

    private Chances() {
    }

    /** Sets {@code chance} of the exported outputs. An item that comes twice, once for certain, keeps the order of the recipe. */
    static void apply(JsonArray outputs, JsonElement recipe) {
        List<Result> results = new ArrayList<>();
        collect(recipe, null, results);
        if (results.stream().allMatch(result -> result.chance == null)) {
            return;
        }
        Map<String, List<Result>> byId = new HashMap<>();
        results.forEach(result -> byId.computeIfAbsent(result.id, id -> new ArrayList<>()).add(result));
        for (JsonElement element : outputs) {
            JsonObject output = element.getAsJsonObject();
            List<Result> same = output.get("id").isJsonNull() ? null : byId.get(output.get("id").getAsString());
            if (same != null && !same.isEmpty()) {
                BigDecimal chance = same.removeFirst().chance;
                if (chance != null) {
                    output.addProperty("chance", chance);
                }
            }
        }
    }

    /** @param chance of everything in the element, null if certain */
    private static void collect(JsonElement element, BigDecimal chance, List<Result> results) {
        if (element.isJsonArray()) {
            element.getAsJsonArray().forEach(child -> collect(child, chance, results));
        } else if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            BigDecimal own = chance(object, "chance", chance);
            for (String key : List.of("id", "item")) {
                if (object.get(key) != null && object.get(key).isJsonPrimitive()) {
                    results.add(new Result(object.get(key).getAsString(), own));
                    return;
                }
            }
            object.asMap().forEach((key, child) -> {
                if (!INPUTS.contains(key)) {
                    collect(child, key.equals("secondary_output") ? chance(object, "secondary_chance", own) : own, results);
                }
            });
        }
    }

    private static BigDecimal chance(JsonObject object, String key, BigDecimal otherwise) {
        JsonElement value = object.get(key);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            return otherwise;
        }
        BigDecimal chance = value.getAsBigDecimal();
        return chance.signum() > 0 && chance.compareTo(BigDecimal.ONE) < 0 ? chance : otherwise;
    }
}
