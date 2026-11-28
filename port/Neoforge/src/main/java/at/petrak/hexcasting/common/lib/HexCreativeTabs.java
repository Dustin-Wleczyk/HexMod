package at.petrak.hexcasting.common.lib;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.mod.HexTags;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.common.items.storage.ItemScroll;
import at.petrak.hexcasting.api.utils.HexUtils;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import static at.petrak.hexcasting.api.HexAPI.modLoc;

public class HexCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> REGISTER =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, HexAPI.MOD_ID);

    public static void register(IEventBus bus) { REGISTER.register(bus); }

    public static final Holder<CreativeModeTab> HEX = REGISTER.register("hexcasting", () ->
            CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                    .icon(() -> new ItemStack(HexItems.SPELLBOOK.get()))
                    .title(Component.translatable("itemGroup.hexcasting.hexcasting"))
                    .displayItems((parameters, output) -> {
                        // The source registers block items first, then ordinary items.
                        for (var block : java.util.List.of(
                                HexItems.CONJURED_LIGHT, HexItems.CONJURED_BLOCK,
                                HexItems.IMPETUS_EMPTY, HexItems.IMPETUS_RIGHTCLICK, HexItems.IMPETUS_LOOK,
                                HexItems.IMPETUS_REDSTONE, HexItems.EMPTY_DIRECTRIX, HexItems.DIRECTRIX_REDSTONE,
                                HexItems.DIRECTRIX_BOOLEAN, HexItems.AKASHIC_RECORD, HexItems.AKASHIC_BOOKSHELF,
                                HexItems.AKASHIC_LIGATURE, HexItems.QUENCHED_ALLAY, HexItems.QUENCHED_ALLAY_TILES,
                                HexItems.QUENCHED_ALLAY_BRICKS, HexItems.QUENCHED_ALLAY_BRICKS_SMALL,
                                HexItems.SLATE_BLOCK, HexItems.SLATE_TILES,
                                HexItems.SLATE_BRICKS, HexItems.SLATE_BRICKS_SMALL, HexItems.SLATE_PILLAR,
                                HexItems.AMETHYST_DUST_BLOCK,
                                HexItems.AMETHYST_TILES, HexItems.AMETHYST_BRICKS, HexItems.AMETHYST_BRICKS_SMALL,
                                HexItems.AMETHYST_PILLAR, HexItems.SLATE_AMETHYST_TILES,
                                HexItems.SLATE_AMETHYST_BRICKS, HexItems.SLATE_AMETHYST_BRICKS_SMALL,
                                HexItems.SLATE_AMETHYST_PILLAR, HexItems.SCROLL_PAPER, HexItems.ANCIENT_SCROLL_PAPER,
                                HexItems.SCROLL_PAPER_LANTERN, HexItems.ANCIENT_SCROLL_PAPER_LANTERN,
                                HexItems.AMETHYST_SCONCE)) {
                            output.accept(block.get());
                        }
                        for(var block:java.util.List.of(HexItems.EDIFIED_LOG,HexItems.EDIFIED_LOG_AMETHYST,HexItems.EDIFIED_LOG_AVENTURINE,HexItems.EDIFIED_LOG_CITRINE,HexItems.EDIFIED_LOG_PURPLE,HexItems.STRIPPED_EDIFIED_LOG,HexItems.EDIFIED_WOOD,HexItems.STRIPPED_EDIFIED_WOOD,HexItems.EDIFIED_PLANKS,HexItems.EDIFIED_PANEL,HexItems.EDIFIED_TILE,HexItems.AMETHYST_EDIFIED_LEAVES,HexItems.AVENTURINE_EDIFIED_LEAVES,HexItems.CITRINE_EDIFIED_LEAVES,HexItems.EDIFIED_DOOR,HexItems.EDIFIED_TRAPDOOR,HexItems.EDIFIED_STAIRS,HexItems.EDIFIED_FENCE,HexItems.EDIFIED_FENCE_GATE,HexItems.EDIFIED_SLAB,HexItems.EDIFIED_BUTTON,HexItems.EDIFIED_PRESSURE_PLATE))output.accept(block.get());
                        output.accept(HexItems.AMETHYST_DUST.get());
                        output.accept(HexItems.CHARGED_AMETHYST.get());
                        output.accept(HexItems.QUENCHED_SHARD.get());
                        for(var staff:java.util.List.of(HexItems.STAFF_OAK,HexItems.STAFF_SPRUCE,HexItems.STAFF_BIRCH,HexItems.STAFF_JUNGLE,HexItems.STAFF_ACACIA,HexItems.STAFF_DARK_OAK,HexItems.STAFF_CRIMSON,HexItems.STAFF_WARPED,HexItems.STAFF_MANGROVE,HexItems.STAFF_CHERRY,HexItems.STAFF_BAMBOO,HexItems.STAFF_EDIFIED,HexItems.STAFF_QUENCHED,HexItems.STAFF_MINDSPLICE))output.accept(staff.get());
                        output.accept(HexItems.SCRYING_LENS.get());
                        output.accept(HexItems.ABACUS.get());
                        output.accept(HexItems.THOUGHT_KNOT.get());
                        output.accept(HexItems.FOCUS.get());
                        output.accept(HexItems.SPELLBOOK.get());
                        output.accept(HexItems.GUIDEBOOK.get());
                        output.accept(HexItems.ANCIENT_CYPHER.get());
                        output.accept(HexItems.CYPHER.get());
                        output.accept(HexItems.TRINKET.get());
                        output.accept(HexItems.ARTIFACT.get());
                        output.accept(HexItems.JEWELER_HAMMER.get());
                        output.accept(HexItems.SCROLL_SMOL.get());
                        output.accept(HexItems.SCROLL_MEDIUM.get());
                        output.accept(HexItems.SCROLL_LARGE.get());
                        output.accept(HexItems.SLATE.get());
                        for (var fill : java.util.List.of(
                                at.petrak.hexcasting.api.misc.MediaConstants.DUST_UNIT,
                                at.petrak.hexcasting.api.misc.MediaConstants.SHARD_UNIT,
                                at.petrak.hexcasting.api.misc.MediaConstants.CRYSTAL_UNIT,
                                at.petrak.hexcasting.api.misc.MediaConstants.QUENCHED_SHARD_UNIT,
                                at.petrak.hexcasting.api.misc.MediaConstants.QUENCHED_BLOCK_UNIT)) {
                            output.accept(at.petrak.hexcasting.common.items.magic.ItemMediaHolder.withMedia(
                                    new ItemStack(HexItems.BATTERY.get()), fill * 64, fill * 64));
                        }
                        HexItems.DYE_PIGMENTS.values().forEach(pigment -> output.accept(pigment.get()));
                        HexItems.PRIDE_PIGMENTS.values().forEach(pigment -> output.accept(pigment.get()));
                        output.accept(HexItems.UUID_PIGMENT.get());
                        output.accept(HexItems.DEFAULT_PIGMENT.get());
                        output.accept(HexItems.ANCIENT_PIGMENT.get());
                        output.accept(HexItems.SUBMARINE_SANDWICH.get());
                        output.accept(HexItems.LORE_FRAGMENT.get());
                        output.accept(HexItems.CREATIVE_UNLOCKER.get());
                    }).build());
    public static final ResourceKey<CreativeModeTab> HEX_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, modLoc("hexcasting"));

    // The scroll tab is intentionally populated at tab-build time: its entries are
    // generated from the active per-world-pattern tag, including datapack additions.
    public static final Holder<CreativeModeTab> SCROLLS = REGISTER.register("scrolls", () ->
            CreativeModeTab.builder(CreativeModeTab.Row.TOP, 1)
                    .icon(() -> new ItemStack(HexItems.SCROLL_LARGE.get()))
                    .title(Component.translatable("itemGroup.hexcasting.scrolls"))
                    .build());
    public static final ResourceKey<CreativeModeTab> SCROLLS_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, modLoc("scrolls"));

    public static void addScrollEntries(BuildCreativeModeTabContentsEvent event) {
        if (!SCROLLS_KEY.equals(event.getTabKey())) return;

        var registry = HexActions.REGISTRY;
        var keys = new java.util.ArrayList<ResourceKey<at.petrak.hexcasting.api.casting.ActionRegistryEntry>>();
        for (var key : registry.registryKeySet()) {
            if (HexUtils.isOfTag(registry, key, HexTags.Actions.PER_WORLD_PATTERN)) keys.add(key);
        }
        keys.sort(java.util.Comparator.comparing(key -> key.identifier().toString()));
        for (var key : keys) {
            event.accept(ItemScroll.withPerWorldPattern(new ItemStack(HexItems.SCROLL_LARGE.get()), key));
        }
    }
}
