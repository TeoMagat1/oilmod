package com.oilmod;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Shows a short message above the hotbar (26.x replaced displayClientMessage). */
public final class Msg {
	public static void overlay(Player player, Component text, boolean ignored) {
		if (player instanceof ServerPlayer sp) {
			sp.sendOverlayMessage(text);
		}
	}

	private Msg() {
	}
}
