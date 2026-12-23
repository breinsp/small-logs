package stillwild.smalllogs.screenshots;

import static stillwild.smalllogs.screenshots.Stage.block;
import static stillwild.smalllogs.screenshots.Stage.small;
import static stillwild.smalllogs.screenshots.Stage.with;

import net.minecraft.world.level.block.state.BlockState;

/**
 * The cabin of the pictures. The front is the gable to the south (+z), with a porch under the roof.
 * x 0..8 is the width, z 0..DEPTH the length, y 0 the first air above the ground.
 */
final class Cabin {
    static final int WIDTH = 8, DEPTH = 8, PORCH = 3;

    private Cabin() {}

    static void build(Stage s) {
        BlockState air = block("air");
        BlockState alongX = small("spruce_small_logs", "axis=x"), alongZ = small("spruce_small_logs", "axis=z");
        BlockState upright = small("stripped_spruce_small_logs", "axis=y");
        BlockState beam = small("stripped_spruce_small_logs", "axis=x");
        int porch = DEPTH + PORCH - 1;  // the row of the porch posts

        // foundation and floors
        s.fill(0, -1, 0, WIDTH, -1, DEPTH, block("cobblestone"));
        s.fill(1, -1, 1, WIDTH - 1, -1, DEPTH - 1, block("spruce_planks"));
        s.fill(0, -1, DEPTH + 1, WIDTH, -1, porch, small("stripped_spruce_small_logs", "axis=x"));
        s.fill(0, 0, 0, WIDTH, 7, porch + 1, air);

        // walls, three blocks high, then the two gables up to the ridge
        for (int y = 0; y < 3; y++) {
            s.fill(0, y, 0, WIDTH, y, 0, alongX);
            s.fill(0, y, DEPTH, WIDTH, y, DEPTH, alongX);
            s.fill(0, y, 1, 0, y, DEPTH - 1, alongZ);
            s.fill(WIDTH, y, 1, WIDTH, y, DEPTH - 1, alongZ);
        }
        for (int step = 0; step < 4; step++) {
            s.fill(1 + step, 3 + step, 0, WIDTH - 1 - step, 3 + step, 0, alongX);
            s.fill(1 + step, 3 + step, DEPTH, WIDTH - 1 - step, 3 + step, DEPTH, alongX);
        }

        // door and windows
        s.put(4, 0, DEPTH, with(block("spruce_door"), "facing=north", "half=lower"));
        s.put(4, 1, DEPTH, with(block("spruce_door"), "facing=north", "half=upper"));
        BlockState pane = block("glass_pane");
        for (int x : new int[] {2, 6}) {
            s.put(x, 1, DEPTH, pane);
            s.put(x, 1, 0, pane);
        }
        for (int z : new int[] {2, 3, 5, 6}) {
            s.put(WIDTH, 1, z, pane);
            s.put(0, 1, z, pane);
        }
        s.put(4, 4, DEPTH, pane);
        s.put(4, 4, 0, pane);

        // the roof: stairs up both slopes, slabs on the ridge, one block over the back and over the porch
        for (int z = -1; z <= porch + 1; z++) {
            for (int step = 0; step <= 4; step++) {
                s.put(step - 1, 2 + step, z, small("sod_roof_stairs", "facing=east"));
                s.put(WIDTH + 1 - step, 2 + step, z, small("sod_roof_stairs", "facing=west"));
            }
            s.put(4, 7, z, small("sod_roof_slab", "axis=z", "type=bottom"));
            s.put(4, 6, z, z == 0 || z == DEPTH ? alongX : small("spruce_small_logs", "axis=z"));  // the ridge log
        }

        // the porch: posts, a beam and a king post in the gable, a railing with a way in
        for (int x : new int[] {0, WIDTH}) {
            s.fill(x, 0, porch, x, 2, porch, upright);
        }
        s.fill(1, 3, porch, WIDTH - 1, 3, porch, beam);
        s.fill(4, 4, porch, 4, 5, porch, upright);
        BlockState rail = small("spruce_small_log_fence");
        for (int x : new int[] {1, 2, 6, 7}) {
            s.put(x, 0, porch, rail);
        }
        s.put(0, 0, DEPTH + 1, rail).put(WIDTH, 0, DEPTH + 1, rail);
        BlockState lantern = with(block("lantern"), "hanging=true");
        s.put(2, 2, porch, lantern).put(6, 2, porch, lantern);

        // inside: light in the windows, and something to see through the door
        s.put(4, 3, 4, small("stripped_spruce_small_logs", "axis=z")).put(4, 2, 4, lantern);
        s.put(1, 0, 1, with(block("furnace"), "facing=south", "lit=true"));
        s.put(2, 0, 1, block("crafting_table")).put(6, 0, 1, with(block("barrel"), "facing=up"));
        s.put(1, 0, 4, block("lantern")).put(7, 0, 4, block("lantern")).put(7, 0, 1, block("lantern"));
        s.put(1, 0, 7, block("lantern")).put(7, 0, 7, block("lantern"));

        // the chimney, through the eastern slope at the back
        s.fill(7, 0, 2, 7, 7, 2, block("cobblestone"));
        s.put(7, 5, 2, block("mossy_cobblestone")).put(7, 8, 2, with(block("campfire"), "lit=true"));
        for (String side : new String[] {"north", "south", "east", "west"}) {
            int dx = side.equals("east") ? 1 : side.equals("west") ? -1 : 0, dz = side.equals("south") ? 1 : side.equals("north") ? -1 : 0;
            s.put(7 + dx, 8, 2 + dz, with(block("spruce_trapdoor"), "facing=" + side, "open=true", "half=bottom"));
        }
    }

    /** the yard: a path to the door, a log fence with a gate, a wood pile and a chopping block */
    static void yard(Stage s) {
        int front = DEPTH + PORCH, fence = front + 7;
        BlockState rail = small("spruce_small_log_fence"), path = block("dirt_path");
        for (int z = front; z <= fence + 3; z++) {
            s.put(4, -1, z, path);
            if (z % 3 != 0) {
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
        for (int z = 2; z <= 6; z++) {
            s.put(-1, 0, z, logs("x", true, true, true, true));
        }
        for (int z = 2; z <= 5; z++) {
            s.put(-1, 1, z, logs("x", true, false, z < 5, false));
        }

        // the chopping block, and logs waiting for it
        s.put(9, 0, 14, with(block("stripped_spruce_log"), "axis=y"));
        s.put(10, 0, 15, logs("x", true, false, true, false));
        s.put(9, 0, 16, logs("z", true, false, false, false));
        s.put(0, 0, 15, with(block("sweet_berry_bush"), "age=3")).put(-1, 0, 16, with(block("sweet_berry_bush"), "age=3"));
        s.put(1, 0, 13, block("fern")).put(7, 0, 13, block("fern")).put(6, 0, 16, block("short_grass"));
        s.put(-2, 0, 13, block("poppy")).put(2, 0, 16, block("oxeye_daisy")).put(10, 0, 12, block("oxeye_daisy"));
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
