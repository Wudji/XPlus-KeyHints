package top.wudji.xplus_keyhints.client.tutorial;

import java.util.stream.Collectors;
import com.google.common.collect.ImmutableList;
import java.util.Collections;
import net.minecraft.client.util.InputMappings;
import net.minecraft.client.Minecraft;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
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
			List<Hint> hints = page.hints().stream().map(hint -> resolve(hint, bindings, translations)).collect(Collectors.toList());
			pages.add(new Page(title.trim().isEmpty() ? new TranslationTextComponent("xplus_keyhints.tutorial") : new StringTextComponent(title), hints));
		}
		return ImmutableList.copyOf(pages);
	}

	private static Hint resolve(TutorialConfig.Hint hint, Map<String, RegisteredBindings.Binding> bindings,
								TutorialConfig.Translations translations) {
		String binding = hint.binding() == null ? "" : hint.binding().trim();
		RegisteredBindings.Binding registered = bindings.get(binding);
		String name = translations.text(hint.nameKey(), hint.name());
		String description = translations.text(hint.descriptionKey(), hint.description());
		ITextComponent label = new StringTextComponent(name);
		if (name.trim().isEmpty() && !binding.isEmpty()) {
			label = registered == null ? new TranslationTextComponent(binding) : registered.name();
		}
		List<InputMappings.Input> keys = resolveKeys(hint.keys(), binding, registered);
		return new Hint(label, new StringTextComponent(description), keys, hint.preview());
	}

	private static List<InputMappings.Input> resolveKeys(List<String> configured, String binding,
													  RegisteredBindings.Binding registered) {
		if (!binding.isEmpty() && (registered == null || registered.keys().isEmpty())) {
			return Collections.emptyList();
		}
		Set<InputMappings.Input> keys = new LinkedHashSet<>();
		for (String entry : configured) {
			// An array also accepts chords written as a single entry such as "Ctrl+K".
			String[] members = entry.contains("+") && !entry.equals("+") ? entry.split("\\+", -1) : new String[]{entry};
			for (String member : members) {
				try {
					InputMappings.Input key = InputMappings.getKey(keyId(member));
					if (key.equals(InputMappings.UNKNOWN)) {
						return Collections.emptyList();
					}
					keys.add(key);
				} catch (IllegalArgumentException e) {
					LOGGER.warn("Unknown tutorial key '{}' in {}", member, configured);
					return Collections.emptyList();
				}
			}
		}
		if (registered != null) {
			keys.addAll(registered.keys());
		}
		return ImmutableList.copyOf(keys);
	}

	private static String keyId(String input) {
		String key = input.trim().toLowerCase(Locale.ROOT);
		if (key.startsWith("key.") || key.startsWith("scancode.")) {
			return key;
		}
		String suffix;
		switch (key) {
			case "esc": suffix = "escape"; break;
			case "ctrl":
			case "control": suffix = "left.control"; break;
			case "shift":
			case "alt": suffix = "left." + key; break;
			case "win":
			case "super": suffix = "left.win"; break;
			case "spacebar": suffix = "space"; break;
			case "+": suffix = "keypad.add"; break;
			case "-": suffix = "minus"; break;
			case "=": suffix = "equal"; break;
			case ",": suffix = "comma"; break;
			case ".": suffix = "period"; break;
			case "/": suffix = "slash"; break;
			default: suffix = key.replace(' ', '.');
		}
		return "key.keyboard." + suffix;
	}

	public static final class Page {
		private final ITextComponent title;
		private final List<Hint> hints;

		public Page(ITextComponent title, List<Hint> hints) {
			this.title = title;
			this.hints = hints;
		}

		public ITextComponent title() {
			return this.title;
		}

		public List<Hint> hints() {
			return this.hints;
		}
	}

	public static final class Hint {
		private final ITextComponent name;
		private final ITextComponent description;
		private final List<InputMappings.Input> keys;
		private final String preview;

		public Hint(ITextComponent name, ITextComponent description, List<InputMappings.Input> keys, String preview) {
			this.name = name;
			this.description = description;
			this.keys = keys;
			this.preview = preview;
		}

		public ITextComponent name() {
			return this.name;
		}

		public ITextComponent description() {
			return this.description;
		}

		public List<InputMappings.Input> keys() {
			return this.keys;
		}

		public String preview() {
			return this.preview;
		}
	}
}
