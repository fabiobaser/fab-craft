package dev.extremecrops.compat.jade;

import dev.extremecrops.ExtremeCrops;
import dev.extremecrops.block.CropSticksBlockEntity;
import dev.extremecrops.genetics.GenomeText;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;
import snownee.jade.api.ui.IElement;
import snownee.jade.api.ui.IElementHelper;

/**
 * Shows the soil values of crop sticks. If they hold a plant, it is shown instead of the sticks: its seed as icon, its
 * name, the progress and, per gene, the expressed value followed by both alleles.
 */
public enum PlantProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    private static final ResourceLocation UID = ExtremeCrops.id("plant");
    private static final String PROGRESS = "progress";
    private static final String TICKS_UNTIL_RIPE = "ticks_until_ripe";
    private static final String MOISTURE = "moisture";
    private static final String NUTRIENTS = "nutrients";
    private static final String DRY = "dry";
    private static final String UNDERFED = "underfed";

    /** The client does not know the exact progress, so Jade asks the server for it while a player looks at the plant. */
    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof CropSticksBlockEntity sticks) {
            data.putFloat(MOISTURE, sticks.soil().moisture());
            data.putFloat(NUTRIENTS, sticks.soil().nutrients());
            data.putBoolean(DRY, sticks.isDry());
            data.putBoolean(UNDERFED, sticks.isUnderfed());
            sticks.ticksUntilRipe().ifPresent(ticks -> {
                data.putFloat(PROGRESS, sticks.progress());
                data.putInt(TICKS_UNTIL_RIPE, ticks);
            });
        }
    }

    @Override
    @Nullable
    public IElement getIcon(BlockAccessor accessor, IPluginConfig config, IElement currentIcon) {
        return accessor.getBlockEntity() instanceof CropSticksBlockEntity sticks
                ? sticks.seed().map(IElementHelper.get()::item).orElse(null)
                : null;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof CropSticksBlockEntity sticks)) {
            return;
        }
        sticks.cropName().ifPresent(name ->
                tooltip.replace(JadeIds.CORE_OBJECT_NAME, IThemeHelper.get().title(name)));
        CompoundTag data = accessor.getServerData();
        addProgress(tooltip, data);
        addSoilValue(tooltip, data, MOISTURE, DRY);
        addSoilValue(tooltip, data, NUTRIENTS, UNDERFED);
        sticks.genome().ifPresent(genome -> GenomeText.lines(genome, true).forEach(tooltip::add));
    }

    /** For example "Moisture: 0% (Dry)". */
    private static void addSoilValue(ITooltip tooltip, CompoundTag data, String value, String warning) {
        if (!data.contains(value)) {
            return;
        }
        // Rounded up, so that 0 % really means that there is nothing left.
        MutableComponent line = Component.translatable("jade.extremecrops." + value, Mth.ceil(data.getFloat(value)));
        if (data.getBoolean(warning)) {
            line.append(" (")
                    .append(Component.translatable("jade.extremecrops." + warning).withStyle(ChatFormatting.RED))
                    .append(")");
        }
        tooltip.add(line);
    }

    private static void addProgress(ITooltip tooltip, CompoundTag data) {
        if (!data.contains(TICKS_UNTIL_RIPE)) {
            return;
        }
        int ticks = data.getInt(TICKS_UNTIL_RIPE);
        if (ticks == 0) {
            Component ripe = Component.translatable("jade.extremecrops.ripe").withStyle(ChatFormatting.GREEN);
            tooltip.add(Component.translatable("jade.extremecrops.progress.ripe", ripe));
            return;
        }
        int percent = (int) (data.getFloat(PROGRESS) * 100);
        int seconds = Mth.positiveCeilDiv(ticks, SharedConstants.TICKS_PER_SECOND);
        tooltip.add(Component.translatable("jade.extremecrops.progress", percent, seconds));
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
