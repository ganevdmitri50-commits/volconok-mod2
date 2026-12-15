package com.volchonok.item;

import com.volchonok.logic.WerewolfLogic;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Клык альфы: использование делает игрока оборотнем. */
public class AlphaFangItem extends Item {
    public AlphaFangItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            if (WerewolfLogic.becomeWerewolf(sp)) {
                if (!sp.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                sp.getCooldowns().addCooldown(this, 20);
            } else {
                sp.displayClientMessage(Component.translatable("message.volchonok.already_werewolf"), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.volchonok.alpha_fang.tooltip").withStyle(ChatFormatting.GRAY));
    }
}
