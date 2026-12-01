package top.wudji.xplus_keyhints.client.tutorial;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import top.wudji.xplus_keyhints.client.ClientTutorials;

final class KeycapRenderer {
	private static final Identifier NORMAL = ClientTutorials.id("textures/gui/keycap_normal.png");
	private static final Identifier HIGHLIGHT = ClientTutorials.id("textures/gui/keycap_highlight.png");
	private static final Identifier CARD_HOVER = ClientTutorials.id("textures/gui/keycap_card_hover.png");
	private static final float EDGE = 3.0f / 18.0f;
	private static final int INK = 0xff30292a;

	private KeycapRenderer() {
	}

	static void draw(GuiGraphicsExtractor graphics, Font font, String text, int left, int top, int right, int bottom,
					 boolean highlight, boolean focused, boolean cardFocused) {
		int height = bottom - top;
		int width = right - left;
		if (width < 3 || height < 3) {
			return;
		}
		Identifier texture = highlight ? HIGHLIGHT : NORMAL;
		if (cardFocused) {
			texture = CARD_HOVER;
		}
		int edge = Math.min((width - 1) / 2, Math.max(1, height / 6));
		graphics.blit(texture, left, top, left + edge, bottom, 0, EDGE, 0, 1);
		graphics.blit(texture, left + edge, top, right - edge, bottom, EDGE, 1 - EDGE, 0, 1);
		graphics.blit(texture, right - edge, top, right, bottom, 1 - EDGE, 1, 0, 1);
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
		graphics.pose().pushMatrix();
		graphics.pose().translate(centerX - labelWidth * scale / 2, centerY - font.lineHeight * scale / 2);
		graphics.pose().scale(scale);
		graphics.text(font, text, 0, 0, INK, false);
		graphics.pose().popMatrix();
	}

	private static boolean drawArrow(GuiGraphicsExtractor graphics, char arrow, int x, int y) {
		switch (arrow) {
			case '←', '→' -> {
				int direction = arrow == '←' ? -1 : 1;
				graphics.fill(x - 2, y, x + 3, y + 1, INK);
				graphics.fill(x + direction, y - 1, x + direction + 1, y + 2, INK);
				graphics.fill(x, y - 2, x + 1, y + 3, INK);
			}
			case '↑', '↓' -> {
				int direction = arrow == '↑' ? -1 : 1;
				graphics.fill(x, y - 2, x + 1, y + 3, INK);
				graphics.fill(x - 1, y + direction, x + 2, y + direction + 1, INK);
				graphics.fill(x - 2, y, x + 3, y + 1, INK);
			}
			default -> {
				return false;
			}
		}
		return true;
	}
}
