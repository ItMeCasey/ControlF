package com.itmecasey.controlf.v26_2;

import com.itmecasey.controlf.ControlFConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/**
 * Dev helper for Minecraft 26.2: when {@code -Dcontrolf.demoWorld=true} is passed,
 * creates a flat Creative world and populates nearby chests/barrels/shulkers with
 * various items so the user can test Control+F + BEI immediately.
 */
public final class DevDemoWorld262 {

    private static final boolean ENABLED = "true".equalsIgnoreCase(System.getProperty("controlf.demoWorld"));
    private static boolean worldLaunched = false;
    private static boolean chestsPlaced = false;
    private static int waitTicks = 0;

    private DevDemoWorld262() {}

    public static void onScreen(Screen screen) {
        if (!ENABLED || worldLaunched) {
            return;
        }
        if (screen instanceof TitleScreen) {
            worldLaunched = true;
            Minecraft mc = Minecraft.getInstance();
            String worldName = "controlf_demo_" + (System.currentTimeMillis() % 100000);
            ControlFConstants.LOGGER.info("DevDemoWorld262: Creating flat demo world '{}'...", worldName);
            mc.createWorldOpenFlows().createFreshLevel(
                    worldName,
                    new LevelSettings(
                            worldName,
                            GameType.CREATIVE,
                            new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false),
                            true,
                            WorldDataConfiguration.DEFAULT
                    ),
                    new WorldOptions(1L, false, false),
                    registries -> registries.lookupOrThrow(Registries.WORLD_PRESET)
                            .getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                    screen
            );
        }
    }

    public static void onTick() {
        if (!ENABLED || chestsPlaced) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) {
            return;
        }
        if (++waitTicks < 25) {
            return;
        }
        chestsPlaced = true;
        MinecraftServer server = mc.getSingleplayerServer();
        server.execute(() -> {
            ServerPlayer sp = server.getPlayerList().getPlayer(mc.player.getUUID());
            if (sp == null) return;
            ServerLevel level = sp.level();
            BlockPos base = sp.blockPosition();

            // Place a semicircle of chests, barrels, and a shulker box around the player
            BlockPos c1 = base.offset(-2, 0, -3);
            BlockPos c2 = base.offset(0, 0, -3);
            BlockPos b1 = base.offset(2, 0, -3);
            BlockPos b2 = base.offset(-3, 1, -1);
            BlockPos s1 = base.offset(3, 0, -1);

            level.setBlock(c1, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 3);
            fill(level, c1,
                    new ItemStack(Items.DIAMOND, 16),
                    new ItemStack(Items.EMERALD, 24),
                    new ItemStack(Items.NETHERITE_INGOT, 4));

            level.setBlock(c2, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 3);
            fill(level, c2,
                    new ItemStack(Items.IRON_INGOT, 64),
                    new ItemStack(Items.GOLD_INGOT, 32),
                    new ItemStack(Items.COPPER_INGOT, 64));

            level.setBlock(b1, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.SOUTH), 3);
            fill(level, b1,
                    new ItemStack(Items.REDSTONE, 64),
                    new ItemStack(Items.PISTON, 12),
                    new ItemStack(Items.HOPPER, 8),
                    new ItemStack(Items.OBSERVER, 6));

            level.setBlock(b2, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.EAST), 3);
            fill(level, b2,
                    new ItemStack(Items.OAK_LOG, 64),
                    new ItemStack(Items.COBBLESTONE, 64),
                    new ItemStack(Items.GLASS, 48));

            level.setBlock(s1, Blocks.SHULKER_BOX.defaultBlockState(), 3);
            fill(level, s1,
                    new ItemStack(Items.ENDER_PEARL, 16),
                    new ItemStack(Items.GOLDEN_APPLE, 8),
                    new ItemStack(Items.BLAZE_ROD, 16));

            ControlFConstants.LOGGER.info("DevDemoWorld262: Populated 5 containers around {}!", base);
        });
    }

    private static void fill(ServerLevel level, BlockPos pos, ItemStack... stacks) {
        if (level.getBlockEntity(pos) instanceof Container container) {
            for (int i = 0; i < stacks.length && i < container.getContainerSize(); i++) {
                container.setItem(i, stacks[i]);
            }
            container.setChanged();
        }
    }
}
