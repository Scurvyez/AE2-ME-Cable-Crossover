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
import com.ae2mecablecrossover.blockentity.MECrossoverBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
  public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
      DeferredRegister.create(
          Registries.BLOCK_ENTITY_TYPE,
          AE2MECableCrossover.MOD_ID
      );

  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MECrossoverBlockEntity>>
      ME_CROSSOVER = BLOCK_ENTITIES.register(
      "me_crossover",
      () -> BlockEntityType.Builder.of(
          MECrossoverBlockEntity::new,
          ModBlocks.ME_CROSSOVER.get(),
          ModBlocks.ME_DENSE_CROSSOVER.get()
      ).build(null)
  );

  public static void register(IEventBus modEventBus) {
    BLOCK_ENTITIES.register(modEventBus);
  }

  private ModBlockEntities() {
  }
}
