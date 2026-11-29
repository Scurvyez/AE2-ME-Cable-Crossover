/*
 * This file is part of AE2 ME Cable Crossover.
 * Copyright (C) 2026 Scurvyez.
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * See the LICENSE and COPYING files for license details.
 */

package com.ae2mecablecrossover.registry;

import com.ae2mecablecrossover.AE2MECableCrossover;
import net.minecraft.world.item.BlockItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {

  public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AE2MECableCrossover.MOD_ID);
  public static final DeferredItem<BlockItem> ME_CROSSOVER = ITEMS.registerSimpleBlockItem(ModBlocks.ME_CROSSOVER);
  public static final DeferredItem<BlockItem> ME_DENSE_CROSSOVER = ITEMS.registerSimpleBlockItem(ModBlocks.ME_DENSE_CROSSOVER);

  public static void register(IEventBus modEventBus) {
    ITEMS.register(modEventBus);
  }

  private ModItems() {
  }
}
