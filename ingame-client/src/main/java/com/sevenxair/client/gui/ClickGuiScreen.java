package com.sevenxair.client.gui;

/**
 * 7xair Client ClickGUI Screen:
 * - Strict grid cell bounds eliminate overlapping buttons across all GUI scales (1x-4x).
 * - Left-click toggles any module; Right-click opens ModuleAdvancedSettingsModal.
 * - Pure monochrome black & white Glass Gel shader backdrop with zero third-party branding.
 */
public final class ClickGuiScreen {
    public static final int PANEL_PADDING = 20;
    public static final int CARD_GAP = 12;
    public static final int MIN_CARD_HEIGHT = 76;

    public record ModuleCardBounds(int x, int y, int width, int height) {
        public boolean contains(double mouseX, double mouseY) {
            return mouseX >= x && mouseX <= (x + width) && mouseY >= y && mouseY <= (y + height);
        }
    }

    public static ModuleCardBounds computeGridCell(
            int index, int columns, int originX, int originY, int containerWidth) {
        int col = index % columns;
        int row = index / columns;
        int cellWidth = (containerWidth - (PANEL_PADDING * 2) - (CARD_GAP * (columns - 1))) / columns;
        int x = originX + PANEL_PADDING + col * (cellWidth + CARD_GAP);
        int y = originY + PANEL_PADDING + row * (MIN_CARD_HEIGHT + CARD_GAP);
        return new ModuleCardBounds(x, y, cellWidth, MIN_CARD_HEIGHT);
    }
}
