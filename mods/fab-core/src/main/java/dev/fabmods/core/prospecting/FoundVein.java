package dev.fabmods.core.prospecting;

import net.minecraft.network.chat.Component;

/**
 * An ore vein a prospector found.
 *
 * @param name     the vein's name, such as "Tin Vein"
 * @param distance blocks from the player to its middle, height left out
 */
public record FoundVein(Component name, double distance) {
}
