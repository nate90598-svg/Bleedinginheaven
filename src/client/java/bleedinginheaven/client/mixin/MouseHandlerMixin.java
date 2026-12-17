package bleedinginheaven.client.mixin;

import bleedinginheaven.client.BleedingInHeavenClient;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
	@Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
	private void bih$blockButtons(CallbackInfo ci) {
		if (BleedingInHeavenClient.isLocked()) ci.cancel();
	}

	@Inject(method = "onMove", at = @At("HEAD"), cancellable = true)
	private void bih$blockMove(CallbackInfo ci) {
		if (BleedingInHeavenClient.isLocked()) ci.cancel();
	}

	@Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
	private void bih$blockScroll(CallbackInfo ci) {
		if (BleedingInHeavenClient.isLocked()) ci.cancel();
	}
}
