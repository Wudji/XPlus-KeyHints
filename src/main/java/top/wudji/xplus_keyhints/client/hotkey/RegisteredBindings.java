package top.wudji.xplus_keyhints.client.hotkey;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class RegisteredBindings {
	private static final boolean MALILIB_LOADED = FabricLoader.getInstance().isModLoaded("malilib");

	private RegisteredBindings() {
	}

	public static Map<String, Binding> read(Minecraft client) {
		Map<String, Binding> bindings = new LinkedHashMap<>();
		for (KeyMapping mapping : client.options.keyMappings) {
			String id = mapping.getName();
			List<InputConstants.Key> keys = mapping.isUnbound()
					? List.of()
					: List.of(KeyMappingHelper.getBoundKeyOf(mapping));
			bindings.putIfAbsent(id, new Binding(Component.translatable(id), keys));
		}
		if (MALILIB_LOADED) {
			MaLiLibBindings.addTo(bindings);
		}
		return bindings;
	}

	public record Binding(Component name, List<InputConstants.Key> keys) {
	}
}
