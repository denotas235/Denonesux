package dev.denotas.sodium2;

import dev.denotas.sodium2.gl.Sodium2ExtensionScanner;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Sodium2Mod implements ClientModInitializer {
    public static final String MOD_ID = "sodium2";
    public static final Logger LOGGER = LoggerFactory.getLogger("Sodium2");

    @Override
    public void onInitializeClient() {
        LOGGER.info("[Sodium2] Inicializando Sodium 2.0");
        Sodium2ExtensionScanner.register();
    }
}
