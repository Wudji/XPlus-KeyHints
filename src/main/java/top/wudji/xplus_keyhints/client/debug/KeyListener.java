package top.wudji.xplus_keyhints.client.debug;

import java.util.stream.Collectors;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.util.InputMappings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.glfw.GLFW;
import top.wudji.xplus_keyhints.client.hotkey.RegisteredBindings;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class KeyListener {
	private static final int HISTORY_SIZE = 48;
	private static final Set<InputMappings.Input> HELD_KEYS = new LinkedHashSet<>();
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

	public static void observe(Minecraft client, int action, int keyCode, int scanCode, int modifiers) {
		if (!listening || !validScene(client)) {
			return;
		}
		if (action != GLFW.GLFW_PRESS && action != GLFW.GLFW_RELEASE) {
			return;
		}
		InputMappings.Input key = InputMappings.getKey(keyCode, scanCode);
		if (key.equals(InputMappings.UNKNOWN)) {
			return;
		}
		boolean pressed = action == GLFW.GLFW_PRESS;
		if (pressed && !HELD_KEYS.add(key)) {
			return;
		}
		Set<InputMappings.Input> chord = new LinkedHashSet<>(HELD_KEYS);
		chord.add(key);
		addModifier(chord, modifiers, GLFW.GLFW_MOD_CONTROL, "control");
		addModifier(chord, modifiers, GLFW.GLFW_MOD_SHIFT, "shift");
		addModifier(chord, modifiers, GLFW.GLFW_MOD_ALT, "alt");
		addModifier(chord, modifiers, GLFW.GLFW_MOD_SUPER, "win");
		if (!pressed) {
			HELD_KEYS.remove(key);
		}
		List<String> bindings = RegisteredBindings.read(client).entrySet().stream()
				.filter(entry -> entry.getValue().matches(key, chord))
				.map(Map.Entry::getKey)
				.collect(Collectors.toList());
		HISTORY.addFirst(new Entry(pressed, key.getName(), chord.stream().map(InputMappings.Input::getName).collect(Collectors.toList()), bindings));
		if (HISTORY.size() > HISTORY_SIZE) {
			HISTORY.removeLast();
		}
	}

	private static void addModifier(Set<InputMappings.Input> chord, int flags, int flag, String modifier) {
		if ((flags & flag) == 0) {
			return;
		}
		InputMappings.Input left = InputMappings.getKey("key.keyboard.left." + modifier);
		InputMappings.Input right = InputMappings.getKey("key.keyboard.right." + modifier);
		if (!chord.contains(left) && !chord.contains(right)) {
			chord.add(left);
		}
	}

	private static boolean validScene(Minecraft client) {
		if (!client.isWindowActive() || client.getOverlay() != null) {
			return false;
		}
		Screen screen = client.screen;
		return screen instanceof KeyDebugScreen || (screen == null && client.level != null && client.player != null);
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
