package com.totopos.funworld.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * Sombrero para totopos. Se coloca haciendo clic derecho sobre un totopo; se guarda en su
 * ranura de cabeza (como el casco de un jugador) y lo dibuja {@code TotopoHatLayer}.
 */
public class HatItem extends Item {
    private final TotopoHat hat;

    public HatItem(TotopoHat hat, Properties properties) {
        super(properties);
        this.hat = hat;
    }

    public TotopoHat hat() {
        return hat;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.totopos.hat.tooltip").withStyle(ChatFormatting.GRAY));
    }
}
