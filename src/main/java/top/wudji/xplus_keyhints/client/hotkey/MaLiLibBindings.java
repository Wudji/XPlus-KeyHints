package top.wudji.xplus_keyhints.client.hotkey;

import fi.dy.masa.malilib.event.InputEventHandler;
import fi.dy.masa.malilib.hotkeys.IHotkey;
import fi.dy.masa.malilib.hotkeys.KeybindCategory;
import net.minecraft.client.util.InputMappings;
import net.minecraft.util.text.StringTextComponent;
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
						new StringTextComponent(hotkey.getConfigGuiDisplayName()), readKeys(hotkey.getKeybind().getKeys()), KeyModifier.NONE));
			}
		}
	}

	private static List<InputMappings.Input> readKeys(List<Integer> codes) {
		List<InputMappings.Input> keys = new ArrayList<>(codes.size());
		for (int code : codes) {
			if (code >= 0) {
				keys.add(InputMappings.Type.KEYSYM.getOrCreate(code));
			} else if (code >= -100 && code <= -93) {
				keys.add(InputMappings.Type.MOUSE.getOrCreate(code + 100));
			} else {
				return Collections.emptyList();
			}
		}
		return keys;
	}
}
