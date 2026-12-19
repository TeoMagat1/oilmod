package com.oilmod.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Tank: stores up to 16 units of 1000 mB of crude oil in its "level" block state. */
public class OilTankBlock extends Block {
	public static final MapCodec<OilTankBlock> CODEC = simpleCodec(OilTankBlock::new);
	public static final int MAX = 16;
	public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, MAX);

	public OilTankBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(LEVEL, 0));
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LEVEL);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (!level.isClientSide()) {
			player.displayClientMessage(Component.translatable("message.oilmod.tank",
					state.getValue(LEVEL) * 1000, MAX * 1000), true);
		}
		return InteractionResult.SUCCESS;
	}
}
