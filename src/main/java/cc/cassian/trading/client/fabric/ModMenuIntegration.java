//? fabric {
package cc.cassian.trading.client.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;

/** Mod Menu entrypoint. Only loaded by Mod Menu itself; the Cloth Config code lives in {@link ClothConfigScreen}. */
public final class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        if (!FabricLoader.getInstance().isModLoaded("cloth-config")) {
            // Without Cloth Config there is no screen; edit the TOML file instead.
            return parent -> null;
        }
        return ClothConfigScreen::create;
    }
}
//?}
