package com.itmecasey.controlf.v1_21_1;

import com.itmecasey.controlf.ControlFConstants;
import com.itmecasey.controlf.ControlFMod;
import com.itmecasey.controlf.client.ControlFClient;
import com.itmecasey.controlf.core.config.HighlightStyle;
import com.itmecasey.controlf.core.search.SearchResultEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.util.List;

/**
 * Automated dev-only screenshot tour for capturing real in-game chest outlines across all 6 styles.
 * Only active when {@code -Dcontrolf.captureOutlines=true} is passed.
 */
public final class DevOutlineTour {

    private static final boolean ENABLED = "true".equalsIgnoreCase(System.getProperty("controlf.captureOutlines"));
    private static final HighlightStyle[] STYLES = HighlightStyle.values();

    private static boolean worldLaunched = false;
    private static boolean scenePrepared = false;
    private static boolean styleApplied = false;
    private static boolean finished = false;
    private static int waitTicks = 0;
    private static int styleIndex = 0;
    private static int settleTicks = 0;

    private DevOutlineTour() {}

    public static void onScreen(Screen screen) {
        if (!ENABLED || finished || worldLaunched) {
            return;
        }
        if (screen instanceof TitleScreen) {
            worldLaunched = true;
            Minecraft mc = Minecraft.getInstance();
            ControlFConstants.LOGGER.info("DevOutlineTour: Creating flat world for outline capture...");
            mc.createWorldOpenFlows().createFreshLevel(
                    "controlf_tour",
                    new LevelSettings("controlf_tour", GameType.CREATIVE, false, Difficulty.PEACEFUL, true,
                            new GameRules(), WorldDataConfiguration.DEFAULT),
                    new WorldOptions(1L, false, false),
                    registries -> registries.registryOrThrow(Registries.WORLD_PRESET)
                            .getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                    screen
            );
        }
    }

    public static void onTick() {
        if (!ENABLED || finished) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.screen != null) {
            return;
        }
        if (mc.mouseHandler.isMouseGrabbed()) {
            mc.mouseHandler.releaseMouse();
        }

        if (!scenePrepared) {
            if (++waitTicks < 40) {
                return;
            }
            scenePrepared = true;
            setupChestScene(mc);
            settleTicks = 25;
            return;
        }

        if (settleTicks > 0) {
            settleTicks--;
            return;
        }

        if (styleIndex < STYLES.length) {
            HighlightStyle style = STYLES[styleIndex];
            if (!styleApplied) {
                ControlFMod.config().setHighlightStyle(style);
                double distSq = style == HighlightStyle.DISTANCE_GRADIENT
                        ? Math.pow(ControlFMod.config().searchRadius() * 0.45, 2)
                        : 4.0;
                ControlFClient.onSearchResultsReceived(
                        List.of(new SearchResultEntry(0, -60, 0, 64, "chest", distSq)),
                        "oak_chest"
                );
                styleApplied = true;
                settleTicks = 6;
                return;
            }

            String filename = "outline_" + style.name().toLowerCase() + ".png";
            ControlFConstants.LOGGER.info("DevOutlineTour: Capturing {}", filename);
            Screenshot.grab(mc.gameDirectory, filename, mc.getMainRenderTarget(), msg -> {});
            styleApplied = false;
            styleIndex++;
            settleTicks = 6;
            return;
        }

        finished = true;
        ControlFConstants.LOGGER.info("DevOutlineTour: Finished capturing all 6 outline styles, stopping client.");
        mc.stop();
    }

    private static void setupChestScene(Minecraft mc) {
        mc.options.hideGui = true;
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            return;
        }
        server.execute(() -> {
            ServerLevel level = server.overworld();
            level.setDayTime(6000);
            level.setWeatherParameters(6000, 0, false, false);

            // Clear a clean area around (0, -60, 0) and place a single oak chest on grass/stone
            BlockPos chestPos = new BlockPos(0, -60, 0);
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    level.setBlockAndUpdate(new BlockPos(dx, -61, dz), Blocks.SMOOTH_STONE.defaultBlockState());
                    for (int dy = 0; dy <= 4; dy++) {
                        level.setBlockAndUpdate(new BlockPos(dx, -60 + dy, dz), Blocks.AIR.defaultBlockState());
                    }
                }
            }
            level.setBlockAndUpdate(chestPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));

            ServerPlayer sp = server.getPlayerList().getPlayer(mc.player.getUUID());
            if (sp != null) {
                // Position camera at classic 3/4 isometric angle looking at (0.5, -59.5, 0.5)
                sp.teleportTo(level, -1.35, -58.55, 2.35, -144.0f, 24.0f);
            }
        });
    }
}
