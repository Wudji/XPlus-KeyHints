package top.wudji.xplus_keyhints.client.debug;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class KeyListener {
	private static final int HISTORY_SIZE = 48;
	private static final Set<InputConstants.Key> HELD_KEYS = new LinkedHashSet<>();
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

	public static void observe(Minecraft client, long window, int action, KeyEvent event) {
		if (!listening || window == 0 || window != client.getWindow().handle() || !validScene(client)) {
			return;
		}
		if (action != InputConstants.PRESS && action != InputConstants.RELEASE) {
			return;
		}
		InputConstants.Key key = InputConstants.getKey(event);
		if (key.equals(InputConstants.UNKNOWN)) {
			return;
		}
		boolean pressed = action == InputConstants.PRESS;
		if (pressed && !HELD_KEYS.add(key)) {
			return;
		}
		Set<InputConstants.Key> chord = new LinkedHashSet<>(HELD_KEYS);
		chord.add(key);
		addModifier(chord, event.modifiers(), InputConstants.MOD_CONTROL, "control");
		addModifier(chord, event.modifiers(), InputConstants.MOD_SHIFT, "shift");
		addModifier(chord, event.modifiers(), InputConstants.MOD_ALT, "alt");
		addModifier(chord, event.modifiers(), InputConstants.MOD_SUPER, "win");
		if (!pressed) {
			HELD_KEYS.remove(key);
		}
		List<String> bindings = new ArrayList<>();
		for (KeyMapping mapping : client.options.keyMappings) {
			if (key.equals(KeyMappingHelper.getBoundKeyOf(mapping))) {
				bindings.add(mapping.getName());
			}
		}
		HISTORY.addFirst(new Entry(pressed, key.getName(), chord.stream().map(InputConstants.Key::getName).toList(), bindings));
		if (HISTORY.size() > HISTORY_SIZE) {
			HISTORY.removeLast();
		}
	}

	private static void addModifier(Set<InputConstants.Key> chord, int flags, int flag, String modifier) {
		if ((flags & flag) == 0) {
			return;
		}
		InputConstants.Key left = InputConstants.getKey("key.keyboard.left." + modifier);
		InputConstants.Key right = InputConstants.getKey("key.keyboard.right." + modifier);
		if (!chord.contains(left) && !chord.contains(right)) {
			chord.add(left);
		}
	}

	private static boolean validScene(Minecraft client) {
		if (!client.isWindowActive() || client.gui.overlay() != null) {
			return false;
		}
		Screen screen = client.gui.screen();
		return screen instanceof KeyDebugScreen || (screen == null && client.level != null && client.player != null);
	}

	static List<Entry> entries() {
		return List.copyOf(HISTORY);
	}

	record Entry(boolean pressed, String key, List<String> chord, List<String> bindings) {
	}
}
