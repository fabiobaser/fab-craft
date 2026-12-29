package dev.fabmods.core.mixin.ultimineaddition;

import java.util.ArrayList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Ultimine Addition 8.1.2 makes an empty list with a class of Apache Commons Compress. Only the client has that library:
 * on a dedicated server the description of a challenge failed, and every player was kicked shortly after joining.
 */
@Pseudo
@Mixin(targets = "net.ixdarklord.ultimine_addition.common.data.challenge.ChallengesManager", remap = false)
abstract class ChallengesManagerMixin {
    @Redirect(
            method = "createChallengeDescription(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/network/chat/Style;FLnet/minecraft/network/chat/Style;)Ljava/util/List;",
            at = @At(value = "INVOKE", target = "Lorg/apache/commons/compress/utils/Lists;newArrayList()Ljava/util/ArrayList;"))
    private ArrayList<Object> fabcore$listWithoutCommonsCompress() {
        return new ArrayList<>();
    }
}
