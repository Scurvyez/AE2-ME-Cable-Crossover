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
import com.ae2mecablecrossover.menu.MECrossoverMenu;
import com.ae2mecablecrossover.menu.MECrossoverMenuData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class MECrossoverScreen extends AbstractContainerScreen<MECrossoverMenu> {

  private static final int WIDTH = 248;
  private static final int HEIGHT = 222;

  private static final int BACKGROUND = 0xFFC6C6C6;
  private static final int BORDER_LIGHT = 0xFFFFFFFF;
  private static final int BORDER_DARK = 0xFF555555;

  private static final int PANEL = 0xFF292D34;
  private static final int PANEL_BORDER = 0xFF171A1F;

  private static final int TEXT = 0xFFE0E0E0;
  private static final int MUTED = 0xFFAAAAAA;

  private static final int BAR_BACKGROUND = 0xFF444A52;

  private static final String GUI_PREFIX = "gui.ae2mecablecrossover.";

  private static final Component[] AXIS_NAMES = {
      Component.translatable(GUI_PREFIX + "axis.x"),
      Component.translatable(GUI_PREFIX + "axis.y"),
      Component.translatable(GUI_PREFIX + "axis.z")
  };

  private static final Direction[][] AXIS_FACES = {
      {Direction.WEST, Direction.EAST},
      {Direction.DOWN, Direction.UP},
      {Direction.NORTH, Direction.SOUTH}
  };

  public MECrossoverScreen(MECrossoverMenu menu, Inventory inventory, Component title) {
    super(menu, inventory, title);

    this.imageWidth = WIDTH;
    this.imageHeight = HEIGHT;
  }

  // Main screen rendering

  @Override
  public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    super.render(graphics, mouseX, mouseY, partialTick);

    renderTooltip(graphics, mouseX, mouseY);
  }

  @Override
  protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
    int x = leftPos;
    int y = topPos;

    drawFrame(graphics, x, y, WIDTH, HEIGHT);

    for (int axis = 0; axis < 3; axis++) {
      drawAxis(graphics, axis, x + 8, y + 23 + axis * 53, WIDTH - 16);
    }

    drawSummary(graphics, x + 8, y + 186, WIDTH - 16);
  }

  @Override
  protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    graphics.drawString(font, title, 8, 7, 0x404040, false);
  }

  // Outer frame

  private static void drawFrame(GuiGraphics graphics, int x, int y, int width, int height) {
    graphics.fill(x, y, x + width, y + height, BORDER_DARK);
    graphics.fill(x + 1, y + 1, x + width - 2, y + height - 2, BORDER_LIGHT);
    graphics.fill(x + 3, y + 3, x + width - 3, y + height - 3, BACKGROUND);
  }

  // Axis panels

  private void drawAxis(GuiGraphics graphics, int axis, int x, int y, int width) {
    int used = menu.getUsedChannels(axis);
    int max = menu.getMaxChannels(axis);
    int status = menu.getAxisStatus(axis);

    Direction first = AXIS_FACES[axis][0];
    Direction second = AXIS_FACES[axis][1];

    graphics.fill(x, y, x + width, y + 49, PANEL_BORDER);
    graphics.fill(x + 1, y + 1, x + width - 1, y + 48, PANEL);

    graphics.drawString(font, AXIS_NAMES[axis], x + 6, y + 5, TEXT, false);

    Component statusText = getStatusText(status);

    graphics.drawString(font, statusText, x + width - 6 - font.width(statusText), y + 5,
        getStatusColor(status), false);

    drawFace(graphics, first, x + 6, y + 18);
    drawFace(graphics, second, x + width / 2, y + 18);

    Component channels = Component.translatable(GUI_PREFIX + "channels", used, max);

    int barWidth = width - 20 - font.width(channels);
    int barColor = getAxisColor(first, second);

    drawChannelBar(graphics, x + 6, y + 34, barWidth, 8, used, max, barColor, status);

    graphics.drawString(font, channels, x + width - 6 - font.width(channels), y + 34, TEXT, false);
  }

  // Face information

  private void drawFace(GuiGraphics graphics, Direction direction, int x, int y) {
    boolean connected = menu.isConnected(direction);

    AEColor color = menu.getFaceColor(direction);

    int swatchColor = connected
        ? 0xFF000000 | color.mediumVariant
        : BAR_BACKGROUND;

    graphics.fill(x, y, x + 8, y + 8, swatchColor);

    Component name = Component.translatable(GUI_PREFIX + "direction." + direction.getSerializedName());

    String value = connected
        ? String.valueOf(menu.getFaceChannels(direction))
        : "-";

    graphics.drawString(font, Component.translatable(GUI_PREFIX + "face", name, value), x + 12, y,
        connected ? TEXT : MUTED, false);
  }

  private int getAxisColor(Direction first, Direction second) {
    if (menu.isConnected(first)) {
      return 0xFF000000 | menu.getFaceColor(first).mediumVariant;
    }

    if (menu.isConnected(second)) {
      return 0xFF000000 | menu.getFaceColor(second).mediumVariant;
    }

    return 0xFF000000 | AEColor.TRANSPARENT.mediumVariant;
  }

  // Channel visualization

  private static void drawChannelBar(GuiGraphics graphics, int x, int y, int width, int height, int used, int maximum,
                                     int color, int status) {
    graphics.fill(x, y, x + width, y + height, BAR_BACKGROUND);

    if (maximum <= 0 || width <= 0) {
      return;
    }

    float fraction = Math.min(1.0f, Math.max(0.0f, (float) used / maximum));

    int filledWidth = Math.round(width * fraction);

    int fillColor = status == MECrossoverMenuData.ONLINE
        ? color
        : 0xFF777777;

    if (filledWidth > 0) {
      graphics.fill(x, y, x + filledWidth, y + height, fillColor);
    }
  }

  // Summary

  private void drawSummary(GuiGraphics graphics, int x, int y, int width) {
    int used = 0;
    int capacity = 0;
    int connectedFaces = 0;

    for (int axis = 0; axis < 3; axis++) {
      used += menu.getUsedChannels(axis);
      capacity += menu.getMaxChannels(axis);

      for (Direction direction : AXIS_FACES[axis]) {
        if (menu.isConnected(direction)) {
          connectedFaces++;
        }
      }
    }

    drawSummaryRow(
        graphics,
        Component.translatable(GUI_PREFIX + "total_utilization"),
        Component.translatable(GUI_PREFIX + "channels", used, capacity), x, y, width);

    drawSummaryRow(
        graphics,
        Component.translatable(GUI_PREFIX + "connected_faces"),
        Component.literal(connectedFaces + " / 6"), x, y + 14, width);
  }

  private void drawSummaryRow(GuiGraphics graphics, Component label, Component value, int x, int y, int width) {
    graphics.drawString(font, label, x, y, 0x404040, false);
    graphics.drawString(font, value, x + width - font.width(value), y, 0x202020, false);
  }

  // Status formatting

  private static Component getStatusText(int status) {
    String key = switch (status) {
      case MECrossoverMenuData.DISCONNECTED -> "disconnected";
      case MECrossoverMenuData.UNPOWERED -> "unpowered";
      case MECrossoverMenuData.BOOTING -> "booting";
      case MECrossoverMenuData.INACTIVE -> "inactive";
      case MECrossoverMenuData.ONLINE -> "online";
      default -> "unavailable";
    };

    return Component.translatable(GUI_PREFIX + "status." + key);
  }

  private static int getStatusColor(int status) {
    return switch (status) {
      case MECrossoverMenuData.ONLINE -> 0xFF83DC98;
      case MECrossoverMenuData.BOOTING -> 0xFFFFD166;
      case MECrossoverMenuData.UNPOWERED, MECrossoverMenuData.INACTIVE -> 0xFFE57373;
      default -> MUTED;
    };
  }
}
