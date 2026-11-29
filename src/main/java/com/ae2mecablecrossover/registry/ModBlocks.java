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
import com.ae2mecablecrossover.block.MECrossoverBlock;
import com.ae2mecablecrossover.block.MECrossoverType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {

  public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AE2MECableCrossover.MOD_ID);

  public static final DeferredBlock<MECrossoverBlock> ME_CROSSOVER =
      registerCrossover("me_crossover", MECrossoverType.STANDARD);

  public static final DeferredBlock<MECrossoverBlock> ME_DENSE_CROSSOVER =
      registerCrossover("me_dense_crossover", MECrossoverType.DENSE);

  private static DeferredBlock<MECrossoverBlock> registerCrossover(String name, MECrossoverType type) {
    return BLOCKS.registerBlock(
        name,
        properties -> new MECrossoverBlock(properties, type),
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(2.5f, 6.0f)
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()
            .noOcclusion()
    );
  }

  public static void register(IEventBus modEventBus) {
    BLOCKS.register(modEventBus);
  }

  private ModBlocks() {
  }
}
