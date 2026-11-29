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
import com.ae2mecablecrossover.menu.MECrossoverMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {

  public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, AE2MECableCrossover.MOD_ID);

  public static final DeferredHolder<
      MenuType<?>,
      MenuType<MECrossoverMenu>
      > ME_CROSSOVER = MENUS.register(
      "me_crossover",
      () -> new MenuType<>(
          MECrossoverMenu::new,
          FeatureFlags.DEFAULT_FLAGS
      )
  );

  public static void register(IEventBus modEventBus) {
    MENUS.register(modEventBus);
  }

  private ModMenus() {
  }
}
