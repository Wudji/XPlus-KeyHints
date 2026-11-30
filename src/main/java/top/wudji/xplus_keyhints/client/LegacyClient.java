package top.wudji.xplus_keyhints.client;

import net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory;
import net.minecraftforge.fml.ModLoadingContext;
import top.wudji.xplus_keyhints.client.debug.KeyDebugScreen;

public final class LegacyClient {
	private LegacyClient() {
	}

	public static void initialize() {
		ModLoadingContext.get().registerExtensionPoint(ConfigScreenFactory.class,
				() -> new ConfigScreenFactory((minecraft, parent) -> new KeyDebugScreen(parent)));
		ClientTutorials.initialize();
	}
}
