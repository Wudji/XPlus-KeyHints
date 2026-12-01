package top.wudji.xplus_keyhints.client;

import net.minecraft.client.MainWindow;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.IReorderingProcessor;
import org.lwjgl.opengl.GL11;

public final class KeyHintsGraphics extends AbstractGui {
	private final MatrixStack pose;

	public KeyHintsGraphics(MatrixStack pose) {
		this.pose = pose;
	}

	public MatrixStack pose() {
		return this.pose;
	}

	public void fill(int left, int top, int right, int bottom, int color) {
		fill(this.pose, left, top, right, bottom, color);
	}

	public void fillGradient(int left, int top, int right, int bottom, int first, int second) {
		this.fillGradient(this.pose, left, top, right, bottom, first, second);
	}

	public void drawCenteredString(FontRenderer font, ITextComponent text, int middle, int y, int color) {
		drawCenteredString(this.pose, font, text, middle, y, color);
	}

	public void drawString(FontRenderer font, ITextComponent text, int x, int y, int color, boolean shadow) {
		this.drawString(font, text.getVisualOrderText(), x, y, color, shadow);
	}

	public void drawString(FontRenderer font, IReorderingProcessor text, int x, int y, int color, boolean shadow) {
		if (shadow) {
			font.drawShadow(this.pose, text, x, y, color);
		} else {
			font.draw(this.pose, text, x, y, color);
		}
	}

	public void drawString(FontRenderer font, String text, int x, int y, int color, boolean shadow) {
		if (shadow) {
			font.drawShadow(this.pose, text, x, y, color);
		} else {
			font.draw(this.pose, text, x, y, color);
		}
	}

	public void blit(ResourceLocation texture, int x, int y, int width, int height, float u, float v,
					 int regionWidth, int regionHeight, int textureWidth, int textureHeight) {
		Minecraft.getInstance().getTextureManager().bind(texture);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		blit(this.pose, x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight);
		RenderSystem.disableBlend();
	}

	public void enableScissor(int left, int top, int right, int bottom) {
		MainWindow window = Minecraft.getInstance().getWindow();
		double scale = window.getGuiScale();
		int x = (int) (left * scale);
		int y = window.getHeight() - (int) (bottom * scale);
		GL11.glEnable(GL11.GL_SCISSOR_TEST);
		GL11.glScissor(x, y, Math.max(0, (int) ((right - left) * scale)),
				Math.max(0, (int) ((bottom - top) * scale)));
	}

	public void disableScissor() {
		GL11.glDisable(GL11.GL_SCISSOR_TEST);
	}
}
