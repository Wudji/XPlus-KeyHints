package top.wudji.xplus_keyhints

import net.fabricmc.api.ClientModInitializer
import net.minecraft.resources.Identifier
import top.wudji.xplus_keyhints.client.ClientTutorials

object XPlusKeyHints : ClientModInitializer {
	const val MOD_ID: String = "xplus_keyhints"

	override fun onInitializeClient() {
		ClientTutorials.initialize()
	}

	fun id(path: String): Identifier
		= Identifier.fromNamespaceAndPath(MOD_ID, path)
}
