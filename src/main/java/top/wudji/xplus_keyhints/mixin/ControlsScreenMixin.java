package top.wudji.xplus_keyhints.mixin;

import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.OptionsSubScreen;
import net.minecraft.client.gui.screens.controls.ControlsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.wudji.xplus_keyhints.client.ClientTutorials;
import top.wudji.xplus_keyhints.client.KeyHintsButton;

@Mixin(ControlsScreen.class)
public abstract class ControlsScreenMixin extends OptionsSubScreen {
	protected ControlsScreenMixin(Screen parent, Options options, Component title) {
		super(parent, options, title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void xplus_keyhints$addTutorialButton(CallbackInfo callback) {
		for (var child : this.children()) {
			if (child instanceof Button done && done.getMessage().equals(Component.translatable("gui.done"))) {
				int center = this.width / 2;
				done.setX(center + 4);
				done.setWidth(96);
				this.addRenderableWidget(new KeyHintsButton(center - 100, done.getY(), 96,
						Component.translatable("xplus_keyhints.tutorial"), "controls", false,
						button -> ClientTutorials.open(this, false)));
				return;
			}
		}
	}
}
