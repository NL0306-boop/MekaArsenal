package dev.nl0306.mekaarsenal.registries;

import com.mojang.serialization.Codec;
import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.weapon.AmmoCanisterItem;
import io.netty.buffer.ByteBuf;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MekaArsenalDataComponents {

    private MekaArsenalDataComponents() {
    }

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
          DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MekaArsenal.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ENERGY =
          DATA_COMPONENTS.register("energy", () -> DataComponentType.<Integer>builder()
                .persistent(Codec.INT)
                .networkSynchronized(ByteBufCodecs.VAR_INT)
                .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> DOSES =
          DATA_COMPONENTS.register("doses", () -> DataComponentType.<Integer>builder()
                .persistent(Codec.INT)
                .networkSynchronized(ByteBufCodecs.VAR_INT)
                .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ChemicalStack>> CHEMICAL_CONTENT =
          DATA_COMPONENTS.register("chemical_content", () -> DataComponentType.<ChemicalStack>builder()
                .persistent(ChemicalStack.CODEC)
                .networkSynchronized(ChemicalStack.OPTIONAL_STREAM_CODEC)
                .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<AmmoCanisterItem.Type>> AMMO_TYPE =
          DATA_COMPONENTS.register("ammo_type", () -> DataComponentType.<AmmoCanisterItem.Type>builder()
                .persistent(Codec.intRange(0, AmmoCanisterItem.Type.values().length - 1)
                      .xmap(index -> AmmoCanisterItem.Type.values()[index], AmmoCanisterItem.Type::ordinal))
                .networkSynchronized(ByteBufCodecs.idMapper(
                      index -> AmmoCanisterItem.Type.values()[index], AmmoCanisterItem.Type::ordinal))
                .build());
}
