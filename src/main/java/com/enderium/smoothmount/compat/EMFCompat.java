package com.enderium.smoothmount.compat;

import com.enderium.smoothmount.client.model.animation.entity.PlayerAnimationState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import traben.entity_model_features.EMFAnimationApi;
import traben.entity_model_features.utils.EMFEntity;

import java.util.HashSet;

public class EMFCompat {

    private static final Logger log = LoggerFactory.getLogger(EMFCompat.class);

    private static final HashSet<EMFEntity> disabledEntities=new HashSet<>();

    private static boolean isEMFEnabled;

    public static void init() {

        try {
/*            EMFAnimationApi.registerAnimationHook(new EMFAnimationApi.EMFAnimationHook() {
                @Override
                public boolean onAnimationStart(AnimationContext context, boolean isCancelledByHook) {

                    context.animatingModelRoot();


                    return true;
//                    return !isCancelledByHook;
                }
            });*/

            EMFAnimationApi.registerPauseCondition(emfEntity -> {
                if (emfEntity.etf$isBlockEntity())return false;
                if (emfEntity instanceof PlayerAnimationState state)return !state.smoothMount$IsStopped();
                return false;
                //return disabledEntities.contains(emfEntity);
            });
            isEMFEnabled=true;

        } catch (Exception e) {
            log.error("EMF compat not load", e);
        }

    }


    public static void disableAnimation() {
        if (!isEMFEnabled)return;
        disabledEntities.add(EMFAnimationApi.getCurrentEntity());


    }

    public static void enableAnimation() {
        if (!isEMFEnabled)return;
        disabledEntities.remove(EMFAnimationApi.getCurrentEntity());

    }

}
