package top.wudji.xplus_keyhints.client.hotkey;

import java.util.Locale;
import java.util.Arrays;
import java.util.Collections;
import top.wudji.xplus_keyhints.client.hotkey.LegacyKeys;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.Loader;
import net.minecraft.client.Minecraft;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.client.settings.KeyModifier;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class RegisteredBindings {
	private RegisteredBindings() {
	}

	public static Map<String, Binding> read(Minecraft client) {
		Map<String, Binding> bindings = new LinkedHashMap<>();
		for (KeyBinding mapping : client.gameSettings.keyBindings) {
			String id = mapping.getKeyDescription();
			KeyModifier modifier = mapping.getKeyModifier();
			LegacyKeys.Key key = LegacyKeys.byCode(mapping.getKeyCode());
			List<LegacyKeys.Key> keys = key == LegacyKeys.UNKNOWN ? Collections.emptyList() : keys(key, modifier);
			bindings.putIfAbsent(id, new Binding(new TextComponentTranslation(id), keys, modifier));
		}
		if (Loader.isModLoaded("malilib")) {
			MaLiLibBindings.addTo(bindings);
		}
		return bindings;
	}

	private static List<LegacyKeys.Key> keys(LegacyKeys.Key key, KeyModifier modifier) {
		String prefix = modifier == KeyModifier.NONE ? null : modifier.name().toLowerCase(Locale.ROOT);
		return prefix == null ? Arrays.asList(key) : Arrays.asList(LegacyKeys.getKey("key.keyboard.left." + prefix), key);
	}

	public static final class Binding {
		private final ITextComponent name;
		private final List<LegacyKeys.Key> keys;
		private final KeyModifier modifier;

		public Binding(ITextComponent name, List<LegacyKeys.Key> keys, KeyModifier modifier) {
			this.name = name;
			this.keys = keys;
			this.modifier = modifier;
		}

		public ITextComponent name() {
			return this.name;
		}

		public List<LegacyKeys.Key> keys() {
			return this.keys;
		}
		public boolean matches(LegacyKeys.Key key, Set<LegacyKeys.Key> held) {
			return !keys.isEmpty() && keys.contains(key) && (modifier == KeyModifier.NONE
					? held.containsAll(keys) : keys.get(keys.size() - 1).equals(key)
					&& held.stream().anyMatch(heldKey -> modifier.matches(heldKey.code())));
		}
	}
}
