package top.wudji.xplus_keyhints.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;

public abstract class KeyHintsScreen extends GuiScreen {
	@Override
	public final void initGui() {
		this.init();
	}

	protected abstract void init();

	protected abstract void onClose();

	protected final void addRenderableWidget(KeyHintsButton button) {
		this.buttonList.add(button);
	}

	protected final void clearWidgets() {
		this.buttonList.clear();
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button instanceof KeyHintsButton) {
			((KeyHintsButton) button).press();
		}
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) throws IOException {
		if (keyCode == Keyboard.KEY_ESCAPE) {
			this.onClose();
		} else {
			super.keyTyped(typedChar, keyCode);
		}
	}

	@Override
	public void handleMouseInput() throws IOException {
		int delta = Mouse.getEventDWheel();
		if (delta != 0) {
			ScaledResolution scale = new ScaledResolution(this.mc);
			int x = Mouse.getEventX() * scale.getScaledWidth() / this.mc.displayWidth;
			int y = scale.getScaledHeight() - Mouse.getEventY() * scale.getScaledHeight() / this.mc.displayHeight - 1;
			if (this.mouseScrolled(x, y, delta / 120.0)) {
				return;
			}
		}
		super.handleMouseInput();
	}

	public boolean mouseScrolled(double x, double y, double delta) {
		return false;
	}
}
