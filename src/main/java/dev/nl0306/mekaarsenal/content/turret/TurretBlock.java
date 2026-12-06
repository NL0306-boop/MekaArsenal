package dev.nl0306.mekaarsenal.content.turret;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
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
