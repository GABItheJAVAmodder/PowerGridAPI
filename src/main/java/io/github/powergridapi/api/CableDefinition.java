
package io.github.powergridapi.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class CableDefinition {

    private static final int DEFAULT_CONDUCTOR_COLOR = 0xC0C0C0;

    private final String id;
    private final int outerColor;
    private final String texture;
    private final float thickness;
    private final List<Integer> conductorColors;
    private final boolean insulated;
    private final boolean shielded;

    private CableDefinition(Builder builder) {
        this.id = builder.id;
        this.outerColor = builder.outerColor;
        this.texture = builder.texture;
        this.thickness = builder.thickness;
        this.conductorColors = List.copyOf(builder.conductorColors);
        this.insulated = builder.insulated;
        this.shielded = builder.shielded;
    }

    public static Builder create(String id) {
        return new Builder(id);
    }

    public String getId() {
        return id;
    }

    public int getOuterColor() {
        return outerColor;
    }

    public String getTexture() {
        return texture;
    }

    public float getThickness() {
        return thickness;
    }

    public int getConductorCount() {
        return conductorColors.size();
    }

    public List<Integer> getConductorColors() {
        return conductorColors;
    }

    public int getConductorColor(int index) {
        return conductorColors.get(index);
    }

    public boolean isInsulated() {
        return insulated;
    }

    public boolean isShielded() {
        return shielded;
    }

    private static void validateColor(int color) {
        if (color < 0 || color > 0xFFFFFF) {
            throw new IllegalArgumentException(
                    "Color must be a 24-bit RGB value: " + color
            );
        }
    }

    public static final class Builder {

        private final String id;

        private int outerColor = 0xFFFFFF;
        private String texture = "";
        private float thickness = 0.0625f;

        private final List<Integer> conductorColors = new ArrayList<>(
                List.of(DEFAULT_CONDUCTOR_COLOR)
        );

        private boolean insulated;
        private boolean shielded;

        private Builder(String id) {
            Objects.requireNonNull(id, "Cable ID");

            if (id.isBlank()) {
                throw new IllegalArgumentException(
                        "Cable ID cannot be blank"
                );
            }

            this.id = id;
        }

        public Builder outerColor(int color) {
            validateColor(color);
            this.outerColor = color;
            return this;
        }

        public Builder texture(String texture) {
            this.texture = Objects.requireNonNull(texture, "Texture");

            if (texture.isBlank()) {
                throw new IllegalArgumentException(
                        "Texture cannot be blank"
                );
            }

            return this;
        }

        public Builder thickness(float thickness) {
            if (!Float.isFinite(thickness) || thickness <= 0f) {
                throw new IllegalArgumentException(
                        "Thickness must be finite and positive"
                );
            }

            this.thickness = thickness;
            return this;
        }

        public Builder conductorCount(int count) {
            if (count < 1) {
                throw new IllegalArgumentException(
                        "A cable must have at least one conductor"
                );
            }

            while (conductorColors.size() < count) {
                conductorColors.add(DEFAULT_CONDUCTOR_COLOR);
            }

            while (conductorColors.size() > count) {
                conductorColors.remove(conductorColors.size() - 1);
            }

            return this;
        }

        public Builder conductorColor(int index, int color) {
            validateColor(color);

            if (index < 0 || index >= conductorColors.size()) {
                throw new IndexOutOfBoundsException(
                        "Invalid conductor index: " + index
                );
            }

            conductorColors.set(index, color);
            return this;
        }

        public Builder conductors(int... colors) {
            Objects.requireNonNull(colors, "Conductor colors");

            if (colors.length == 0) {
                throw new IllegalArgumentException(
                        "A cable must have at least one conductor"
                );
            }

            conductorColors.clear();

            for (int color : colors) {
                validateColor(color);
                conductorColors.add(color);
            }

            return this;
        }

        public Builder insulated(boolean insulated) {
            this.insulated = insulated;
            return this;
        }

        public Builder shielded(boolean shielded) {
            this.shielded = shielded;
            return this;
        }

        public CableDefinition build() {
            return new CableDefinition(this);
        }
    }
}
