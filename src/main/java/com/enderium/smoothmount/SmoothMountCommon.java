package com.enderium.smoothmount;

import com.enderium.smoothmount.util.ModColors;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.enderium.smoothmount.util.ComponentUtils.withColor;

public class SmoothMountCommon {

    public static final String MODID = "smoothmount";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);
    public static final String VERSION = /*$ mod_version*/ "0.3.0-beta-1";
    public static final String MINECRAFT = /*$ minecraft*/ "26.3";

    public static final MutableComponent LABEL = withColor(Component.literal("[SmoothMount]"), ModColors.GREEN_MOD_COLOR);



    public static Identifier modId(String path){
        return MCCommon.id(MODID,path);
    }

}
