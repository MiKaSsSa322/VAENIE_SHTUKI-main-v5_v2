package com.frontiermilitary.prone;

import com.frontiermilitary.FrontierMilitary;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Положение «лёжа»: принудительная поза SWIMMING на суше (ванильная анимация ползка, хитбокс 0.6 блока —
 * можно проползать под блоками). Включается клавишей C на клиенте и синхронно на сервере (PronePacket).
 */
@Mod.EventBusSubscriber(modid = FrontierMilitary.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ProneHandler {
    private ProneHandler() {}

    public static boolean isProne(Player player) {
        return player.getForcedPose() == Pose.SWIMMING;
    }

    public static boolean canProne(Player player) {
        return player.isAlive() && !player.isPassenger() && !player.isFallFlying() && !player.isSleeping()
                && !player.getAbilities().flying && !player.isInWater() && !player.isSpectator();
    }

    public static void set(Player player, boolean prone) {
        if (prone) {
            if (!canProne(player)) {
                return;
            }
            player.setForcedPose(Pose.SWIMMING);
            player.setSprinting(false);
        } else if (isProne(player)) {
            player.setForcedPose(null);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Player player = event.player;
        if (isProne(player)) {
            if (!canProne(player)) {
                player.setForcedPose(null);
            } else if (player.isSprinting()) {
                player.setSprinting(false);
            }
        }
    }
}
