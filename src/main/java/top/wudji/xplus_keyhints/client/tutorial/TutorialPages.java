package top.wudji.xplus_keyhints.client.tutorial;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import top.wudji.xplus_keyhints.client.TutorialConfig;
import top.wudji.xplus_keyhints.client.hotkey.RegisteredBindings;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class TutorialPages {
	private static final Logger LOGGER = LogManager.getLogger("xplus_keyhints/bindings");

	private TutorialPages() {
	}

	public static List<Page> resolve(Minecraft client, TutorialConfig config) {
		Map<String, RegisteredBindings.Binding> bindings = RegisteredBindings.read(client);
		TutorialConfig.Translations translations = config.translations(client.getLanguageManager().getSelected().getCode());
		List<Page> pages = new ArrayList<>();
		for (TutorialConfig.Page page : config.pages()) {
			String title = translations.text(page.nameKey(), page.name());
			List<Hint> hints = page.hints().stream().map(hint -> resolve(hint, bindings, translations)).toList();
			pages.add(new Page(title.isBlank() ? new TranslatableComponent("xplus_keyhints.tutorial") : new TextComponent(title), hints));
		}
		return List.copyOf(pages);
	}

	private static Hint resolve(TutorialConfig.Hint hint, Map<String, RegisteredBindings.Binding> bindings,
								TutorialConfig.Translations translations) {
		String binding = hint.binding() == null ? "" : hint.binding().strip();
		RegisteredBindings.Binding registered = bindings.get(binding);
		String name = translations.text(hint.nameKey(), hint.name());
		String description = translations.text(hint.descriptionKey(), hint.description());
		Component label = new TextComponent(name);
		if (name.isBlank() && !binding.isEmpty()) {
			label = registered == null ? new TranslatableComponent(binding) : registered.name();
		}
		List<InputConstants.Key> keys = resolveKeys(hint.keys(), binding, registered);
		return new Hint(label, new TextComponent(description), keys, hint.preview());
	}

	private static List<InputConstants.Key> resolveKeys(List<String> configured, String binding,
													  RegisteredBindings.Binding registered) {
		if (!binding.isEmpty() && (registered == null || registered.keys().isEmpty())) {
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
		if (registered != null) {
			keys.addAll(registered.keys());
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
