package top.wudji.xplus_keyhints.client.hotkey;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.util.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.settings.KeyModifier;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class RegisteredBindings {
	private RegisteredBindings() {
	}

	public static Map<String, Binding> read(Minecraft client) {
		Map<String, Binding> bindings = new LinkedHashMap<>();
		for (KeyMapping mapping : client.options.keyMappings) {
			String id = mapping.getName();
			KeyModifier modifier = mapping.getKeyModifier();
			InputConstants.Key key = mapping.getKey();
			List<InputConstants.Key> keys = mapping.isUnbound() ? List.of() : keys(key, modifier);
			bindings.putIfAbsent(id, new Binding(Component.translatable(id), keys, modifier));
		}
		return bindings;
	}

	private static List<InputConstants.Key> keys(InputConstants.Key key, KeyModifier modifier) {
		String prefix = switch (modifier) {
			case CONTROL -> "control";
			case CONTROL_OR_COMMAND -> Util.getPlatform() == Util.OS.OSX ? "win" : "control";
			case SHIFT -> "shift";
			case ALT -> "alt";
			default -> null;
		};
		return prefix == null ? List.of(key) : List.of(InputConstants.getKey("key.keyboard.left." + prefix), key);
	}

	public record Binding(Component name, List<InputConstants.Key> keys, KeyModifier modifier) {
		public boolean matches(InputConstants.Key key, Set<InputConstants.Key> held) {
			return !keys.isEmpty() && keys.get(keys.size() - 1).equals(key)
					&& (modifier == KeyModifier.NONE || held.stream().anyMatch(modifier::matches));
		}
	}
}
