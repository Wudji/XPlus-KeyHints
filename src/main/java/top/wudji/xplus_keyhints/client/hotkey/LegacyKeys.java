package top.wudji.xplus_keyhints.client.hotkey;

import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import org.lwjgl.input.Keyboard;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class LegacyKeys {
	public static final Key UNKNOWN = new Key(0, "key.keyboard.unknown");
	public static final int MOUSE_BUTTON_LEFT = 0;
	private static final String KEYBOARD = "key.keyboard.";
	private static final String MOUSE = "key.mouse.";
	private static final Map<Integer, Key> BY_CODE = new HashMap<>();
	private static final Map<String, Key> BY_NAME = new HashMap<>();

	static {
		register(UNKNOWN);
		for (int code = 1; code < Keyboard.KEYBOARD_SIZE; code++) {
			String name = Keyboard.getKeyName(code);
			if (name != null) {
				register(new Key(code, KEYBOARD + suffix(name)));
			}
		}
		register(new Key(-100, MOUSE + "left"));
		register(new Key(-99, MOUSE + "right"));
		register(new Key(-98, MOUSE + "middle"));
		for (int button = 4; button <= 16; button++) {
			register(new Key(button - 101, MOUSE + button));
		}
	}

	private LegacyKeys() {
	}

	public static Key byCode(int code) {
		return BY_CODE.getOrDefault(code, UNKNOWN);
	}

	public static Key getKey(String id) {
		Key key = BY_NAME.get(id);
		if (key != null) {
			return key;
		}
		if (id.startsWith("scancode.")) {
			return byCode(Integer.parseInt(id.substring("scancode.".length())));
		}
		throw new IllegalArgumentException("Unknown key " + id);
	}

	private static void register(Key key) {
		BY_CODE.put(key.code, key);
		BY_NAME.put(key.name, key);
	}

	private static String suffix(String name) {
		switch (name) {
			case "BACK": return "backspace";
			case "RETURN": return "enter";
			case "GRAVE": return "grave.accent";
			case "LBRACKET": return "left.bracket";
			case "RBRACKET": return "right.bracket";
			case "LCONTROL": return "left.control";
			case "RCONTROL": return "right.control";
			case "LSHIFT": return "left.shift";
			case "RSHIFT": return "right.shift";
			case "LMENU": return "left.alt";
			case "RMENU": return "right.alt";
			case "LMETA": return "left.win";
			case "RMETA": return "right.win";
			case "CAPITAL": return "caps.lock";
			case "SYSRQ": return "print.screen";
			case "SCROLL": return "scroll.lock";
			case "PRIOR": return "page.up";
			case "NEXT": return "page.down";
			case "NUMLOCK": return "num.lock";
			case "APPS": return "menu";
			case "EQUALS": return "equal";
			case "DIVIDE": return "keypad.divide";
			case "MULTIPLY": return "keypad.multiply";
			case "SUBTRACT": return "keypad.subtract";
			case "ADD": return "keypad.add";
			case "DECIMAL": return "keypad.period";
			case "NUMPADENTER": return "keypad.enter";
			case "NUMPADEQUALS": return "keypad.equal";
			default:
				return name.matches("NUMPAD[0-9]") ? "keypad." + name.charAt(6) : name.toLowerCase(Locale.ROOT);
		}
	}

	public static final class Key {
		private final int code;
		private final String name;

		private Key(int code, String name) {
			this.code = code;
			this.name = name;
		}

		public int code() {
			return this.code;
		}

		public String getName() {
			return this.name;
		}

		public ITextComponent getDisplayName() {
			return new TextComponentString(GameSettings.getKeyDisplayString(this.code));
		}
	}
}
