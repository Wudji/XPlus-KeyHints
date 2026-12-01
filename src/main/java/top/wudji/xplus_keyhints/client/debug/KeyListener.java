package top.wudji.xplus_keyhints.client.debug;

import java.util.stream.Collectors;
import com.google.common.collect.ImmutableList;
import top.wudji.xplus_keyhints.client.hotkey.LegacyKeys;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;
import top.wudji.xplus_keyhints.client.hotkey.RegisteredBindings;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class KeyListener {
	private static final int HISTORY_SIZE = 48;
	private static final Set<LegacyKeys.Key> HELD_KEYS = new LinkedHashSet<>();
	private static final Deque<Entry> HISTORY = new ArrayDeque<>();
	private static boolean listening;

	private KeyListener() {
	}

	static boolean isListening() {
		return listening;
	}

	static void toggle() {
		listening = !listening;
		clearHeldKeys();
	}

	public static void clearHeldKeys() {
		HELD_KEYS.clear();
	}

	public static void tick(Minecraft client) {
		if (!HELD_KEYS.isEmpty() && !validScene(client)) {
			clearHeldKeys();
		}
	}

	public static void observe(Minecraft client) {
		if (!listening || !validScene(client) || Keyboard.isRepeatEvent()) {
			return;
		}
		LegacyKeys.Key key = LegacyKeys.byCode(Keyboard.getEventKey());
		if (key == LegacyKeys.UNKNOWN) {
			return;
		}
		boolean pressed = Keyboard.getEventKeyState();
		if (pressed && !HELD_KEYS.add(key)) {
			return;
		}
		Set<LegacyKeys.Key> chord = new LinkedHashSet<>(HELD_KEYS);
		chord.add(key);
		addModifier(chord, Keyboard.KEY_LCONTROL, Keyboard.KEY_RCONTROL);
		addModifier(chord, Keyboard.KEY_LSHIFT, Keyboard.KEY_RSHIFT);
		addModifier(chord, Keyboard.KEY_LMENU, Keyboard.KEY_RMENU);
		addModifier(chord, Keyboard.KEY_LMETA, Keyboard.KEY_RMETA);
		if (!pressed) {
			HELD_KEYS.remove(key);
		}
		List<String> bindings = RegisteredBindings.read(client).entrySet().stream()
				.filter(entry -> entry.getValue().matches(key, chord))
				.map(Map.Entry::getKey)
				.collect(Collectors.toList());
		HISTORY.addFirst(new Entry(pressed, key.getName(), chord.stream().map(LegacyKeys.Key::getName).collect(Collectors.toList()), bindings));
		if (HISTORY.size() > HISTORY_SIZE) {
			HISTORY.removeLast();
		}
	}

	private static void addModifier(Set<LegacyKeys.Key> chord, int left, int right) {
		if (Keyboard.isKeyDown(left)) {
			chord.add(LegacyKeys.byCode(left));
		}
		if (Keyboard.isKeyDown(right)) {
			chord.add(LegacyKeys.byCode(right));
		}
	}

	private static boolean validScene(Minecraft client) {
		if (!Display.isActive()) {
			return false;
		}
		GuiScreen screen = client.currentScreen;
		return screen instanceof KeyDebugScreen || (screen == null && client.world != null && client.player != null);
	}

	static List<Entry> entries() {
		return ImmutableList.copyOf(HISTORY);
	}

	static final class Entry {
		private final boolean pressed;
		private final String key;
		private final List<String> chord;
		private final List<String> bindings;

		Entry(boolean pressed, String key, List<String> chord, List<String> bindings) {
			this.pressed = pressed;
			this.key = key;
			this.chord = chord;
			this.bindings = bindings;
		}

		public boolean pressed() {
			return this.pressed;
		}

		public String key() {
			return this.key;
		}

		public List<String> chord() {
			return this.chord;
		}

		public List<String> bindings() {
			return this.bindings;
		}
	}
}
