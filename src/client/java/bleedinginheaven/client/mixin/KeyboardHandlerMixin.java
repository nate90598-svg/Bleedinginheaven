package bleedinginheaven.client.mixin;

import bleedinginheaven.client.BleedingInHeavenClient;
import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
	@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
	private void bih$blockKeys(CallbackInfo ci) {
		if (BleedingInHeavenClient.isLocked()) ci.cancel();
	}

	@Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
	private void bih$blockChars(CallbackInfo ci) {
		if (BleedingInHeavenClient.isLocked()) ci.cancel();
	}
}
