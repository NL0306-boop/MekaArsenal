package dev.nl0306.mekaarsenal.registries;

import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.turret.AACannonTurretBlockEntity;
import dev.nl0306.mekaarsenal.content.turret.ChemicalTurretBlockEntity;
import dev.nl0306.mekaarsenal.content.turret.FlakTurretBlockEntity;
import dev.nl0306.mekaarsenal.content.turret.LaserTurretBlockEntity;
import dev.nl0306.mekaarsenal.content.turret.ResonanceTurretBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MekaArsenalBlockEntities {

    private MekaArsenalBlockEntities() {
    }

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MekaArsenal.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LaserTurretBlockEntity>> LASER_TURRET =
          BLOCK_ENTITIES.register("laser_turret", () -> BlockEntityType.Builder.of(LaserTurretBlockEntity::new, MekaArsenalBlocks.LASER_TURRET.get())
                .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChemicalTurretBlockEntity>> CHEMICAL_TURRET =
          BLOCK_ENTITIES.register("chemical_turret",
                () -> BlockEntityType.Builder.of(ChemicalTurretBlockEntity::new, MekaArsenalBlocks.CHEMICAL_TURRET.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ResonanceTurretBlockEntity>> RESONANCE_TURRET =
          BLOCK_ENTITIES.register("resonance_turret",
                () -> BlockEntityType.Builder.of(ResonanceTurretBlockEntity::new, MekaArsenalBlocks.RESONANCE_TURRET.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlakTurretBlockEntity>> FLAK_TURRET =
          BLOCK_ENTITIES.register("flak_turret",
                () -> BlockEntityType.Builder.of(FlakTurretBlockEntity::new, MekaArsenalBlocks.FLAK_TURRET.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AACannonTurretBlockEntity>> AA_CANNON_TURRET =
          BLOCK_ENTITIES.register("aa_cannon_turret",
                () -> BlockEntityType.Builder.of(AACannonTurretBlockEntity::new, MekaArsenalBlocks.AA_CANNON_TURRET.get())
                      .build(null));
}
