package com.oilmod.item;

import com.oilmod.Msg;
import com.oilmod.oil.OilDeposits;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class GeoscannerItem extends Item {
	private static final String[] ARROWS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};
	private static final int SCAN_RADIUS = OilDeposits.REGION * 3;

	public GeoscannerItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level instanceof ServerLevel server) {
			OilDeposits.Deposit d = OilDeposits.nearest(server, player.blockPosition(), SCAN_RADIUS);
			if (d == null) {
				Msg.overlay(player, Component.translatable("message.oilmod.scan.none"), true);
			} else {
				double dx = d.x() - player.getX();
				double dz = d.z() - player.getZ();
				double dist = Math.sqrt(dx * dx + dz * dz);
				float targetYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
				float rel = Mth.wrapDegrees(targetYaw - player.getYRot());
				String arrow = ARROWS[Math.floorMod(Math.round(rel / 45f), 8)];

				double frac = (double) d.remaining() / OilDeposits.MAX_TOTAL;
				String r = frac < 0.33 ? "poor" : frac < 0.66 ? "medium" : "rich";
				Msg.overlay(player, Component.translatable("message.oilmod.scan.found", arrow,
						(int) dist, Component.translatable("richness.oilmod." + r)), true);
			}
			player.getCooldowns().addCooldown(player.getItemInHand(hand), 20);
		}
		return InteractionResult.SUCCESS;
	}
}
