package vibe.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public class SkyMixin {
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void vibe$sky(Vec3 pos, float delta, CallbackInfoReturnable<Vec3> cir) {
        Vec3 c = cir.getReturnValue();
        cir.setReturnValue(new Vec3(Math.min(1, c.x * 1.3), c.y * 0.85, Math.min(1, c.z * 1.1)));
    }
}
