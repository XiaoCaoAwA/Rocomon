package xiaocaoawa.minecraft.mod.rocomon.fabric;

import xiaocaoawa.minecraft.mod.rocomon.Rocomon;
import net.fabricmc.api.ModInitializer;

public final class RocomonFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        // This code runs as soon as Minecraft is in a mod-load-ready state.
        // However, some things (like resources) may still be uninitialized.
        // Proceed with mild caution.

        // Run our common setup.
        Rocomon.init();
    }
}
