package top.wudji.xplus_keyhints.client.hotkey;

import fi.dy.masa.malilib.event.InputEventHandler;
import fi.dy.masa.malilib.hotkeys.IHotkey;
import fi.dy.masa.malilib.hotkeys.KeybindCategory;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.client.settings.KeyModifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

final class MaLiLibBindings {
	private MaLiLibBindings() {
	}

	static void addTo(Map<String, RegisteredBindings.Binding> bindings) {
		for (KeybindCategory category : InputEventHandler.getKeybindManager().getKeybindCategories()) {
			String prefix = "malilib:" + category.getModName() + "/";
			for (IHotkey hotkey : category.getHotkeys()) {
				bindings.putIfAbsent(prefix + hotkey.getName(), new RegisteredBindings.Binding(
						new TextComponentString(hotkey.getConfigGuiDisplayName()), readKeys(hotkey.getKeybind().getKeys()), KeyModifier.NONE));
			}
		}
	}

	private static List<LegacyKeys.Key> readKeys(List<Integer> codes) {
		List<LegacyKeys.Key> keys = new ArrayList<>(codes.size());
		for (int code : codes) {
			LegacyKeys.Key key = LegacyKeys.byCode(code);
			if (key == LegacyKeys.UNKNOWN) {
				return Collections.emptyList();
			}
			keys.add(key);
		}
		return keys;
	}
}
