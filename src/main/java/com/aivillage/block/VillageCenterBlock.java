package com.aivillage.block;

import com.aivillage.blockentity.VillageCenterBlockEntity;
import com.aivillage.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * «Центр деревни» - стол мэра. Хранит данные деревни (казну, стройки).
 * ПКМ - статус деревни. ПКМ с изумрудом - положить в казну (Shift - всю стопку).
 */
public class VillageCenterBlock extends BaseEntityBlock {

    public VillageCenterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        // BaseEntityBlock по умолчанию INVISIBLE, нам нужна обычная модель
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VillageCenterBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.VILLAGE_CENTER.get(), VillageCenterBlockEntity::serverTick);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player
                && level.getBlockEntity(pos) instanceof VillageCenterBlockEntity be) {
            be.getVillage().setMayor(player.getUUID());
            be.setChanged();
            player.sendSystemMessage(Component.literal("Вы стали мэром новой деревни! Положите изумруды в казну (ПКМ по блоку)."));
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (level.getBlockEntity(pos) instanceof VillageCenterBlockEntity be) {
            ItemStack held = player.getItemInHand(hand);
            if (held.is(Items.EMERALD)) {
                int count = player.isShiftKeyDown() ? held.getCount() : 1;
                if (!player.getAbilities().instabuild) {
                    held.shrink(count);
                }
                be.getVillage().addEmeralds(count);
                be.setChanged();
                player.sendSystemMessage(Component.literal(
                        "В казну деревни внесено изумрудов: " + count + ". Всего: " + be.getVillage().getEmeralds()));
            } else {
                be.sendStatus(player);
            }
        }
        return InteractionResult.CONSUME;
    }
}
