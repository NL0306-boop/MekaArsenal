package dev.nl0306.mekaarsenal.content.turret;

import com.mojang.serialization.MapCodec;
import dev.nl0306.mekaarsenal.registries.MekaArsenalBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class LaserTurretBlock extends BaseEntityBlock {

    private static final MapCodec<LaserTurretBlock> CODEC = simpleCodec(LaserTurretBlock::new);

    public LaserTurretBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LaserTurretBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != MekaArsenalBlockEntities.LASER_TURRET.get()) {
            return null;
        }
        return (l, s, p, be) -> {
            if (!l.isClientSide && be instanceof LaserTurretBlockEntity turret) {
                turret.serverTick();
            }
        };
    }
}
