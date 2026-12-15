package com.volchonok.item;

import com.volchonok.logic.WerewolfLogic;
import com.volchonok.data.WerewolfData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Волчий аконит: яд для оборотня. Подавляет все способности на 5 минут.
 * Обычному человеку просто вредит.
 */
public class WolfsbaneItem extends Item {
    private static final int SUPPRESS_TICKS = 6000;

    public WolfsbaneItem(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.EAT;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide() && entity instanceof ServerPlayer sp) {
            WerewolfData d = WerewolfLogic.get(sp);
            if (d != null && d.isWerewolf()) {
                WerewolfLogic.suppress(sp, SUPPRESS_TICKS);
                sp.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
                sp.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600, 1));
                sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 1));
            } else {
                sp.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
            }
        }
        if (entity instanceof Player player && player.getAbilities().instabuild) {
            return stack;
        }
        stack.shrink(1);
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.volchonok.wolfsbane.tooltip").withStyle(ChatFormatting.GRAY));
    }
}
