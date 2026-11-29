/*
 * This file is part of AE2 ME Cable Crossover.
 * Copyright (C) 2026 Scurvyez.
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * See the LICENSE and COPYING files for license details.
 */

package com.ae2mecablecrossover.menu;

import appeng.api.networking.IGridConnection;
import appeng.api.networking.IGridNode;
import appeng.api.util.AEColor;
import com.ae2mecablecrossover.blockentity.MECrossoverBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.ContainerData;

public final class MECrossoverMenuData implements ContainerData {

  public static final int AXIS_COUNT = 3;
  public static final int AXIS_STRIDE = 3;
  public static final int FACE_COUNT = 6;
  public static final int FACE_STRIDE = 3;
  public static final int FACE_OFFSET = AXIS_COUNT * AXIS_STRIDE;
  public static final int DATA_COUNT = FACE_OFFSET + FACE_COUNT * FACE_STRIDE;
  public static final int UNAVAILABLE = 0;
  public static final int DISCONNECTED = 1;
  public static final int UNPOWERED = 2;
  public static final int BOOTING = 3;
  public static final int INACTIVE = 4;
  public static final int ONLINE = 5;

  private static final Direction[] AXIS_DIRECTIONS = {
      Direction.EAST,
      Direction.UP,
      Direction.SOUTH
  };

  private static final Direction[] DIRECTIONS = Direction.values();
  private final MECrossoverBlockEntity crossover;
  private final int[] values = new int[DATA_COUNT];

  public MECrossoverMenuData(MECrossoverBlockEntity crossover
  ) {
    this.crossover = crossover;
  }

  public void refresh() {
    refreshAxes();
    refreshFaces();
  }

  // Axis diagnostics

  private void refreshAxes() {
    for (int axis = 0; axis < AXIS_COUNT; axis++) {

      IGridNode node = crossover.getGridNode(AXIS_DIRECTIONS[axis]);

      int offset = axis * AXIS_STRIDE;

      values[offset] = node == null ? 0 : node.getUsedChannels();
      values[offset + 1] = node == null ? 0 : node.getMaxChannels();
      values[offset + 2] = getNodeStatus(node);
    }
  }

  private static int getNodeStatus(IGridNode node) {
    if (node == null) {
      return UNAVAILABLE;
    }

    if (node.getInWorldConnections().isEmpty()) {
      return DISCONNECTED;
    }

    if (!node.isPowered()) {
      return UNPOWERED;
    }

    if (!node.hasGridBooted()) {
      return BOOTING;
    }

    return node.isActive() ? ONLINE : INACTIVE;
  }

  // Individual face diagnostics

  private void refreshFaces() {
    for (Direction direction : DIRECTIONS) {

      int offset = FACE_OFFSET + direction.ordinal() * FACE_STRIDE;

      IGridNode node = crossover.getGridNode(direction);

      IGridConnection connection = node == null
          ? null
          : node.getInWorldConnections().get(direction);

      boolean connected = connection != null;

      values[offset] = connected ? 1 : 0;

      values[offset + 1] = connected
          ? connection.getUsedChannels()
          : 0;

      values[offset + 2] = connected
          ? connection.getOtherSide(node)
          .getGridColor().ordinal()
          : AEColor.TRANSPARENT.ordinal();
    }
  }

  // ContainerData implementation

  @Override
  public int get(int index) {
    return values[index];
  }

  @Override
  public void set(int index, int value) {
    // Server-side diagnostics are read-only.
  }

  @Override
  public int getCount() {
    return DATA_COUNT;
  }
}
