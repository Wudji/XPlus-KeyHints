package top.wudji.xplus_keyhints;

import net.fabricmc.api.ClientModInitializer;
import top.wudji.xplus_keyhints.client.ClientTutorials;

public final class XPlusKeyHints implements ClientModInitializer {
	public static final String MOD_ID = "xplus_keyhints";

	@Override
	public void onInitializeClient() {
		ClientTutorials.initialize();
	}
}
