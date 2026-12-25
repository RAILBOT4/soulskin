package soulskin.mixin;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import soulskin.Disguises;

import java.util.function.BooleanSupplier;

@Mixin(MinecraftServer.class)
public abstract class ServerTickMixin {
    @Inject(method = "tickServer", at = @At("TAIL"))
    private void soulskin$tick(BooleanSupplier hasTime, CallbackInfo ci) {
        Disguises.tick((MinecraftServer) (Object) this);
    }
}
