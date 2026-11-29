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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class MECrossoverShapes {

  private static final Direction[] DIRECTIONS = Direction.values();
  private static final VoxelShape[] STANDARD = createShapes(4.0, 8.0);
  private static final VoxelShape[] DENSE = createShapes(8.0, 12.0);

  public static VoxelShape getShape(MECrossoverType type, int mask) {
    return switch (type) {
      case STANDARD -> STANDARD[mask];
      case DENSE -> DENSE[mask];
    };
  }

  private static VoxelShape[] createShapes(double cableWidth, double coreWidth) {
    double cableMin = 8.0 - cableWidth / 2.0;
    double cableMax = 8.0 + cableWidth / 2.0;

    double coreMin = 8.0 - coreWidth / 2.0;
    double coreMax = 8.0 + coreWidth / 2.0;

    VoxelShape core = Block.box(
        coreMin, coreMin, coreMin,
        coreMax, coreMax, coreMax
    );

    VoxelShape[] arms = new VoxelShape[MECrossoverConnections.FACE_COUNT];

    arms[Direction.DOWN.ordinal()] = Block.box(
        cableMin, 0, cableMin,
        cableMax, coreMin, cableMax
    );

    arms[Direction.UP.ordinal()] = Block.box(
        cableMin, coreMax, cableMin,
        cableMax, 16, cableMax
    );

    arms[Direction.NORTH.ordinal()] = Block.box(
        cableMin, cableMin, 0,
        cableMax, cableMax, coreMin
    );

    arms[Direction.SOUTH.ordinal()] = Block.box(
        cableMin, cableMin, coreMax,
        cableMax, cableMax, 16
    );

    arms[Direction.WEST.ordinal()] = Block.box(
        0, cableMin, cableMin,
        coreMin, cableMax, cableMax
    );

    arms[Direction.EAST.ordinal()] = Block.box(
        coreMax, cableMin, cableMin,
        16, cableMax, cableMax
    );

    VoxelShape[] shapes = new VoxelShape[MECrossoverConnections.STATE_COUNT];

    for (int mask = 0; mask < shapes.length; mask++) {
      VoxelShape shape = core;

      for (Direction direction : DIRECTIONS) {
        if (MECrossoverConnections.isConnected(mask, direction)) {
          shape = Shapes.or(
              shape,
              arms[direction.ordinal()]
          );
        }
      }

      shapes[mask] = shape.optimize();
    }

    return shapes;
  }

  private MECrossoverShapes() {
  }
}
