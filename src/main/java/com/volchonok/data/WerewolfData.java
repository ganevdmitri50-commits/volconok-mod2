package com.volchonok.data;

import net.minecraft.nbt.CompoundTag;

/**
 * Данные оборотня, хранящиеся в игроке (capability).
 */
public class WerewolfData {
    public static final int MAX_LEVEL = 10;

    private boolean werewolf;
    private int level = 1;
    private int xp;

    private boolean transformed;
    private boolean claws;
    private boolean vision;
    private boolean strength;
    private boolean regen;

    /** Игровое время, до которого способности подавлены (волчий аконит). */
    private long suppressedUntil;

    /** Не сохраняется: время, до которого способность на перезарядке. */
    private final long[] cooldowns = new long[Ability.values().length];

    // ---------- состояние ----------

    public boolean isWerewolf() { return werewolf; }
    public void setWerewolf(boolean v) { this.werewolf = v; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = Math.max(1, Math.min(MAX_LEVEL, level)); }

    public int getXp() { return xp; }
    public void setXp(int xp) { this.xp = Math.max(0, xp); }

    public int xpForNext() { return 100 * level; }

    public boolean isTransformed() { return transformed; }
    public void setTransformed(boolean v) { this.transformed = v; }

    public boolean isClaws() { return claws; }
    public void setClaws(boolean v) { this.claws = v; }

    public boolean isVision() { return vision; }
    public void setVision(boolean v) { this.vision = v; }

    public boolean isStrength() { return strength; }
    public void setStrength(boolean v) { this.strength = v; }

    public boolean isRegen() { return regen; }
    public void setRegen(boolean v) { this.regen = v; }

    public long getSuppressedUntil() { return suppressedUntil; }
    public void setSuppressedUntil(long t) { this.suppressedUntil = t; }

    public boolean isSuppressed(long gameTime) { return gameTime < suppressedUntil; }

    public long getCooldown(Ability a) { return cooldowns[a.ordinal()]; }
    public void setCooldown(Ability a, long untilTime) { cooldowns[a.ordinal()] = untilTime; }

    // ---------- вспомогательное ----------

    public boolean isOn(Ability a) {
        return switch (a) {
            case TRANSFORM -> transformed;
            case CLAWS -> claws;
            case VISION -> vision;
            case STRENGTH -> strength;
            case REGEN -> regen;
            case ROAR -> false;
        };
    }

    public void setOn(Ability a, boolean value) {
        switch (a) {
            case TRANSFORM -> transformed = value;
            case CLAWS -> claws = value;
            case VISION -> vision = value;
            case STRENGTH -> strength = value;
            case REGEN -> regen = value;
            case ROAR -> { }
        }
    }

    public boolean isUnlocked(Ability a) {
        return werewolf && level >= a.minLevel;
    }

    /** Способность включена, открыта и не подавлена. */
    public boolean isActive(Ability a, long gameTime) {
        return werewolf && !isSuppressed(gameTime) && level >= a.minLevel && isOn(a);
    }

    public boolean anyActive() {
        return transformed || claws || vision || strength || regen;
    }

    public void disableAll() {
        transformed = false;
        claws = false;
        vision = false;
        strength = false;
        regen = false;
    }

    /** Сброс при исцелении. */
    public void reset() {
        werewolf = false;
        level = 1;
        xp = 0;
        suppressedUntil = 0L;
        disableAll();
    }

    /** При смерти способности выключаются, уровень сохраняется. */
    public void onDeath() {
        disableAll();
    }

    public void copyFrom(WerewolfData o) {
        this.werewolf = o.werewolf;
        this.level = o.level;
        this.xp = o.xp;
        this.transformed = o.transformed;
        this.claws = o.claws;
        this.vision = o.vision;
        this.strength = o.strength;
        this.regen = o.regen;
        this.suppressedUntil = o.suppressedUntil;
    }

    // ---------- NBT ----------

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("Werewolf", werewolf);
        tag.putInt("Level", level);
        tag.putInt("Xp", xp);
        tag.putBoolean("Transformed", transformed);
        tag.putBoolean("Claws", claws);
        tag.putBoolean("Vision", vision);
        tag.putBoolean("Strength", strength);
        tag.putBoolean("Regen", regen);
        tag.putLong("Suppressed", suppressedUntil);
        return tag;
    }

    public void load(CompoundTag tag) {
        werewolf = tag.getBoolean("Werewolf");
        level = Math.max(1, Math.min(MAX_LEVEL, tag.contains("Level") ? tag.getInt("Level") : 1));
        xp = Math.max(0, tag.getInt("Xp"));
        transformed = tag.getBoolean("Transformed");
        claws = tag.getBoolean("Claws");
        vision = tag.getBoolean("Vision");
        strength = tag.getBoolean("Strength");
        regen = tag.getBoolean("Regen");
        suppressedUntil = tag.getLong("Suppressed");
    }
}
