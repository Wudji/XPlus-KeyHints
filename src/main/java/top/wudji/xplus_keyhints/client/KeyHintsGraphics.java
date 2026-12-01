package top.wudji.xplus_keyhints.client;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

public final class KeyHintsGraphics extends GuiComponent {
	private final PoseStack pose;

	public KeyHintsGraphics(PoseStack pose) {
		this.pose = pose;
	}

	public PoseStack pose() {
		return this.pose;
	}

	public void fill(int left, int top, int right, int bottom, int color) {
		fill(this.pose, left, top, right, bottom, color);
	}

	public void fillGradient(int left, int top, int right, int bottom, int first, int second) {
		this.fillGradient(this.pose, left, top, right, bottom, first, second);
	}

	public void drawCenteredString(Font font, Component text, int middle, int y, int color) {
		drawCenteredString(this.pose, font, text, middle, y, color);
	}

	public void drawString(Font font, Component text, int x, int y, int color, boolean shadow) {
		this.drawString(font, text.getVisualOrderText(), x, y, color, shadow);
	}

	public void drawString(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
		if (shadow) {
			font.drawShadow(this.pose, text, x, y, color);
		} else {
			font.draw(this.pose, text, x, y, color);
		}
	}

	public void drawString(Font font, String text, int x, int y, int color, boolean shadow) {
		if (shadow) {
			font.drawShadow(this.pose, text, x, y, color);
		} else {
			font.draw(this.pose, text, x, y, color);
		}
	}

	public void blit(ResourceLocation texture, int x, int y, int width, int height, float u, float v,
					 int regionWidth, int regionHeight, int textureWidth, int textureHeight) {
		RenderSystem.setShaderTexture(0, texture);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		blit(this.pose, x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight);
		RenderSystem.disableBlend();
	}

	public void enableScissor(int left, int top, int right, int bottom) {
		Window window = Minecraft.getInstance().getWindow();
		double scale = window.getGuiScale();
		int x = (int) (left * scale);
		int y = window.getHeight() - (int) (bottom * scale);
		RenderSystem.enableScissor(x, y, Math.max(0, (int) ((right - left) * scale)),
				Math.max(0, (int) ((bottom - top) * scale)));
	}

	public void disableScissor() {
		RenderSystem.disableScissor();
	}
}
