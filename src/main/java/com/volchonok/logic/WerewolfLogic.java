package com.volchonok.logic;

import com.volchonok.data.Ability;
import com.volchonok.data.ModCapabilities;
import com.volchonok.data.WerewolfData;
import com.volchonok.network.ModNetwork;
import com.volchonok.network.SyncDataPacket;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Серверная логика оборотня: превращение, способности, прокачка, синхронизация.
 */
public final class WerewolfLogic {
    /** С этого уровня оборотень контролирует превращение в полнолуние. */
    public static final int CONTROL_LEVEL = 5;

    private static final UUID ID_FORM_DAMAGE = UUID.fromString("8d6a3f10-5c11-4b6e-9a77-0a1c5e2b7d01");
    private static final UUID ID_FORM_HEALTH = UUID.fromString("8d6a3f10-5c11-4b6e-9a77-0a1c5e2b7d02");
    private static final UUID ID_FORM_SPEED = UUID.fromString("8d6a3f10-5c11-4b6e-9a77-0a1c5e2b7d03");
    private static final UUID ID_FORM_ARMOR = UUID.fromString("8d6a3f10-5c11-4b6e-9a77-0a1c5e2b7d04");
    private static final UUID ID_CLAWS_DAMAGE = UUID.fromString("8d6a3f10-5c11-4b6e-9a77-0a1c5e2b7d05");
    private static final UUID ID_STR_DAMAGE = UUID.fromString("8d6a3f10-5c11-4b6e-9a77-0a1c5e2b7d06");
    private static final UUID ID_STR_KNOCKBACK = UUID.fromString("8d6a3f10-5c11-4b6e-9a77-0a1c5e2b7d07");
    private static final UUID ID_STR_SPEED = UUID.fromString("8d6a3f10-5c11-4b6e-9a77-0a1c5e2b7d08");

    private WerewolfLogic() { }

    // ------------------------------------------------------------------ доступ

    @Nullable
    public static WerewolfData get(Player player) {
        return player.getCapability(ModCapabilities.WEREWOLF).resolve().orElse(null);
    }

    public static boolean isFullMoonNight(Level level) {
        if (level.dimension() != Level.OVERWORLD) {
            return false;
        }
        long t = level.getDayTime() % 24000L;
        return level.getMoonPhase() == 0 && t >= 13000L && t <= 23000L;
    }

    /** Луна принуждает к превращению тех, кто ещё не научился себя контролировать. */
    public static boolean isForcedByMoon(Level level, WerewolfData d) {
        return d.isWerewolf() && d.getLevel() < CONTROL_LEVEL && isFullMoonNight(level);
    }

    public static void sync(ServerPlayer player) {
        WerewolfData d = get(player);
        if (d == null) {
            return;
        }
        ModNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new SyncDataPacket(player.getId(), d.save()));
    }

    private static void msg(ServerPlayer p, String key, Object... args) {
        p.displayClientMessage(Component.translatable(key, args), true);
    }

    // ------------------------------------------------------------ становление

    public static boolean becomeWerewolf(ServerPlayer p) {
        WerewolfData d = get(p);
        if (d == null || d.isWerewolf()) {
            return false;
        }
        d.setWerewolf(true);
        d.setLevel(1);
        d.setXp(0);
        d.disableAll();

        p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0));
        p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));

        ServerLevel l = p.serverLevel();
        l.playSound(null, p.blockPosition(), SoundEvents.WOLF_GROWL, SoundSource.PLAYERS, 1.0F, 0.6F);
        l.sendParticles(ParticleTypes.SOUL, p.getX(), p.getY() + 1.0D, p.getZ(), 25, 0.4D, 0.7D, 0.4D, 0.03D);

        p.sendSystemMessage(Component.translatable("message.volchonok.bitten"));
        refresh(p);
        sync(p);
        return true;
    }

    public static boolean cure(ServerPlayer p) {
        WerewolfData d = get(p);
        if (d == null || !d.isWerewolf()) {
            return false;
        }
        d.reset();
        refresh(p);
        cleanupEffects(p, d);
        sync(p);
        p.sendSystemMessage(Component.translatable("message.volchonok.cured"));
        return true;
    }

    public static void setLevel(ServerPlayer p, int level) {
        WerewolfData d = get(p);
        if (d == null) {
            return;
        }
        if (!d.isWerewolf()) {
            becomeWerewolf(p);
        }
        d.setLevel(level);
        d.setXp(0);
        refresh(p);
        sync(p);
    }

    /** Подавляет способности на заданное время (волчий аконит). */
    public static void suppress(ServerPlayer p, int ticks) {
        WerewolfData d = get(p);
        if (d == null || !d.isWerewolf()) {
            return;
        }
        d.setSuppressedUntil(p.level().getGameTime() + ticks);
        d.disableAll();
        refresh(p);
        cleanupEffects(p, d);
        sync(p);
        msg(p, "message.volchonok.suppressed");
    }

    /** Принудительно возвращает человеческий облик (рябина). */
    public static void forceHuman(ServerPlayer p) {
        WerewolfData d = get(p);
        if (d == null || !d.isTransformed()) {
            return;
        }
        untransform(p, d);
        refresh(p);
        cleanupEffects(p, d);
        sync(p);
        msg(p, "message.volchonok.ash_forced");
    }

    // --------------------------------------------------------------- прокачка

    public static void addXp(ServerPlayer p, int amount) {
        WerewolfData d = get(p);
        if (d == null || !d.isWerewolf() || amount <= 0 || d.getLevel() >= WerewolfData.MAX_LEVEL) {
            return;
        }
        d.setXp(d.getXp() + amount);
        boolean leveled = false;
        while (d.getLevel() < WerewolfData.MAX_LEVEL && d.getXp() >= d.xpForNext()) {
            d.setXp(d.getXp() - d.xpForNext());
            d.setLevel(d.getLevel() + 1);
            leveled = true;
            onLevelUp(p, d);
        }
        if (d.getLevel() >= WerewolfData.MAX_LEVEL) {
            d.setXp(0);
        }
        if (leveled) {
            refresh(p);
        }
        sync(p);
    }

    private static void onLevelUp(ServerPlayer p, WerewolfData d) {
        ServerLevel l = p.serverLevel();
        l.playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 0.8F);
        p.sendSystemMessage(Component.translatable("message.volchonok.level_up", d.getLevel()));
        for (Ability a : Ability.values()) {
            if (a.minLevel == d.getLevel()) {
                p.sendSystemMessage(Component.translatable("message.volchonok.unlocked",
                        Component.translatable(a.translationKey())));
            }
        }
        if (d.getLevel() == CONTROL_LEVEL) {
            p.sendSystemMessage(Component.translatable("message.volchonok.control"));
        }
        if (d.getLevel() == WerewolfData.MAX_LEVEL) {
            p.sendSystemMessage(Component.translatable("message.volchonok.alpha"));
        }
    }

    // ---------------------------------------------------------- использование

    public static void handleAction(ServerPlayer p, Ability a) {
        WerewolfData d = get(p);
        if (d == null) {
            return;
        }
        long time = p.level().getGameTime();
        if (!d.isWerewolf()) {
            msg(p, "message.volchonok.not_werewolf");
            return;
        }
        if (d.isSuppressed(time)) {
            msg(p, "message.volchonok.suppressed");
            return;
        }
        if (d.getLevel() < a.minLevel) {
            msg(p, "message.volchonok.locked", a.minLevel);
            return;
        }
        if (time < d.getCooldown(a)) {
            return;
        }
        d.setCooldown(a, time + a.cooldown);

        switch (a) {
            case TRANSFORM -> {
                if (d.isTransformed()) {
                    if (isForcedByMoon(p.level(), d)) {
                        msg(p, "message.volchonok.forced_deny");
                        return;
                    }
                    untransform(p, d);
                } else {
                    transform(p, d);
                }
            }
            case ROAR -> roar(p, d);
            default -> {
                boolean now = !d.isOn(a);
                d.setOn(a, now);
                msg(p, "message.volchonok.toggled", Component.translatable(a.translationKey()),
                        Component.translatable(now ? "gui.volchonok.on" : "gui.volchonok.off"));
            }
        }

        refresh(p);
        cleanupEffects(p, d);
        sync(p);
    }

    private static void transform(ServerPlayer p, WerewolfData d) {
        d.setTransformed(true);
        if (d.getLevel() >= Ability.CLAWS.minLevel) {
            d.setClaws(true);
        }
        if (d.getLevel() >= Ability.VISION.minLevel) {
            d.setVision(true);
        }
        ServerLevel l = p.serverLevel();
        l.playSound(null, p.blockPosition(), SoundEvents.WOLF_GROWL, SoundSource.PLAYERS, 1.3F, 0.5F);
        l.sendParticles(ParticleTypes.POOF, p.getX(), p.getY() + 1.0D, p.getZ(), 25, 0.4D, 0.7D, 0.4D, 0.05D);
        msg(p, "message.volchonok.transformed");
    }

    private static void untransform(ServerPlayer p, WerewolfData d) {
        d.setTransformed(false);
        d.setClaws(false);
        d.setVision(false);
        ServerLevel l = p.serverLevel();
        l.playSound(null, p.blockPosition(), SoundEvents.WOLF_WHINE, SoundSource.PLAYERS, 1.0F, 0.8F);
        l.sendParticles(ParticleTypes.POOF, p.getX(), p.getY() + 1.0D, p.getZ(), 12, 0.3D, 0.5D, 0.3D, 0.03D);
        msg(p, "message.volchonok.untransformed");
    }

    private static void roar(ServerPlayer p, WerewolfData d) {
        ServerLevel l = p.serverLevel();
        int lvl = d.getLevel();
        l.playSound(null, p.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1.5F, 0.7F);
        l.sendParticles(ParticleTypes.SONIC_BOOM, p.getX(), p.getY() + 1.2D, p.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);

        double radius = 6.0D + lvl;
        for (LivingEntity target : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(radius),
                t -> t != p && t.isAlive())) {
            double dx = p.getX() - target.getX();
            double dz = p.getZ() - target.getZ();
            target.knockback(0.8D + 0.1D * lvl, dx, dz);
            if (target instanceof Monster) {
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100 + 10 * lvl, 0));
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
            }
        }
        p.causeFoodExhaustion(1.5F);
        addXp(p, 1);
    }

    // ------------------------------------------------------------- атрибуты

    /** Пересчитывает все модификаторы атрибутов игрока. */
    public static void refresh(ServerPlayer p) {
        WerewolfData d = get(p);
        if (d == null) {
            return;
        }
        long time = p.level().getGameTime();
        boolean on = d.isWerewolf() && !d.isSuppressed(time);
        boolean form = on && d.isTransformed();
        boolean claws = d.isActive(Ability.CLAWS, time);
        boolean strength = d.isActive(Ability.STRENGTH, time);
        int lvl = d.getLevel();

        setMod(p, Attributes.ATTACK_DAMAGE, ID_FORM_DAMAGE, "Werewolf form damage",
                form ? 1.0D + 0.25D * lvl : 0.0D, AttributeModifier.Operation.ADDITION);
        setMod(p, Attributes.MAX_HEALTH, ID_FORM_HEALTH, "Werewolf form health",
                form ? 2.0D + lvl : 0.0D, AttributeModifier.Operation.ADDITION);
        setMod(p, Attributes.MOVEMENT_SPEED, ID_FORM_SPEED, "Werewolf form speed",
                form ? 0.10D + 0.015D * lvl : 0.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        setMod(p, Attributes.ARMOR, ID_FORM_ARMOR, "Werewolf fur",
                form ? 0.5D * lvl : 0.0D, AttributeModifier.Operation.ADDITION);

        setMod(p, Attributes.ATTACK_DAMAGE, ID_CLAWS_DAMAGE, "Werewolf claws",
                claws ? 1.0D + 0.2D * lvl : 0.0D, AttributeModifier.Operation.ADDITION);

        setMod(p, Attributes.ATTACK_DAMAGE, ID_STR_DAMAGE, "Werewolf strength",
                strength ? 1.0D + 0.4D * lvl : 0.0D, AttributeModifier.Operation.ADDITION);
        setMod(p, Attributes.KNOCKBACK_RESISTANCE, ID_STR_KNOCKBACK, "Werewolf strength knockback",
                strength ? Math.min(0.8D, 0.3D + 0.05D * lvl) : 0.0D, AttributeModifier.Operation.ADDITION);
        setMod(p, Attributes.MOVEMENT_SPEED, ID_STR_SPEED, "Werewolf strength speed",
                strength ? 0.05D + 0.01D * lvl : 0.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);

        if (p.getHealth() > p.getMaxHealth()) {
            p.setHealth(p.getMaxHealth());
        }
    }

    private static void setMod(Player p, Attribute attribute, UUID id, String name, double amount,
                               AttributeModifier.Operation op) {
        AttributeInstance inst = p.getAttribute(attribute);
        if (inst == null) {
            return;
        }
        AttributeModifier existing = inst.getModifier(id);
        if (amount == 0.0D) {
            if (existing != null) {
                inst.removeModifier(id);
            }
            return;
        }
        if (existing != null) {
            if (existing.getAmount() == amount) {
                return;
            }
            inst.removeModifier(id);
        }
        inst.addTransientModifier(new AttributeModifier(id, name, amount, op));
    }

    private static void cleanupEffects(ServerPlayer p, WerewolfData d) {
        long time = p.level().getGameTime();
        if (!d.isActive(Ability.VISION, time)) {
            removeHidden(p, MobEffects.NIGHT_VISION);
        }
        if (!d.isActive(Ability.STRENGTH, time)) {
            removeHidden(p, MobEffects.JUMP);
        }
    }

    private static void removeHidden(ServerPlayer p, MobEffect effect) {
        MobEffectInstance inst = p.getEffect(effect);
        if (inst != null && !inst.isVisible() && !inst.showIcon()) {
            p.removeEffect(effect);
        }
    }

    // ------------------------------------------------------------------ тик

    public static void tick(ServerPlayer p) {
        WerewolfData d = get(p);
        if (d == null || !d.isWerewolf()) {
            return;
        }
        long time = p.level().getGameTime();

        if (d.isSuppressed(time)) {
            if (d.anyActive()) {
                d.disableAll();
                refresh(p);
                cleanupEffects(p, d);
                sync(p);
            }
            return;
        }

        // Всё остальное - раз в секунду.
        if (p.tickCount % 20 != 0) {
            return;
        }

        ServerLevel level = p.serverLevel();
        int lvl = d.getLevel();
        boolean moon = isFullMoonNight(level);

        // Страховочная синхронизация раз в 5 секунд.
        if (p.tickCount % 100 == 0) {
            sync(p);
        }

        // Полнолуние заставляет превращаться неопытных оборотней.
        if (!d.isTransformed() && isForcedByMoon(level, d)) {
            transform(p, d);
            msg(p, "message.volchonok.forced_moon");
            refresh(p);
            sync(p);
        }

        // Голод от использования сил.
        float exhaustion = 0.0F;
        if (d.isTransformed()) exhaustion += 0.2F;
        if (d.isActive(Ability.CLAWS, time)) exhaustion += 0.05F;
        if (d.isActive(Ability.VISION, time)) exhaustion += 0.05F;
        if (d.isActive(Ability.STRENGTH, time)) exhaustion += 0.3F;
        if (exhaustion > 0.0F) {
            p.causeFoodExhaustion(exhaustion);
        }

        // Пассивный опыт за жизнь в волчьем облике.
        if (d.isTransformed() && p.tickCount % 200 == 0) {
            addXp(p, moon ? 6 : 3);
        }

        // Регенерация (исцеляющий фактор).
        if (d.isActive(Ability.REGEN, time)) {
            if (p.getHealth() < p.getMaxHealth() && p.getFoodData().getFoodLevel() > 0) {
                float heal = 1.0F + (lvl - Ability.REGEN.minLevel) * 0.5F;
                p.heal(heal);
                p.causeFoodExhaustion(1.0F);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1.0D, p.getZ(),
                        3, 0.3D, 0.5D, 0.3D, 0.0D);
            }
            if (lvl >= 8) {
                p.removeEffect(MobEffects.POISON);
                p.removeEffect(MobEffects.WITHER);
                p.removeEffect(MobEffects.CONFUSION);
                p.removeEffect(MobEffects.BLINDNESS);
            }
        }

        // Волчье зрение: ночное зрение, а на 7+ уровне - чутьё на монстров.
        if (d.isActive(Ability.VISION, time)) {
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
            if (lvl >= 7) {
                AABB box = p.getBoundingBox().inflate(16.0D + lvl);
                for (Monster m : level.getEntitiesOfClass(Monster.class, box)) {
                    m.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, false, false, false));
                }
            }
        }

        // Сверхсила: высокие прыжки.
        if (d.isActive(Ability.STRENGTH, time)) {
            p.addEffect(new MobEffectInstance(MobEffects.JUMP, 40, lvl >= 8 ? 2 : 1, false, false, false));
        }
    }
}
