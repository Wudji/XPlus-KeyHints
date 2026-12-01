package top.wudji.xplus_keyhints.client.tutorial;

import com.google.common.collect.ImmutableList;
import top.wudji.xplus_keyhints.client.hotkey.LegacyKeys;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class KeyboardLayout {
	private static final String KEYBOARD = "key.keyboard.";
	private static final float BOARD_HEIGHT = 6.22f;
	private static final List<Key> MAIN = mainKeys();
	private static final List<Key> NUMPAD = numpadKeys();
	private static final Map<String, String> LABELS = Stream.concat(MAIN.stream(), NUMPAD.stream())
			.collect(Collectors.toMap(Key::id, Key::label));

	private KeyboardLayout() {
	}

	static float width(boolean numpad) {
		return numpad ? 22.8f : 18.32f;
	}

	static float height() {
		return BOARD_HEIGHT;
	}

	static List<PlacedKey> place(float centerX, float centerY, float unit, boolean numpad) {
		float left = centerX - width(numpad) * unit / 2;
		float top = centerY - BOARD_HEIGHT * unit / 2;
		List<PlacedKey> placed = new ArrayList<>(MAIN.size() + (numpad ? NUMPAD.size() : 0));
		placeKeys(placed, MAIN, left, top, unit);
		if (numpad) {
			placeKeys(placed, NUMPAD, left, top, unit);
		}
		return placed;
	}

	static String label(LegacyKeys.Key key) {
		String label = LABELS.get(key.getName());
		return label == null ? key.getDisplayName().getUnformattedText() : label;
	}

	private static void placeKeys(List<PlacedKey> placed, List<Key> keys, float left, float top, float unit) {
		int gap = Math.max(1, Math.round(unit / 9));
		for (Key key : keys) {
			int x = Math.round(left + key.x * unit);
			int y = Math.round(top + key.y * unit);
			int right = Math.round(left + (key.x + key.width) * unit) - gap;
			int bottom = Math.round(top + (key.y + key.height) * unit) - gap;
			placed.add(new PlacedKey(key.id, key.label, x, y, right, bottom));
		}
	}

	private static List<Key> mainKeys() {
		List<Key> keys = new ArrayList<>();
		row(keys, 0, 0, "escape:ESC:1.25");
		row(keys, 2.1f, 0, "f1 f2 f3 f4");
		row(keys, 6.44f, 0, "f5 f6 f7 f8");
		row(keys, 10.78f, 0, "f9 f10 f11 f12");
		row(keys, 0, 1.22f, "grave.accent:` 1 2 3 4 5 6 7 8 9 0 minus:- equal:= backspace:BS:2");
		row(keys, 0, 2.22f, "tab:TAB:1.5 q w e r t y u i o p left.bracket:[ right.bracket:] backslash:\\:1.5");
		row(keys, 0, 3.22f, "caps.lock:CAPS:1.75 a s d f g h j k l semicolon:; apostrophe:' enter:ENTER:2.25");
		row(keys, 0, 4.22f, "left.shift:SHIFT:2.25 z x c v b n m comma:, period:. slash:/ right.shift:SHIFT:2.75");
		row(keys, 0, 5.22f, "left.control:CTRL:1.25 left.win:WIN:1.25 left.alt:ALT:1.25"
				+ " space:SPACE:6.25 right.alt:ALT:1.25 right.win:WIN:1.25 menu:MENU:1.25 right.control:CTRL:1.25");
		row(keys, 15.32f, 0, "print.screen:PRT scroll.lock:SCR pause:PAU");
		row(keys, 15.32f, 1.22f, "insert:INS home:HM page.up:PU");
		row(keys, 15.32f, 2.22f, "delete:DEL end:END page.down:PD");
		row(keys, 16.32f, 4.22f, "up:↑");
		row(keys, 15.32f, 5.22f, "left:← down:↓ right:→");
		return ImmutableList.copyOf(keys);
	}

	private static List<Key> numpadKeys() {
		List<Key> keys = new ArrayList<>();
		row(keys, 18.8f, 1.22f, "num.lock:NUM keypad.divide:/ keypad.multiply:* keypad.subtract:-");
		row(keys, 18.8f, 2.22f, "keypad.7:7 keypad.8:8 keypad.9:9");
		row(keys, 18.8f, 3.22f, "keypad.4:4 keypad.5:5 keypad.6:6");
		row(keys, 18.8f, 4.22f, "keypad.1:1 keypad.2:2 keypad.3:3");
		row(keys, 18.8f, 5.22f, "keypad.0:0:2 keypad.period:.");
		keys.add(new Key(KEYBOARD + "keypad.add", "+", 21.8f, 2.22f, 1, 2));
		keys.add(new Key(KEYBOARD + "keypad.enter", "⏎", 21.8f, 4.22f, 1, 2));
		return ImmutableList.copyOf(keys);
	}

	private static void row(List<Key> keys, float x, float y, String row) {
		for (String token : row.split(" ")) {
			String[] parts = token.split(":");
			String key = parts[0];
			String label = parts.length > 1 ? parts[1] : key.toUpperCase(Locale.ROOT);
			float width = parts.length > 2 ? Float.parseFloat(parts[2]) : 1;
			keys.add(new Key(KEYBOARD + key, label, x, y, width, 1));
			x += width;
		}
	}

	private static final class Key {
		private final String id;
		private final String label;
		private final float x;
		private final float y;
		private final float width;
		private final float height;

		private Key(String id, String label, float x, float y, float width, float height) {
			this.id = id;
			this.label = label;
			this.x = x;
			this.y = y;
			this.width = width;
			this.height = height;
		}

		public String id() {
			return this.id;
		}

		public String label() {
			return this.label;
		}

		public float height() {
			return this.height;
		}
	}

	static final class PlacedKey {
		private final String id;
		private final String label;
		private final int left;
		private final int top;
		private final int right;
		private final int bottom;

		PlacedKey(String id, String label, int left, int top, int right, int bottom) {
			this.id = id;
			this.label = label;
			this.left = left;
			this.top = top;
			this.right = right;
			this.bottom = bottom;
		}

		public String id() {
			return this.id;
		}

		public String label() {
			return this.label;
		}

		public int left() {
			return this.left;
		}

		public int top() {
			return this.top;
		}

		public int right() {
			return this.right;
		}

		public int bottom() {
			return this.bottom;
		}
		boolean contains(int x, int y) {
			return x >= this.left && x < this.right && y >= this.top && y < this.bottom;
		}
	}
}
