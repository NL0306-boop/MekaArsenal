package dev.nl0306.mekaarsenal.content.turret;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import mekanism.api.security.ISecurityUtils;
import dev.nl0306.mekaarsenal.registries.MekaArsenalMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class TurretBlock extends BaseEntityBlock {

    private final Supplier<? extends BlockEntityType<? extends AbstractTurretBlockEntity>> blockEntityType;
    private final MapCodec<TurretBlock> codec;

    public TurretBlock(Properties properties, Supplier<? extends BlockEntityType<? extends AbstractTurretBlockEntity>> blockEntityType) {
        super(properties);
        this.blockEntityType = blockEntityType;
        this.codec = simpleCodec(props -> new TurretBlock(props, blockEntityType));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return codec;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return blockEntityType.get().create(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
          InteractionHand hand, BlockHitResult hit) {
        TurretTier upgrade = TurretTier.forUpgradeItem(stack.getItem());
        if (upgrade == null || !(level.getBlockEntity(pos) instanceof AbstractTurretBlockEntity turret)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!ISecurityUtils.INSTANCE.canAccessObject(player, turret)) {
            return ItemInteractionResult.FAIL;
        }
        if (upgrade.ordinal() != turret.getTier().ordinal() + 1) {
            player.displayClientMessage(Component.translatable("tooltip.mekaarsenal.turret_upgrade.wrong"), true);
            return ItemInteractionResult.FAIL;
        }
        turret.setTier(upgrade);
        stack.shrink(1);
        level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.7F, 1.4F);
        player.displayClientMessage(Component.translatable("tooltip.mekaarsenal.turret_upgrade.applied",
              Component.translatable("turret_tier.mekaarsenal." + upgrade.name().toLowerCase())), true);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof AbstractTurretBlockEntity turret)) {
            return super.useWithoutItem(state, level, pos, player, hit);
        }
        if (level.isClientSide) {
            return InteractionResult.sidedSuccess(true);
        }
        if (!ISecurityUtils.INSTANCE.canAccessObject(player, turret)) {
            return InteractionResult.FAIL;
        }
        player.openMenu(new SimpleMenuProvider(
              (id, inventory, p) -> new TurretMenu(id, inventory, pos),
              state.getBlock().getName()), pos);
        return InteractionResult.CONSUME;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide && placer instanceof Player player
              && level.getBlockEntity(pos) instanceof AbstractTurretBlockEntity turret) {
            turret.setOwnerUUID(player.getUUID());
        }
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != blockEntityType.get()) {
            return null;
        }
        return (l, s, p, be) -> {
            if (!l.isClientSide && be instanceof AbstractTurretBlockEntity turret) {
                turret.serverTick();
            }
        };
    }
}
