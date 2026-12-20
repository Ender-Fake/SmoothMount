package com.enderium.smoothmount.client;

import com.enderium.smoothmount.client.util.EntityUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public class SmoothMountClient {
    private static final SmoothMountClient instance = new SmoothMountClient();

    private Vec3 lastPlayerPos;
    private Vec3 lastPlayerPosStart;

    public void init() {

    }

    public void onStartTick(Minecraft client) {
        if (client.player == null) return;
        lastPlayerPosStart = client.player.position();

    }

    public void onEndTick(Minecraft client) {
        if (client.player == null) return;
        lastPlayerPos = EntityUtils.oldPosition(client.player);

    }


    public Vec3 lastPlayerPos() {
        return lastPlayerPos;
    }

    public Vec3 lastPlayerPosStart() {
        return lastPlayerPosStart;
    }

    public static SmoothMountClient instance() {
        return instance;
    }


}
