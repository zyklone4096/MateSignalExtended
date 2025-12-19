package dev.zyklone.matesignalextended;

import java.util.UUID;

public sealed interface Message {
    String encode();

    Day DAY = new Day();
    final class Day implements Message {
        @Override
        public String encode() {
            return "{\"type\":\"time_day\"}";
        }
    }

    Night NIGHT = new Night();
    final class Night implements Message {
        @Override
        public String encode() {
            return "{\"type\":\"time_night\"}";
        }
    }

    record LowHealth(float hp) implements Message {
        @Override
        public String encode() {
            return "{\"type\":\"low_health\",\"hp\":%.1f}".formatted(hp);
        }
    }

    record LowHunger(int hunger) implements Message {
        @Override
        public String encode() {
            return "{\"type\":\"low_hunger\",\"hunger\":%s}".formatted(hunger);
        }
    }

    RainStart RAIN_START = new RainStart();
    final class RainStart implements Message {
        @Override
        public String encode() {
            return "{\"type\":\"rain_start\"}";
        }
    }

    Death DEATH = new Death();
    final class Death implements Message {
        @Override
        public String encode() {
            return "{\"type\":\"death\"}";
        }
    }

    record DrowningHalf(int max, int air) implements Message {
        @Override
        public String encode() {
            return "{\"type\":\"drowning_half\",\"air\": %s,\"max\": %s}".formatted(air, max);
        }
    }

    SleepStart SLEEP_START = new SleepStart();
    final class SleepStart implements Message {
        @Override
        public String encode() {
            return "{\"type\":\"sleep_start\"}";
        }
    }

    record MobProximity(UUID id, String type, String name, int dist) implements Message {
        @Override
        public String encode() {
            return "{\"type\": \"mob_proximity\",\"phase\": \"enter\",\"uuid\": \"%s\",\"id\": \"%s\",\"name\": \"%s\",\"distance\": %s,\"ts\": %s}".formatted(
                    id,
                    type,
                    name,
                    dist,
                    System.currentTimeMillis()
            );
        }
    }

    Crafted CRAFTED = new Crafted();
    final class Crafted implements Message {
        @Override
        public String encode() {
            return "{\"type\":\"crafted\"}";
        }
    }
}
