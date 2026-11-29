/*
 * This file is part of AE2 ME Cable Crossover.
 * Copyright (C) 2026 Scurvyez.
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * See the LICENSE and COPYING files for license details.
 */

package com.ae2mecablecrossover.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public final class MECrossoverConnections {

  public static final int FACE_COUNT = 6;
  public static final int STATE_COUNT = 1 << FACE_COUNT;
  public static final int NONE = 0;
  private static final Direction[] DIRECTIONS = Direction.values();

  public static BooleanProperty getProperty(Direction direction) {
    return switch (direction) {
      case DOWN -> BlockStateProperties.DOWN;
      case UP -> BlockStateProperties.UP;
      case NORTH -> BlockStateProperties.NORTH;
      case SOUTH -> BlockStateProperties.SOUTH;
      case WEST -> BlockStateProperties.WEST;
      case EAST -> BlockStateProperties.EAST;
    };
  }

  public static int getBit(Direction direction) {
    return 1 << direction.ordinal();
  }

  public static boolean isConnected(int mask, Direction direction) {
    return (mask & getBit(direction)) != 0;
  }

  public static int getMask(BlockState state) {
    int mask = NONE;

    for (Direction direction : DIRECTIONS) {
      if (state.getValue(getProperty(direction))) {
        mask |= getBit(direction);
      }
    }

    return mask;
  }

  public static BlockState applyMask(BlockState state, int mask) {
    for (Direction direction : DIRECTIONS) {
      BooleanProperty property = getProperty(direction);

      boolean connected = isConnected(mask, direction);

      if (state.getValue(property) != connected) {
        state = state.setValue(property, connected);
      }
    }

    return state;
  }

  private MECrossoverConnections() {
  }
}
