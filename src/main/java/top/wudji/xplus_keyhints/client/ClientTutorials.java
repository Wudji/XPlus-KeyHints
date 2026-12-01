package top.wudji.xplus_keyhints.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;
import top.wudji.xplus_keyhints.XPlusKeyHints;
import top.wudji.xplus_keyhints.client.debug.KeyListener;
import top.wudji.xplus_keyhints.client.tutorial.TutorialPages;
import top.wudji.xplus_keyhints.client.tutorial.TutorialScreen;

import java.util.UUID;
import java.util.function.Consumer;

public final class ClientTutorials {
	private static SeenPlayers seenPlayers;
	private static boolean pending;

	private ClientTutorials() {
	}

	public static void initialize() {
		TutorialConfig.installDefaults();
		seenPlayers = new SeenPlayers(TutorialConfig.DIRECTORY.resolve("seen_players.json"));
	}

	static void connectionChanged(boolean connected) {
		pending = connected;
		if (!connected) {
			KeyListener.clearHeldKeys();
		}
	}

	static void tick(Minecraft client) {
		KeyListener.tick(client);
		if (!pending || client.player == null || client.world == null
				|| client.currentScreen != null) {
			return;
		}
		pending = false;
		TutorialConfig config = TutorialConfig.load();
		if (isDeveloper(client, config) || !seenPlayers.contains(client.player.getUniqueID())) {
			show(client, null, config, false);
		}
	}

	public static void open(GuiScreen parent, boolean preview) {
		Minecraft client = Minecraft.getMinecraft();
		if (!preview && client.player != null) {
			pending = false;
		}
		show(client, parent, TutorialConfig.load(), preview);
	}

	private static void show(Minecraft client, GuiScreen parent, TutorialConfig config, boolean preview) {
		UUID playerId = client.player == null ? null : client.player.getUniqueID();
		Consumer<Boolean> close = completed -> {
			if (completed && !preview && playerId != null && !isDeveloper(client, config)) {
				seenPlayers.mark(playerId);
			}
			client.displayGuiScreen(parent);
		};
		client.displayGuiScreen(new TutorialScreen(TutorialPages.resolve(client, config), close));
	}

	private static boolean isDeveloper(Minecraft client, TutorialConfig config) {
		return client.player != null && !config.developerId().isEmpty()
				&& config.developerId().equalsIgnoreCase(client.player.getGameProfile().getName());
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(XPlusKeyHints.MOD_ID, path);
	}
}
