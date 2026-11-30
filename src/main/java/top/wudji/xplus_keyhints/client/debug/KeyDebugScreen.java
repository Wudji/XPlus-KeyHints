package top.wudji.xplus_keyhints.client.debug;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import top.wudji.xplus_keyhints.client.ClientTutorials;
import top.wudji.xplus_keyhints.client.KeyHintsButton;

import java.util.List;

public final class KeyDebugScreen extends Screen {
	private static final int ROW_HEIGHT = 33;
	private static final int LIST_TOP = 68;

	private final Screen parent;
	private int scroll;

	public KeyDebugScreen(Screen parent) {
		super(Component.translatable("xplus_keyhints.debug"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int buttonWidth = Math.min(146, (this.width - 36) / 2);
		int middle = this.width / 2;
		this.addRenderableWidget(new KeyHintsButton(middle - buttonWidth - 4, 39, buttonWidth,
				Component.translatable("xplus_keyhints.debug.show"), "debug_show", true,
				button -> ClientTutorials.open(this, true)));
		this.addRenderableWidget(new KeyHintsButton(middle + 4, 39, buttonWidth, toggleLabel(),
				"debug_listen", false, button -> {
					KeyListener.toggle();
					button.setMessage(toggleLabel());
				}));
	}

	private static Component toggleLabel() {
		return Component.translatable(KeyListener.isListening() ? "xplus_keyhints.debug.stop" : "xplus_keyhints.debug.start");
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}

	@Override
	public void removed() {
		KeyListener.clearHeldKeys();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		graphics.fillGradient(0, 0, this.width, this.height, 0xff1d2028, 0xff12151a);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		graphics.centeredText(this.font, this.title, this.width / 2, 19, 0xfff2e5c9);
		List<KeyListener.Entry> entries = KeyListener.entries();
		this.scroll = Mth.clamp(this.scroll, 0, this.maxScroll(entries.size()));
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
				String event = Component.translatable(entry.pressed() ? "xplus_keyhints.debug.press"
						: "xplus_keyhints.debug.release").getString();
				String detail = String.join(" + ", entry.chord());
				if (!entry.bindings().isEmpty()) {
					detail += "   /   " + String.join(", ", entry.bindings());
				}
				int textWidth = right - left - 16;
				graphics.text(this.font, this.font.plainSubstrByWidth(event + "   " + entry.key(), textWidth),
						left + 8, top + 6, 0xfff3e0aa, false);
				graphics.text(this.font, this.font.plainSubstrByWidth(detail, textWidth),
						left + 8, top + 18, 0xffc5cbd8, false);
			}
			graphics.disableScissor();
		}
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		if (y >= LIST_TOP && y < this.height - 14) {
			this.scroll = Mth.clamp(this.scroll - (int) Math.round(scrollY * ROW_HEIGHT), 0,
					this.maxScroll(KeyListener.entries().size()));
			return true;
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
		List<KeyListener.Entry> entries = KeyListener.entries();
		int left = this.listLeft();
		if (click.button() == InputConstants.MOUSE_BUTTON_LEFT && click.x() >= left && click.x() < this.width - left
				&& click.y() >= LIST_TOP && click.y() < this.height - 14) {
			int row = ((int) click.y() - LIST_TOP + this.scroll) / ROW_HEIGHT;
			if (row < entries.size()) {
				this.minecraft.keyboardHandler.setClipboard(String.join("+", entries.get(row).chord()));
				return true;
			}
		}
		return super.mouseClicked(click, doubleClick);
	}

	private int listLeft() {
		return Math.max(12, (this.width - 516) / 2);
	}

	private int maxScroll(int size) {
		return Math.max(0, size * ROW_HEIGHT - Math.max(0, this.height - 14 - LIST_TOP));
	}
}
