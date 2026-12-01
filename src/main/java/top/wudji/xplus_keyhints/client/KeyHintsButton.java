package top.wudji.xplus_keyhints.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class KeyHintsButton extends Button {
	private static final int TEXTURE_WIDTH = 24;
	private static final int TEXTURE_HEIGHT = 20;
	private static final int BORDER = 3;

	private final ResourceLocation normal;
	private final ResourceLocation highlighted;
	private final ResourceLocation disabled;
	private final boolean primary;

	public KeyHintsButton(int x, int y, int width, Component label, String sprite, boolean primary, OnPress onPress) {
		super(x, y, width, TEXTURE_HEIGHT, label, onPress);
		String path = "textures/gui/sprites/widget/" + sprite;
		this.normal = ClientTutorials.id(path + ".png");
		this.highlighted = ClientTutorials.id(path + "_highlighted.png");
		this.disabled = ClientTutorials.id(path + "_disabled.png");
		this.primary = primary;
	}

	@Override
	public void renderButton(PoseStack pose, int mouseX, int mouseY, float partialTick) {
		KeyHintsGraphics graphics = new KeyHintsGraphics(pose);
		ResourceLocation sprite = this.normal;
		int text = this.primary ? 0xff29232a : 0xfff1e3ca;
		if (!this.active) {
			sprite = this.disabled;
			text = 0xffa59e94;
		} else if (this.isHoveredOrFocused()) {
			sprite = this.highlighted;
		}
		int x = this.x;
		int y = this.y;
		int width = this.getWidth();
		int height = this.getHeight();
		int edge = Math.min(width / 2, BORDER);
		graphics.blit(sprite, x, y, edge, height,
				0.0f, 0.0f, BORDER, TEXTURE_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
		graphics.blit(sprite, x + edge, y, width - 2 * edge, height,
				(float) BORDER, 0.0f, TEXTURE_WIDTH - 2 * BORDER, TEXTURE_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
		graphics.blit(sprite, x + width - edge, y, edge, height,
				(float) (TEXTURE_WIDTH - BORDER), 0.0f, BORDER, TEXTURE_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
		var font = Minecraft.getInstance().font;
		graphics.drawString(font, this.getMessage(), x + (width - font.width(this.getMessage())) / 2, y + 6, text, false);
	}
}
