//? fabric {
package cc.cassian.trading.client.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Mod Menu entrypoint. Only loaded by Mod Menu itself; the screen classes behind {@link ConfigScreens} are touched only when their library is loaded. */
public final class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ConfigScreens::create;
    }
}
//?}
