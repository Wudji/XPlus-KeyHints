package top.wudji.xplus_keyhints.client;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import net.minecraftforge.fml.common.Loader;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public final class TutorialConfig {
	public static final Path DIRECTORY = Loader.instance().getConfigDir().toPath().resolve("xplus_keyhint");
	private static final String DEFAULTS = "/assets/xplus_keyhints/default_config/";
	private static final String TUTORIAL_FILE = "tutorial.json";
	private static final Gson GSON = new Gson();
	private static final Logger LOGGER = LogManager.getLogger("xplus_keyhints/config");
	private static final TypeToken<Map<String, String>> STRINGS = new TypeToken<Map<String, String>>() {};

	private String developerId;
	private String defaultLanguage;
	private List<Page> pages;

	public String developerId() {
		return this.developerId == null ? "" : this.developerId.trim();
	}

	public List<Page> pages() {
		return this.pages == null ? Collections.emptyList()
				: this.pages.stream().filter(Objects::nonNull).collect(Collectors.toList());
	}

	static void installDefaults() {
		for (String file : Arrays.asList(TUTORIAL_FILE, "lang/en_us.json", "lang/zh_cn.json")) {
			Path target = DIRECTORY.resolve(file);
			if (Files.exists(target)) {
				continue;
			}
			try (InputStream defaults = openDefault(file)) {
				Files.createDirectories(target.getParent());
				Files.copy(defaults, target);
			} catch (IOException e) {
				LOGGER.warn("Could not install {}", target, e);
			}
		}
	}

	static TutorialConfig load() {
		Path file = DIRECTORY.resolve(TUTORIAL_FILE);
		if (Files.exists(file)) {
			try (Reader reader = Files.newBufferedReader(file)) {
				TutorialConfig config = GSON.fromJson(reader, TutorialConfig.class);
				if (config != null && !config.pages().isEmpty()) {
					return config;
				}
				LOGGER.warn("{} needs at least one tutorial page", file);
			} catch (IOException | JsonParseException e) {
				LOGGER.warn("Could not load {}", file, e);
			}
		}
		try (Reader reader = new InputStreamReader(openDefault(TUTORIAL_FILE), StandardCharsets.UTF_8)) {
			return GSON.fromJson(reader, TutorialConfig.class);
		} catch (IOException e) {
			throw new IllegalStateException("Could not read packaged tutorial", e);
		}
	}

	public Translations translations(String selected) {
		String language = languageCode(selected);
		String fallbackLanguage = languageCode(this.defaultLanguage);
		Map<String, String> fallback = readLanguage(fallbackLanguage);
		return new Translations(language.equals(fallbackLanguage) ? fallback : readLanguage(language), fallback);
	}

	private static Map<String, String> readLanguage(String language) {
		String name = "lang/" + language + ".json";
		Path file = DIRECTORY.resolve(name);
		try (Reader reader = Files.exists(file) ? Files.newBufferedReader(file) : packagedLanguage(name)) {
			if (reader != null) {
				Map<String, String> translations = GSON.fromJson(reader, STRINGS.getType());
				return translations == null ? Collections.emptyMap() : translations;
			}
		} catch (IOException | JsonParseException e) {
			LOGGER.warn("Could not load tutorial language {}", file, e);
		}
		return Collections.emptyMap();
	}

	private static Reader packagedLanguage(String name) {
		InputStream input = TutorialConfig.class.getResourceAsStream(DEFAULTS + name);
		return input == null ? null : new InputStreamReader(input, StandardCharsets.UTF_8);
	}

	private static InputStream openDefault(String file) {
		return Objects.requireNonNull(TutorialConfig.class.getResourceAsStream(DEFAULTS + file), file);
	}

	private static String languageCode(String value) {
		if (value == null) {
			return "en_us";
		}
		String code = value.toLowerCase(Locale.ROOT);
		return code.matches("[a-z0-9_]+") ? code : "en_us";
	}

	public static final class Page {
		private String name;
		private String nameKey;
		private List<Hint> hints;

		public String name() {
			return this.name;
		}

		public String nameKey() {
			return this.nameKey;
		}

		public List<Hint> hints() {
			return this.hints == null ? Collections.emptyList()
					: this.hints.stream().filter(Objects::nonNull).collect(Collectors.toList());
		}
	}

	public static final class Hint {
		private String binding;
		private List<String> keys;
		private String name;
		private String nameKey;
		private String description;
		private String descriptionKey;
		private String preview;

		public String binding() {
			return this.binding;
		}

		public List<String> keys() {
			return this.keys == null ? Collections.emptyList()
					: this.keys.stream().filter(Objects::nonNull).collect(Collectors.toList());
		}

		public String name() {
			return this.name;
		}

		public String nameKey() {
			return this.nameKey;
		}

		public String description() {
			return this.description;
		}

		public String descriptionKey() {
			return this.descriptionKey;
		}

		public String preview() {
			return this.preview;
		}
	}

	public static final class Translations {
		private final Map<String, String> selected;
		private final Map<String, String> fallback;

		private Translations(Map<String, String> selected, Map<String, String> fallback) {
			this.selected = selected;
			this.fallback = fallback;
		}

		public String text(String key, String literal) {
			if (key != null) {
				String translated = selected.get(key);
				if (translated == null) {
					translated = fallback.get(key);
				}
				if (translated != null) {
					return translated;
				}
			}
			return literal == null ? "" : literal;
		}
	}
}
