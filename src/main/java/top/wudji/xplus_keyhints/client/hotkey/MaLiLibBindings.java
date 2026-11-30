package top.wudji.xplus_keyhints.client.hotkey;

import com.mojang.blaze3d.platform.InputConstants;
import fi.dy.masa.malilib.event.InputEventHandler;
import fi.dy.masa.malilib.hotkeys.IHotkey;
import fi.dy.masa.malilib.hotkeys.KeybindCategory;
import fi.dy.masa.malilib.util.input.ScanCodes;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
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
						Component.literal(hotkey.getConfigGuiDisplayName()), readKeys(hotkey.getKeybind().getKeys())));
			}
		}
	}

	private static List<InputConstants.Key> readKeys(List<Integer> scanCodes) {
		List<InputConstants.Key> keys = new ArrayList<>(scanCodes.size());
		for (int scanCode : scanCodes) {
			if (ScanCodes.isKeyboard(scanCode)) {
				keys.add(InputConstants.Type.KEYBOARD.getOrCreate(scanCode));
			} else if (ScanCodes.isMouse(scanCode)) {
				keys.add(InputConstants.Type.MOUSE.getOrCreate(scanCode + ScanCodes.OFFSET_MOUSE));
			} else {
				return List.of();
			}
		}
		return List.copyOf(keys);
	}
}
