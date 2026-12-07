package dev.nl0306.mekaarsenal.registries;

import com.mojang.serialization.Codec;
import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.weapon.AmmoCanisterItem;
import io.netty.buffer.ByteBuf;
import java.util.List;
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

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> PART_MODEL =
          DATA_COMPONENTS.register("part_model", () -> DataComponentType.<Integer>builder()
                .persistent(Codec.INT)
                .networkSynchronized(ByteBufCodecs.VAR_INT)
                .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> SPUN =
          DATA_COMPONENTS.register("spun", () -> DataComponentType.<Boolean>builder()
                .persistent(Codec.BOOL)
                .networkSynchronized(ByteBufCodecs.BOOL)
                .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> CHEMICAL_CHARGE =
          DATA_COMPONENTS.register("chemical_charge", () -> DataComponentType.<Boolean>builder()
                .persistent(Codec.BOOL)
                .networkSynchronized(ByteBufCodecs.BOOL)
                .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> URANIUM_ROUND =
          DATA_COMPONENTS.register("uranium_round", () -> DataComponentType.<Boolean>builder()
                .persistent(Codec.BOOL)
                .networkSynchronized(ByteBufCodecs.BOOL)
                .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SLUGS =
          DATA_COMPONENTS.register("slugs", () -> DataComponentType.<Integer>builder()
                .persistent(Codec.INT)
                .networkSynchronized(ByteBufCodecs.VAR_INT)
                .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> BLADES_ACTIVE =
          DATA_COMPONENTS.register("blades_active", () -> DataComponentType.<Boolean>builder()
                .persistent(Codec.BOOL)
                .networkSynchronized(ByteBufCodecs.BOOL)
                .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<String>>> ATTACHMENTS =
          DATA_COMPONENTS.register("attachments", () -> DataComponentType.<List<String>>builder()
                .persistent(Codec.STRING.listOf())
                .networkSynchronized(ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()))
                .build());
}
