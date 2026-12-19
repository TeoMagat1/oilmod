package com.oilmod;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.api.ModInitializer;

public class OilMod implements ModInitializer {
	public static final String MOD_ID = "oilmod";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModBlocks.init();
		ModItems.init();

		CreativeModeTab tab = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
				.title(Component.translatable("itemGroup.oilmod"))
				.icon(() -> new ItemStack(ModItems.GEOSCANNER))
				.displayItems((params, output) -> {
					output.accept(ModItems.GEOSCANNER);
					output.accept(ModBlocks.OIL_DERRICK);
					output.accept(ModBlocks.OIL_TANK);
					output.accept(ModBlocks.OIL_REFINERY);
					output.accept(ModBlocks.ASPHALT);
					output.accept(ModItems.GASOLINE);
					output.accept(ModItems.PLASTIC);
					output.accept(ModItems.LUBRICANT);
					output.accept(ModItems.BITUMEN);
				})
				.build();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
				ResourceKey.create(Registries.CREATIVE_MODE_TAB, id("main")), tab);
	}
}
