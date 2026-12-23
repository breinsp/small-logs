package stillwild.smalllogs.screenshots;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.GraphicsPreset;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Takes the pictures of the README and the web page in a real game: builds a cabin in a taiga and a few
 * close-ups, and photographs them. ./gradlew runClientGameTest writes them to build/run/clientGameTest/screenshots,
 * tools/pictures.py turns them into the files in docs/images. To take only some of them:
 * -Pshots=day,corner
 */
@SuppressWarnings("UnstableApiUsage")
public class Screenshots implements FabricClientGameTest {
    private static final int DAY = 3000, EVENING = 12750, NIGHT = 14200;
    private static final Set<String> ONLY = Set.of(System.getProperty("smalllogs.shots", "").split(","));

    private ClientGameTestContext context;
    private TestSingleplayerContext world;
    /** a clearing at the edge of a taiga in the world of the seed SEED, looking south at a hill of spruces */
    private static final String SEED = "small logs";
    private static final BlockPos SITE = new BlockPos(1288, 84, 2237);

    @Override
    public void runTest(ClientGameTestContext context) {
        this.context = context;
        context.runOnClient(mc -> {
            mc.options.applyGraphicsPreset(GraphicsPreset.FANCY);
            mc.options.renderDistance().set(14);
        });
        try (TestSingleplayerContext singleplayer = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(ui -> {
            ui.setSeed(SEED);
            ui.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE);
            ui.setAllowCommands(true);
            ui.setGenerateStructures(false);
        }).create()) {
            world = singleplayer;
            command("gamemode spectator @a");
            command("weather clear");
            command("difficulty peaceful");
            command("tp @a " + SITE.getX() + " 110 " + SITE.getZ());
            settle();
            context.runOnClient(mc -> {
                if (!mc.gui.hud.isHidden()) {
                    mc.gui.hud.toggle();
                }
            });
            icons();
            cabin();
            details();
        }
    }

    private void icons() {
        if (!wanted("icons")) {
            return;
        }
        context.getInput().resizeWindow(2560, 1440);  // the GUI scale is limited by the window
        context.runOnClient(mc -> mc.options.guiScale().set(6));
        context.setScreen(IconSheet::new);
        context.waitTicks(3);
        picture("icons", 2560, 1440);
        context.setScreen(() -> null);
    }

    private void cabin() {
        if (!wanted("day", "evening", "night", "porch", "roof", "woodpile")) {
            return;
        }
        stage(s -> {
            s.level(-5, -3, 13, 21, 8, 16);
            Cabin.build(s);
            Cabin.yard(s);
        }, s -> s.sow(-14, -4, 16, 28));
        animal("chicken", 1.8, 15.2, 40);
        animal("chicken", 6.4, 13.4, -70);
        animal("chicken", 8.6, 16.6, 120);
        context.waitTicks(20);
        // the same picture at three times of the day
        shot("day", -5.2, 4.3, 24.6, 4.9, 3.1, 7, 50, DAY);
        shot("evening", -5.2, 4.3, 24.6, 4.9, 3.1, 7, 50, EVENING);
        shot("night", -5.2, 4.3, 24.6, 4.9, 3.1, 7, 50, NIGHT);
        shot("porch", 9.3, 2.4, 21.3, 4.2, 3.0, 8, 55, NIGHT);
        shot("roof", 13.5, 8.2, 13.5, 6, 4.6, 6.5, 45, DAY);
        shot("woodpile", -4.6, 2.0, 8.6, -0.4, 0.8, 4, 45, DAY);
    }

    private void details() {
        if (wanted("corner")) {
            stage(s -> {
                s.level(-14, -8, 14, 21, 6, 20);
                Details.corner(s);
            }, s -> s.sow(-14, -14, 14, 6));
            shot("corner", 5.4, 3.7, 5.2, -0.1, 1.75, -0.1, 45, DAY);
        }
        if (wanted("woods")) {
            stage(s -> {
                s.level(-9, -8, 25, 21, 6, 20);
                Details.woods(s);
            }, s -> s.sow(-8, -12, 30, 5));
            shot("woods", 11, 6.6, 23.5, 11, 2.5, 3, 40, DAY);
        }
        if (wanted("quarters")) {
            stage(s -> {
                s.level(-9, -8, 25, 21, 6, 20);
                Details.quarters(s);
            }, s -> s.sow(-14, -16, 25, -5));
            shot("quarters", 4.6, 3.0, 5.0, 3.6, 0.55, -1.2, 42, DAY);
        }
        if (wanted("fence")) {
            stage(s -> {
                s.level(-9, -8, 25, 21, 6, 20);
                Details.fence(s);
            }, s -> s.sow(-14, -16, 25, 3));
            shot("fence", 9.6, 2.7, 6.6, 5.2, 1.0, -0.6, 48, DAY);
        }
    }

    private static boolean wanted(String... names) {
        return ONLY.contains("") || Arrays.stream(names).anyMatch(ONLY::contains);
    }

    /** Clears the site of animals and builds a scene on it, then sows around it. */
    private void stage(Consumer<Stage> scene, Consumer<Stage> sowing) {
        world.getServer().runOnServer(server -> {
            List<Entity> animals = new ArrayList<>();
            server.overworld().getAllEntities().forEach(animals::add);
            animals.stream().filter(e -> !(e instanceof Player)).forEach(Entity::discard);
            Stage stage = new Stage(server.overworld(), SITE);
            scene.accept(stage);
            stage.build();
            sowing.accept(stage);
        });
    }

    private void command(String command) {
        world.getServer().runCommand(command);
    }

    /** an animal that stands still, at (x, z) of the site */
    private void animal(String type, double x, double z, int yaw) {
        command(String.format(Locale.ROOT, "summon %s %.2f %d %.2f {NoAI:1b,Silent:1b,Rotation:[%df,0f]}",
            type, SITE.getX() + 1 - x, SITE.getY(), SITE.getZ() + 1 - z, yaw + 180));
    }

    /** a picture from one point of the scene towards another (turned like the scene, see Stage) */
    private void shot(String name, double x, double y, double z, double atX, double atY, double atZ, int fov, int time) {
        if (!wanted(name)) {
            return;
        }
        double dx = atX - x, dy = atY - y, dz = atZ - z;
        double yaw = Math.toDegrees(Math.atan2(dx, -dz)), pitch = -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
        context.runOnClient(mc -> mc.options.fov().set(fov));
        command("time set " + time);
        command(String.format(Locale.ROOT, "tp @a %.3f %.3f %.3f %.2f %.2f",
            SITE.getX() + 1 - x, SITE.getY() + y - 1.62, SITE.getZ() + 1 - z, yaw, pitch));
        settle();
        picture(name, 2560, 1440);
    }

    /**
     * Waits until no more chunks arrive and all are drawn. (waitForChunksRender waits for the whole square
     * of chunks around the player, but the game only sends a circle of them.)
     */
    private void settle() {
        int chunks = -1, steady = 0;
        for (int i = 0; i < 150 && steady < 3; i++) {
            context.waitTicks(5);
            int now = context.computeOnClient(mc -> mc.level.getChunkSource().getLoadedChunksCount());
            steady = now == chunks ? steady + 1 : 0;
            chunks = now;
        }
        world.getConnection().waitForChunksRender(false);
    }

    private void picture(String name, int width, int height) {
        context.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix().withSize(width, height));
    }
}
