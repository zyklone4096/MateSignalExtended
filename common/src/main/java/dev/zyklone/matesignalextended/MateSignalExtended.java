package dev.zyklone.matesignalextended;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.LinkedBlockingQueue;

public final class MateSignalExtended {
    private static final InetSocketAddress TARGET = new InetSocketAddress("127.0.0.1", 32145);
    private static final Logger logger = LoggerFactory.getLogger("MateSignalExtended");

    public static final String MOD_ID = "matesignalextended";

    private static final LinkedBlockingQueue<Message> queue = new LinkedBlockingQueue<>();
    public static void send(Message message) {
        queue.add(message);
    }

    private static volatile boolean messaging = true;
    private static void messageProc() {
        while (messaging) {
            try {
                Message msg = queue.take();
                try (DatagramSocket socket = new DatagramSocket()) {
                    byte[] b = msg.encode().getBytes(StandardCharsets.UTF_8);
                    socket.send(new DatagramPacket(b, b.length, TARGET));
                    logger.info(msg.getClass().getSimpleName());
                } catch (IOException e) {
                    logger.warn("Error sending message", e);
                }
            } catch (InterruptedException e) {
                logger.warn("Interrupting messaging thread");
            }
        }
    }

    private static Thread thread;
    public static void startMessaging() {
        if (thread != null && thread.isAlive())
            return;
        messaging = true;
        thread = Thread.ofVirtual()
                .name("MateSignalExtended-Messaging")
                .start(MateSignalExtended::messageProc);
        logger.info("Messaging thread started as {}", thread.threadId());
    }

    private static long lastTick = -1L;
    public static void updateDaytime(long dt) {
        long t = dt % 24000L;
        if (lastTick >= 0) {
            if (crossed(t, 23500L)) send(Message.DAY);
            if (crossed(t, 12750L)) send(Message.NIGHT);
        }
        lastTick = t;
    }
    private static boolean crossed(long now, long threshold) {
        if (lastTick == now) return false;
        if (lastTick < now) return lastTick < threshold && now >= threshold;
        return lastTick < threshold || now >= threshold;
    }

    private static boolean lowHp = false;
    public static void updateHealth(float hp) {
        boolean low = hp <= 0.6f;
        if (low && !lowHp)
            send(new Message.LowHealth(hp));
        lowHp = low;
    }

    private static boolean lowHung = false;
    public static void updateHung(int hung) {
        boolean low = hung < 10;
        if (low && !lowHung)
            send(new Message.LowHunger(hung));
        lowHung = low;
    }

    private static boolean raining = false;
    public static void updateRaining(boolean state) {
        if (state && !raining)
            send(Message.RAIN_START);
        raining = state;
    }

    private static boolean death = false;
    public static void updateDeath(boolean state) {
        if (state && !death)
            send(Message.DEATH);
        death = state;
    }

    private static boolean drowning = false;
    public static void updateDrowning(LocalPlayer player) {
        int max = player.getMaxAirSupply();
        int air = player.getAirSupply();
        boolean state = player.isUnderWater() && air < max && air <= (max / 2);
        if (state && !drowning)
            send(new Message.DrowningHalf(max, air));
        drowning = state;
    }

    private static boolean sleeping = false;
    public static void updateSleeping(boolean state) {
        if (state && !sleeping)
            send(Message.SLEEP_START);
        sleeping = state;
    }

    private static final HashSet<UUID> inside = new HashSet<>();
    private static final HashSet<UUID> scratch = new HashSet<>();
    public static void tick(LocalPlayer player, Level level) {
        MateSignalExtended.updateDaytime(level.getDayTime());
        MateSignalExtended.updateHealth(player.getHealth());
        MateSignalExtended.updateHung(player.getFoodData().getFoodLevel());
        MateSignalExtended.updateRaining(level.isRainingAt(player.blockPosition()));
        // death: platform specific
        MateSignalExtended.updateDrowning(player);
        // sleep: platform specific

        final int radius = Config.radius;
        double rp = radius * radius;
        double x = player.getX(), y = player.getY(), z = player.getZ();
        AABB box = new AABB(x-radius, y-radius, z-radius, x+radius, y+radius, z+radius);
        List<Entity> entities = level.getEntities(null, box);
        if (entities.isEmpty()) {
            inside.clear();
            return;
        }
        scratch.clear();
        boolean wl = !Config.allow.isEmpty();
        for (Entity entity : entities) {
            if (!entity.isAlive())
                return;
            EntityType<?> type = entity.getType();
            if (type.getCategory() != MobCategory.MONSTER)
                continue;

            double dist = entity.distanceToSqr(player);
            if (dist > rp) continue;

            ResourceLocation rl = EntityType.getKey(type);
            if (wl) {
                if (!Config.allow.contains(rl.getNamespace()) && !Config.allow.contains(rl.getPath()))
                    continue;
            }

            UUID id = entity.getUUID();
            scratch.add(id);
            if (inside.add(id)) {
                int d = (int)Math.floor(Math.sqrt(dist));
                send(new Message.MobProximity(id, rl.toString(), entity.getDisplayName().getString(), d));
            }
        }
        if (!inside.isEmpty())
            inside.retainAll(scratch);
    }

    public static void reset() {
        lastTick = -1L;
        lowHp = false;
        lowHung = false;
        raining = false;
        death = false;
        drowning = false;
        sleeping = false;
        inside.clear();
    }
}
