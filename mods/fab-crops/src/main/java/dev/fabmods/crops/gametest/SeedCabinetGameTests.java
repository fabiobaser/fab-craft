package dev.fabmods.crops.gametest;

import dev.fabmods.crops.FabCrops;
import dev.fabmods.crops.ModContent;
import dev.fabmods.crops.cabinet.SeedCabinetBlock;
import dev.fabmods.crops.cabinet.SeedCabinetBlockEntity;
import dev.fabmods.crops.cabinet.SeedCabinetMenu;
import dev.fabmods.crops.cabinet.SeedStorage;
import dev.fabmods.crops.crop.Crop;
import dev.fabmods.crops.crop.SeedItem;
import dev.fabmods.crops.genetics.AllelePair;
import dev.fabmods.crops.genetics.Genome;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(FabCrops.MOD_ID)
@PrefixGameTestTemplate(false)
public class SeedCabinetGameTests {
    private static final BlockPos CONTROLLER = new BlockPos(1, 1, 1);

    @GameTest(template = "gametest_empty")
    public static void placedAsAWhole(GameTestHelper helper) {
        place(helper);
        // The player looks south, so the front faces north, and its left is east.
        for (SeedCabinetBlock.Part part : SeedCabinetBlock.Part.values()) {
            BlockPos pos = part.at(CONTROLLER, Direction.NORTH);
            helper.assertBlockProperty(pos, SeedCabinetBlock.PART, part);
            helper.assertBlockProperty(pos, SeedCabinetBlock.FACING, Direction.NORTH);
        }
        helper.assertBlockProperty(CONTROLLER.east().above(), SeedCabinetBlock.PART, SeedCabinetBlock.Part.LEFT_TOP);
        helper.assertTrue(helper.getBlockEntity(CONTROLLER) instanceof SeedCabinetBlockEntity, "controller");
        helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(CONTROLLER.above())) == null,
                "only the controller has the seeds");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void notPlacedWithoutRoom(GameTestHelper helper) {
        helper.setBlock(CONTROLLER.west().above(), Blocks.STONE);
        ServerPlayer player = player(helper);
        helper.assertFalse(placeWith(helper, player).consumesAction(), "placed although a block is in the way");
        helper.assertBlockNotPresent(ModContent.SEED_CABINET.get(), CONTROLLER);
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void storesAndExtractsSeeds(GameTestHelper helper) {
        SeedCabinetBlockEntity cabinet = place(helper);
        ItemStack good = seed(helper, "wheat", 9);
        ItemStack plain = seed(helper, "wheat", 3);
        SeedStorage storage = cabinet.storage();
        helper.assertTrue(storage.insert(good.copyWithCount(60)), "takes bred seeds");
        helper.assertTrue(storage.insert(good.copyWithCount(40)), "takes more of them");
        helper.assertTrue(storage.insert(plain.copyWithCount(5)), "takes other seeds");
        helper.assertFalse(storage.insert(new ItemStack(Items.WHEAT_SEEDS, 5)), "vanilla seeds are not taken");
        helper.assertValueEqual(storage.count(good), 100L, "same genome in one entry");
        helper.assertValueEqual(storage.entries().size(), 2, "one entry per genome");

        ServerPlayer player = player(helper);
        SeedCabinetMenu menu = new SeedCabinetMenu(1, player.getInventory(), cabinet);
        helper.assertValueEqual(menu.extract(good, 70), 70L, "moved");
        helper.assertValueEqual(player.getInventory().countItem(ModContent.SEED.get()), 70, "in the inventory");
        helper.assertValueEqual(player.getInventory().getItem(0).getCount(), 64, "in stacks");
        helper.assertValueEqual(storage.count(good), 30L, "left in the cabinet");
        helper.assertValueEqual(menu.extract(plain, 1000), 5L, "no more than there is");
        helper.assertValueEqual(storage.count(plain), 0L, "all taken");

        menu.depositAll();
        helper.assertValueEqual(storage.count(good), 100L, "back after Deposit all");
        helper.assertValueEqual(player.getInventory().countItem(ModContent.SEED.get()), 0, "inventory empty");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void extractStopsWhenTheInventoryIsFull(GameTestHelper helper) {
        SeedCabinetBlockEntity cabinet = place(helper);
        ItemStack seed = seed(helper, "potato", 8);
        cabinet.storage().insert(seed.copyWithCount(64));
        cabinet.storage().insert(seed.copyWithCount(64));
        ServerPlayer player = player(helper);
        for (int i = 1; i < player.getInventory().items.size(); i++) {
            player.getInventory().items.set(i, new ItemStack(Items.DIRT, 64));
        }
        SeedCabinetMenu menu = new SeedCabinetMenu(1, player.getInventory(), cabinet);
        helper.assertValueEqual(menu.extract(seed, 128), 64L, "only one free slot");
        helper.assertValueEqual(cabinet.storage().count(seed), 64L, "the rest stays");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty")
    public static void brokenCabinetKeepsItsSeeds(GameTestHelper helper) {
        SeedCabinetBlockEntity cabinet = place(helper);
        ItemStack seed = seed(helper, "carrot", 7);
        cabinet.storage().insert(seed.copyWithCount(500));
        // Breaking any part breaks all of it.
        helper.getLevel().destroyBlock(helper.absolutePos(CONTROLLER.west().above()), true);
        for (SeedCabinetBlock.Part part : SeedCabinetBlock.Part.values()) {
            helper.assertBlockNotPresent(ModContent.SEED_CABINET.get(), part.at(CONTROLLER, Direction.NORTH));
        }
        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(helper.absolutePos(CONTROLLER)).inflate(3));
        helper.assertValueEqual(drops.size(), 1, "drops");
        ItemStack item = drops.getFirst().getItem();
        helper.assertTrue(item.is(ModContent.SEED_CABINET_ITEM.get()), "drops the cabinet");
        List<SeedStorage.Entry> contents = item.getOrDefault(ModContent.SEED_CABINET_CONTENTS, List.of());
        helper.assertValueEqual(contents.size(), 1, "kinds in the item");
        helper.assertValueEqual(contents.getFirst().count(), 500L, "seeds in the item");

        // Placed again, it has them back.
        drops.getFirst().discard();
        ServerPlayer player = player(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, item);
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, floorHit(helper)));
        SeedCabinetBlockEntity placed = (SeedCabinetBlockEntity) helper.getBlockEntity(CONTROLLER);
        helper.assertValueEqual(placed.storage().count(seed), 500L, "seeds after placing it again");
        helper.succeed();
    }

    @GameTest(template = "gametest_empty", timeoutTicks = 100)
    public static void hoppersPutSeedsInButCannotTakeThemOut(GameTestHelper helper) {
        SeedCabinetBlockEntity cabinet = place(helper);
        ItemStack seed = seed(helper, "beetroot", 6);
        BlockPos hopper = CONTROLLER.above(2);
        helper.setBlock(hopper, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
        ((HopperBlockEntity) helper.getBlockEntity(hopper)).setItem(0, seed.copyWithCount(3));
        helper.setBlock(hopper.east(), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
        ((HopperBlockEntity) helper.getBlockEntity(hopper.east())).setItem(0, new ItemStack(Items.WHEAT_SEEDS, 2));

        IItemHandler input = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(CONTROLLER.west()), Direction.UP);
        helper.assertTrue(input != null, "every part takes items");
        helper.succeedWhen(() -> {
            helper.assertValueEqual(cabinet.storage().count(seed), 3L, "seeds from the hopper");
            helper.assertTrue(input.extractItem(0, 64, false).isEmpty(), "nothing comes out");
            helper.assertValueEqual(((HopperBlockEntity) helper.getBlockEntity(hopper.east())).getItem(0).getCount(),
                    2, "vanilla seeds stay in the hopper");
        });
    }

    @GameTest(template = "gametest_empty")
    public static void creativePlayersCheatSeeds(GameTestHelper helper) {
        SeedCabinetBlockEntity cabinet = place(helper);
        ServerPlayer player = player(helper);
        ResourceKey<Crop> wheat = ResourceKey.create(Crop.REGISTRY, FabCrops.id("wheat"));
        Genome genome = seed(helper, "wheat", 10).get(ModContent.GENOME);
        SeedCabinetMenu menu = new SeedCabinetMenu(1, player.getInventory(), cabinet);

        player.setGameMode(GameType.SURVIVAL);
        helper.assertValueEqual(menu.cheat(wheat, genome, 10), 0, "given in survival mode");
        player.setGameMode(GameType.CREATIVE);
        helper.assertValueEqual(menu.cheat(ResourceKey.create(Crop.REGISTRY, FabCrops.id("no_such_crop")), genome, 5),
                0, "given of a crop that does not exist");
        helper.assertValueEqual(menu.cheat(wheat, genome, 100), 100, "given in creative mode");
        ItemStack first = player.getInventory().getItem(0);
        helper.assertValueEqual(first.getCount(), 64, "in stacks");
        helper.assertValueEqual(first.get(ModContent.GENOME), genome, "genome of the cheated seeds");
        helper.assertValueEqual(cabinet.storage().total(), 0L, "the cabinet stays empty");
        player.setGameMode(GameType.SURVIVAL);
        helper.succeed();
    }

    private static SeedCabinetBlockEntity place(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        helper.assertTrue(placeWith(helper, player).consumesAction(), "placed");
        return (SeedCabinetBlockEntity) helper.getBlockEntity(CONTROLLER);
    }

    private static net.minecraft.world.InteractionResult placeWith(GameTestHelper helper, ServerPlayer player) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModContent.SEED_CABINET_ITEM.get()));
        return player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, floorHit(helper)));
    }

    private static BlockHitResult floorHit(GameTestHelper helper) {
        BlockPos floor = helper.absolutePos(CONTROLLER.below());
        helper.getLevel().setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
        return new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false);
    }

    /** A player that looks south. Also clears the room for the cabinet, which is larger than the test structure. */
    private static ServerPlayer player(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(-1, 1, 0), new BlockPos(3, 4, 2))) {
            if (!helper.getBlockState(pos).is(Blocks.STONE)) {
                helper.setBlock(pos, Blocks.AIR);
            }
        }
        ServerPlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
        player.getInventory().clearContent();
        player.setYRot(0);
        return player;
    }

    /** A seed of the crop whose Growth alleles are both {@code growth}. */
    private static ItemStack seed(GameTestHelper helper, String crop, int growth) {
        ResourceKey<Crop> key = ResourceKey.create(Crop.REGISTRY, FabCrops.id(crop));
        Genome base = helper.getLevel().registryAccess().lookupOrThrow(Crop.REGISTRY).getOrThrow(key).value().genome();
        Genome genome = new Genome(AllelePair.purebred(growth), base.yield(), base.fertility(), base.resilience(),
                base.climate(), base.trait());
        ItemStack stack = SeedItem.of(key);
        stack.set(ModContent.GENOME, genome);
        return stack;
    }
}
