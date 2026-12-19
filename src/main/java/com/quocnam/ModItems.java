package com.quocnam;

import com.quocnam.items.weapons.*;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    // Create a Deferred Register to hold Blocks which will all be registered under the "quocnamsartifacts" namespace
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(QuocnamsArtifacts.MODID);
    // Create a Deferred Register to hold Items which will all be registered under the "quocnamsartifacts" namespace;
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(QuocnamsArtifacts.MODID);
    // Creates a new Block with the id "quocnamsartifacts:example_block", combining the namespace and path
    public static final DeferredBlock<Block> EXAMPLE_BLOCK = BLOCKS.registerSimpleBlock("example_block", p -> p.mapColor(MapColor.STONE));
    // Creates a new BlockItem with the id "quocnamsartifacts:example_block", combining the namespace and path
    public static final DeferredItem<BlockItem> EXAMPLE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("example_block", EXAMPLE_BLOCK);

    // Creates a new food item with the id "quocnamsartifacts:example_id", nutrition 1 and saturation 2
    public static final DeferredItem<Item> EXAMPLE_ITEM = ITEMS.registerSimpleItem("example_item", p -> p.food(new FoodProperties.Builder()
            .alwaysEdible().nutrition(1).saturationModifier(2f).build()));

    public static final DeferredItem<Item> SABRE = ITEMS.registerItem("sabre", SabreItem::new);

    public static final DeferredItem<Item> AQUATIC_SACRED_BLADE = ITEMS.registerItem("aquatic_sacred_blade", AquaticSacredBladeItem::new);

    public static final DeferredItem<Item> SOUL_DEVOURER = ITEMS.registerItem("soul_devourer", SoulDevourerItem::new);

    public static final DeferredItem<Item> YORU = ITEMS.registerItem("yoru", YoruItem::new);

    public static final DeferredItem<Item> KATANA = ITEMS.registerItem("katana", KatanaItem::new);

    public static final DeferredItem<Item> WAKIZASHI = ITEMS.registerItem("wakizashi", WakizashiItem::new);

    public static final DeferredItem<Item> WAKIZASHIB = ITEMS.registerItem("wakizashib", WakizashiBItem::new);
}
