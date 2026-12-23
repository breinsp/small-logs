package stillwild.smalllogs.screenshots;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Collects the blocks of a scene around an origin, then places them all and lets them join up. Scenes are
 * written with their front to the south; the site is best seen from the north, so everything is turned
 * by half a turn: (x, z) of a scene lies at (-x, -z) from the origin.
 */
final class Stage {
    private final ServerLevel level;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    Stage(ServerLevel level, BlockPos origin) {
        this.level = level;
        this.origin = origin;
    }

    /** a block by name ("smalllogs:oak_small_logs", or a vanilla one without the namespace) */
    static BlockState block(String name) {
        Identifier id = name.contains(":") ? Identifier.parse(name) : Identifier.withDefaultNamespace(name);
        if (!BuiltInRegistries.BLOCK.containsKey(id)) {
            throw new IllegalArgumentException("no block " + id);
        }
        return BuiltInRegistries.BLOCK.getValue(id).defaultBlockState();
    }

    /** a block of the mod with properties: small("oak_small_logs", "axis=x") */
    static BlockState small(String name, String... properties) {
        return with(block("smalllogs:" + name), properties);
    }

    static BlockState with(BlockState state, String... properties) {
        for (String p : properties) {
            String[] kv = p.split("=");
            Property<?> property = state.getBlock().getStateDefinition().getProperty(kv[0]);
            if (property == null) {
                throw new IllegalArgumentException(state + " has no " + kv[0]);
            }
            state = set(state, property, kv[1]);
        }
        return state;
    }

    private static <T extends Comparable<T>> BlockState set(BlockState state, Property<T> property, String value) {
        return state.setValue(property, property.getValue(value).orElseThrow(() -> new IllegalArgumentException(property + " " + value)));
    }

    Stage put(int x, int y, int z, BlockState state) {
        blocks.put(at(x, y, z), state.rotate(Rotation.CLOCKWISE_180));
        return this;
    }

    Stage fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
        for (int y = y0; y <= y1; y++) {
            for (int z = z0; z <= z1; z++) {
                for (int x = x0; x <= x1; x++) {
                    put(x, y, z, state);
                }
            }
        }
        return this;
    }

    private BlockPos at(int x, int y, int z) {
        return origin.offset(-x, y, -z);
    }

    /** Places everything without updates, then lets each block look at its neighbours, as if built by hand. */
    void build() {
        int quiet = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
        blocks.forEach((pos, state) -> level.setBlock(pos, state, quiet));
        for (int pass = 0; pass < 3; pass++) {
            for (BlockPos pos : blocks.keySet()) {
                BlockState state = level.getBlockState(pos);
                BlockState joined = Block.updateFromNeighbourShapes(state, level, pos);
                if (joined != state && !joined.isAir()) {
                    level.setBlock(pos, joined, quiet);
                }
            }
        }
    }

    /**
     * Levels the ground around the scene: soil below, nothing above, with a natural slope back to the
     * land around it over the outer margin.
     */
    void level(int x0, int z0, int x1, int z1, int margin, int height) {
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState(), dirt = Blocks.DIRT.defaultBlockState(), air = Blocks.AIR.defaultBlockState();
        int quiet = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
        fell(x0 - 9, z0 - 2, x1 + 2, z1 + 8);
        for (int x = x0 - margin; x <= x1 + margin; x++) {
            for (int z = z0 - margin; z <= z1 + margin; z++) {
                int out = Math.max(Math.max(x0 - x, x - x1), Math.max(Math.max(z0 - z, z - z1), 0));
                BlockPos column = at(x, 0, z);
                int ground = ground(level, column.getX(), column.getZ()) - origin.getY();
                int want = Math.abs(ground) <= out ? ground : Integer.signum(ground) * out;
                if (want == ground && out > 0) {
                    continue;
                }
                for (int y = want; y < height; y++) {
                    level.setBlock(column.above(y), air, quiet);
                }
                for (int y = want - 1; y >= Math.min(ground, want) - 3; y--) {
                    level.setBlock(column.above(y), y == want - 1 ? grass : dirt, quiet);
                }
            }
        }
    }

    /** Sows grass, ferns and flowers on the bare grass of an area, the same ones every time. */
    void sow(int x0, int z0, int x1, int z1) {
        String[] plants = {"short_grass", "short_grass", "short_grass", "short_grass", "fern", "fern", "oxeye_daisy", "cornflower", "dandelion"};
        Random random = new Random(26);
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                BlockPos pos = at(x, 0, z);
                pos = pos.atY(ground(level, pos.getX(), pos.getZ()));
                boolean sown = random.nextInt(100) < 22;
                String plant = plants[random.nextInt(plants.length)];
                if (sown && level.getBlockState(pos).isAir() && level.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK)) {
                    level.setBlock(pos, block(plant), Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    /** the first block above the ground, below any tree */
    private static int ground(ServerLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockState below;
        while (y > level.getMinY() && ((below = level.getBlockState(new BlockPos(x, y - 1, z))).is(BlockTags.LOGS) || below.isAir())) {
            y--;
        }
        return y;
    }

    /** Removes the trees that stand in an area, each with its own leaves, and leaves the ones around it whole. */
    private void fell(int x0, int z0, int x1, int z1) {
        int reach = 8, quiet = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
        List<int[]> trunks = new ArrayList<>();  // x, z, 1: goes, 0: stays
        for (int x = x0 - reach; x <= x1 + reach; x++) {
            for (int z = z0 - reach; z <= z1 + reach; z++) {
                BlockPos pos = at(x, 0, z);
                BlockPos foot = pos.atY(ground(level, pos.getX(), pos.getZ()));
                if (level.getBlockState(foot).is(BlockTags.LOGS)) {
                    boolean goes = x >= x0 && x <= x1 && z >= z0 && z <= z1;
                    trunks.add(new int[] {x, z, goes ? 1 : 0});
                    if (goes) {  // a tree turns the grass under it to dirt
                        level.setBlock(foot.below(), Blocks.GRASS_BLOCK.defaultBlockState(), quiet);
                    }
                }
            }
        }
        for (int x = x0 - reach; x <= x1 + reach; x++) {
            for (int z = z0 - reach; z <= z1 + reach; z++) {
                int nearest = Integer.MAX_VALUE;
                boolean goes = false;
                for (int[] t : trunks) {
                    int distance = (t[0] - x) * (t[0] - x) + (t[1] - z) * (t[1] - z);
                    if (distance < nearest) {
                        nearest = distance;
                        goes = t[2] == 1;
                    }
                }
                for (int y = -6; goes && y < 40; y++) {
                    BlockPos pos = at(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), quiet);
                    }
                }
            }
        }
    }
}
