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
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
  public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
      DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AE2MECableCrossover.MOD_ID);

  public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB =
      CREATIVE_TABS.register(
          "main",
          () -> CreativeModeTab.builder()
              .title(Component.translatable(
                  "itemGroup.ae2mecablecrossover.main"
              ))
              .icon(() -> new ItemStack(
                  ModItems.ME_CROSSOVER.get()
              ))
              .displayItems((parameters, output) -> {
                output.accept(ModItems.ME_CROSSOVER.get());
                output.accept(ModItems.ME_DENSE_CROSSOVER.get());
              })
              .build()
      );

  public static void register(IEventBus modEventBus) {
    CREATIVE_TABS.register(modEventBus);
  }

  private ModCreativeTabs() {
  }
}
