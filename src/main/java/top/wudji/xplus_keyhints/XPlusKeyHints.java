package top.wudji.xplus_keyhints;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import top.wudji.xplus_keyhints.client.ClientTutorials;
import top.wudji.xplus_keyhints.client.debug.KeyDebugScreen;

@Mod(value = XPlusKeyHints.MOD_ID, dist = Dist.CLIENT)
public final class XPlusKeyHints {
	public static final String MOD_ID = "xplus_keyhints";

	public XPlusKeyHints(ModContainer container) {
		container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new KeyDebugScreen(parent));
		ClientTutorials.initialize();
	}
}
