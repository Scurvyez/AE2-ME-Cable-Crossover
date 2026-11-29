/*
 * This file is part of AE2 ME Cable Crossover.
 * Copyright (C) 2026 Scurvyez.
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * See the LICENSE and COPYING files for license details.
 */

package com.ae2mecablecrossover;

import com.ae2mecablecrossover.registry.ModBlockEntities;
import com.ae2mecablecrossover.registry.ModBlocks;
import com.ae2mecablecrossover.registry.ModCapabilities;
import com.ae2mecablecrossover.registry.ModCreativeTabs;
import com.ae2mecablecrossover.registry.ModItems;
import com.ae2mecablecrossover.registry.ModMenus;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(AE2MECableCrossover.MOD_ID)
public final class AE2MECableCrossover {
  public static final String MOD_ID = "ae2mecablecrossover";
  public static final Logger LOGGER = LogUtils.getLogger();

  public AE2MECableCrossover(IEventBus modEventBus) {
    ModBlocks.register(modEventBus);
    ModItems.register(modEventBus);
    ModBlockEntities.register(modEventBus);
    ModCreativeTabs.register(modEventBus);
    ModMenus.register(modEventBus);

    modEventBus.addListener(ModCapabilities::register);
  }
}
