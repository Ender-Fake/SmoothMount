package com.enderium.smoothmount.client;

//? if fabric {
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class SmoothMountClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SmoothMountClient common = SmoothMountClient.instance();

        common.init();

        ClientTickEvents.END_CLIENT_TICK.register(common::onEndTick);
        ClientTickEvents.START_CLIENT_TICK.register(common::onStartTick);
    }
}
//?}
