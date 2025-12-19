package dev.zyklone.matesignalextended.neoforge;

import dev.zyklone.matesignalextended.Message;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.fml.common.Mod;

import dev.zyklone.matesignalextended.MateSignalExtended;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@Mod(MateSignalExtended.MOD_ID)
public final class MateSignalExtendedNeoForge {
    public MateSignalExtendedNeoForge() {
        NeoForge.EVENT_BUS.addListener(this::changeWorld);
        NeoForge.EVENT_BUS.addListener(this::tick);
        NeoForge.EVENT_BUS.addListener(this::livingDeath);

        MateSignalExtended.startMessaging();
    }

    private void changeWorld(LevelEvent.Load ignored) {
        MateSignalExtended.reset();
    }

    private void tick(LevelTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        Level level = event.getLevel();

        MateSignalExtended.tick(player, level);
        MateSignalExtended.updateSleeping(player.isSleeping());
    }

    private void livingDeath(LivingDeathEvent event) {
        if (event.getEntity() == Minecraft.getInstance().player) {
            MateSignalExtended.send(Message.DEATH);
        }
    }
}
