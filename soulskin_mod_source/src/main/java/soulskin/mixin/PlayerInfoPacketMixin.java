package soulskin.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import soulskin.Disguises;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

@Mixin(ClientboundPlayerInfoUpdatePacket.class)
public abstract class PlayerInfoPacketMixin {
    @Shadow @Final @Mutable private List<ClientboundPlayerInfoUpdatePacket.Entry> entries;

    @Inject(method = "<init>(Ljava/util/EnumSet;Ljava/util/Collection;)V", at = @At("TAIL"))
    private void soulskin$disguise(EnumSet<ClientboundPlayerInfoUpdatePacket.Action> actions, Collection<ServerPlayer> players, CallbackInfo ci) {
        entries = entries.stream().map(e -> {
            GameProfile fake = Disguises.ACTIVE.get(e.profileId());
            if (fake == null) return e;
            // Same UUID (your data stays yours), their name and skin.
            GameProfile shown = new GameProfile(e.profileId(), fake.name(), fake.properties());
            return new ClientboundPlayerInfoUpdatePacket.Entry(e.profileId(), shown, e.listed(), e.latency(),
                    e.gameMode(), e.displayName(), e.showHat(), e.listOrder(), e.chatSession());
        }).toList();
    }
}
