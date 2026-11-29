/*
 * This file is part of AE2 ME Cable Crossover.
 * Copyright (C) 2026 Scurvyez.
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * See the LICENSE and COPYING files for license details.
 */

package com.ae2mecablecrossover.client;

import appeng.api.util.AEColor;
import com.ae2mecablecrossover.AE2MECableCrossover;
import com.ae2mecablecrossover.blockentity.MECrossoverBlockEntity;
import com.ae2mecablecrossover.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import com.ae2mecablecrossover.registry.ModMenus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import com.ae2mecablecrossover.registry.ModItems;

@EventBusSubscriber(modid = AE2MECableCrossover.MOD_ID, value = Dist.CLIENT)
public final class ModClientEvents {

  private static final Direction[] DIRECTIONS = Direction.values();

  @SubscribeEvent
  public static void registerScreens(RegisterMenuScreensEvent event) {
    event.register(ModMenus.ME_CROSSOVER.get(), MECrossoverScreen::new);
  }

  @SubscribeEvent
  public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
    event.register(
        (state, level, pos, tintIndex) -> {
          int directionIndex = tintIndex - 1;

          if (directionIndex < 0 || directionIndex >= DIRECTIONS.length) {
            return -1;
          }

          Direction direction = DIRECTIONS[directionIndex];
          AEColor color = AEColor.TRANSPARENT;

          if (level != null && pos != null && level.getBlockEntity(pos)
              instanceof MECrossoverBlockEntity crossover) {
            color = crossover.getCableColor(direction);
          }

          return 0xFF000000 | color.mediumVariant;
        },
        ModBlocks.ME_CROSSOVER.get(),
        ModBlocks.ME_DENSE_CROSSOVER.get()
    );
  }

  @SubscribeEvent
  public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
    event.register(
        (stack, tintIndex) -> {
          if (tintIndex != 1) {
            return -1;
          }

          return 0xFF000000 | AEColor.TRANSPARENT.mediumVariant;
        },
        ModItems.ME_CROSSOVER.get(),
        ModItems.ME_DENSE_CROSSOVER.get()
    );
  }

  private ModClientEvents() {
  }
}
