/*
 * This file is part of AE2 ME Cable Crossover.
 * Copyright (C) 2026 Scurvyez.
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * See the LICENSE and COPYING files for license details.
 */

package com.ae2mecablecrossover.block;

import appeng.api.networking.GridFlags;
import appeng.api.util.AECableType;

public enum MECrossoverType {

  STANDARD(GridFlags.PREFERRED, AECableType.GLASS, 8),
  DENSE(GridFlags.DENSE_CAPACITY, AECableType.DENSE_SMART, 32);

  private final GridFlags gridFlag;
  private final AECableType cableType;
  private final int nominalChannelCapacity;

  MECrossoverType(GridFlags gridFlag, AECableType cableType, int nominalChannelCapacity) {
    this.gridFlag = gridFlag;
    this.cableType = cableType;
    this.nominalChannelCapacity = nominalChannelCapacity;
  }

  public GridFlags getGridFlag() {
    return gridFlag;
  }

  public AECableType getCableType() {
    return cableType;
  }

  public int getNominalChannelCapacity() {
    return nominalChannelCapacity;
  }

  public int getNominalTotalCapacity() {
    return nominalChannelCapacity * 3;
  }
}
