package xiaocaoawa.minecraft.mod.rocomon.neoforge;

import xiaocaoawa.minecraft.mod.rocomon.Rocomon;
import net.neoforged.fml.common.Mod;

@Mod(Rocomon.MOD_ID)
public final class RocomonNeoForge {
    public RocomonNeoForge() {
        // Run our common setup.
        Rocomon.init();
    }
}
