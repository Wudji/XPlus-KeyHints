package top.wudji.xplus_keyhints.client.hotkey;

import java.util.Locale;
import java.util.Arrays;
import java.util.Collections;
import net.minecraft.client.util.InputMappings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.Minecraft;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.fml.ModList;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class RegisteredBindings {
	private RegisteredBindings() {
	}

	public static Map<String, Binding> read(Minecraft client) {
		Map<String, Binding> bindings = new LinkedHashMap<>();
		for (KeyBinding mapping : client.options.keyMappings) {
			String id = mapping.getName();
			KeyModifier modifier = mapping.getKeyModifier();
			InputMappings.Input key = mapping.getKey();
			List<InputMappings.Input> keys = mapping.isUnbound() ? Collections.emptyList() : keys(key, modifier);
			bindings.putIfAbsent(id, new Binding(new TranslationTextComponent(id), keys, modifier));
		}
		if (ModList.get().isLoaded("malilib")) {
			MaLiLibBindings.addTo(bindings);
		}
		return bindings;
	}

	private static List<InputMappings.Input> keys(InputMappings.Input key, KeyModifier modifier) {
		String prefix = modifier == KeyModifier.NONE ? null : modifier.name().toLowerCase(Locale.ROOT);
		return prefix == null ? Arrays.asList(key) : Arrays.asList(InputMappings.getKey("key.keyboard.left." + prefix), key);
	}

	public static final class Binding {
		private final ITextComponent name;
		private final List<InputMappings.Input> keys;
		private final KeyModifier modifier;

		public Binding(ITextComponent name, List<InputMappings.Input> keys, KeyModifier modifier) {
			this.name = name;
			this.keys = keys;
			this.modifier = modifier;
		}

		public ITextComponent name() {
			return this.name;
		}

		public List<InputMappings.Input> keys() {
			return this.keys;
		}
		public boolean matches(InputMappings.Input key, Set<InputMappings.Input> held) {
			return !keys.isEmpty() && keys.contains(key) && (modifier == KeyModifier.NONE
					? held.containsAll(keys) : keys.get(keys.size() - 1).equals(key) && held.stream().anyMatch(modifier::matches));
		}
	}
}
