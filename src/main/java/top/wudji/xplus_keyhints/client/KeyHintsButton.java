package top.wudji.xplus_keyhints.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

import java.util.function.Consumer;

public final class KeyHintsButton extends GuiButton {
	private static final int TEXTURE_WIDTH = 24;
	private static final int TEXTURE_HEIGHT = 20;
	private static final int BORDER = 3;

	private final ResourceLocation normal;
	private final ResourceLocation highlighted;
	private final ResourceLocation disabled;
	private final boolean primary;
	private final Consumer<KeyHintsButton> action;

	public KeyHintsButton(int x, int y, int width, ITextComponent label, String sprite, boolean primary,
						  Consumer<KeyHintsButton> action) {
		super(10100, x, y, width, TEXTURE_HEIGHT, label.getFormattedText());
		String path = "textures/gui/sprites/widget/" + sprite;
		this.normal = ClientTutorials.id(path + ".png");
		this.highlighted = ClientTutorials.id(path + "_highlighted.png");
		this.disabled = ClientTutorials.id(path + "_disabled.png");
		this.primary = primary;
		this.action = action;
	}

	public void press() {
		this.action.accept(this);
	}

	public void setMessage(ITextComponent message) {
		this.displayString = message.getFormattedText();
	}

	@Override
	public void drawButton(Minecraft client, int mouseX, int mouseY, float partialTick) {
		if (!this.visible) {
			return;
		}
		this.hovered = mouseX >= this.x && mouseY >= this.y
				&& mouseX < this.x + this.width && mouseY < this.y + this.height;
		ResourceLocation sprite = this.normal;
		int text = this.primary ? 0xff29232a : 0xfff1e3ca;
		if (!this.enabled) {
			sprite = this.disabled;
			text = 0xffa59e94;
		} else if (this.hovered) {
			sprite = this.highlighted;
		}
		KeyHintsGraphics graphics = new KeyHintsGraphics();
		int edge = Math.min(this.width / 2, BORDER);
		graphics.blit(sprite, this.x, this.y, edge, this.height,
				0.0f, 0.0f, BORDER, TEXTURE_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
		graphics.blit(sprite, this.x + edge, this.y, this.width - 2 * edge, this.height,
				BORDER, 0.0f, TEXTURE_WIDTH - 2 * BORDER, TEXTURE_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
		graphics.blit(sprite, this.x + this.width - edge, this.y, edge, this.height,
				TEXTURE_WIDTH - BORDER, 0.0f, BORDER, TEXTURE_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
		FontRenderer font = client.fontRenderer;
		graphics.drawString(font, this.displayString, this.x + (this.width - font.getStringWidth(this.displayString)) / 2,
				this.y + 6, text, false);
	}
}
