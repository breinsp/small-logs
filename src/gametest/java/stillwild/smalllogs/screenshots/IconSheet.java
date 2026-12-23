package stillwild.smalllogs.screenshots;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** The items of the recipes in a row on plain magenta, to be cut out as icons (tools/pictures.py). */
final class IconSheet extends Screen {
    static final List<String> ITEMS = List.of("minecraft:spruce_log", "smalllogs:spruce_small_logs",
        "smalllogs:spruce_small_log", "smalllogs:spruce_small_log_fence", "minecraft:wheat_seeds", "minecraft:dirt",
        "smalllogs:sod_roof", "smalllogs:sod_roof_stairs", "smalllogs:sod_roof_slab", "minecraft:stonecutter",
        "minecraft:crafting_table", "minecraft:iron_axe");
    static final int CELL = 20;

    IconSheet() {
        super(Component.empty());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0xFFFF00FF);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        for (int i = 0; i < ITEMS.size(); i++) {
            var item = BuiltInRegistries.ITEM.getValue(Identifier.parse(ITEMS.get(i)));
            graphics.fakeItem(new ItemStack(item), 2 + CELL * (i % 4), 2 + CELL * (i / 4));
        }
    }
}
