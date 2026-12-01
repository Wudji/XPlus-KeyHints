package top.wudji.xplus_keyhints.client.tutorial;

import net.minecraft.client.gui.FontRenderer;
import top.wudji.xplus_keyhints.client.KeyHintsGraphics;
import net.minecraft.util.ResourceLocation;
import top.wudji.xplus_keyhints.client.ClientTutorials;

final class KeycapRenderer {
	private static final ResourceLocation NORMAL = ClientTutorials.id("textures/gui/keycap_normal.png");
	private static final ResourceLocation HIGHLIGHT = ClientTutorials.id("textures/gui/keycap_highlight.png");
	private static final ResourceLocation CARD_HOVER = ClientTutorials.id("textures/gui/keycap_card_hover.png");
	private static final int SIZE = 18;
	private static final int EDGE = 3;
	private static final int INK = 0xff30292a;

	private KeycapRenderer() {
	}

	static void draw(KeyHintsGraphics graphics, FontRenderer font, String text, int left, int top, int right, int bottom,
					 boolean highlight, boolean focused, boolean cardFocused) {
		int height = bottom - top;
		int width = right - left;
		if (width < 3 || height < 3) {
			return;
		}
		ResourceLocation texture = highlight ? HIGHLIGHT : NORMAL;
		if (cardFocused) {
			texture = CARD_HOVER;
		}
		int edge = Math.min((width - 1) / 2, Math.max(1, height / 6));
		graphics.blit(texture, left, top, edge, height, 0.0f, 0.0f, EDGE, SIZE, SIZE, SIZE);
		graphics.blit(texture, left + edge, top, width - 2 * edge, height,
				(float) EDGE, 0.0f, SIZE - 2 * EDGE, SIZE, SIZE, SIZE);
		graphics.blit(texture, right - edge, top, edge, height,
				(float) (SIZE - EDGE), 0.0f, EDGE, SIZE, SIZE, SIZE);
		if (focused && !cardFocused) {
			graphics.fill(left + edge, top + 1, right - edge, top + 2, 0xfffff7ce);
		}
		int centerX = left + width / 2;
		int centerY = top + Math.round(height * 0.43f);
		if (text.length() == 1 && drawArrow(graphics, text.charAt(0), centerX, centerY)) {
			return;
		}
		int labelWidth = font.width(text);
		float scale = Math.min(1, Math.min((width - 3.0f) / Math.max(1, labelWidth), (height - 2.0f) / 11));
		if (scale <= 0) {
			return;
		}
		graphics.pose().pushPose();
		graphics.pose().translate(centerX - labelWidth * scale / 2, centerY - font.lineHeight * scale / 2, 0);
		graphics.pose().scale(scale, scale, 1);
		graphics.drawString(font, text, 0, 0, INK, false);
		graphics.pose().popPose();
	}

	private static boolean drawArrow(KeyHintsGraphics graphics, char arrow, int x, int y) {
		switch (arrow) {
			case '←':
			case '→': {
				int direction = arrow == '←' ? -1 : 1;
				graphics.fill(x - 2, y, x + 3, y + 1, INK);
				graphics.fill(x + direction, y - 1, x + direction + 1, y + 2, INK);
				graphics.fill(x, y - 2, x + 1, y + 3, INK);
				return true;
			}
			case '↑':
			case '↓': {
				int direction = arrow == '↑' ? -1 : 1;
				graphics.fill(x, y - 2, x + 1, y + 3, INK);
				graphics.fill(x - 1, y + direction, x + 2, y + direction + 1, INK);
				graphics.fill(x - 2, y, x + 3, y + 1, INK);
				return true;
			}
			default: {
				return false;
			}
		}
	}
}
