package top.wudji.xplus_keyhints.client.debug;

import top.wudji.xplus_keyhints.client.hotkey.LegacyKeys;
import top.wudji.xplus_keyhints.client.KeyHintsGraphics;
import net.minecraft.client.gui.GuiScreen;
import top.wudji.xplus_keyhints.client.KeyHintsScreen;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.math.MathHelper;
import top.wudji.xplus_keyhints.client.ClientTutorials;
import top.wudji.xplus_keyhints.client.KeyHintsButton;

import java.util.List;

public final class KeyDebugScreen extends KeyHintsScreen {
	private static final int ROW_HEIGHT = 33;
	private static final int LIST_TOP = 68;

	private final GuiScreen parent;
	private int scroll;

	public KeyDebugScreen(GuiScreen parent) {
		this.parent = parent;
	}

	@Override
	protected void init() {
		int buttonWidth = Math.min(146, (this.width - 36) / 2);
		int middle = this.width / 2;
		this.addRenderableWidget(new KeyHintsButton(middle - buttonWidth - 4, 39, buttonWidth,
				new TextComponentTranslation("xplus_keyhints.debug.show"), "debug_show", true,
				button -> ClientTutorials.open(this, true)));
		this.addRenderableWidget(new KeyHintsButton(middle + 4, 39, buttonWidth, toggleLabel(),
				"debug_listen", false, button -> {
					KeyListener.toggle();
					button.setMessage(toggleLabel());
				}));
	}

	private static ITextComponent toggleLabel() {
		return new TextComponentTranslation(KeyListener.isListening() ? "xplus_keyhints.debug.stop" : "xplus_keyhints.debug.start");
	}

	@Override
	public void onClose() {
		this.mc.displayGuiScreen(this.parent);
	}

	@Override
	public void onGuiClosed() {
		KeyListener.clearHeldKeys();
	}

	private void drawBackground(KeyHintsGraphics graphics) {
		graphics.fillGradient(0, 0, this.width, this.height, 0xff1d2028, 0xff12151a);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTick) {
		KeyHintsGraphics graphics = new KeyHintsGraphics();
		this.drawBackground(graphics);
		graphics.drawCenteredString(this.fontRenderer, new TextComponentTranslation("xplus_keyhints.debug"), this.width / 2, 19, 0xfff2e5c9);
		List<KeyListener.Entry> entries = KeyListener.entries();
		this.scroll = MathHelper.clamp(this.scroll, 0, this.maxScroll(entries.size()));
		int left = this.listLeft();
		int right = this.width - left;
		int bottom = this.height - 14;
		if (bottom > LIST_TOP) {
			graphics.enableScissor(left, LIST_TOP, right, bottom);
			for (int index = 0; index < entries.size(); index++) {
				int top = LIST_TOP + index * ROW_HEIGHT - this.scroll;
				if (top > bottom || top + ROW_HEIGHT < LIST_TOP) {
					continue;
				}
				KeyListener.Entry entry = entries.get(index);
				boolean hovered = mouseX >= left && mouseX < right && mouseY >= Math.max(top, LIST_TOP)
						&& mouseY < Math.min(top + ROW_HEIGHT - 2, bottom);
				graphics.fill(left, top, right, top + ROW_HEIGHT - 2, hovered ? 0xff363b45 : 0xff252a34);
				String event = new TextComponentTranslation(entry.pressed() ? "xplus_keyhints.debug.press"
						: "xplus_keyhints.debug.release").getUnformattedText();
				String detail = String.join(" + ", entry.chord());
				if (!entry.bindings().isEmpty()) {
					detail += "   /   " + String.join(", ", entry.bindings());
				}
				int textWidth = right - left - 16;
				graphics.drawString(this.fontRenderer, this.fontRenderer.trimStringToWidth(event + "   " + entry.key(), textWidth),
						left + 8, top + 6, 0xfff3e0aa, false);
				graphics.drawString(this.fontRenderer, this.fontRenderer.trimStringToWidth(detail, textWidth),
						left + 8, top + 18, 0xffc5cbd8, false);
			}
			graphics.disableScissor();
		}
		super.drawScreen(mouseX, mouseY, partialTick);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollY) {
		if (y >= LIST_TOP && y < this.height - 14) {
			this.scroll = MathHelper.clamp(this.scroll - (int) Math.round(scrollY * ROW_HEIGHT), 0,
					this.maxScroll(KeyListener.entries().size()));
			return true;
		}
		return super.mouseScrolled(x, y, scrollY);
	}

	@Override
	protected void mouseClicked(int x, int y, int button) throws java.io.IOException {
		List<KeyListener.Entry> entries = KeyListener.entries();
		int left = this.listLeft();
		if (button == LegacyKeys.MOUSE_BUTTON_LEFT && x >= left && x < this.width - left
				&& y >= LIST_TOP && y < this.height - 14) {
			int row = ((int) y - LIST_TOP + this.scroll) / ROW_HEIGHT;
			if (row < entries.size()) {
				setClipboardString(String.join("+", entries.get(row).chord()));
				return;
			}
		}
		super.mouseClicked(x, y, button);
	}

	private int listLeft() {
		return Math.max(12, (this.width - 516) / 2);
	}

	private int maxScroll(int size) {
		return Math.max(0, size * ROW_HEIGHT - Math.max(0, this.height - 14 - LIST_TOP));
	}
}
