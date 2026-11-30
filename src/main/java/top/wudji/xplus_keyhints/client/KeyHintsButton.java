package top.wudji.xplus_keyhints.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class KeyHintsButton extends Button {
	private final Identifier normal;
	private final Identifier highlighted;
	private final Identifier disabled;
	private final boolean primary;

	public KeyHintsButton(int x, int y, int width, Component label, String sprite, boolean primary, OnPress onPress) {
		super(x, y, width, 20, label, onPress, DEFAULT_NARRATION);
		String path = "widget/" + sprite;
		this.normal = ClientTutorials.id(path);
		this.highlighted = ClientTutorials.id(path + "_highlighted");
		this.disabled = ClientTutorials.id(path + "_disabled");
		this.primary = primary;
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		Identifier sprite = this.normal;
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
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, this.getHeight());
		var font = Minecraft.getInstance().font;
		graphics.text(font, this.getMessage(), x + (width - font.width(this.getMessage())) / 2, y + 6, text, false);
	}
}
