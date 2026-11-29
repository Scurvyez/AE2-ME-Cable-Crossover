/*
 * This file is part of AE2 ME Cable Crossover.
 * Copyright (C) 2026 Scurvyez.
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * See the LICENSE and COPYING files for license details.
 */

package com.ae2mecablecrossover.visual;

import appeng.api.util.AEColor;
import net.minecraft.core.Direction;

public final class MECrossoverColors {

  private static final int BITS_PER_COLOR = 5;
  private static final int COLOR_MASK = (1 << BITS_PER_COLOR) - 1;
  private static final AEColor[] COLORS = AEColor.values();
  private static final Direction[] DIRECTIONS = Direction.values();
  public static final int DEFAULT_COLORS = createDefaultColors();

  private static int createDefaultColors() {
    int packed = 0;

    for (Direction direction : DIRECTIONS) {
      packed = setColor(packed, direction, AEColor.TRANSPARENT);
    }

    return packed;
  }

  public static AEColor getColor(int packed, Direction direction) {
    int shift = direction.ordinal() * BITS_PER_COLOR;

    int index = (packed >>> shift) & COLOR_MASK;

    if (index >= COLORS.length) {
      return AEColor.TRANSPARENT;
    }

    return COLORS[index];
  }

  public static int setColor(int packed, Direction direction, AEColor color) {
    int shift = direction.ordinal() * BITS_PER_COLOR;

    int cleared = packed & ~(COLOR_MASK << shift);

    return cleared
        | ((color.ordinal() & COLOR_MASK) << shift);
  }

  private MECrossoverColors() {
  }
}
