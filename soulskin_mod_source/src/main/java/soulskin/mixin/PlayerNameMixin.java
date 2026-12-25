package soulskin.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import soulskin.Disguises;

/** Chat and death messages use their name too. */
@Mixin(Player.class)
public abstract class PlayerNameMixin {
    @Inject(method = "getDisplayName", at = @At("HEAD"), cancellable = true)
    private void soulskin$name(CallbackInfoReturnable<Component> cir) {
        GameProfile fake = Disguises.ACTIVE.get(((Player) (Object) this).getUUID());
        if (fake != null) cir.setReturnValue(Component.literal(fake.name()));
    }
}
