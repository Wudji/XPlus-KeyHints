package top.wudji.xplus_keyhints.client.tutorial;

import java.util.Arrays;
import net.minecraft.client.renderer.texture.NativeImage;
import net.minecraft.client.Minecraft;
import top.wudji.xplus_keyhints.client.KeyHintsGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.resources.IResourceManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import top.wudji.xplus_keyhints.client.ClientTutorials;
import top.wudji.xplus_keyhints.client.TutorialConfig;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

final class PreviewMedia {
	private static final Logger LOGGER = LogManager.getLogger("xplus_keyhints/media");
	private static final ResourceLocation TEXTURE_ID = ClientTutorials.id("dynamic/tutorial_preview");
	private static final long MAX_FRAME_PIXELS = 4_194_304;
	private static final long MAX_DECODED_PIXELS = 24_000_000;
	private static final Path MEDIA_DIRECTORY = TutorialConfig.DIRECTORY.resolve("media").toAbsolutePath().normalize();

	private final Minecraft client;
	private final LinkedHashMap<String, CompletableFuture<Decoded>> cache = new LinkedHashMap<>(4, 0.75f, true);
	private String selection;
	private CompletableFuture<Decoded> pending;
	private Decoded displayed;
	private long startedAt;
	private int shownFrame = -1;
	private DynamicTexture texture;

	PreviewMedia(Minecraft client) {
		this.client = client;
	}

	boolean update(String resource, long now) {
		if (!Objects.equals(this.selection, resource)) {
			this.selection = resource;
			this.pending = resource == null ? null : this.cache.computeIfAbsent(resource, path -> {
				IResourceManager resources = this.client.getResourceManager();
				return CompletableFuture.supplyAsync(() -> decode(resources, path));
			});
			if (this.cache.size() > 3) {
				this.cache.remove(this.cache.keySet().iterator().next());
			}
		}
		Decoded ready = this.pending == null ? null : this.pending.getNow(null);
		if (ready != null && ready != this.displayed) {
			this.displayed = ready;
			this.startedAt = now;
			this.shownFrame = -1;
		}
		if (this.displayed != null) {
			this.updateTexture(now);
		}
		return ready != null;
	}

	void draw(KeyHintsGraphics graphics, int left, int top, int right, int bottom) {
		if (this.texture == null) {
			return;
		}
		float scale = Math.min((right - left) / (float) this.displayed.width, (bottom - top) / (float) this.displayed.height);
		if (scale <= 0) {
			return;
		}
		int width = Math.max(1, Math.round(this.displayed.width * scale));
		int height = Math.max(1, Math.round(this.displayed.height * scale));
		int x = (left + right - width) / 2;
		int y = (top + bottom - height) / 2;
		graphics.blit(TEXTURE_ID, x, y, width, height, 0, 0,
				this.displayed.width, this.displayed.height, this.displayed.width, this.displayed.height);
	}

	void close() {
		if (this.texture != null) {
			this.client.getTextureManager().release(TEXTURE_ID);
			this.texture = null;
		}
		this.cache.clear();
		this.selection = null;
		this.pending = null;
		this.displayed = null;
	}

	private void updateTexture(long now) {
		int index = 0;
		if (this.displayed.frames.size() > 1) {
			long elapsed = (now - this.startedAt) % this.displayed.duration;
			while (elapsed >= this.displayed.frames.get(index).delay) {
				elapsed -= this.displayed.frames.get(index++).delay;
			}
		}
		if (this.shownFrame == index) {
			return;
		}
		this.shownFrame = index;
		int width = this.displayed.width;
		int height = this.displayed.height;
		if (this.texture != null && (this.texture.getPixels().getWidth() != width
				|| this.texture.getPixels().getHeight() != height)) {
			this.client.getTextureManager().release(TEXTURE_ID);
			this.texture = null;
		}
		int[] frame = this.displayed.frames.get(index).argb;
		NativeImage pixels = this.texture == null ? new NativeImage(width, height, false) : this.texture.getPixels();
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				int argb = frame[y * width + x];
				int abgr = (argb & 0xff00ff00) | ((argb >>> 16) & 0xff) | ((argb & 0xff) << 16);
				pixels.setPixelRGBA(x, y, abgr);
			}
		}
		if (this.texture == null) {
			this.texture = new DynamicTexture(pixels);
			this.client.getTextureManager().register(TEXTURE_ID, this.texture);
		} else {
			this.texture.upload();
		}
	}

	private static Decoded decode(IResourceManager resources, String path) {
		try (InputStream input = open(resources, path);
			 MemoryCacheImageInputStream image = new MemoryCacheImageInputStream(input)) {
			Iterator<ImageReader> readers = ImageIO.getImageReaders(image);
			if (!readers.hasNext()) {
				throw new IOException("Unsupported image format");
			}
			ImageReader reader = readers.next();
			try {
				reader.setInput(image);
				if (reader.getFormatName().equalsIgnoreCase("gif")) {
					return readGif(reader);
				}
				int width = reader.getWidth(0);
				int height = reader.getHeight(0);
				checkSize(width, height, 1);
				return new Decoded(width, height, Arrays.asList(snapshot(reader.read(0), 1)), 1);
			} finally {
				reader.dispose();
			}
		} catch (IOException | IllegalArgumentException e) {
			LOGGER.warn("Could not load tutorial preview {}", path, e);
			return null;
		}
	}

	private static InputStream open(IResourceManager resources, String path) throws IOException {
		if (path.contains(":")) {
			ResourceLocation id = ResourceLocation.tryParse(path);
			if (id == null) {
				throw new IOException("Invalid resource ID " + path);
			}
			return resources.getResource(id).getInputStream();
		}
		Path file = MEDIA_DIRECTORY.resolve(path).normalize();
		if (!file.startsWith(MEDIA_DIRECTORY)) {
			throw new IOException("Preview paths must stay within the media directory");
		}
		return Files.newInputStream(file);
	}

	private static Decoded readGif(ImageReader reader) throws IOException {
		Node screen = child(reader.getStreamMetadata().getAsTree("javax_imageio_gif_stream_1.0"), "LogicalScreenDescriptor");
		int width = number(screen, "logicalScreenWidth");
		int height = number(screen, "logicalScreenHeight");
		int count = reader.getNumImages(true);
		checkSize(width, height, count);
		List<Frame> frames = new ArrayList<>(count);
		BufferedImage canvas = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		int duration = 0;
		for (int index = 0; index < count; index++) {
			Node metadata = reader.getImageMetadata(index).getAsTree("javax_imageio_gif_image_1.0");
			Node descriptor = child(metadata, "ImageDescriptor");
			Node control = child(metadata, "GraphicControlExtension");
			int x = number(descriptor, "imageLeftPosition");
			int y = number(descriptor, "imageTopPosition");
			int frameWidth = reader.getWidth(index);
			int frameHeight = reader.getHeight(index);
			checkSize(frameWidth, frameHeight, 1);
			if (x < 0 || y < 0 || x + frameWidth > width || y + frameHeight > height) {
				throw new IOException("GIF frame lies outside the canvas");
			}
			String disposal = attribute(control, "disposalMethod", "none");
			int[] prior = disposal.equals("restoreToPrevious")
					? canvas.getRGB(0, 0, width, height, null, 0, width) : null;
			Graphics2D graphics = canvas.createGraphics();
			try {
				graphics.drawImage(reader.read(index), x, y, null);
				int delay = Math.max(20, number(control, "delayTime") * 10);
				frames.add(snapshot(canvas, delay));
				duration += delay;
				if (disposal.equals("restoreToBackgroundColor")) {
					graphics.setComposite(AlphaComposite.Clear);
					graphics.fillRect(x, y, frameWidth, frameHeight);
				}
			} finally {
				graphics.dispose();
			}
			if (prior != null) {
				canvas.setRGB(0, 0, width, height, prior, 0, width);
			}
		}
		return new Decoded(width, height, frames, duration);
	}

	private static void checkSize(int width, int height, int frames) throws IOException {
		long pixels = (long) width * height;
		if (width < 1 || height < 1 || frames < 1 || frames > 600 || pixels > MAX_FRAME_PIXELS
				|| pixels * frames > MAX_DECODED_PIXELS) {
			throw new IOException("Preview dimensions or frame count exceed the decoded image budget");
		}
	}

	private static Frame snapshot(BufferedImage image, int delay) {
		int width = image.getWidth();
		int height = image.getHeight();
		return new Frame(image.getRGB(0, 0, width, height, null, 0, width), delay);
	}

	private static Node child(Node parent, String name) {
		for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
			if (node.getNodeName().equals(name)) {
				return node;
			}
		}
		return null;
	}

	private static int number(Node node, String name) {
		return Integer.parseInt(attribute(node, name, "0"));
	}

	private static String attribute(Node node, String name, String fallback) {
		if (node == null) {
			return fallback;
		}
		NamedNodeMap attributes = node.getAttributes();
		Node value = attributes.getNamedItem(name);
		return value == null ? fallback : value.getNodeValue();
	}

	private static final class Frame {
		private final int[] argb;
		private final int delay;

		private Frame(int[] argb, int delay) {
			this.argb = argb;
			this.delay = delay;
		}
	}

	private static final class Decoded {
		private final int width;
		private final int height;
		private final List<Frame> frames;
		private final int duration;

		private Decoded(int width, int height, List<Frame> frames, int duration) {
			this.width = width;
			this.height = height;
			this.frames = frames;
			this.duration = duration;
		}

		public int height() {
			return this.height;
		}
	}
}
