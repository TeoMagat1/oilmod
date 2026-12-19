package com.oilmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;

public class OilMod implements ModInitializer {
	public static final String MOD_ID = "oilmod";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModBlocks.init();
		ModItems.init();

		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
				.register(e -> e.accept(ModItems.GEOSCANNER));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(e -> {
			e.accept(ModBlocks.OIL_DERRICK);
			e.accept(ModBlocks.OIL_TANK);
			e.accept(ModBlocks.OIL_REFINERY);
		});
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS)
				.register(e -> e.accept(ModBlocks.ASPHALT));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(e -> {
			e.accept(ModItems.GASOLINE);
			e.accept(ModItems.PLASTIC);
			e.accept(ModItems.LUBRICANT);
			e.accept(ModItems.BITUMEN);
		});
	}
}
