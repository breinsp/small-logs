package stillwild.smalllogs.screenshots;

import static stillwild.smalllogs.screenshots.Stage.block;
import static stillwild.smalllogs.screenshots.Stage.small;
import static stillwild.smalllogs.screenshots.Stage.with;

import java.util.List;

/** The close-ups: every wood, the single logs filling a block, and the fence. Each is built on level ground. */
final class Details {
    /** wood, and what its blocks are called */
    static final List<String[]> WOODS = List.of(
        new String[] {"oak", "logs"}, new String[] {"spruce", "logs"}, new String[] {"birch", "logs"},
        new String[] {"jungle", "logs"}, new String[] {"acacia", "logs"}, new String[] {"dark_oak", "logs"},
        new String[] {"mangrove", "logs"}, new String[] {"cherry", "logs"}, new String[] {"pale_oak", "logs"},
        new String[] {"bamboo", "bundles"}, new String[] {"crimson", "stems"}, new String[] {"warped", "stems"});

    private Details() {}

    /** a row of cabin corners, one for each wood, the stripped logs on top; corners point south-east */
    static void woods(Stage s) {
        for (int i = 0; i < WOODS.size(); i++) {
            String wood = WOODS.get(i)[0], kind = "_small_" + WOODS.get(i)[1];
            int x = 4 * (i % 6), z = 6 * (i / 6), y = i < 6 ? 2 : 0;
            for (int h = 0; h < 4; h++) {
                String name = (h < 2 ? "" : "stripped_") + wood + kind;
                s.put(x + 1, y + h, z, small(name, "axis=x")).put(x, y + h, z, small(name, "axis=x"));
                s.put(x + 1, y + h, z - 1, small(name, "axis=z"));
            }
            if (y > 0) {
                s.fill(x - 1, 0, z - 2, x + 2, y - 1, z, block("grass_block"));
            }
        }
    }

    /** two walls that meet: the corner points south-east */
    static void corner(Stage s) {
        for (int y = 0; y < 4; y++) {
            s.fill(-6, y, 0, 0, y, 0, small("oak_small_logs", "axis=x"));
            s.fill(0, y, -6, 0, y, -1, small("oak_small_logs", "axis=z"));
        }
        s.fill(-6, -1, 0, 0, -1, 0, block("cobblestone")).fill(0, -1, -6, 0, -1, -1, block("mossy_cobblestone"));
        s.fill(-6, -1, -6, -1, -1, -1, block("oak_planks"));
    }

    /** one, two, three and four single logs in a block, lying and standing */
    static void quarters(Stage s) {
        for (int n = 1; n <= 4; n++) {
            boolean two = n >= 2, three = n >= 3, four = n == 4;
            // lying along z, the ends to the south: a = x, b = y, so quarters 0 and 1 are the bottom row
            s.put(2 * n - 2, 0, 0, Cabin.logs("z", true, two, three, four));
            s.put(2 * n - 2, 0, -3, Cabin.logs("y", true, two, three, four));
        }
    }

    /** rails between posts, a gate and lanterns, and a stripped birch one along the side */
    static void fence(Stage s) {
        var rail = small("spruce_small_log_fence");
        var birch = small("stripped_birch_small_log_fence");
        for (int x = 0; x <= 10; x++) {
            if (x != 5) {
                s.put(x, 0, 0, rail);
            }
        }
        for (int z = -1; z >= -5; z--) {
            s.put(0, 0, z, rail).put(10, 0, z, birch);
        }
        s.put(5, 0, 0, with(block("spruce_fence_gate"), "facing=south"));
        for (int x : new int[] {0, 4, 6, 10}) {
            s.put(x, 1, 0, rail).put(x, 2, 0, block("lantern"));
        }
        for (int x = 1; x <= 3; x++) {  // two rails high
            s.put(x, 1, 0, rail);
        }
    }
}
