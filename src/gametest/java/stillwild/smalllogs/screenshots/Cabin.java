package stillwild.smalllogs.screenshots;

import static stillwild.smalllogs.screenshots.Stage.block;
import static stillwild.smalllogs.screenshots.Stage.small;
import static stillwild.smalllogs.screenshots.Stage.with;

import net.minecraft.world.level.block.state.BlockState;

/**
 * The hut of the pictures: four walls of small logs under a sod roof of the same size. The front is the
 * gable to the south (+z). x 0..WIDTH is the width, z 0..DEPTH the length, y 0 the first air above the ground.
 */
final class Cabin {
    static final int WIDTH = 8, DEPTH = 8, WALL = 3;

    private Cabin() {}

    static void build(Stage s) {
        BlockState alongX = small("spruce_small_logs", "axis=x"), alongZ = small("spruce_small_logs", "axis=z");

        // foundation and floor
        s.fill(0, -1, 0, WIDTH, -1, DEPTH, block("cobblestone"));
        s.fill(1, -1, 1, WIDTH - 1, -1, DEPTH - 1, block("spruce_planks"));

        // the walls
        for (int y = 0; y < WALL; y++) {
            s.fill(0, y, 0, WIDTH, y, 0, alongX);
            s.fill(0, y, DEPTH, WIDTH, y, DEPTH, alongX);
            s.fill(0, y, 1, 0, y, DEPTH - 1, alongZ);
            s.fill(WIDTH, y, 1, WIDTH, y, DEPTH - 1, alongZ);
        }

        // the roof: stairs up both slopes from the top of the walls, slabs on the ridge, the gables filled with logs
        int middle = WIDTH / 2;
        for (int step = 0; step < middle; step++) {
            int y = WALL + step;
            s.fill(step, y, 0, step, y, DEPTH, small("sod_roof_stairs", "facing=east"));
            s.fill(WIDTH - step, y, 0, WIDTH - step, y, DEPTH, small("sod_roof_stairs", "facing=west"));
            s.fill(step + 1, y, 0, WIDTH - 1 - step, y, 0, alongX);
            s.fill(step + 1, y, DEPTH, WIDTH - 1 - step, y, DEPTH, alongX);
        }
        s.fill(middle, WALL + middle - 1, 1, middle, WALL + middle - 1, DEPTH - 1, alongZ);  // the ridge log
        s.fill(middle, WALL + middle, 0, middle, WALL + middle, DEPTH, small("sod_roof_slab", "axis=z", "type=bottom"));

        // door and windows
        s.put(4, 0, DEPTH, with(block("spruce_door"), "facing=north", "half=lower"));
        s.put(4, 1, DEPTH, with(block("spruce_door"), "facing=north", "half=upper"));
        BlockState pane = block("glass_pane");
        for (int x : new int[] {2, 6}) {
            s.put(x, 1, DEPTH, pane).put(x, 1, 0, pane);
        }
        for (int z : new int[] {5, 6}) {
            s.put(0, 1, z, pane).put(WIDTH, 1, z, pane);
        }

        // inside: a lantern on a barrel behind every window
        for (int[] at : new int[][] {{2, 7}, {6, 7}, {1, 5}, {7, 5}, {6, 1}}) {
            s.put(at[0], 0, at[1], with(block("barrel"), "facing=up")).put(at[0], 1, at[1], block("lantern"));
        }
        s.put(1, 0, 1, with(block("furnace"), "facing=south", "lit=true"));
        s.put(2, 0, 1, block("crafting_table"));
    }

    /** the yard: a path to the door, a log fence with a gate, a wood pile and a chopping block */
    static void yard(Stage s) {
        int front = DEPTH + 1, fence = front + 7;
        BlockState rail = small("spruce_small_log_fence"), path = block("dirt_path");
        for (int z = front; z <= fence + 3; z++) {
            s.put(4, -1, z, path);
            if (z % 3 != 0 && z != fence) {
                s.put(z % 2 == 0 ? 3 : 5, -1, z, path);
            }
        }
        for (int x = -4; x <= 12; x++) {
            if (x != 4) {
                s.put(x, 0, fence, rail);
            }
        }
        s.put(4, 0, fence, with(block("spruce_fence_gate"), "facing=south"));
        s.put(3, 1, fence, block("lantern")).put(5, 1, fence, block("lantern"));
        for (int z = fence - 1; z >= 2; z--) {
            s.put(-4, 0, z, rail).put(12, 0, z, rail);
        }

        // firewood against the western wall: single small logs, the top row not full yet
        for (int z = 1; z <= 3; z++) {
            s.put(-1, 0, z, logs("x", true, true, true, true));
        }
        s.put(-1, 1, 1, logs("x", true, false, true, false)).put(-1, 1, 2, logs("x", true, false, false, false));

        // a lantern on each side of the door
        s.put(3, 0, front, block("lantern")).put(5, 0, front, block("lantern"));

        // the chopping block, and logs waiting for it
        s.put(9, 0, 12, with(block("stripped_spruce_log"), "axis=y"));
        s.put(10, 0, 13, logs("x", true, false, true, false));
        s.put(9, 0, 14, logs("z", true, false, false, false));
        s.put(0, 0, 13, with(block("sweet_berry_bush"), "age=3")).put(-1, 0, 14, with(block("sweet_berry_bush"), "age=3"));
        s.put(1, 0, 11, block("fern")).put(7, 0, 11, block("fern")).put(6, 0, 14, block("short_grass"));
        s.put(-2, 0, 11, block("poppy")).put(2, 0, 14, block("oxeye_daisy")).put(10, 0, 10, block("oxeye_daisy"));
        s.put(11, 0, 9, block("fern")).put(10, 0, 6, block("short_grass")).put(-3, 0, 9, block("cornflower"));
    }

    /** single small logs of spruce in the quarters of one block (see SingleLogBlock for their order) */
    static BlockState logs(String axis, boolean... quarters) {
        BlockState state = small("spruce_small_log", "axis=" + axis);
        for (int i = 0; i < 4; i++) {
            state = with(state, "log_" + i + "=" + quarters[i]);
        }
        return state;
    }
}
