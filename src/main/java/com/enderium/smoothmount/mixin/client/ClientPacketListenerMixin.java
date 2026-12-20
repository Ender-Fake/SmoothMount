package com.enderium.smoothmount.mixin.client;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;

//? if <=1.21.1 {
/*import com.enderium.smoothmount.client.util.PredictRidingManager;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {



    @Inject(method = "handleMovePlayer", at = @At("HEAD"), cancellable = true)
    public void sendRidding(ClientboundPlayerPositionPacket packet, CallbackInfo ci){
        Set<RelativeMovement> arguments = packet.getRelativeArguments();
        if (arguments.contains(RelativeMovement.X) ||
                arguments.contains(RelativeMovement.Y) ||
                arguments.contains(RelativeMovement.Z)) return;
        PredictRidingManager.onTeleported(new Vec3(packet.getX(),packet.getY(),packet.getZ()));
    }


}
*///?} else {
@Mixin(Minecraft.class)
public class ClientPacketListenerMixin {}
//?}
