package top.wudji.xplus_keyhints.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class KeyHintsButton extends Button {
	private final ResourceLocation normal;
	private final ResourceLocation highlighted;
	private final ResourceLocation disabled;
	private final boolean primary;

	public KeyHintsButton(int x, int y, int width, Component label, String sprite, boolean primary, OnPress onPress) {
		super(x, y, width, 20, label, onPress, DEFAULT_NARRATION);
		String path = "textures/gui/sprites/widget/" + sprite;
		this.normal = ClientTutorials.id(path + ".png");
		this.highlighted = ClientTutorials.id(path + "_highlighted.png");
		this.disabled = ClientTutorials.id(path + "_disabled.png");
		this.primary = primary;
	}

	@Override
	protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		ResourceLocation sprite = this.normal;
		int text = this.primary ? 0xff29232a : 0xfff1e3ca;
		if (!this.active) {
			sprite = this.disabled;
			text = 0xffa59e94;
		} else if (this.isHoveredOrFocused()) {
			sprite = this.highlighted;
		}
		int x = this.getX();
		int y = this.getY();
		int width = this.getWidth();
		graphics.blitNineSliced(sprite, x, y, width, this.getHeight(), 3, 24, 20, 0, 0);
		var font = Minecraft.getInstance().font;
		graphics.drawString(font, this.getMessage(), x + (width - font.width(this.getMessage())) / 2, y + 6, text, false);
	}
}
