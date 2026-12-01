package top.wudji.xplus_keyhints;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import top.wudji.xplus_keyhints.client.LegacyClient;

@Mod(modid = XPlusKeyHints.MOD_ID, name = "XPlus KeyHints", useMetadata = true,
		acceptedMinecraftVersions = "[1.12.2]", acceptableRemoteVersions = "*", clientSideOnly = true,
		guiFactory = "top.wudji.xplus_keyhints.client.KeyHintsGuiFactory", dependencies = "after:malilib")
public final class XPlusKeyHints {
	public static final String MOD_ID = "xplus_keyhints";

	@Mod.EventHandler
	public void initialize(FMLInitializationEvent event) {
		LegacyClient.initialize();
	}
}
