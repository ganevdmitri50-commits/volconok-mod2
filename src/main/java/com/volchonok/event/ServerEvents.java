package com.volchonok.event;

import com.volchonok.VolchonokMod;
import com.volchonok.command.WerewolfCommand;
import com.volchonok.data.Ability;
import com.volchonok.data.ModCapabilities;
import com.volchonok.data.WerewolfData;
import com.volchonok.data.WerewolfProvider;
import com.volchonok.logic.WerewolfLogic;
import com.volchonok.network.ModNetwork;
import com.volchonok.network.SyncDataPacket;
import com.volchonok.registry.ModEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = VolchonokMod.MODID)
public final class ServerEvents {
    private ServerEvents() { }

    @SubscribeEvent
    public static void attachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(new ResourceLocation(VolchonokMod.MODID, "werewolf"), new WerewolfProvider());
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(ModCapabilities.WEREWOLF).ifPresent(old ->
                event.getEntity().getCapability(ModCapabilities.WEREWOLF).ifPresent(fresh -> {
                    fresh.copyFrom(old);
                    if (event.isWasDeath()) {
                        fresh.onDeath();
                    }
                }));
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            WerewolfLogic.refresh(sp);
            WerewolfLogic.sync(sp);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            WerewolfLogic.refresh(sp);
            WerewolfLogic.sync(sp);
        }
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            WerewolfLogic.refresh(sp);
            WerewolfLogic.sync(sp);
        }
    }

    /** Когда игрок начинает видеть другого игрока - отправляем ему данные об облике. */
    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            WerewolfData d = WerewolfLogic.get(target);
            if (d != null && d.isWerewolf()) {
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer),
                        new SyncDataPacket(target.getId(), d.save()));
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer sp) {
            WerewolfLogic.tick(sp);
        }
    }

    /** Опыт за убийства. */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        LivingEntity victim = event.getEntity();
        WerewolfData d = WerewolfLogic.get(sp);
        if (d == null || !d.isWerewolf() || victim == sp || victim instanceof Player) {
            return;
        }
        float base = Math.max(2.0F, victim.getMaxHealth() / 2.0F);
        float mult = victim instanceof Monster ? 1.0F : 0.25F;
        if (d.isTransformed()) {
            mult *= 1.5F;
        }
        if (WerewolfLogic.isFullMoonNight(sp.level())) {
            mult *= 2.0F;
        }
        WerewolfLogic.addXp(sp, Math.round(base * mult));
    }

    /** Когти вызывают кровотечение. */
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        DamageSource source = event.getSource();
        if (!(source.getEntity() instanceof ServerPlayer sp) || source.getDirectEntity() != sp) {
            return;
        }
        WerewolfData d = WerewolfLogic.get(sp);
        if (d != null && d.isActive(Ability.CLAWS, sp.level().getGameTime())) {
            int lvl = d.getLevel();
            event.getEntity().addEffect(new MobEffectInstance(ModEffects.BLEEDING.get(),
                    80 + 10 * lvl, lvl >= 8 ? 1 : 0));
        }
    }

    /** Сильный оборотень мягко приземляется. */
    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            WerewolfData d = WerewolfLogic.get(sp);
            if (d != null) {
                long time = sp.level().getGameTime();
                if (d.isActive(Ability.STRENGTH, time) || (d.isWerewolf() && d.isTransformed() && !d.isSuppressed(time))) {
                    event.setDistance(event.getDistance() * 0.4F);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        WerewolfCommand.register(event.getDispatcher());
    }
}
