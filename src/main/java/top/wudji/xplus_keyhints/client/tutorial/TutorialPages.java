package top.wudji.xplus_keyhints.client.tutorial;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.wudji.xplus_keyhints.client.TutorialConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class TutorialPages {
	private static final Logger LOGGER = LoggerFactory.getLogger("xplus_keyhints/bindings");

	private TutorialPages() {
	}

	public static List<Page> resolve(Minecraft client, TutorialConfig config) {
		Map<String, KeyMapping> mappings = new HashMap<>();
		for (KeyMapping mapping : client.options.keyMappings) {
			mappings.putIfAbsent(mapping.getName(), mapping);
		}
		TutorialConfig.Translations translations = config.translations(client.getLanguageManager().getSelected());
		List<Page> pages = new ArrayList<>();
		for (TutorialConfig.Page page : config.pages()) {
			String title = translations.text(page.nameKey(), page.name());
			List<Hint> hints = page.hints().stream().map(hint -> resolve(hint, mappings, translations)).toList();
			pages.add(new Page(title.isBlank() ? Component.translatable("xplus_keyhints.tutorial") : Component.literal(title), hints));
		}
		return List.copyOf(pages);
	}

	private static Hint resolve(TutorialConfig.Hint hint, Map<String, KeyMapping> mappings,
								TutorialConfig.Translations translations) {
		String binding = hint.binding() == null ? "" : hint.binding().strip();
		KeyMapping mapping = mappings.get(binding);
		String name = translations.text(hint.nameKey(), hint.name());
		String description = translations.text(hint.descriptionKey(), hint.description());
		Component label = Component.literal(name);
		if (name.isBlank() && !binding.isEmpty()) {
			label = Component.translatable(binding);
		}
		List<InputConstants.Key> keys = resolveKeys(hint.keys(), binding, mapping);
		return new Hint(label, Component.literal(description), keys, hint.preview());
	}

	private static List<InputConstants.Key> resolveKeys(List<String> configured, String binding, KeyMapping mapping) {
		if (!binding.isEmpty() && (mapping == null || mapping.isUnbound())) {
			return List.of();
		}
		Set<InputConstants.Key> keys = new LinkedHashSet<>();
		for (String entry : configured) {
			// An array also accepts chords written as a single entry such as "Ctrl+K".
			String[] members = entry.contains("+") && !entry.equals("+") ? entry.split("\\+", -1) : new String[]{entry};
			for (String member : members) {
				try {
					InputConstants.Key key = InputConstants.getKey(keyId(member));
					if (key.equals(InputConstants.UNKNOWN)) {
						return List.of();
					}
					keys.add(key);
				} catch (IllegalArgumentException e) {
					LOGGER.warn("Unknown tutorial key '{}' in {}", member, configured);
					return List.of();
				}
			}
		}
		if (mapping != null) {
			keys.add(KeyMappingHelper.getBoundKeyOf(mapping));
		}
		return List.copyOf(keys);
	}

	private static String keyId(String input) {
		String key = input.strip().toLowerCase(Locale.ROOT);
		if (key.startsWith("key.") || key.startsWith("scancode.")) {
			return key;
		}
		String suffix = switch (key) {
			case "esc" -> "escape";
			case "ctrl", "control" -> "left.control";
			case "shift", "alt" -> "left." + key;
			case "win", "super" -> "left.win";
			case "spacebar" -> "space";
			case "+" -> "keypad.add";
			case "-" -> "minus";
			case "=" -> "equal";
			case "," -> "comma";
			case "." -> "period";
			case "/" -> "slash";
			default -> key.replace(' ', '.');
		};
		return "key.keyboard." + suffix;
	}

	public record Page(Component title, List<Hint> hints) {
	}

	public record Hint(Component name, Component description, List<InputConstants.Key> keys, String preview) {
	}
}
