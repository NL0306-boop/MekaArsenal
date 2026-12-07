package dev.nl0306.mekaarsenal.registries;

import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.turret.TurretBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MekaArsenalBlocks {

    private MekaArsenalBlocks() {
    }

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MekaArsenal.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MekaArsenal.MODID);

    public static final DeferredBlock<TurretBlock> LASER_TURRET = BLOCKS.register("laser_turret",
          () -> new TurretBlock(turretProperties(MapColor.COLOR_RED), MekaArsenalBlockEntities.LASER_TURRET));

    public static final DeferredBlock<TurretBlock> CHEMICAL_TURRET = BLOCKS.register("chemical_turret",
          () -> new TurretBlock(turretProperties(MapColor.COLOR_GREEN), MekaArsenalBlockEntities.CHEMICAL_TURRET));

    public static final DeferredBlock<TurretBlock> RESONANCE_TURRET = BLOCKS.register("resonance_turret",
          () -> new TurretBlock(turretProperties(MapColor.COLOR_PURPLE), MekaArsenalBlockEntities.RESONANCE_TURRET));

    public static final DeferredBlock<TurretBlock> FLAK_TURRET = BLOCKS.register("flak_turret",
          () -> new TurretBlock(turretProperties(MapColor.COLOR_ORANGE), MekaArsenalBlockEntities.FLAK_TURRET));

    public static final DeferredBlock<TurretBlock> AA_CANNON_TURRET = BLOCKS.register("aa_cannon_turret",
          () -> new TurretBlock(turretProperties(MapColor.COLOR_YELLOW), MekaArsenalBlockEntities.AA_CANNON_TURRET));

    public static final DeferredItem<BlockItem> LASER_TURRET_ITEM = ITEMS.registerSimpleBlockItem("laser_turret", LASER_TURRET);
    public static final DeferredItem<BlockItem> CHEMICAL_TURRET_ITEM = ITEMS.registerSimpleBlockItem("chemical_turret", CHEMICAL_TURRET);
    public static final DeferredItem<BlockItem> RESONANCE_TURRET_ITEM = ITEMS.registerSimpleBlockItem("resonance_turret", RESONANCE_TURRET);

    public static final DeferredItem<BlockItem> FLAK_TURRET_ITEM = ITEMS.registerSimpleBlockItem("flak_turret", FLAK_TURRET);

    public static final DeferredItem<BlockItem> AA_CANNON_TURRET_ITEM = ITEMS.registerSimpleBlockItem("aa_cannon_turret", AA_CANNON_TURRET);

    private static BlockBehaviour.Properties turretProperties(MapColor color) {
        return BlockBehaviour.Properties.of()
              .mapColor(color)
              .strength(3.5F, 8.0F)
              .requiresCorrectToolForDrops()
              .sound(SoundType.METAL);
    }
}
