package top.wudji.xplus_keyhints;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import top.wudji.xplus_keyhints.client.LegacyClient;

@Mod(XPlusKeyHints.MOD_ID)
public final class XPlusKeyHints {
	public static final String MOD_ID = "xplus_keyhints";

	public XPlusKeyHints() {
		DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> LegacyClient::initialize);
	}
}
