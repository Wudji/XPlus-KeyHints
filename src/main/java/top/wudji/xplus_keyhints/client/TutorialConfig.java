package top.wudji.xplus_keyhints.client;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public record TutorialConfig(String developerId, String defaultLanguage, List<Page> pages) {
	public static final Path DIRECTORY = FabricLoader.getInstance().getConfigDir().resolve("xplus_keyhint");
	private static final String DEFAULTS = "/assets/xplus_keyhints/default_config/";
	private static final String TUTORIAL_FILE = "tutorial.json";
	private static final Gson GSON = new Gson();
	private static final Logger LOGGER = LoggerFactory.getLogger("xplus_keyhints/config");
	private static final TypeToken<Map<String, String>> STRINGS = new TypeToken<>() {};

	public TutorialConfig {
		developerId = developerId == null ? "" : developerId.trim();
		defaultLanguage = languageCode(defaultLanguage);
		pages = pages == null ? List.of() : pages.stream().filter(Objects::nonNull).toList();
	}

	static void installDefaults() {
		for (String file : List.of(TUTORIAL_FILE, "lang/en_us.json", "lang/zh_cn.json")) {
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
				if (config != null && !config.pages.isEmpty()) {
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
		Map<String, String> fallback = readLanguage(defaultLanguage);
		return new Translations(language.equals(defaultLanguage) ? fallback : readLanguage(language), fallback);
	}

	private static Map<String, String> readLanguage(String language) {
		String name = "lang/" + language + ".json";
		Path file = DIRECTORY.resolve(name);
		try (Reader reader = Files.exists(file) ? Files.newBufferedReader(file) : packagedLanguage(name)) {
			if (reader != null) {
				Map<String, String> translations = GSON.fromJson(reader, STRINGS.getType());
				return translations == null ? Map.of() : translations;
			}
		} catch (IOException | JsonParseException e) {
			LOGGER.warn("Could not load tutorial language {}", file, e);
		}
		return Map.of();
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

	public record Page(String name, String nameKey, List<Hint> hints) {
		public Page {
			hints = hints == null ? List.of() : hints.stream().filter(Objects::nonNull).toList();
		}
	}

	public record Hint(String binding, List<String> keys, String name, String nameKey,
					   String description, String descriptionKey, String preview) {
		public Hint {
			keys = keys == null ? List.of() : keys.stream().filter(Objects::nonNull).toList();
		}
	}

	public record Translations(Map<String, String> selected, Map<String, String> fallback) {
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
			return Objects.requireNonNullElse(literal, "");
		}
	}
}
