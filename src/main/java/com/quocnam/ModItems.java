package com.quocnam;

import com.quocnam.items.weapons.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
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

    public static final DeferredItem<Item> SABRE = ITEMS.registerItem(
            "sabre",
            SabreItem::new,
            props -> props.sword(new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 6.0F, 0.0F, 22, ItemTags.IRON_TOOL_MATERIALS), 5F, -2.4f).rarity(Rarity.UNCOMMON)
    );


    public static final DeferredItem<Item> AQUATIC_SACRED_BLADE = ITEMS.registerItem(
            "aquatic_sacred_blade",
            AquaticSacredBladeItem::new,
            props -> props.sword(new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 6.0F, 0.0F, 22, ItemTags.IRON_TOOL_MATERIALS), 5F, -2.4f).rarity(Rarity.RARE)
    );

    public static final DeferredItem<Item> SOUL_DEVOURER = ITEMS.registerItem(
            "soul_devourer",
            SoulDevourerItem::new,
            props -> props.sword(new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 6.0F, 0.0F, 22, ItemTags.IRON_TOOL_MATERIALS), 5F, -2.4f)
                    .rarity(Rarity.UNCOMMON)
                    .component(DataComponents.MINIMUM_ATTACK_CHARGE, 0.90F)
    );

    public static final DeferredItem<Item> YORU = ITEMS.registerItem(
            "yoru",
            YoruItem::new,
            props -> props.sword(new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 1000, 6.0F, 0.0F, 22, ItemTags.IRON_TOOL_MATERIALS), 9F, -3.9f).rarity(Rarity.EPIC)
                    .component(DataComponents.MINIMUM_ATTACK_CHARGE, 0.80F)
    );
    public static final DeferredItem<Item> KATANA = ITEMS.registerItem(
            "katana",
            KatanaItem::new,
            props -> props.sword(new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 6.0F, 0.0F, 22, ItemTags.IRON_TOOL_MATERIALS), 5F, -2.4f)
                    .rarity(Rarity.UNCOMMON)
                    .useCooldown(3.0F)
    );
    public static final DeferredItem<Item> WAKIZASHI = ITEMS.registerItem(
            "wakizashi",
            WakizashiItem::new,
            props -> props.sword(new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 6.0F, 0.0F, 22, ItemTags.IRON_TOOL_MATERIALS), 5F, -2.4f)
                    .rarity(Rarity.UNCOMMON)
                    .useCooldown(3.0F)
    );
    public static final DeferredItem<Item> WAKIZASHIB = ITEMS.registerItem(
            "wakizashib",
            WakizashiBItem::new,
            props -> props.sword(new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 6.0F, 0.0F, 22, ItemTags.IRON_TOOL_MATERIALS), 5F, -2.4f)
                    .rarity(Rarity.RARE)
                    .useCooldown(3.0F)
    );
}
