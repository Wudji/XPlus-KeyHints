package top.wudji.xplus_keyhints.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import top.wudji.xplus_keyhints.client.debug.KeyDebugScreen;
import top.wudji.xplus_keyhints.client.debug.KeyListener;

public final class LegacyClient {
	private LegacyClient() {
	}

	public static void initialize() {
		ClientTutorials.initialize();
		MinecraftForge.EVENT_BUS.register(new LegacyClient());
	}

	@SubscribeEvent
	public void tick(TickEvent.ClientTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			ClientTutorials.tick(Minecraft.getMinecraft());
		}
	}

	@SubscribeEvent
	public void joined(FMLNetworkEvent.ClientConnectedToServerEvent event) {
		Minecraft.getMinecraft().addScheduledTask(() -> ClientTutorials.connectionChanged(true));
	}

	@SubscribeEvent
	public void disconnected(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
		Minecraft.getMinecraft().addScheduledTask(() -> ClientTutorials.connectionChanged(false));
	}

	@SubscribeEvent
	public void addControlsButton(GuiScreenEvent.InitGuiEvent.Post event) {
		if (!(event.getGui() instanceof GuiControls)) {
			return;
		}
		int center = event.getGui().width / 2;
		GuiButton done = null;
		for (GuiButton button : event.getButtonList()) {
			if (button.id == 200) {
				done = button;
				button.x = center + 52;
				button.setWidth(96);
			} else if (button.id == 201) {
				button.x = center - 148;
				button.setWidth(96);
			}
		}
		if (done != null) {
			event.getButtonList().add(new KeyHintsButton(center - 48, done.y, 96,
					new TextComponentTranslation("xplus_keyhints.tutorial"), "controls", false,
					pressed -> ClientTutorials.open(event.getGui(), false)));
		}
	}

	@SubscribeEvent
	public void openControlsTutorial(GuiScreenEvent.ActionPerformedEvent.Pre event) {
		if (event.getGui() instanceof GuiControls && event.getButton() instanceof KeyHintsButton) {
			event.setCanceled(true);
			((KeyHintsButton) event.getButton()).press();
		}
	}

	@SubscribeEvent
	public void onGameplayKey(InputEvent.KeyInputEvent event) {
		Minecraft minecraft = Minecraft.getMinecraft();
		if (minecraft.currentScreen == null) {
			KeyListener.observe(minecraft);
		}
	}

	@SubscribeEvent
	public void onScreenKey(GuiScreenEvent.KeyboardInputEvent.Pre event) {
		if (event.getGui() instanceof KeyDebugScreen) {
			KeyListener.observe(Minecraft.getMinecraft());
		}
	}
}
