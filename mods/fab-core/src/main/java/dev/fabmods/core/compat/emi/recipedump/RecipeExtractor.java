package dev.fabmods.core.compat.emi.recipedump;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.FluidEmiStack;
import dev.emi.emi.api.stack.ItemEmiStack;
import dev.emi.emi.api.stack.TagEmiIngredient;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

/**
 * Converts EMI recipes into detached Gson trees. Client thread only: touches registries, codecs
 * and EMI objects. The produced trees reference no game objects.
 */
final class RecipeExtractor {
    private static final int MAX_REMAINDER_DEPTH = 4;

    private final RegistryOps<JsonElement> ops;
    private final HolderLookup.Provider registries;
    private final List<JsonObject> recipes = new ArrayList<>();
    private final List<JsonObject> errors = new ArrayList<>();
    /** Categories of the exported recipes, by id. */
    private final Map<String, EmiRecipeCategory> categories = new LinkedHashMap<>();

    private final StackVisuals visuals;

    // Context of the recipe currently being converted, for error records.
    private String currentId;
    private String currentCategory;

    RecipeExtractor(HolderLookup.Provider registries, StackVisuals visuals) {
        this.visuals = visuals;
        this.registries = registries;
        this.ops = RegistryOps.create(JsonOps.INSTANCE, registries);
    }

    List<JsonObject> recipes() {
        return recipes;
    }

    List<JsonObject> errors() {
        return errors;
    }

    /** Name and icon of every category seen by {@link #extract}. Call after the last recipe. */
    List<JsonObject> categories() {
        List<JsonObject> out = new ArrayList<>(categories.size());
        categories.forEach((id, category) -> {
            currentId = null;
            currentCategory = id;
            JsonObject c = new JsonObject();
            c.addProperty("id", id);
            c.add("name", categoryName(category));
            c.add("icon", categoryIcon(category));
            out.add(c);
        });
        return out;
    }

    private JsonElement categoryName(EmiRecipeCategory category) {
        try {
            return new JsonPrimitive(category.getName().getString());
        } catch (RuntimeException e) {
            error("name", "Category name not readable: " + describe(e));
            return JsonNull.INSTANCE;
        }
    }

    private JsonElement categoryIcon(EmiRecipeCategory category) {
        try {
            return string(visuals.icon(category));
        } catch (VirtualMachineError e) {
            throw e;
        } catch (Throwable t) {
            error("icon", "Category icon not renderable: " + describe(t));
            return JsonNull.INSTANCE;
        }
    }

    /**
     * Replaces the icon placeholders in a recipe or category with file names. Codec output and
     * components belong to the game and are left alone.
     */
    static void resolveIcons(JsonElement element, Map<String, String> files) {
        if (element.isJsonArray()) {
            element.getAsJsonArray().forEach(e -> resolveIcons(e, files));
        } else if (element.isJsonObject()) {
            for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
                switch (entry.getKey()) {
                    case "icon" -> {
                        if (!entry.getValue().isJsonNull()) {
                            entry.setValue(new JsonPrimitive(files.get(entry.getValue().getAsString())));
                        }
                    }
                    case "backingRecipe", "components" -> {}
                    default -> resolveIcons(entry.getValue(), files);
                }
            }
        }
    }

    void extract(EmiRecipe recipe) {
        currentId = null;
        currentCategory = "unknown";
        try {
            ResourceLocation id = recipe.getId();
            currentId = id == null ? null : id.toString();
            EmiRecipeCategory category = recipe.getCategory();
            if (category != null && category.getId() != null) {
                currentCategory = category.getId().toString();
                categories.putIfAbsent(currentCategory, category);
            }

            JsonObject out = new JsonObject();
            out.addProperty("id", currentId);
            out.addProperty("category", currentCategory);
            out.add("inputs", slots(recipe.getInputs()));
            out.add("catalysts", slots(recipe.getCatalysts()));
            out.add("outputs", stacks(recipe.getOutputs()));
            JsonElement backing = backingRecipe(recipe);
            out.add("backingRecipe", backing);
            out.addProperty("synthetic", backing.isJsonNull());
            recipes.add(out);
        } catch (VirtualMachineError e) {
            throw e;
        } catch (Throwable t) {
            error("exception", describe(t));
            RecipeDump.LOGGER.warn("Failed to export recipe {} ({})", currentId, currentCategory, t);
        }
    }

    // ---- slots and stacks ------------------------------------------------------------------

    private JsonArray slots(List<EmiIngredient> ingredients) {
        JsonArray array = new JsonArray();
        if (ingredients == null) {
            return array;
        }
        for (EmiIngredient ingredient : ingredients) {
            if (ingredient == null || ingredient.isEmpty()) {
                continue;
            }
            JsonArray options = new JsonArray();
            for (EmiStack option : ingredient.getEmiStacks()) {
                if (option != null && !option.isEmpty()) {
                    options.add(stack(option, 0));
                }
            }
            if (options.isEmpty()) {
                continue; // empty slot
            }
            JsonObject slot = new JsonObject();
            slot.addProperty("amount", ingredient.getAmount());
            slot.add("chance", number(ingredient.getChance()));
            slot.add("options", options);
            if (ingredient instanceof TagEmiIngredient tag) {
                slot.addProperty("tag", tag.key.location().toString());
                slot.addProperty("tagRegistry", tag.key.registry().location().toString());
            } else {
                slot.add("tag", JsonNull.INSTANCE);
                slot.add("tagRegistry", JsonNull.INSTANCE);
            }
            array.add(slot);
        }
        return array;
    }

    private JsonArray stacks(List<EmiStack> stacks) {
        JsonArray array = new JsonArray();
        if (stacks == null) {
            return array;
        }
        for (EmiStack stack : stacks) {
            if (stack != null && !stack.isEmpty()) {
                array.add(stack(stack, 0));
            }
        }
        return array;
    }

    private JsonObject stack(EmiStack stack, int depth) {
        JsonObject out = new JsonObject();
        String kind;
        if (stack instanceof ItemEmiStack) {
            kind = "item";
        } else if (stack instanceof FluidEmiStack) {
            kind = "fluid";
        } else {
            kind = "other";
        }
        out.addProperty("kind", kind);
        ResourceLocation id = stack.getId();
        out.addProperty("id", id == null ? null : id.toString());
        out.addProperty("amount", stack.getAmount());
        out.add("chance", number(stack.getChance()));
        // For kind=other (e.g. Mekanism chemicals) the EMI stack class tells what the id refers to.
        out.addProperty("otherType", "other".equals(kind) ? stack.getClass().getName() : null);
        DataComponentPatch patch = stack.getComponentChanges();
        JsonElement components = components(patch);
        out.add("components", components);
        // Without serialisable components, variants are indistinguishable: do not cache those.
        boolean unknownVariant = components.isJsonNull() && patch != null && !patch.isEmpty();
        String identity = unknownVariant
                ? null
                : kind + "|" + out.get("otherType") + "|" + id + "|" + components;
        out.add("name", name(stack, identity));
        out.add("icon", icon(stack, identity));

        EmiStack remainder = stack.getRemainder();
        if (remainder != null && !remainder.isEmpty() && depth < MAX_REMAINDER_DEPTH) {
            out.add("remainder", stack(remainder, depth + 1));
        } else {
            out.add("remainder", JsonNull.INSTANCE);
        }
        return out;
    }

    private JsonElement name(EmiStack stack, String identity) {
        try {
            return new JsonPrimitive(visuals.name(stack, identity));
        } catch (RuntimeException e) {
            error("name", "Name not readable: " + describe(e));
            return JsonNull.INSTANCE;
        }
    }

    private JsonElement icon(EmiStack stack, String identity) {
        try {
            return string(visuals.icon(stack, identity));
        } catch (VirtualMachineError e) {
            throw e;
        } catch (Throwable t) {
            error("icon", "Icon not renderable (" + stack.getId() + "): " + describe(t));
            return JsonNull.INSTANCE;
        }
    }

    private static JsonElement string(String value) {
        return value == null ? JsonNull.INSTANCE : new JsonPrimitive(value);
    }

    private JsonElement components(DataComponentPatch patch) {
        if (patch == null || patch.isEmpty()) {
            return JsonNull.INSTANCE;
        }
        try {
            DataResult<JsonElement> result = DataComponentPatch.CODEC.encodeStart(ops, patch);
            if (result.result().isPresent()) {
                return result.result().get();
            }
            error("components", "Data components not serializable: "
                    + result.error().map(e -> e.message()).orElse("unknown"));
        } catch (RuntimeException e) {
            error("components", "Data components not serializable: " + describe(e));
        }
        return JsonNull.INSTANCE;
    }

    // ---- backing recipe --------------------------------------------------------------------

    private JsonElement backingRecipe(EmiRecipe recipe) {
        RecipeHolder<?> holder;
        try {
            holder = recipe.getBackingRecipe();
        } catch (RuntimeException e) {
            error("backingRecipe", "getBackingRecipe() failed: " + describe(e));
            return JsonNull.INSTANCE;
        }
        if (holder == null) {
            return JsonNull.INSTANCE;
        }
        Recipe<?> value = holder.value();
        JsonObject out = new JsonObject();
        out.addProperty("id", holder.id().toString());
        out.addProperty("type", key(BuiltInRegistries.RECIPE_TYPE, value.getType()));
        out.addProperty("serializer", key(BuiltInRegistries.RECIPE_SERIALIZER, value.getSerializer()));
        JsonElement json = JsonNull.INSTANCE;
        boolean reconstructed = false;
        try {
            DataResult<JsonElement> result = Recipe.CODEC.encodeStart(ops, value);
            if (result.result().isPresent()) {
                json = result.result().get();
            } else if (value instanceof ShapedRecipe shaped) {
                // Shaped recipes arrive on the client without key/pattern (the network codec only
                // sends the flattened grid), so Recipe.CODEC fails with "Cannot encode unpacked
                // recipe". This also hits wrappers such as Mekanism's mekanism:mek_data.
                String failure = result.error().map(e -> e.message()).orElse("unknown");
                JsonElement rebuilt = reconstructShaped(shaped, value.getSerializer());
                if (rebuilt != null) {
                    json = rebuilt;
                    reconstructed = true;
                } else {
                    error("codec", "Recipe.CODEC: " + failure
                            + " (cannot be rebuilt as a shaped recipe)");
                }
            } else {
                error("codec", "Recipe.CODEC: " + result.error().map(e -> e.message()).orElse("unknown"));
            }
        } catch (RuntimeException e) {
            json = JsonNull.INSTANCE;
            reconstructed = false;
            error("codec", "Recipe.CODEC: " + describe(e));
        }
        out.add("json", json);
        out.addProperty("reconstructed", reconstructed);
        return out;
    }

    /**
     * Encodes a rebuilt vanilla copy with the shaped format, sets {@code type} to the original
     * serializer and accepts the result only if decoding it through {@link Recipe#CODEC} (i.e. via
     * the original serializer) yields the same grid and result. Returns null otherwise, so
     * wrappers with a different JSON format are never misrepresented.
     */
    private JsonElement reconstructShaped(ShapedRecipe original, RecipeSerializer<?> serializer) {
        ResourceLocation serializerId = BuiltInRegistries.RECIPE_SERIALIZER.getKey(serializer);
        if (serializerId == null) {
            return null;
        }
        ShapedRecipe copy = rebuildShaped(original);
        JsonElement encoded = Recipe.CODEC.encodeStart(ops, copy).result().orElse(null);
        if (encoded == null || !encoded.isJsonObject()) {
            return null;
        }
        JsonObject json = encoded.getAsJsonObject();
        json.addProperty("type", serializerId.toString());

        Recipe<?> decoded = Recipe.CODEC.parse(ops, json).result().orElse(null);
        if (!(decoded instanceof ShapedRecipe check)
                || check.getSerializer() != serializer
                || check.getWidth() != original.getWidth()
                || check.getHeight() != original.getHeight()
                || !sameIngredients(check.getIngredients(), original.getIngredients())
                || !ItemStack.matches(check.getResultItem(registries), original.getResultItem(registries))) {
            return null;
        }
        return json;
    }

    private boolean sameIngredients(List<Ingredient> a, List<Ingredient> b) {
        if (a.size() != b.size()) {
            return false;
        }
        for (int i = 0; i < a.size(); i++) {
            if (!ingredientIdentity(a.get(i)).equals(ingredientIdentity(b.get(i)))) {
                return false;
            }
        }
        return true;
    }

    private String ingredientIdentity(Ingredient ingredient) {
        if (ingredient.isEmpty()) {
            return "";
        }
        return Ingredient.CODEC.encodeStart(ops, ingredient).result()
                .map(JsonElement::toString)
                .orElseGet(() -> "#" + System.identityHashCode(ingredient));
    }

    /**
     * Rebuilds key and pattern of a network-received shaped recipe. Equal ingredients (by their
     * serialised form) share one symbol; symbols A, B, C ... are assigned in row-major order of
     * first appearance; empty cells become spaces. Symbols therefore differ from the datapack
     * source, the recipe meaning is identical.
     */
    private ShapedRecipe rebuildShaped(ShapedRecipe shaped) {
        // ShapedRecipe.pattern is package-private; the public getters expose the same grid.
        int width = shaped.getWidth();
        int height = shaped.getHeight();
        NonNullList<Ingredient> cells = shaped.getIngredients();
        if (cells.size() != width * height) {
            throw new IllegalStateException("Grid " + width + "x" + height + " does not match "
                    + cells.size() + " ingredients");
        }
        Map<String, Character> symbolByIngredient = new HashMap<>();
        Map<Character, Ingredient> key = new LinkedHashMap<>();
        List<String> rows = new ArrayList<>(height);
        for (int y = 0; y < height; y++) {
            StringBuilder row = new StringBuilder(width);
            for (int x = 0; x < width; x++) {
                Ingredient ingredient = cells.get(y * width + x);
                if (ingredient.isEmpty()) {
                    row.append(' ');
                    continue;
                }
                String identity = ingredientIdentity(ingredient);
                Character symbol = symbolByIngredient.get(identity);
                if (symbol == null) {
                    if (key.size() >= SYMBOLS.length()) {
                        throw new IllegalStateException("Too many different ingredients to rebuild");
                    }
                    symbol = SYMBOLS.charAt(key.size());
                    symbolByIngredient.put(identity, symbol);
                    key.put(symbol, ingredient);
                }
                row.append(symbol);
            }
            rows.add(row.toString());
        }
        ShapedRecipePattern rebuilt = new ShapedRecipePattern(width, height, cells,
                Optional.of(new ShapedRecipePattern.Data(key, rows)));
        return new ShapedRecipe(shaped.getGroup(), shaped.category(), rebuilt,
                shaped.getResultItem(registries), shaped.showNotification());
    }

    private static final String SYMBOLS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private static <T> String key(Registry<T> registry, T value) {
        ResourceLocation key = value == null ? null : registry.getKey(value);
        return key == null ? null : key.toString();
    }

    // ---- helpers ---------------------------------------------------------------------------

    /** Floats via their shortest decimal form, so 0.1f is written as 0.1 and not 0.10000000149. */
    private static JsonPrimitive number(float value) {
        if (!Float.isFinite(value)) {
            throw new IllegalStateException("Non-finite value for chance: " + value);
        }
        return new JsonPrimitive(new BigDecimal(Float.toString(value)));
    }

    private void error(String kind, String message) {
        errors.add(DumpWriter.error(currentId, currentCategory, kind, message));
    }

    private static String describe(Throwable t) {
        String msg = t.getMessage();
        return t.getClass().getName() + (msg == null ? "" : ": " + msg);
    }
}
