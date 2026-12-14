package com.globalbattle.ban;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.entity.SpawnEvent;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.globalbattle.GlobalBattleCoreMod;
import com.globalbattle.rules.ModeMovePool;
import com.globalbattle.rules.SystemSwitches;

/** Natural spawn switches are independent of any player's battle rules. */
public final class RocoWildFix {
    private static boolean registered;
    private RocoWildFix() {}

    public static synchronized void register() {
        if (registered) return;
        registered = true;
        CobblemonEvents.ENTITY_SPAWN.subscribe(Priority.HIGHEST, RocoWildFix::onSpawn);
        GlobalBattleCoreMod.LOGGER.info("[Rocomon] 已注册两类野外刷新开关。");
    }

    private static void onSpawn(SpawnEvent<?> event) {
        if (event.isCanceled() || !(event.getEntity() instanceof PokemonEntity entity)) return;
        var mon = entity.getPokemon();
        if (mon == null || !mon.isWild() || entity.isBattleClone()) return;
        if (SystemSwitches.spawnsRoco() && SystemSwitches.spawnsVanilla()) return;
        if (!SystemSwitches.allowsSpawn(ModeMovePool.managed(mon))) event.cancel();
    }
}
