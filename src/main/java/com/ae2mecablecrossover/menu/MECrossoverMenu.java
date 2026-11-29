/*
 * This file is part of AE2 ME Cable Crossover.
 * Copyright (C) 2026 Scurvyez.
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * See the LICENSE and COPYING files for license details.
 */

package com.ae2mecablecrossover.menu;

import appeng.api.util.AEColor;
import com.ae2mecablecrossover.blockentity.MECrossoverBlockEntity;
import com.ae2mecablecrossover.registry.ModMenus;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class MECrossoverMenu extends AbstractContainerMenu {

  private static final AEColor[] COLORS = AEColor.values();
  private static final int REFRESH_INTERVAL = 5;
  private final MECrossoverBlockEntity crossover;
  private final ContainerData data;
  private int refreshTicks;

  // Client-side constructor

  public MECrossoverMenu(int containerId, Inventory inventory) {
    this(containerId, null, new SimpleContainerData(MECrossoverMenuData.DATA_COUNT));
  }

  // Server-side constructor

  public MECrossoverMenu(int containerId, Inventory inventory, MECrossoverBlockEntity crossover) {
    this(containerId, crossover, new MECrossoverMenuData(crossover));
  }

  // Shared constructor

  private MECrossoverMenu(int containerId, MECrossoverBlockEntity crossover, ContainerData data) {
    super(ModMenus.ME_CROSSOVER.get(), containerId);

    this.crossover = crossover;
    this.data = data;

    checkContainerDataCount(data, MECrossoverMenuData.DATA_COUNT);

    if (data instanceof MECrossoverMenuData serverData) {
      serverData.refresh();
    }

    addDataSlots(data);
  }

  // Synchronization

  @Override
  public void broadcastChanges() {
    if (data instanceof MECrossoverMenuData serverData) {

      if (isCrossoverAvailable() && ++refreshTicks >= REFRESH_INTERVAL) {
        refreshTicks = 0;
        serverData.refresh();
      }
    }

    super.broadcastChanges();
  }

  // Axis diagnostics

  public int getUsedChannels(int axis) {
    return data.get(axis * MECrossoverMenuData.AXIS_STRIDE);
  }

  public int getMaxChannels(int axis) {
    return data.get(axis * MECrossoverMenuData.AXIS_STRIDE + 1);
  }

  public int getAxisStatus(int axis) {
    return data.get(axis * MECrossoverMenuData.AXIS_STRIDE + 2);
  }

  // Face diagnostics

  private static int getFaceOffset(Direction direction) {
    return MECrossoverMenuData.FACE_OFFSET
        + direction.ordinal()
        * MECrossoverMenuData.FACE_STRIDE;
  }

  public boolean isConnected(Direction direction) {
    return data.get(getFaceOffset(direction)) != 0;
  }

  public int getFaceChannels(Direction direction) {
    return data.get(getFaceOffset(direction) + 1);
  }

  public AEColor getFaceColor(Direction direction) {
    int index = data.get(getFaceOffset(direction) + 2);

    if (index < 0 || index >= COLORS.length) {
      return AEColor.TRANSPARENT;
    }

    return COLORS[index];
  }

  // Menu lifecycle

  private boolean isCrossoverAvailable() {
    if (crossover == null || crossover.isRemoved()) {
      return false;
    }

    Level level = crossover.getLevel();

    return level != null
        && level.hasChunkAt(crossover.getBlockPos())
        && level.getBlockEntity(
        crossover.getBlockPos()
    ) == crossover;
  }

  @Override
  public boolean stillValid(Player player) {
    if (crossover == null) {
      return true;
    }

    if (!isCrossoverAvailable() || player.level() != crossover.getLevel()) {
      return false;
    }

    return player.distanceToSqr(
        crossover.getBlockPos().getX() + 0.5,
        crossover.getBlockPos().getY() + 0.5,
        crossover.getBlockPos().getZ() + 0.5
    ) <= 64.0;
  }

  @Override
  public ItemStack quickMoveStack(Player player, int index) {
    return ItemStack.EMPTY;
  }
}
