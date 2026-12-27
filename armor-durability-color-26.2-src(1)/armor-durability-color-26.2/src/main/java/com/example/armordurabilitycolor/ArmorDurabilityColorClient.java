package com.example.armordurabilitycolor;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.world.item.ItemStack;

/**
 * Клиентский мод для Minecraft 26.2:
 * окрашивает броню по её текущей прочности (от зелёного к красному).
 */
public class ArmorDurabilityColorClient implements ClientModInitializer {
    /**
     * Если true — окрашивает только броню других игроков/существ.
     * Поставьте false, если хотите видеть цвет и на своей броне (от 3-го лица).
     */
    public static boolean ONLY_OTHERS = true;

    /**
     * Порог отображения: 1.0f = окрашивать всегда, 0.99f = начинать окрашивать после первого удара.
     */
    public static float START_TINTING_BELOW = 0.999f;

    @Override
    public void onInitializeClient() {
        // Инициализация не требуется: логика работает через Mixin в EquipmentLayerRenderer.
    }

    /**
     * Возвращает ARGB-цвет для окраски брони по остатку прочности (0.0 .. 1.0).
     * Если предмет не имеет прочности или целый (выше порога), возвращает -1 (без окраски).
     */
    public static int getDurabilityTintArgb(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.isDamageableItem()) {
            return -1;
        }
        int maxDamage = stack.getMaxDamage();
        if (maxDamage <= 0) {
            return -1;
        }
        int damage = stack.getDamageValue();
        float remaining = Math.clamp(1.0f - ((float) damage / (float) maxDamage), 0.0f, 1.0f);

        if (remaining > START_TINTING_BELOW) {
            return -1;
        }

        // Градиент: 1.0 (зелёный) -> 0.5 (жёлтый) -> 0.25 (оранжевый) -> 0.0 (красный)
        int r, g, b;
        if (remaining >= 0.5f) {
            float t = (remaining - 0.5f) / 0.5f; // 0 = жёлтый, 1 = зелёный
            r = lerp(255, 60, t);
            g = lerp(224, 230, t);
            b = lerp(51, 80, t);
        } else if (remaining >= 0.25f) {
            float t = (remaining - 0.25f) / 0.25f; // 0 = оранжевый, 1 = жёлтый
            r = 255;
            g = lerp(140, 224, t);
            b = lerp(26, 51, t);
        } else {
            float t = remaining / 0.25f; // 0 = красный, 1 = оранжевый
            r = 255;
            g = lerp(46, 140, t);
            b = lerp(46, 26, t);
        }

        return (0xFF << 24) | (r << 16) | (g << 8) | b;
    }

    private static int lerp(int a, int b, float t) {
        return Math.round(a + (b - a) * t);
    }
}
