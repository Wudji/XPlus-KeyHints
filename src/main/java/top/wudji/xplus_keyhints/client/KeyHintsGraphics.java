package top.wudji.xplus_keyhints.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import org.lwjgl.opengl.GL11;

public final class KeyHintsGraphics extends Gui {
	public void fill(int left, int top, int right, int bottom, int color) {
		drawRect(left, top, right, bottom, color);
	}

	public void fillGradient(int left, int top, int right, int bottom, int first, int second) {
		this.drawGradientRect(left, top, right, bottom, first, second);
	}

	public void drawCenteredString(FontRenderer font, ITextComponent text, int middle, int y, int color) {
		drawCenteredString(font, text.getFormattedText(), middle, y, color);
	}

	public void drawString(FontRenderer font, String text, int x, int y, int color, boolean shadow) {
		font.drawString(text, x, y, color, shadow);
	}

	public void blit(ResourceLocation texture, int x, int y, int width, int height, float u, float v,
					 int regionWidth, int regionHeight, int textureWidth, int textureHeight) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		GlStateManager.color(1, 1, 1, 1);
		GlStateManager.enableBlend();
		GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
				GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
				GlStateManager.DestFactor.ZERO);
		drawScaledCustomSizeModalRect(x, y, u, v, regionWidth, regionHeight, width, height, textureWidth, textureHeight);
		GlStateManager.disableBlend();
	}

	public void enableScissor(int left, int top, int right, int bottom) {
		Minecraft client = Minecraft.getMinecraft();
		int scale = new ScaledResolution(client).getScaleFactor();
		GL11.glEnable(GL11.GL_SCISSOR_TEST);
		GL11.glScissor(left * scale, client.displayHeight - bottom * scale,
				Math.max(0, (right - left) * scale), Math.max(0, (bottom - top) * scale));
	}

	public void disableScissor() {
		GL11.glDisable(GL11.GL_SCISSOR_TEST);
	}

	public void pushPose() {
		GlStateManager.pushMatrix();
	}

	public void popPose() {
		GlStateManager.popMatrix();
	}

	public void translate(float x, float y, float z) {
		GlStateManager.translate(x, y, z);
	}

	public void scale(float x, float y, float z) {
		GlStateManager.scale(x, y, z);
	}
}
