package at.petrak.hexcasting.common.lib;

import at.petrak.hexcasting.common.items.magic.*;
import at.petrak.hexcasting.common.items.magic.ItemMediaBattery;
import at.petrak.hexcasting.common.items.ItemJewelerHammer;
import at.petrak.hexcasting.common.items.ItemHexGuidebook;
import at.petrak.hexcasting.common.items.ItemLens;
import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.common.items.pigment.ItemAmethystPigment;
import at.petrak.hexcasting.common.items.pigment.ItemAmethystAndCopperPigment;
import at.petrak.hexcasting.common.items.pigment.ItemDyePigment;
import at.petrak.hexcasting.common.items.pigment.ItemPridePigment;
import at.petrak.hexcasting.common.items.pigment.ItemUUIDPigment;
import net.minecraft.world.item.DyeColor;
import java.util.EnumMap;
import at.petrak.hexcasting.common.items.storage.ItemFocus;
import at.petrak.hexcasting.common.items.storage.ItemSpellbook;
import at.petrak.hexcasting.common.items.storage.ItemAbacus;
import at.petrak.hexcasting.common.items.storage.ItemThoughtKnot;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Original simple media items. Stateful items follow their holder/casting APIs. */
public class HexItems {
    private static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(HexAPI.MOD_ID);
    private static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider>
        EDIFIED_LEAVES_COMPOSTABILITY = net.minecraft.resources.ResourceKey.create(
            net.minecraft.core.registries.Registries.CONTEXT_INT_PROVIDER, HexAPI.modLoc("compostable/edified_leaves"));

    public static final Supplier<net.minecraft.world.item.BlockItem> AKASHIC_RECORD=REGISTER.registerSimpleBlockItem("akashic_record",HexBlocks.AKASHIC_RECORD, props->props.rarity(net.minecraft.world.item.Rarity.RARE));
    public static final Supplier<net.minecraft.world.item.BlockItem> AKASHIC_BOOKSHELF=REGISTER.registerSimpleBlockItem("akashic_bookshelf",HexBlocks.AKASHIC_BOOKSHELF);
    public static final Supplier<net.minecraft.world.item.BlockItem> AKASHIC_LIGATURE=REGISTER.registerSimpleBlockItem("akashic_ligature",HexBlocks.AKASHIC_LIGATURE);
    public static final Supplier<ItemHexGuidebook> GUIDEBOOK = REGISTER.registerItem("guidebook", ItemHexGuidebook::new, props -> props.stacksTo(1));
    public static final Supplier<at.petrak.hexcasting.common.items.ItemLoreFragment> LORE_FRAGMENT=REGISTER.registerItem("lore_fragment",at.petrak.hexcasting.common.items.ItemLoreFragment::new,props->props.stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE));
    public static final Supplier<ItemCreativeUnlocker> CREATIVE_UNLOCKER = REGISTER.registerItem("creative_unlocker", ItemCreativeUnlocker::new,
        props -> props.stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC)
            .food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(20).saturationModifier(1f).alwaysEdible().build()));
    public static final Supplier<at.petrak.hexcasting.common.items.storage.ItemSlate> SLATE=REGISTER.registerItem("slate",props -> new at.petrak.hexcasting.common.items.storage.ItemSlate(HexBlocks.SLATE.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> IMPETUS_EMPTY=REGISTER.registerSimpleBlockItem("impetus/empty",HexBlocks.IMPETUS_EMPTY);
    public static final Supplier<net.minecraft.world.item.BlockItem> IMPETUS_RIGHTCLICK=REGISTER.registerSimpleBlockItem("impetus/rightclick",HexBlocks.IMPETUS_RIGHTCLICK,props -> props.rarity(net.minecraft.world.item.Rarity.UNCOMMON));
    public static final Supplier<net.minecraft.world.item.BlockItem> IMPETUS_LOOK=REGISTER.registerSimpleBlockItem("impetus/look",HexBlocks.IMPETUS_LOOK,props -> props.rarity(net.minecraft.world.item.Rarity.UNCOMMON));
    public static final Supplier<net.minecraft.world.item.BlockItem> IMPETUS_REDSTONE=REGISTER.registerSimpleBlockItem("impetus/redstone",HexBlocks.IMPETUS_REDSTONE,props -> props.rarity(net.minecraft.world.item.Rarity.UNCOMMON));
    public static final Supplier<net.minecraft.world.item.BlockItem> EMPTY_DIRECTRIX=REGISTER.registerSimpleBlockItem("directrix/empty",HexBlocks.EMPTY_DIRECTRIX);
    public static final Supplier<net.minecraft.world.item.BlockItem> DIRECTRIX_REDSTONE=REGISTER.registerSimpleBlockItem("directrix/redstone",HexBlocks.DIRECTRIX_REDSTONE,props -> props.rarity(net.minecraft.world.item.Rarity.UNCOMMON));
    public static final Supplier<net.minecraft.world.item.BlockItem> DIRECTRIX_BOOLEAN=REGISTER.registerSimpleBlockItem("directrix/boolean",HexBlocks.DIRECTRIX_BOOLEAN,props -> props.rarity(net.minecraft.world.item.Rarity.UNCOMMON));
    public static final Supplier<net.minecraft.world.item.BlockItem> SLATE_BLOCK=REGISTER.registerSimpleBlockItem("slate_block",HexBlocks.SLATE_BLOCK);
    public static final Supplier<net.minecraft.world.item.BlockItem> SLATE_TILES=REGISTER.registerSimpleBlockItem("slate_tiles",HexBlocks.SLATE_TILES);
    public static final Supplier<net.minecraft.world.item.BlockItem> SLATE_BRICKS=REGISTER.registerSimpleBlockItem("slate_bricks",HexBlocks.SLATE_BRICKS);
    public static final Supplier<net.minecraft.world.item.BlockItem> SLATE_BRICKS_SMALL=REGISTER.registerSimpleBlockItem("slate_bricks_small",HexBlocks.SLATE_BRICKS_SMALL);
    public static final Supplier<net.minecraft.world.item.BlockItem> SLATE_PILLAR=REGISTER.registerSimpleBlockItem("slate_pillar",HexBlocks.SLATE_PILLAR);
    public static final Supplier<net.minecraft.world.item.BlockItem> AMETHYST_TILES=REGISTER.registerSimpleBlockItem("amethyst_tiles",HexBlocks.AMETHYST_TILES);
    public static final Supplier<net.minecraft.world.item.BlockItem> AMETHYST_BRICKS=REGISTER.registerSimpleBlockItem("amethyst_bricks",HexBlocks.AMETHYST_BRICKS);
    public static final Supplier<net.minecraft.world.item.BlockItem> AMETHYST_BRICKS_SMALL=REGISTER.registerSimpleBlockItem("amethyst_bricks_small",HexBlocks.AMETHYST_BRICKS_SMALL);
    public static final Supplier<net.minecraft.world.item.BlockItem> AMETHYST_PILLAR=REGISTER.registerSimpleBlockItem("amethyst_pillar",HexBlocks.AMETHYST_PILLAR);
    public static final Supplier<net.minecraft.world.item.BlockItem> SLATE_AMETHYST_TILES=REGISTER.registerSimpleBlockItem("slate_amethyst_tiles",HexBlocks.SLATE_AMETHYST_TILES);
    public static final Supplier<net.minecraft.world.item.BlockItem> SLATE_AMETHYST_BRICKS=REGISTER.registerSimpleBlockItem("slate_amethyst_bricks",HexBlocks.SLATE_AMETHYST_BRICKS);
    public static final Supplier<net.minecraft.world.item.BlockItem> SLATE_AMETHYST_BRICKS_SMALL=REGISTER.registerSimpleBlockItem("slate_amethyst_bricks_small",HexBlocks.SLATE_AMETHYST_BRICKS_SMALL);
    public static final Supplier<net.minecraft.world.item.BlockItem> SLATE_AMETHYST_PILLAR=REGISTER.registerSimpleBlockItem("slate_amethyst_pillar",HexBlocks.SLATE_AMETHYST_PILLAR);
    public static final Supplier<net.minecraft.world.item.BlockItem> QUENCHED_ALLAY=REGISTER.registerSimpleBlockItem("quenched_allay",HexBlocks.QUENCHED_ALLAY,props->props.rarity(net.minecraft.world.item.Rarity.UNCOMMON));
    public static final Supplier<net.minecraft.world.item.BlockItem> QUENCHED_ALLAY_TILES=REGISTER.registerSimpleBlockItem("quenched_allay_tiles",HexBlocks.QUENCHED_ALLAY_TILES);
    public static final Supplier<net.minecraft.world.item.BlockItem> QUENCHED_ALLAY_BRICKS=REGISTER.registerSimpleBlockItem("quenched_allay_bricks",HexBlocks.QUENCHED_ALLAY_BRICKS);
    public static final Supplier<net.minecraft.world.item.BlockItem> QUENCHED_ALLAY_BRICKS_SMALL=REGISTER.registerSimpleBlockItem("quenched_allay_bricks_small",HexBlocks.QUENCHED_ALLAY_BRICKS_SMALL);
    public static final Supplier<net.minecraft.world.item.BlockItem> AMETHYST_DUST_BLOCK=REGISTER.registerSimpleBlockItem("amethyst_dust_block",HexBlocks.AMETHYST_DUST_BLOCK);
    public static final Supplier<net.minecraft.world.item.BlockItem> AMETHYST_SCONCE=REGISTER.registerSimpleBlockItem("amethyst_sconce",HexBlocks.SCONCE);
    public static final Supplier<net.minecraft.world.item.BlockItem> SCROLL_PAPER=REGISTER.registerSimpleBlockItem("scroll_paper",HexBlocks.SCROLL_PAPER);
    public static final Supplier<net.minecraft.world.item.BlockItem> ANCIENT_SCROLL_PAPER=REGISTER.registerSimpleBlockItem("ancient_scroll_paper",HexBlocks.ANCIENT_SCROLL_PAPER);
    public static final Supplier<net.minecraft.world.item.BlockItem> SCROLL_PAPER_LANTERN=REGISTER.registerSimpleBlockItem("scroll_paper_lantern",HexBlocks.SCROLL_PAPER_LANTERN);
    public static final Supplier<net.minecraft.world.item.BlockItem> ANCIENT_SCROLL_PAPER_LANTERN=REGISTER.registerSimpleBlockItem("ancient_scroll_paper_lantern",HexBlocks.ANCIENT_SCROLL_PAPER_LANTERN);
    public static void register(IEventBus bus) { REGISTER.register(bus); }

    public static final Supplier<at.petrak.hexcasting.common.items.ItemStaff> STAFF_OAK = REGISTER.registerItem("staff/oak", at.petrak.hexcasting.common.items.ItemStaff::new, props -> props.stacksTo(1));

    public static final Supplier<at.petrak.hexcasting.common.items.ItemStaff> STAFF_SPRUCE = REGISTER.registerItem("staff/spruce", at.petrak.hexcasting.common.items.ItemStaff::new, props -> props.stacksTo(1));
    public static final Supplier<at.petrak.hexcasting.common.items.ItemStaff> STAFF_BIRCH = REGISTER.registerItem("staff/birch", at.petrak.hexcasting.common.items.ItemStaff::new, props -> props.stacksTo(1));
    public static final Supplier<at.petrak.hexcasting.common.items.ItemStaff> STAFF_JUNGLE = REGISTER.registerItem("staff/jungle", at.petrak.hexcasting.common.items.ItemStaff::new, props -> props.stacksTo(1));
    public static final Supplier<at.petrak.hexcasting.common.items.ItemStaff> STAFF_ACACIA = REGISTER.registerItem("staff/acacia", at.petrak.hexcasting.common.items.ItemStaff::new, props -> props.stacksTo(1));
    public static final Supplier<at.petrak.hexcasting.common.items.ItemStaff> STAFF_DARK_OAK = REGISTER.registerItem("staff/dark_oak", at.petrak.hexcasting.common.items.ItemStaff::new, props -> props.stacksTo(1));
    public static final Supplier<at.petrak.hexcasting.common.items.ItemStaff> STAFF_CRIMSON = REGISTER.registerItem("staff/crimson", at.petrak.hexcasting.common.items.ItemStaff::new, props -> props.stacksTo(1));
    public static final Supplier<at.petrak.hexcasting.common.items.ItemStaff> STAFF_WARPED = REGISTER.registerItem("staff/warped", at.petrak.hexcasting.common.items.ItemStaff::new, props -> props.stacksTo(1));
    public static final Supplier<at.petrak.hexcasting.common.items.ItemStaff> STAFF_MANGROVE = REGISTER.registerItem("staff/mangrove", at.petrak.hexcasting.common.items.ItemStaff::new, props -> props.stacksTo(1));
    public static final Supplier<at.petrak.hexcasting.common.items.ItemStaff> STAFF_CHERRY = REGISTER.registerItem("staff/cherry", at.petrak.hexcasting.common.items.ItemStaff::new, props -> props.stacksTo(1));
    public static final Supplier<at.petrak.hexcasting.common.items.ItemStaff> STAFF_BAMBOO = REGISTER.registerItem("staff/bamboo", at.petrak.hexcasting.common.items.ItemStaff::new, props -> props.stacksTo(1));

    public static final Supplier<net.minecraft.world.item.BlockItem> CONJURED_BLOCK = REGISTER.registerItem("conjured_block", props -> new net.minecraft.world.item.BlockItem(HexBlocks.CONJURED_BLOCK.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> CONJURED_LIGHT = REGISTER.registerItem("conjured_light", props -> new net.minecraft.world.item.BlockItem(HexBlocks.CONJURED_LIGHT.get(),props));

    public static final Supplier<ItemSpellbook> SPELLBOOK = REGISTER.registerItem("spellbook", ItemSpellbook::new, props -> props.stacksTo(1));
    public static final Supplier<at.petrak.hexcasting.common.items.storage.ItemScroll> SCROLL_SMOL = REGISTER.registerItem("scroll_small", props -> new at.petrak.hexcasting.common.items.storage.ItemScroll(props,1));
    public static final Supplier<at.petrak.hexcasting.common.items.storage.ItemScroll> SCROLL_MEDIUM = REGISTER.registerItem("scroll_medium", props -> new at.petrak.hexcasting.common.items.storage.ItemScroll(props,2));
    public static final Supplier<at.petrak.hexcasting.common.items.storage.ItemScroll> SCROLL_LARGE = REGISTER.registerItem("scroll", props -> new at.petrak.hexcasting.common.items.storage.ItemScroll(props,3));
    public static final Supplier<ItemAbacus> ABACUS = REGISTER.registerItem("abacus", ItemAbacus::new, props -> props.stacksTo(1));

    public static final Supplier<at.petrak.hexcasting.common.items.ItemStaff> STAFF_EDIFIED=REGISTER.registerItem("staff/edified",at.petrak.hexcasting.common.items.ItemStaff::new,props -> props.stacksTo(1));
    public static final Supplier<at.petrak.hexcasting.common.items.ItemStaff> STAFF_QUENCHED=REGISTER.registerItem("staff/quenched",at.petrak.hexcasting.common.items.ItemStaff::new,props -> props.stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON));
    public static final Supplier<at.petrak.hexcasting.common.items.ItemStaff> STAFF_MINDSPLICE=REGISTER.registerItem("staff/mindsplice",at.petrak.hexcasting.common.items.ItemStaff::new,props -> props.stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON));
    public static final Supplier<ItemThoughtKnot> THOUGHT_KNOT=REGISTER.registerItem("thought_knot",ItemThoughtKnot::new,props -> props.stacksTo(1));
    public static final Supplier<ItemJewelerHammer> JEWELER_HAMMER=REGISTER.registerItem("jeweler_hammer",props -> new ItemJewelerHammer(props.pickaxe(net.minecraft.world.item.ToolMaterial.IRON,1.0f,-2.8f).durability(net.minecraft.world.item.ToolMaterial.DIAMOND.durability()).stacksTo(1)));
    public static final Supplier<ItemLens> SCRYING_LENS=REGISTER.registerItem("lens",ItemLens::new,props -> props);

    public static final Supplier<net.minecraft.world.item.BlockItem> EDIFIED_LOG=REGISTER.registerItem("edified_log",props -> new net.minecraft.world.item.BlockItem(HexBlocks.EDIFIED_LOG.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> EDIFIED_LOG_AMETHYST=REGISTER.registerItem("edified_log_amethyst",props -> new net.minecraft.world.item.BlockItem(HexBlocks.EDIFIED_LOG_AMETHYST.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> EDIFIED_LOG_AVENTURINE=REGISTER.registerItem("edified_log_aventurine",props -> new net.minecraft.world.item.BlockItem(HexBlocks.EDIFIED_LOG_AVENTURINE.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> EDIFIED_LOG_CITRINE=REGISTER.registerItem("edified_log_citrine",props -> new net.minecraft.world.item.BlockItem(HexBlocks.EDIFIED_LOG_CITRINE.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> EDIFIED_LOG_PURPLE=REGISTER.registerItem("edified_log_purple",props -> new net.minecraft.world.item.BlockItem(HexBlocks.EDIFIED_LOG_PURPLE.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> STRIPPED_EDIFIED_LOG=REGISTER.registerItem("stripped_edified_log",props -> new net.minecraft.world.item.BlockItem(HexBlocks.STRIPPED_EDIFIED_LOG.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> EDIFIED_WOOD=REGISTER.registerItem("edified_wood",props -> new net.minecraft.world.item.BlockItem(HexBlocks.EDIFIED_WOOD.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> STRIPPED_EDIFIED_WOOD=REGISTER.registerItem("stripped_edified_wood",props -> new net.minecraft.world.item.BlockItem(HexBlocks.STRIPPED_EDIFIED_WOOD.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> EDIFIED_PLANKS=REGISTER.registerItem("edified_planks",props -> new net.minecraft.world.item.BlockItem(HexBlocks.EDIFIED_PLANKS.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> EDIFIED_PANEL=REGISTER.registerItem("edified_panel",props -> new net.minecraft.world.item.BlockItem(HexBlocks.EDIFIED_PANEL.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> EDIFIED_TILE=REGISTER.registerItem("edified_tile",props -> new net.minecraft.world.item.BlockItem(HexBlocks.EDIFIED_TILE.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> AMETHYST_EDIFIED_LEAVES=REGISTER.registerItem("amethyst_edified_leaves",props -> new net.minecraft.world.item.BlockItem(HexBlocks.AMETHYST_EDIFIED_LEAVES.get(),props.compostable(EDIFIED_LEAVES_COMPOSTABILITY)));
    public static final Supplier<net.minecraft.world.item.BlockItem> AVENTURINE_EDIFIED_LEAVES=REGISTER.registerItem("aventurine_edified_leaves",props -> new net.minecraft.world.item.BlockItem(HexBlocks.AVENTURINE_EDIFIED_LEAVES.get(),props.compostable(EDIFIED_LEAVES_COMPOSTABILITY)));
    public static final Supplier<net.minecraft.world.item.BlockItem> CITRINE_EDIFIED_LEAVES=REGISTER.registerItem("citrine_edified_leaves",props -> new net.minecraft.world.item.BlockItem(HexBlocks.CITRINE_EDIFIED_LEAVES.get(),props.compostable(EDIFIED_LEAVES_COMPOSTABILITY)));

    public static final Supplier<net.minecraft.world.item.BlockItem> EDIFIED_DOOR=REGISTER.registerItem("edified_door",props -> new net.minecraft.world.item.BlockItem(HexBlocks.EDIFIED_DOOR.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> EDIFIED_TRAPDOOR=REGISTER.registerItem("edified_trapdoor",props -> new net.minecraft.world.item.BlockItem(HexBlocks.EDIFIED_TRAPDOOR.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> EDIFIED_STAIRS=REGISTER.registerItem("edified_stairs",props -> new net.minecraft.world.item.BlockItem(HexBlocks.EDIFIED_STAIRS.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> EDIFIED_FENCE=REGISTER.registerItem("edified_fence",props -> new net.minecraft.world.item.BlockItem(HexBlocks.EDIFIED_FENCE.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> EDIFIED_FENCE_GATE=REGISTER.registerItem("edified_fence_gate",props -> new net.minecraft.world.item.BlockItem(HexBlocks.EDIFIED_FENCE_GATE.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> EDIFIED_SLAB=REGISTER.registerItem("edified_slab",props -> new net.minecraft.world.item.BlockItem(HexBlocks.EDIFIED_SLAB.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> EDIFIED_BUTTON=REGISTER.registerItem("edified_button",props -> new net.minecraft.world.item.BlockItem(HexBlocks.EDIFIED_BUTTON.get(),props));
    public static final Supplier<net.minecraft.world.item.BlockItem> EDIFIED_PRESSURE_PLATE=REGISTER.registerItem("edified_pressure_plate",props -> new net.minecraft.world.item.BlockItem(HexBlocks.EDIFIED_PRESSURE_PLATE.get(),props));

    public static final Supplier<ItemFocus> FOCUS = REGISTER.registerItem("focus", ItemFocus::new, props -> props.stacksTo(1));

    public static final Supplier<Item> AMETHYST_DUST = REGISTER.registerSimpleItem("amethyst_dust");
    public static final Supplier<Item> CHARGED_AMETHYST = REGISTER.registerSimpleItem("charged_amethyst");
    public static final Supplier<Item> QUENCHED_SHARD = REGISTER.registerItem("quenched_allay_shard",props->new Item(props.rarity(net.minecraft.world.item.Rarity.UNCOMMON)));

    public static final Supplier<ItemCypher> CYPHER=REGISTER.registerItem("cypher",ItemCypher::new,props -> props.stacksTo(1));
    public static final Supplier<ItemAncientCypher> ANCIENT_CYPHER=REGISTER.registerItem("ancient_cypher",ItemAncientCypher::new,props -> props.stacksTo(1));
    public static final Supplier<ItemTrinket> TRINKET=REGISTER.registerItem("trinket",ItemTrinket::new,props -> props.stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON));
    public static final Supplier<ItemArtifact> ARTIFACT=REGISTER.registerItem("artifact",ItemArtifact::new,props -> props.stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE));
    public static final Supplier<ItemMediaBattery> BATTERY = REGISTER.registerItem("battery", ItemMediaBattery::new, props -> props.stacksTo(1));
    public static final Supplier<Item> DEFAULT_PIGMENT = REGISTER.registerItem("default_colorizer", ItemAmethystPigment::new, props -> props.stacksTo(1));
    public static final Supplier<Item> ANCIENT_PIGMENT = REGISTER.registerItem("ancient_colorizer", ItemAmethystAndCopperPigment::new, props -> props.stacksTo(1));
    public static final EnumMap<ItemPridePigment.Type, Supplier<ItemPridePigment>> PRIDE_PIGMENTS = makePridePigments();
    public static final Supplier<Item> UUID_PIGMENT = REGISTER.registerItem("uuid_colorizer", ItemUUIDPigment::new, props -> props.stacksTo(1));
    public static final Supplier<Item> SUBMARINE_SANDWICH = REGISTER.registerItem("sub_sandwich", props -> new Item(props.food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(14).saturationModifier(1.2f).build())));
    public static final EnumMap<DyeColor, Supplier<ItemDyePigment>> DYE_PIGMENTS = makeDyePigments();

    private static EnumMap<DyeColor, Supplier<ItemDyePigment>> makeDyePigments() {
        var result = new EnumMap<DyeColor, Supplier<ItemDyePigment>>(DyeColor.class);
        for (var dye : DyeColor.values()) {
            result.put(dye, REGISTER.registerItem("dye_colorizer_" + dye.getName(), props -> new ItemDyePigment(dye, props), props -> props.stacksTo(1)));
        }
        return result;
    }

    private static EnumMap<ItemPridePigment.Type, Supplier<ItemPridePigment>> makePridePigments() {
        var result = new EnumMap<ItemPridePigment.Type, Supplier<ItemPridePigment>>(ItemPridePigment.Type.class);
        for (var type : ItemPridePigment.Type.values()) result.put(type,
            REGISTER.registerItem("pride_colorizer_" + type.getName(), props -> new ItemPridePigment(type, props)));
        return result;
    }

    public static Item.Properties props() { return new Item.Properties(); }
    public static Item.Properties unstackable() { return props().stacksTo(1); }
}
