/*
 * This file is part of AE2 ME Cable Crossover.
 * Copyright (C) 2026 Scurvyez.
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * See the LICENSE and COPYING files for license details.
 */

package com.ae2mecablecrossover.registry;

import appeng.api.AECapabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public final class ModCapabilities {

  public static void register(RegisterCapabilitiesEvent event) {

    event.registerBlockEntity(
        AECapabilities.IN_WORLD_GRID_NODE_HOST,
        ModBlockEntities.ME_CROSSOVER.get(),
        (blockEntity, context) -> blockEntity
    );
  }

  private ModCapabilities() {
  }
}
