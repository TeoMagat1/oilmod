package com.oilmod.block;

import com.mojang.serialization.MapCodec;
import com.oilmod.ModBlocks;
import com.oilmod.ModItems;
import com.oilmod.oil.OilDeposits;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Derrick (minimal version = single block). Place it above a deposit, put coal / gasoline in it
 * and put an oil tank next to it. Every 2 seconds it pumps 1000 mB into the tank.
 */
public class OilDerrickBlock extends Block {
	public static final MapCodec<OilDerrickBlock> CODEC = simpleCodec(OilDerrickBlock::new);
	public static final int MAX_FUEL = 8;
	public static final IntegerProperty FUEL = IntegerProperty.create("fuel", 0, MAX_FUEL);
	private static final int PUMP_MB = 1000;

	public OilDerrickBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FUEL, 0));
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FUEL);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		level.scheduleTick(pos, this, 40);
	}

	private static int fuelValue(ItemStack stack) {
		if (stack.is(ModItems.GASOLINE)) {
			return 8;
		}
		if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) {
			return 2;
		}
		return 0;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		int add = fuelValue(stack);
		int fuel = state.getValue(FUEL);
		if (add <= 0 || fuel >= MAX_FUEL) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (!level.isClientSide()) {
			level.setBlock(pos, state.setValue(FUEL, Math.min(MAX_FUEL, fuel + add)), Block.UPDATE_ALL);
			if (!player.getAbilities().instabuild) {
				stack.shrink(1);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (level instanceof ServerLevel server) {
			OilDeposits.Deposit d = OilDeposits.nearest(server, pos, OilDeposits.RADIUS);
			if (d == null) {
				player.displayClientMessage(
						Component.translatable("message.oilmod.derrick.nodeposit", state.getValue(FUEL)), true);
			} else {
				player.displayClientMessage(Component.translatable("message.oilmod.derrick.ok",
						state.getValue(FUEL), d.remaining()), true);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		level.scheduleTick(pos, this, 40);

		int fuel = state.getValue(FUEL);
		if (fuel <= 0) {
			return;
		}
		BlockPos tankPos = null;
		BlockState tankState = null;
		for (Direction dir : Direction.values()) {
			BlockPos p = pos.relative(dir);
			BlockState s = level.getBlockState(p);
			if (s.is(ModBlocks.OIL_TANK) && s.getValue(OilTankBlock.LEVEL) < OilTankBlock.MAX) {
				tankPos = p;
				tankState = s;
				break;
			}
		}
		if (tankPos == null) {
			return;
		}
		OilDeposits.Deposit d = OilDeposits.nearest(level, pos, OilDeposits.RADIUS);
		if (d == null) {
			return;
		}
		OilDeposits.extract(level, d, Math.min(PUMP_MB, d.remaining()));
		level.setBlock(tankPos, tankState.setValue(OilTankBlock.LEVEL, tankState.getValue(OilTankBlock.LEVEL) + 1),
				Block.UPDATE_ALL);
		if (random.nextInt(3) == 0) {
			fuel--;
		}
		level.setBlock(pos, state.setValue(FUEL, fuel), Block.UPDATE_ALL);
	}
}
