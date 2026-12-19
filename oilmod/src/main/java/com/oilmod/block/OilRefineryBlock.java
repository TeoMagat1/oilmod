package com.oilmod.block;

import com.mojang.serialization.MapCodec;
import com.oilmod.ModBlocks;
import com.oilmod.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Refinery: takes 1000 mB from an adjacent oil tank every 2 seconds and drops products on top.
 * Right-click with an empty hand to change the mode.
 * Modes: 0 gasoline, 1 plastic, 2 lubricant, 3 bitumen.
 */
public class OilRefineryBlock extends Block {
	public static final MapCodec<OilRefineryBlock> CODEC = simpleCodec(OilRefineryBlock::new);
	public static final IntegerProperty MODE = IntegerProperty.create("mode", 0, 3);

	public OilRefineryBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(MODE, 0));
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(MODE);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		level.scheduleTick(pos, this, 40);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (!level.isClientSide()) {
			int mode = (state.getValue(MODE) + 1) % 4;
			level.setBlock(pos, state.setValue(MODE, mode), Block.UPDATE_ALL);
			player.displayClientMessage(Component.translatable("message.oilmod.refinery",
					Component.translatable("mode.oilmod.refinery." + mode)), true);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		level.scheduleTick(pos, this, 40);

		for (Direction dir : Direction.values()) {
			BlockPos p = pos.relative(dir);
			BlockState s = level.getBlockState(p);
			if (s.is(ModBlocks.OIL_TANK) && s.getValue(OilTankBlock.LEVEL) > 0) {
				level.setBlock(p, s.setValue(OilTankBlock.LEVEL, s.getValue(OilTankBlock.LEVEL) - 1),
						Block.UPDATE_ALL);
				Item out;
				int count;
				switch (state.getValue(MODE)) {
					case 0 -> { out = ModItems.GASOLINE; count = 2; }
					case 1 -> { out = ModItems.PLASTIC; count = 2; }
					case 2 -> { out = ModItems.LUBRICANT; count = 1; }
					default -> { out = ModItems.BITUMEN; count = 3; }
				}
				Block.popResource(level, pos.above(), new ItemStack(out, count));
				return;
			}
		}
	}
}
