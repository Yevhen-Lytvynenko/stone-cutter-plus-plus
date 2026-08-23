package dev.zheki_4_ka.stoneCutterPlusPlus;

import org.bukkit.configuration.file.FileConfiguration;

public class StoneCutterConfig {

    private final StoneCutterPlusPlus plugin;

    private boolean damageEnabled;
    private double damageAmount;
    private int damageIntervalTicks;
    private boolean damageSoundEnabled;
    private float damageSoundVolume;
    private float damageSoundPitch;

    private boolean randomCraftEnabled;
    private int randomCraftCheckDelayTicks;
    private boolean randomCraftSoundEnabled;
    private float randomCraftSoundVolume;
    private float randomCraftSoundPitch;

    public StoneCutterConfig(StoneCutterPlusPlus plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();

        FileConfiguration config = plugin.getConfig();

        damageEnabled = config.getBoolean("damage.enabled", true);
        damageAmount = config.getDouble("damage.amount", 2.0);
        damageIntervalTicks = config.getInt("damage.interval-ticks", 20);
        damageSoundEnabled = config.getBoolean("damage.sound.enabled", true);
        damageSoundVolume = (float) config.getDouble("damage.sound.volume", 0.8);
        damageSoundPitch = (float) config.getDouble("damage.sound.pitch", 0.8);

        randomCraftEnabled = config.getBoolean("random-craft.enabled", true);
        randomCraftCheckDelayTicks = config.getInt("random-craft.check-delay-ticks", 2);
        randomCraftSoundEnabled = config.getBoolean("random-craft.sound.enabled", true);
        randomCraftSoundVolume = (float) config.getDouble("random-craft.sound.volume", 1.0);
        randomCraftSoundPitch = (float) config.getDouble("random-craft.sound.pitch", 1.0);
    }

    public boolean isDamageEnabled() {
        return damageEnabled;
    }

    public double getDamageAmount() {
        return damageAmount;
    }

    public int getDamageIntervalTicks() {
        return damageIntervalTicks;
    }

    public boolean isDamageSoundEnabled() {
        return damageSoundEnabled;
    }

    public float getDamageSoundVolume() {
        return damageSoundVolume;
    }

    public float getDamageSoundPitch() {
        return damageSoundPitch;
    }

    public boolean isRandomCraftEnabled() {
        return randomCraftEnabled;
    }

    public int getRandomCraftCheckDelayTicks() {
        return randomCraftCheckDelayTicks;
    }

    public boolean isRandomCraftSoundEnabled() {
        return randomCraftSoundEnabled;
    }

    public float getRandomCraftSoundVolume() {
        return randomCraftSoundVolume;
    }

    public float getRandomCraftSoundPitch() {
        return randomCraftSoundPitch;
    }
}
