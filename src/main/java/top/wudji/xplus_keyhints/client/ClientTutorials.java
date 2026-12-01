package top.wudji.xplus_keyhints.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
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
		MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggedInEvent event) -> pending = true);
		MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggedOutEvent event) -> {
			pending = false;
			KeyListener.clearHeldKeys();
		});
		MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
			if (event.phase == TickEvent.Phase.END) {
				tick(Minecraft.getInstance());
			}
		});
	}

	private static void tick(Minecraft client) {
		KeyListener.tick(client);
		if (!pending || client.player == null || client.level == null
				|| client.screen != null || client.getOverlay() != null) {
			return;
		}
		pending = false;
		TutorialConfig config = TutorialConfig.load();
		if (isDeveloper(client, config) || !seenPlayers.contains(client.player.getUUID())) {
			show(client, null, config, false);
		}
	}

	public static void open(Screen parent, boolean preview) {
		Minecraft client = Minecraft.getInstance();
		if (!preview && client.player != null) {
			pending = false;
		}
		show(client, parent, TutorialConfig.load(), preview);
	}

	private static void show(Minecraft client, Screen parent, TutorialConfig config, boolean preview) {
		UUID playerId = client.player == null ? null : client.player.getUUID();
		Consumer<Boolean> close = completed -> {
			if (completed && !preview && playerId != null && !isDeveloper(client, config)) {
				seenPlayers.mark(playerId);
			}
			client.setScreen(parent);
		};
		client.setScreen(new TutorialScreen(TutorialPages.resolve(client, config), close));
	}

	private static boolean isDeveloper(Minecraft client, TutorialConfig config) {
		return client.player != null && !config.developerId().isEmpty()
				&& config.developerId().equalsIgnoreCase(client.player.getGameProfile().getName());
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(XPlusKeyHints.MOD_ID, path);
	}
}
