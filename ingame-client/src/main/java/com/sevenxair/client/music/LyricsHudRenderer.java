package com.sevenxair.client.music;

import java.util.List;

/**
 * Renders synchronized lyrics on the 7xair In-Game HUD with smooth alpha/transform
 * interpolation, 12 selectable font profiles, and 6 transition curves.
 */
public final class LyricsHudRenderer {
    public static final List<String> SUPPORTED_FONTS = List.of(
            "Outfit", "Plus Jakarta Sans", "Playfair Display", "JetBrains Mono",
            "Cinzel", "Oswald", "Syne", "DM Serif Display",
            "Bricolage Grotesque", "Archivo Black", "Cormorant Garamond", "Unbounded"
    );

    public enum MotionEffect {
        SMOOTH_FADE, KINETIC_SLIDE, BLUR_REVEAL, GLOW_PULSE, WAVE_FLOAT, TYPEWRITER_REVEAL
    }

    private boolean enabled = true;
    private float posX = 0.50f;
    private float posY = 0.78f;
    private String fontFamily = "Outfit";
    private MotionEffect effect = MotionEffect.SMOOTH_FADE;

    public float computeLineAlpha(float elapsedSec, float lineStartSec, float lineEndSec) {
        float fadeWindow = 0.35f;
        if (elapsedSec < lineStartSec) return 0f;
        if (elapsedSec < lineStartSec + fadeWindow) {
            return (elapsedSec - lineStartSec) / fadeWindow;
        }
        if (elapsedSec > lineEndSec - fadeWindow) {
            return Math.max(0f, (lineEndSec - elapsedSec) / fadeWindow);
        }
        return 1f;
    }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public float getPosX() { return posX; }
    public float getPosY() { return posY; }
    public void setPosition(float x, float y) {
        this.posX = Math.max(0.05f, Math.min(0.95f, x));
        this.posY = Math.max(0.08f, Math.min(0.92f, y));
    }
    public String getFontFamily() { return fontFamily; }
    public void setFontFamily(String fontFamily) { this.fontFamily = fontFamily; }
    public MotionEffect getEffect() { return effect; }
    public void setEffect(MotionEffect effect) { this.effect = effect; }
}
