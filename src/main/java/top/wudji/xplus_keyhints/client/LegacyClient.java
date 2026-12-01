package top.wudji.xplus_keyhints.client;

import net.minecraftforge.client.ConfigGuiHandler.ConfigGuiFactory;
import net.minecraftforge.fml.ModLoadingContext;
import top.wudji.xplus_keyhints.client.debug.KeyDebugScreen;

public final class LegacyClient {
	private LegacyClient() {
	}

	public static void initialize() {
		ModLoadingContext.get().registerExtensionPoint(ConfigGuiFactory.class,
				() -> new ConfigGuiFactory((minecraft, parent) -> new KeyDebugScreen(parent)));
		ClientTutorials.initialize();
	}
}
