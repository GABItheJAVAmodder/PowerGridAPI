package io.github.powergridapi.api.cable;

import java.util.Objects;
import net.minecraft.resources.ResourceLocation;

/**
 * How a cable looks. This is data only and safe to load on a dedicated server.
 *
 * @param texture   texture path
 * @param tint      ARGB sheath color; alpha below 255 is translucent
 * @param glowColor ARGB color while transmitting; 0 disables glow
 */
public record CableVisual(ResourceLocation texture, int tint, int glowColor) {
    public CableVisual {
        Objects.requireNonNull(texture, "texture");
    }

    public boolean translucent() {
        return (tint >>> 24) < 255;
    }

    public boolean glows() {
        return (glowColor >>> 24) != 0;
    }
}