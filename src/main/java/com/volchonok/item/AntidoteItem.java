package com.volchonok.item;

import com.volchonok.logic.WerewolfLogic;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Противоядие: навсегда избавляет от проклятия оборотня (сбрасывает уровень). */
public class AntidoteItem extends Item {
    public AntidoteItem(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 40;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        boolean cured = false;
        if (!level.isClientSide() && entity instanceof ServerPlayer sp) {
            cured = WerewolfLogic.cure(sp);
            if (!cured) {
                sp.displayClientMessage(Component.translatable("message.volchonok.not_werewolf"), true);
            }
        }
        if (entity instanceof Player player && player.getAbilities().instabuild) {
            return stack;
        }
        if (cured || level.isClientSide()) {
            stack.shrink(1);
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.volchonok.antidote.tooltip").withStyle(ChatFormatting.GRAY));
    }
}
