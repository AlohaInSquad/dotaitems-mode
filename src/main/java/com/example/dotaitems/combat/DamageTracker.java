package com.example.dotaitems.combat;

import net.minecraft.world.entity.player.Player;

public class DamageTracker {
    /**
     * Возвращает количество тиков с момента последнего получения урона.
     * Заглушка - всегда возвращает 1000, чтобы предмет не блокировался.
     */
    public static long ticksSinceLastHurt(Player player, long gameTime) {
        return 1000L;
    }
}
