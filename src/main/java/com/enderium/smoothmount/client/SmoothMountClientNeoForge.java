package com.enderium.smoothmount.client;


//? if neoforge {
/*import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "smoothmount", dist = Dist.CLIENT)
public class SmoothMountClientNeoForge {


    public SmoothMountClientNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        SmoothMountClient common = SmoothMountClient.instance();

        common.init();

        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Pre.class, event -> {
            common.onStartTick(Minecraft.getInstance());
        });

        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> {
            common.onEndTick(Minecraft.getInstance());
        });

    }


}
*///?}
