package com.oilmod;

import com.oilmod.item.GeoscannerItem;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public final class ModItems {
	public static final Item GEOSCANNER = register("oil_geoscanner", GeoscannerItem::new,
			new Item.Properties().stacksTo(1));
	public static final Item GASOLINE = register("gasoline", Item::new, new Item.Properties());
	public static final Item PLASTIC = register("plastic", Item::new, new Item.Properties());
	public static final Item LUBRICANT = register("lubricant", Item::new, new Item.Properties());
	public static final Item BITUMEN = register("bitumen", Item::new, new Item.Properties());

	private static <T extends Item> T register(String name, Function<Item.Properties, T> factory,
			Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, OilMod.id(name));
		T item = factory.apply(props.setId(key));
		Registry.register(BuiltInRegistries.ITEM, key, item);
		return item;
	}

	public static void init() {
	}
}
