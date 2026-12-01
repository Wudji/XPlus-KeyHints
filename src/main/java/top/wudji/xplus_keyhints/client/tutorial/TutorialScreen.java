package top.wudji.xplus_keyhints.client.tutorial;

import java.util.stream.Collectors;
import java.util.Arrays;
import java.util.Collections;
import top.wudji.xplus_keyhints.client.hotkey.LegacyKeys;
import top.wudji.xplus_keyhints.client.KeyHintsGraphics;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import top.wudji.xplus_keyhints.client.KeyHintsScreen;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.math.MathHelper;
import top.wudji.xplus_keyhints.client.KeyHintsButton;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public final class TutorialScreen extends KeyHintsScreen {
	private static final int BACKGROUND = 0xff1c1d26;
	private static final int INK = 0xff322d2c;
	private static final int PAPER = 0xffe1d6bd;
	private static final int PAPER_FOCUS = 0xfff3e1b7;
	private static final int GAP = 6;
	private static final int CHIP_HEIGHT = 14;

	private final List<TutorialPages.Page> pages;
	private final Consumer<Boolean> close;
	private final long openedAt = millis();
	private final List<Card> cards = new ArrayList<>();
	private final Map<String, TutorialPages.Hint> hintsByKey = new LinkedHashMap<>();
	private final Map<String, TutorialPages.Hint> demosByKey = new LinkedHashMap<>();

	private PreviewMedia media;
	private int pageIndex;
	private long pageChangedAt = this.openedAt;
	private long lastDrawAt = this.openedAt;
	private long closingAt;
	private boolean completed;
	private int margin;
	private int cardTop;
	private int cardBottom;
	private int cardWidth;
	private int cardContentHeight;
	private int scroll;
	private float keyUnit;
	private float keyboardY;
	private boolean numpad;
	private TutorialPages.Hint activeHint;
	private KeyboardLayout.PlacedKey retainedKey;
	private long keepHintUntil;
	private float revealed;

	public TutorialScreen(List<TutorialPages.Page> pages, Consumer<Boolean> close) {
		this.pages = pages;
		this.close = close;
	}

	@Override
	protected void init() {
		if (this.media == null) {
			this.media = new PreviewMedia(this.mc);
		}
		this.initPage();
	}

	private void initPage() {
		this.clearWidgets();
		this.margin = Math.max(12, (this.width - 790) / 2);
		int bodyWidth = this.width - 2 * this.margin;
		boolean multiple = this.pages.size() > 1;
		ITextComponent exitLabel = new TextComponentTranslation(multiple ? "xplus_keyhints.skip" : "xplus_keyhints.finish");
		int exitWidth = this.fontRenderer.getStringWidth(exitLabel.getFormattedText()) + 24;
		this.addRenderableWidget(new KeyHintsButton(this.width - this.margin - exitWidth, 10, exitWidth,
				exitLabel, multiple ? "skip" : "finish", !multiple, button -> this.startClose(true)));

		if (multiple) {
			int y = this.height - 28;
			int center = this.width / 2;
			if (this.pageIndex > 0) {
				this.addRenderableWidget(new KeyHintsButton(center - 102, y, 96,
						new TextComponentTranslation("xplus_keyhints.previous"), "previous", false, button -> this.changePage(-1)));
			}
			boolean last = this.pageIndex == this.pages.size() - 1;
			this.addRenderableWidget(new KeyHintsButton(this.pageIndex == 0 ? center - 48 : center + 6, y, 96,
					new TextComponentTranslation(last ? "xplus_keyhints.finish" : "xplus_keyhints.next"),
					last ? "finish" : "next", true,
					button -> {
						if (last) {
							this.startClose(true);
						} else {
							this.changePage(1);
						}
					}));
		}

		this.hintsByKey.clear();
		this.demosByKey.clear();
		for (TutorialPages.Hint hint : this.page().hints()) {
			for (LegacyKeys.Key key : hint.keys()) {
				this.hintsByKey.putIfAbsent(key.getName(), hint);
				if (hint.preview() != null && !hint.preview().trim().isEmpty()) {
					this.demosByKey.putIfAbsent(key.getName(), hint);
				}
			}
		}
		this.numpad = this.hintsByKey.keySet().stream().anyMatch(id -> id.startsWith("key.keyboard.keypad.")
				|| id.equals("key.keyboard.num.lock"));
		float maxBoardHeight = Math.max(28, (this.height - 91) * 0.47f);
		this.keyUnit = Math.max(3, Math.min(23, Math.min((bodyWidth - 14) / KeyboardLayout.width(this.numpad),
				maxBoardHeight / KeyboardLayout.height())));
		float boardHeight = KeyboardLayout.height() * this.keyUnit;
		this.keyboardY = 43 + boardHeight / 2;
		this.cardTop = 51 + (int) Math.ceil(boardHeight);
		this.cardBottom = Math.max(this.cardTop + 1, this.height - (multiple ? 37 : 14));
		int columns = MathHelper.clamp(bodyWidth / 119, 1, 4);
		this.cardWidth = (bodyWidth - (columns - 1) * GAP) / columns;
		this.layoutCards(columns);
		this.scroll = MathHelper.clamp(this.scroll, 0, this.maxScroll());
	}

	private void layoutCards(int columns) {
		this.cards.clear();
		List<TutorialPages.Hint> hints = this.page().hints();
		int rowTop = 0;
		for (int first = 0; first < hints.size(); first += columns) {
			List<Card> row = new ArrayList<>(columns);
			int rowHeight = 0;
			for (int column = 0; column < columns && first + column < hints.size(); column++) {
				TutorialPages.Hint hint = hints.get(first + column);
				int textWidth = this.cardWidth - 18;
				List<Chip> chips = this.layoutChips(hint, textWidth, 6);
				Chip lastChip = chips.get(chips.size() - 1);
				int chipWidth = lastChip.x + lastChip.width;
				boolean inline = lastChip.y == 6 && chipWidth <= textWidth * 0.52f;
				int labelWidth = inline ? textWidth - chipWidth - 6 : textWidth;
				List<String> names = this.fontRenderer.listFormattedStringToWidth(hint.name().getFormattedText(), labelWidth);
				List<String> descriptions = hint.description().getUnformattedText().trim().isEmpty()
						? Collections.emptyList() : this.fontRenderer.listFormattedStringToWidth(hint.description().getFormattedText(), textWidth);
				int descriptionY = Math.max(inline ? 22 : 0, 10 + this.fontRenderer.FONT_HEIGHT * names.size());
				int descriptionEnd = descriptionY + descriptions.size() * this.fontRenderer.FONT_HEIGHT;
				int height = descriptionEnd + 6;
				int chipOffset = inline ? textWidth - chipWidth : 0;
				if (!inline) {
					chips = this.layoutChips(hint, textWidth, descriptionEnd + 3);
					height = chips.get(chips.size() - 1).y + CHIP_HEIGHT + 6;
				}
				int left = this.margin + column * (this.cardWidth + GAP);
				row.add(new Card(hint, left, rowTop, height, names, descriptions, descriptionY, chips, chipOffset));
				rowHeight = Math.max(rowHeight, height);
			}
			for (Card card : row) {
				this.cards.add(new Card(card.hint, card.left, card.top, rowHeight, card.names, card.descriptions,
						card.descriptionY, card.chips, card.chipOffset));
			}
			rowTop += rowHeight + GAP;
		}
		this.cardContentHeight = Math.max(0, rowTop - GAP);
	}

	private List<Chip> layoutChips(TutorialPages.Hint hint, int textWidth, int y) {
		List<String> labels = hint.keys().isEmpty() ? Arrays.asList("—")
				: hint.keys().stream().map(KeyboardLayout::label).collect(Collectors.toList());
		List<Chip> chips = new ArrayList<>();
		int x = 0;
		for (int index = 0; index < labels.size(); index++) {
			String label = labels.get(index);
			int width = Math.min(textWidth, Math.max(19, this.fontRenderer.getStringWidth(label) + 9));
			int plusWidth = index == 0 ? 0 : 10;
			if (x > 0 && x + plusWidth + width > textWidth) {
				x = 0;
				y += CHIP_HEIGHT + 2;
			}
			if (plusWidth > 0 && x + plusWidth + width <= textWidth) {
				chips.add(new Chip("+", x, y, plusWidth, true));
				x += plusWidth;
			}
			chips.add(new Chip(label, x, y, width, false));
			x += width;
		}
		return chips;
	}

	private void changePage(int direction) {
		if (this.closingAt != 0) {
			return;
		}
		this.pageIndex += direction;
		this.scroll = 0;
		this.activeHint = null;
		this.retainedKey = null;
		this.keepHintUntil = 0;
		this.revealed = 0;
		this.pageChangedAt = millis();
		this.initPage();
	}

	private void drawBackground(KeyHintsGraphics graphics) {
		graphics.fillGradient(0, 0, this.width, this.height, 0xff292830, 0xff161920);
		GlStateManager.disableAlpha();
		for (int x = 0; x < this.width; x += 16) {
			graphics.fill(x, 0, x + 1, this.height, 0x15d9c59f);
		}
		for (int y = 0; y < this.height; y += 16) {
			graphics.fill(0, y, this.width, y + 1, 0x15d9c59f);
		}
		GlStateManager.enableAlpha();
		graphics.fill(this.margin, 33, this.width - this.margin, 34, 0xff5c5350);
		graphics.fill(this.margin, 33, this.margin + 23, 34, 0xffd3ab67);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTick) {
		KeyHintsGraphics graphics = new KeyHintsGraphics();
		this.drawBackground(graphics);
		long now = millis();
		int areaWidth = this.width - 2 * this.margin;
		float keyboardWidth = KeyboardLayout.width(this.numpad);
		float available = (areaWidth * 0.63f - 12) / keyboardWidth;
		float reduced = Math.min(this.keyUnit, Math.max(3, available));
		float slide = this.revealed;
		List<KeyboardLayout.PlacedKey> keys = this.placedKeys(slide, reduced);
		Card hoveredCard = this.cardAt(mouseX, mouseY);
		this.updateHover(hoveredCard, mouseX, mouseY, keys, now);
		String preview = this.activeHint == null ? null : this.activeHint.preview();
		boolean ready = this.media.update(preview == null || preview.trim().isEmpty() ? null : preview, now);
		float step = (float) (1 - Math.exp(-Math.min(60, now - this.lastDrawAt) / 49.0));
		this.revealed = lerp(step, this.revealed, ready ? 1 : 0);
		if (!ready && this.revealed < 0.01f) {
			this.revealed = 0;
		}
		this.lastDrawAt = now;
		keys = this.placedKeys(this.revealed, reduced);

		this.drawTitle(graphics);
		this.drawKeyboard(graphics, keys, hoveredCard != null);
		this.drawPreview(graphics, areaWidth);
		this.drawCards(graphics);
		super.drawScreen(mouseX, mouseY, partialTick);

		float enter = MathHelper.clamp((now - this.openedAt) / 190.0f, 0, 1);
		float page = MathHelper.clamp((now - this.pageChangedAt) / 155.0f, 0, 1);
		float exit = this.closingAt == 0 ? 0 : MathHelper.clamp((now - this.closingAt) / 155.0f, 0, 1);
		if (page < 1 && this.pageChangedAt != this.openedAt) {
			graphics.fill(this.margin, 36, this.width - this.margin, this.cardBottom,
					((int) ((1 - page) * 170) << 24) | (BACKGROUND & 0xffffff));
		}
		int fade = (int) (Math.max(1 - enter, exit) * 255);
		if (fade > 0) {
			graphics.fill(0, 0, this.width, this.height, (fade << 24) | (BACKGROUND & 0xffffff));
		}
	}

	private List<KeyboardLayout.PlacedKey> placedKeys(float slide, float reduced) {
		float center = lerp(slide, this.width * 0.5f, this.margin + (this.width - 2 * this.margin) * 0.315f);
		return KeyboardLayout.place(center, this.keyboardY, lerp(slide, this.keyUnit, reduced), this.numpad);
	}

	private void updateHover(Card card, int mouseX, int mouseY, List<KeyboardLayout.PlacedKey> keys, long now) {
		if (card != null) {
			this.setHovered(card.hint, null, now);
			return;
		}
		// Keep the original hit area while the keyboard is moving under a stationary cursor.
		if (this.retainedKey != null && this.retainedKey.contains(mouseX, mouseY)) {
			this.keepHintUntil = now + 95;
			return;
		}
		for (KeyboardLayout.PlacedKey key : keys) {
			if (!key.contains(mouseX, mouseY)) {
				continue;
			}
			TutorialPages.Hint hint = this.demosByKey.getOrDefault(key.id(), this.hintsByKey.get(key.id()));
			if (hint != null) {
				this.setHovered(hint, key, now);
				return;
			}
		}
		if (now >= this.keepHintUntil) {
			this.activeHint = null;
			this.retainedKey = null;
		}
	}

	private void setHovered(TutorialPages.Hint hint, KeyboardLayout.PlacedKey key, long now) {
		this.activeHint = hint;
		this.retainedKey = key;
		this.keepHintUntil = now + 95;
	}

	private void drawTitle(KeyHintsGraphics graphics) {
		int maxWidth = Math.max(30, (this.width - 2 * this.margin - 125) * 2 / 3);
		String title = this.fontRenderer.trimStringToWidth(this.page().title().getUnformattedText(), maxWidth);
		graphics.pushPose();
		graphics.translate(this.margin + 2, 13, 0);
		graphics.scale(1.5f, 1.5f, 1);
		graphics.drawString(this.fontRenderer, title, 0, 0, 0xfff8e9c6, false);
		graphics.popPose();
	}

	private void drawKeyboard(KeyHintsGraphics graphics, List<KeyboardLayout.PlacedKey> keys, boolean cardHovered) {
		int left = keys.stream().mapToInt(KeyboardLayout.PlacedKey::left).min().orElseThrow(() -> new IllegalStateException("Keyboard layout has no keys")) - 4;
		int right = keys.stream().mapToInt(KeyboardLayout.PlacedKey::right).max().orElseThrow(() -> new IllegalStateException("Keyboard layout has no keys")) + 4;
		int top = keys.get(0).top() - 4;
		int bottom = keys.stream().mapToInt(KeyboardLayout.PlacedKey::bottom).max().orElseThrow(() -> new IllegalStateException("Keyboard layout has no keys")) + 4;
		graphics.fill(left + 2, top + 2, right + 2, bottom + 2, 0xff12131a);
		graphics.fill(left, top, right, bottom, 0xff34313a);
		graphics.fill(left + 1, top + 1, right - 1, bottom - 1, 0xff22232c);
		List<String> focused = this.activeHint == null ? Collections.emptyList()
				: this.activeHint.keys().stream().map(LegacyKeys.Key::getName).collect(Collectors.toList());
		for (KeyboardLayout.PlacedKey key : keys) {
			boolean keyFocused = focused.contains(key.id());
			KeycapRenderer.draw(graphics, this.fontRenderer, key.label(), key.left(), key.top(), key.right(), key.bottom(),
					this.hintsByKey.containsKey(key.id()), keyFocused, cardHovered && keyFocused);
		}
	}

	private void drawPreview(KeyHintsGraphics graphics, int areaWidth) {
		if (this.revealed < 0.08f) {
			return;
		}
		int right = this.width - this.margin;
		int fullWidth = Math.round(areaWidth * 0.33f);
		int left = right - fullWidth;
		int top = 39;
		int bottom = this.cardTop - 7;
		int clipped = right - Math.round(fullWidth * this.revealed);
		graphics.enableScissor(clipped, top, right, bottom);
		graphics.fill(left, top, right, bottom, 0xff645746);
		graphics.fill(left + 1, top + 1, right - 1, bottom - 1, 0xff171922);
		this.media.draw(graphics, left + 4, top + 4, right - 4, bottom - 4);
		graphics.disableScissor();
	}

	private void drawCards(KeyHintsGraphics graphics) {
		graphics.enableScissor(this.margin, this.cardTop, this.width - this.margin + 2, this.cardBottom);
		for (Card card : this.cards) {
			int top = this.cardTop + card.top - this.scroll;
			int bottom = top + card.height;
			if (top >= this.cardBottom || bottom <= this.cardTop) {
				continue;
			}
			int right = card.left + this.cardWidth;
			boolean highlighted = card.hint == this.activeHint;
			graphics.fill(card.left + 2, top + 2, right + 2, bottom + 2, 0xff15151b);
			graphics.fill(card.left, top, right, bottom, highlighted ? PAPER_FOCUS : PAPER);
			graphics.fill(card.left, top, right, top + 2, highlighted ? 0xffc08a39 : 0xffb6a68d);
			int y = top + 8;
			for (String name : card.names) {
				graphics.drawString(this.fontRenderer, name, card.left + 8, y, INK, false);
				y += this.fontRenderer.FONT_HEIGHT;
			}
			y = top + card.descriptionY;
			for (String description : card.descriptions) {
				graphics.drawString(this.fontRenderer, description, card.left + 8, y, 0xff544b43, false);
				y += this.fontRenderer.FONT_HEIGHT;
			}
			for (Chip chip : card.chips) {
				int x = card.left + 8 + card.chipOffset + chip.x;
				int chipTop = top + chip.y;
				if (chip.plus) {
					graphics.drawString(this.fontRenderer, "+", x + 2, chipTop + 3, INK, false);
				} else {
					KeycapRenderer.draw(graphics, this.fontRenderer, chip.label, x, chipTop, x + chip.width,
							chipTop + CHIP_HEIGHT, true, highlighted, false);
				}
			}
		}
		graphics.disableScissor();
		if (this.maxScroll() > 0) {
			int height = this.cardBottom - this.cardTop;
			int thumb = Math.max(7, height * height / this.cardContentHeight);
			int y = this.cardTop + (height - thumb) * this.scroll / this.maxScroll();
			int x = this.width - this.margin + 4;
			graphics.fill(x, this.cardTop, x + 1, this.cardBottom, 0xff5a5352);
			graphics.fill(x, y, x + 1, y + thumb, 0xffdbb779);
		}
	}

	private Card cardAt(int x, int y) {
		if (y < this.cardTop || y >= this.cardBottom) {
			return null;
		}
		int localY = y - this.cardTop + this.scroll;
		for (Card card : this.cards) {
			if (x >= card.left && x < card.left + this.cardWidth && localY >= card.top && localY < card.top + card.height) {
				return card;
			}
		}
		return null;
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollY) {
		if (y >= this.cardTop && y < this.cardBottom && this.maxScroll() > 0) {
			this.scroll = MathHelper.clamp(this.scroll - (int) Math.round(scrollY * 26), 0, this.maxScroll());
			return true;
		}
		return super.mouseScrolled(x, y, scrollY);
	}

	@Override
	public void onClose() {
		this.startClose(false);
	}

	private void startClose(boolean completed) {
		if (this.closingAt == 0) {
			this.completed = completed;
			this.closingAt = millis();
		}
	}

	@Override
	public void updateScreen() {
		if (this.closingAt != 0 && millis() - this.closingAt >= 155) {
			this.close.accept(this.completed);
		}
	}

	@Override
	public void onGuiClosed() {
		if (this.media != null) {
			this.media.close();
			this.media = null;
		}
	}

	private int maxScroll() {
		return Math.max(0, this.cardContentHeight - (this.cardBottom - this.cardTop));
	}

	private TutorialPages.Page page() {
		return this.pages.get(this.pageIndex);
	}

	private static float lerp(float amount, float start, float end) {
		return start + (end - start) * amount;
	}

	private static long millis() {
		return System.nanoTime() / 1_000_000L;
	}

	private static final class Card {
		private final TutorialPages.Hint hint;
		private final int left;
		private final int top;
		private final int height;
		private final List<String> names;
		private final List<String> descriptions;
		private final int descriptionY;
		private final List<Chip> chips;
		private final int chipOffset;

		private Card(TutorialPages.Hint hint, int left, int top, int height, List<String> names, List<String> descriptions, int descriptionY, List<Chip> chips, int chipOffset) {
			this.hint = hint;
			this.left = left;
			this.top = top;
			this.height = height;
			this.names = names;
			this.descriptions = descriptions;
			this.descriptionY = descriptionY;
			this.chips = chips;
			this.chipOffset = chipOffset;
		}

		public int left() {
			return this.left;
		}

		public int top() {
			return this.top;
		}

		public int height() {
			return this.height;
		}
	}

	private static final class Chip {
		private final String label;
		private final int x;
		private final int y;
		private final int width;
		private final boolean plus;

		private Chip(String label, int x, int y, int width, boolean plus) {
			this.label = label;
			this.x = x;
			this.y = y;
			this.width = width;
			this.plus = plus;
		}

		public String label() {
			return this.label;
		}
	}
}
