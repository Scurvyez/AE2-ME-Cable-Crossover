/*
 * This file is part of AE2 ME Cable Crossover.
 * Copyright (C) 2026 Scurvyez.
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * See the LICENSE and COPYING files for license details.
 */

package com.ae2mecablecrossover.block;

import com.ae2mecablecrossover.blockentity.MECrossoverBlockEntity;
import com.ae2mecablecrossover.menu.MECrossoverMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public final class MECrossoverBlock extends Block implements EntityBlock {

  private final MECrossoverType crossoverType;

  public MECrossoverBlock(BlockBehaviour.Properties properties, MECrossoverType crossoverType) {
    super(properties);

    this.crossoverType = crossoverType;

    registerDefaultState(
        MECrossoverConnections.applyMask(
            stateDefinition.any(),
            MECrossoverConnections.NONE
        )
    );
  }

  public MECrossoverType getCrossoverType() {
    return crossoverType;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);

    builder.add(
        BlockStateProperties.DOWN,
        BlockStateProperties.UP,
        BlockStateProperties.NORTH,
        BlockStateProperties.SOUTH,
        BlockStateProperties.WEST,
        BlockStateProperties.EAST
    );
  }

  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new MECrossoverBlockEntity(pos, state);
  }

  @Override
  public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
    super.setPlacedBy(level, pos, state, placer, stack);

    if (!level.isClientSide() && placer instanceof Player player && level.getBlockEntity(pos)
        instanceof MECrossoverBlockEntity crossover) {
      crossover.setOwner(player);
    }
  }

  @Override
  protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return MECrossoverShapes.getShape(crossoverType, MECrossoverConnections.getMask(state));
  }

  @Override
  protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return MECrossoverShapes.getShape(crossoverType, MECrossoverConnections.getMask(state));
  }

  @Override
  protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                 BlockPos neighborPos, boolean movedByPiston) {
    super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);

    if (!level.isClientSide() && level.getBlockEntity(pos) instanceof MECrossoverBlockEntity crossover) {
      crossover.requestVisualUpdate();
    }
  }

  @Override
  protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
    if (!(level.getBlockEntity(pos) instanceof MECrossoverBlockEntity crossover)) {
      return null;
    }

    return new SimpleMenuProvider(
        (containerId, inventory, player) ->
            new MECrossoverMenu(containerId, inventory, crossover), state.getBlock().getName());
  }

  @Override
  protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                             BlockHitResult hitResult) {
    if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
      MenuProvider provider = getMenuProvider(state, level, pos);

      if (provider == null) {
        return InteractionResult.PASS;
      }

      serverPlayer.openMenu(provider);
    }

    return InteractionResult.sidedSuccess(level.isClientSide());
  }

  @Override
  public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    super.appendHoverText(stack, context, tooltip, flag);

    String prefix = "tooltip.ae2mecablecrossover.";

    tooltip.add(Component.translatable(prefix + "independent_axes").withStyle(ChatFormatting.GRAY));

    tooltip.add(Component.translatable(prefix + "capacity",
        crossoverType.getNominalChannelCapacity()).withStyle(ChatFormatting.AQUA));

    tooltip.add(Component.translatable(prefix + "total_capacity",
        crossoverType.getNominalTotalCapacity()).withStyle(ChatFormatting.GRAY));

    tooltip.add(Component.translatable(prefix + "automatic_colors").withStyle(ChatFormatting.GRAY));
    tooltip.add(Component.translatable(prefix + "diagnostics").withStyle(ChatFormatting.YELLOW));
  }
}
