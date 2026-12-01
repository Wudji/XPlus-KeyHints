package top.wudji.xplus_keyhints.client;

import java.nio.charset.StandardCharsets;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

final class SeenPlayers {
	private static final Logger LOGGER = LogManager.getLogger("xplus_keyhints/seen_players");
	private static final Gson GSON = new Gson();
	private static final TypeToken<Set<UUID>> IDS = new TypeToken<Set<UUID>>() {};

	private final Path file;
	private final Set<UUID> seen;

	SeenPlayers(Path file) {
		this.file = file;
		this.seen = read();
	}

	boolean contains(UUID playerId) {
		return this.seen.contains(playerId);
	}

	void mark(UUID playerId) {
		if (this.contains(playerId)) {
			return;
		}
		Set<UUID> updated = this.read();
		updated.addAll(this.seen);
		updated.add(playerId);
		try {
			Files.createDirectories(this.file.getParent());
			Path temporary = Files.createTempFile(this.file.getParent(), "seen-players-", ".tmp");
			try {
				Files.write(temporary, GSON.toJson(updated).getBytes(StandardCharsets.UTF_8));
				try {
					Files.move(temporary, this.file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
				} catch (AtomicMoveNotSupportedException e) {
					Files.move(temporary, this.file, StandardCopyOption.REPLACE_EXISTING);
				}
			} finally {
				Files.deleteIfExists(temporary);
			}
			this.seen.addAll(updated);
		} catch (IOException e) {
			LOGGER.warn("Could not save tutorial completion to {}", this.file, e);
		}
	}

	private Set<UUID> read() {
		if (Files.exists(this.file)) {
			try (Reader reader = Files.newBufferedReader(this.file)) {
				Set<UUID> ids = GSON.fromJson(reader, IDS.getType());
				if (ids != null) {
					return new LinkedHashSet<>(ids);
				}
			} catch (IOException | JsonParseException e) {
				LOGGER.warn("Could not load tutorial completion from {}", this.file, e);
			}
		}
		return new LinkedHashSet<>();
	}
}
