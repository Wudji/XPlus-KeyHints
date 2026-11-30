package top.wudji.xplus_keyhints.mixin;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.wudji.xplus_keyhints.client.debug.KeyListener;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
	@Inject(method = "keyPress", at = @At("HEAD"))
	private void xplus_keyhints$observeKey(long window, int keyCode, int scanCode, int action, int modifiers, CallbackInfo callback) {
		KeyListener.observe(Minecraft.getInstance(), window, action, keyCode, scanCode, modifiers);
	}
}
