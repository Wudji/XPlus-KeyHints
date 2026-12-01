package top.wudji.xplus_keyhints.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ControlsScreen;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import org.lwjgl.glfw.GLFW;
import top.wudji.xplus_keyhints.client.debug.KeyDebugScreen;
import top.wudji.xplus_keyhints.client.debug.KeyListener;

public final class LegacyClient {
	private LegacyClient() {
	}

	public static void initialize() {
		ModLoadingContext.get().registerExtensionPoint(ExtensionPoint.CONFIGGUIFACTORY,
				() -> (minecraft, parent) -> new KeyDebugScreen(parent));
		MinecraftForge.EVENT_BUS.addListener(LegacyClient::addControlsButton);
		MinecraftForge.EVENT_BUS.addListener(LegacyClient::onGameplayKey);
		MinecraftForge.EVENT_BUS.addListener(LegacyClient::onScreenKeyPressed);
		MinecraftForge.EVENT_BUS.addListener(LegacyClient::onScreenKeyReleased);
		ClientTutorials.initialize();
	}

	private static void addControlsButton(GuiScreenEvent.InitGuiEvent.Post event) {
		if (!(event.getGui() instanceof ControlsScreen)) {
			return;
		}
		Button done = null;
		Button reset = null;
		for (Widget widget : event.getWidgetList()) {
			if (widget instanceof Button && widget.getMessage().equals(new TranslationTextComponent("gui.done"))) {
				done = (Button) widget;
			}
			if (widget instanceof Button && widget.getMessage().equals(new TranslationTextComponent("controls.resetAll"))) {
				reset = (Button) widget;
			}
		}
		if (done == null || reset == null) {
			return;
		}
		int center = event.getGui().width / 2;
		int width = Math.min(96, Math.max(44, (event.getGui().width - 24) / 3));
		int left = center - (3 * width + 16) / 2;
		reset.x = left;
		reset.setWidth(width);
		done.x = left + 2 * (width + 8);
		done.setWidth(width);
		event.addWidget(new KeyHintsButton(left + width + 8, done.y, width,
				new TranslationTextComponent("xplus_keyhints.tutorial"), "controls", false,
				button -> ClientTutorials.open(event.getGui(), false)));
	}

	private static void onGameplayKey(InputEvent.KeyInputEvent event) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.screen == null) {
			KeyListener.observe(minecraft, event.getAction(), event.getKey(), event.getScanCode(), event.getModifiers());
		}
	}

	private static void onScreenKeyPressed(GuiScreenEvent.KeyboardKeyPressedEvent.Pre event) {
		KeyListener.observe(Minecraft.getInstance(), GLFW.GLFW_PRESS, event.getKeyCode(), event.getScanCode(), event.getModifiers());
	}

	private static void onScreenKeyReleased(GuiScreenEvent.KeyboardKeyReleasedEvent.Pre event) {
		KeyListener.observe(Minecraft.getInstance(), GLFW.GLFW_RELEASE, event.getKeyCode(), event.getScanCode(), event.getModifiers());
	}
}
