/*
 * This file is part of AE2 ME Cable Crossover.
 * Copyright (C) 2026 Scurvyez.
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * See the LICENSE and COPYING files for license details.
 */

package com.ae2mecablecrossover.blockentity;

import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.util.AECableType;
import appeng.api.util.AEColor;
import com.ae2mecablecrossover.block.MECrossoverBlock;
import com.ae2mecablecrossover.block.MECrossoverType;
import com.ae2mecablecrossover.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import com.ae2mecablecrossover.block.MECrossoverConnections;
import net.minecraft.world.level.block.Block;
import appeng.api.networking.IGridConnection;
import com.ae2mecablecrossover.visual.MECrossoverColors;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;

import java.util.EnumSet;

public final class MECrossoverBlockEntity extends BlockEntity implements IInWorldGridNodeHost {

  private final MECrossoverType crossoverType;

  private final IManagedGridNode xNode;
  private final IManagedGridNode yNode;
  private final IManagedGridNode zNode;
  private boolean connectionUpdateQueued;
  private static final String TAG_VISUAL_COLORS = "visual_colors";
  private static final Direction[] DIRECTIONS = Direction.values();
  private volatile int packedColors = MECrossoverColors.DEFAULT_COLORS;

  public MECrossoverBlockEntity(BlockPos pos, BlockState state) {
    super(ModBlockEntities.ME_CROSSOVER.get(), pos, state);

    if (!(state.getBlock() instanceof MECrossoverBlock crossover)) {
      throw new IllegalArgumentException("Invalid block for MECrossoverBlockEntity: " + state.getBlock());
    }

    this.crossoverType = crossover.getCrossoverType();

    this.xNode = createNode("x_node", Direction.EAST, Direction.WEST);
    this.yNode = createNode("y_node", Direction.UP, Direction.DOWN);
    this.zNode = createNode("z_node", Direction.NORTH, Direction.SOUTH);
  }

  private static final IGridNodeListener<MECrossoverBlockEntity> NODE_LISTENER = new IGridNodeListener<>() {
    @Override
    public void onSaveChanges(MECrossoverBlockEntity owner, IGridNode node) {
      owner.setChanged();
    }

    @Override
    public void onInWorldConnectionChanged(MECrossoverBlockEntity owner, IGridNode node) {
      owner.scheduleConnectionUpdate();
    }
  };

  // Node configuration

  private IManagedGridNode createNode(String tagName, Direction firstSide, Direction secondSide) {
    return GridHelper.createManagedNode(this, NODE_LISTENER)
        .setInWorldNode(true)
        .setExposedOnSides(EnumSet.of(firstSide, secondSide))
        .setFlags(crossoverType.getGridFlag())
        .setGridColor(AEColor.TRANSPARENT)
        .setIdlePowerUsage(0.0)
        .setVisualRepresentation(getBlockState().getBlock().asItem())
        .setTagName(tagName);
  }

  // AE2 integration

  @Override
  public IGridNode getGridNode(Direction direction) {
    if (direction == null) {
      return null;
    }

    return switch (direction.getAxis()) {
      case X -> xNode.getNode();
      case Y -> yNode.getNode();
      case Z -> zNode.getNode();
    };
  }

  @Override
  public AECableType getCableConnectionType(Direction direction) {
    return crossoverType.getCableType();
  }

  public void setOwner(Player player) {
    xNode.setOwningPlayer(player);
    yNode.setOwningPlayer(player);
    zNode.setOwningPlayer(player);

    setChanged();
  }

  // Lifecycle

  @Override
  public void clearRemoved() {
    super.clearRemoved();

    if (level != null && !level.isClientSide()) {
      GridHelper.onFirstTick(this, MECrossoverBlockEntity::onReady);
    }
  }


  private void onReady() {
    if (level == null || level.isClientSide() || isRemoved()) {
      return;
    }

    if (!xNode.isReady()) {
      xNode.create(level, worldPosition);
    }

    if (!yNode.isReady()) {
      yNode.create(level, worldPosition);
    }

    if (!zNode.isReady()) {
      zNode.create(level, worldPosition);
    }

    scheduleConnectionUpdate();
  }

  private void destroyNodes() {
    connectionUpdateQueued = false;

    xNode.destroy();
    yNode.destroy();
    zNode.destroy();
  }

  @Override
  public void setRemoved() {
    super.setRemoved();
    destroyNodes();
  }

  @Override
  public void onChunkUnloaded() {
    super.onChunkUnloaded();
    destroyNodes();

    connectionUpdateQueued = false;
  }

  // Persistence

  @Override
  protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.saveAdditional(tag, registries);

    xNode.saveToNBT(tag);
    yNode.saveToNBT(tag);
    zNode.saveToNBT(tag);
  }

  @Override
  protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.loadAdditional(tag, registries);

    xNode.loadFromNBT(tag);
    yNode.loadFromNBT(tag);
    zNode.loadFromNBT(tag);
  }


  private void scheduleConnectionUpdate() {
    if (level == null || level.isClientSide() || isRemoved() || connectionUpdateQueued) {
      return;
    }

    connectionUpdateQueued = true;

    GridHelper.onFirstTick(this, MECrossoverBlockEntity::flushConnectionUpdate);
  }

  private void flushConnectionUpdate() {
    connectionUpdateQueued = false;

    if (level == null || level.isClientSide() || isRemoved() || !level.hasChunkAt(worldPosition)
        || level.getBlockEntity(worldPosition) != this) {
      return;
    }

    if (!xNode.isReady() || !yNode.isReady() || !zNode.isReady()) {
      return;
    }

    updateConnections();
  }


  private static int getNodeConnectionMask(IManagedGridNode managedNode) {
    IGridNode node = managedNode.getNode();

    if (node == null) {
      return MECrossoverConnections.NONE;
    }

    int mask = MECrossoverConnections.NONE;

    for (Direction direction : node.getConnectedSides()) {
      mask |= MECrossoverConnections.getBit(direction);
    }

    return mask;
  }

  private void updateConnections() {
    if (level == null || level.isClientSide()) {
      return;
    }

    BlockState currentState = level.getBlockState(worldPosition);

    if (!(currentState.getBlock() instanceof MECrossoverBlock)) {
      return;
    }

    int connectionMask = getNodeConnectionMask(xNode) | getNodeConnectionMask(yNode) | getNodeConnectionMask(zNode);
    int currentMask = MECrossoverConnections.getMask(currentState);

    int updatedColors = calculateColors(connectionMask);

    boolean connectionsChanged = currentMask != connectionMask;
    boolean colorsChanged = packedColors != updatedColors;

    if (!connectionsChanged && !colorsChanged) {
      return;
    }

    packedColors = updatedColors;

    BlockState updatedState = currentState;

    if (connectionsChanged) {
      updatedState = MECrossoverConnections.applyMask(currentState, connectionMask);

      level.setBlock(worldPosition, updatedState, Block.UPDATE_CLIENTS);
    }
    else {
      level.sendBlockUpdated(worldPosition, currentState, currentState, Block.UPDATE_CLIENTS);
    }
  }

  public void requestVisualUpdate() {
    scheduleConnectionUpdate();
  }

  public AEColor getCableColor(Direction direction) {
    return MECrossoverColors.getColor(packedColors, direction);
  }

  private AEColor resolveCableColor(Direction direction) {
    IGridNode node = getGridNode(direction);

    if (node == null) {
      return AEColor.TRANSPARENT;
    }

    IGridConnection connection = node.getInWorldConnections().get(direction);

    if (connection == null) {
      return AEColor.TRANSPARENT;
    }

    IGridNode neighboringNode = connection.getOtherSide(node);

    return neighboringNode.getGridColor();
  }

  private int calculateColors(int connectionMask) {
    int result = MECrossoverColors.DEFAULT_COLORS;

    for (Direction direction : DIRECTIONS) {
      if (!MECrossoverConnections.isConnected(connectionMask, direction)) {
        continue;
      }

      AEColor color = resolveCableColor(direction);

      result = MECrossoverColors.setColor(result, direction, color);
    }

    return result;
  }


  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    CompoundTag tag = new CompoundTag();
    tag.putInt(TAG_VISUAL_COLORS, packedColors);

    return tag;
  }

  @Override
  public ClientboundBlockEntityDataPacket getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  @Override
  public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
    readVisualData(tag);
  }

  @Override
  public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet,
                           HolderLookup.Provider registries) {
    CompoundTag tag = packet.getTag();

    if (tag != null) {
      readVisualData(tag);
    }
  }


  private void readVisualData(CompoundTag tag) {
    int updatedColors = tag.contains(TAG_VISUAL_COLORS)
        ? tag.getInt(TAG_VISUAL_COLORS)
        : MECrossoverColors.DEFAULT_COLORS;

    if (packedColors == updatedColors) {
      return;
    }

    packedColors = updatedColors;

    if (level != null && level.isClientSide()) {
      BlockState state = getBlockState();

      level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
    }
  }
}
