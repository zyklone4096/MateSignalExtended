package dev.zyklone.matesignalextended.fabric;

import dev.zyklone.matesignalextended.MateSignalExtended;
import dev.zyklone.matesignalextended.Message;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;

public final class MateSignalExtendedFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_WORLD_TICK.register(this::tick);
        ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register(this::changeWorld);
        EntitySleepEvents.START_SLEEPING.register(this::sleep);

        MateSignalExtended.startMessaging();
    }

    private void changeWorld(Minecraft client, ClientLevel world) {
        MateSignalExtended.reset();
    }

    private void tick(ClientLevel level) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null)
            return;

        MateSignalExtended.tick(player, level);
        MateSignalExtended.updateDeath(player.isDeadOrDying()); // no death event for Fabric
    }

    private void sleep(LivingEntity entity, BlockPos sleepingPos) {
        if (entity == Minecraft.getInstance().player) {
            MateSignalExtended.send(Message.SLEEP_START);
        }
    }
}
