package com.oilmod;

import com.oilmod.block.OilDerrickBlock;
import com.oilmod.block.OilRefineryBlock;
import com.oilmod.block.OilTankBlock;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
	public static final Block OIL_DERRICK = register("oil_derrick", OilDerrickBlock::new,
			BlockBehaviour.Properties.of().strength(4.0f, 6.0f).sound(SoundType.METAL));
	public static final Block OIL_TANK = register("oil_tank", OilTankBlock::new,
			BlockBehaviour.Properties.of().strength(3.0f, 6.0f).sound(SoundType.METAL));
	public static final Block OIL_REFINERY = register("oil_refinery", OilRefineryBlock::new,
			BlockBehaviour.Properties.of().strength(4.0f, 6.0f).sound(SoundType.METAL));
	// speedFactor > 1 makes players run faster on the block
	public static final Block ASPHALT = register("asphalt", Block::new,
			BlockBehaviour.Properties.of().strength(1.5f, 4.0f).sound(SoundType.STONE).speedFactor(1.4f));

	private static <T extends Block> T register(String name, Function<BlockBehaviour.Properties, T> factory,
			BlockBehaviour.Properties props) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, OilMod.id(name));
		T block = factory.apply(props.setId(blockKey));
		Registry.register(BuiltInRegistries.BLOCK, blockKey, block);

		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, OilMod.id(name));
		Registry.register(BuiltInRegistries.ITEM, itemKey,
				new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
		return block;
	}

	public static void init() {
	}
}
