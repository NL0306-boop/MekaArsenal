package dev.nl0306.mekaarsenal.content;

import com.mojang.serialization.Codec;
import dev.nl0306.mekaarsenal.MekaArsenalConfig;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import mekanism.api.IIncrementalEnum;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import mekanism.api.text.IHasTextComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class ModuleImpulseUnit implements ICustomModule<ModuleImpulseUnit> {

    public static final ResourceLocation IMPULSE_MODE = ResourceLocation.fromNamespaceAndPath("mekaarsenal", "impulse_mode");

    private final Mode mode;

    public ModuleImpulseUnit(IModule<ModuleImpulseUnit> module) {
        this.mode = module.<Mode>getConfigOrThrow(IMPULSE_MODE).get();
    }

    @Override
    public void changeMode(IModule<ModuleImpulseUnit> module, Player player, IModuleContainer moduleContainer, ItemStack stack, int shift,
          boolean displayChangeMessage) {
        Mode newMode = mode.adjust(shift, v -> true);
        if (newMode != mode && displayChangeMessage) {
            module.displayModeChange(player, Component.translatable("module.mekaarsenal.impulse.mode_name"), newMode);
        }
        if (newMode != mode) {
            moduleContainer.replaceModuleConfig(player.registryAccess(), stack, module.getDataHolder(),
                  module.<Mode>getConfigOrThrow(IMPULSE_MODE).with(newMode));
        }
        applyImpulse(module, player, stack, newMode);
    }

    private void applyImpulse(IModule<ModuleImpulseUnit> module, Player player, ItemStack stack, Mode currentMode) {
        double radius = MekaArsenalConfig.IMPULSE_RADIUS.get();
        long cost = MekaArsenalConfig.IMPULSE_ENERGY_PER_ENTITY.get();
        IEnergyContainer energyContainer = module.getEnergyContainer(stack);
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius),
              e -> e != player && e.isAlive() && !e.isAlliedTo(player) && !ModuleAnchorUnit.isAnchored(e))) {
            if (module.useEnergy(player, energyContainer, cost, true) < cost) {
                break;
            }
            Vec3 direction = currentMode == Mode.PUSH
                  ? target.position().subtract(player.position()).normalize()
                  : player.position().subtract(target.position()).normalize();
            if (direction.lengthSqr() < 1.0E-4) {
                direction = new Vec3(0, 0.5, 0);
            }
            target.setDeltaMovement(target.getDeltaMovement().add(direction.scale(1.5)).add(0, 0.3, 0));
            target.hurtMarked = true;
        }
    }

    @Override
    public void addHUDStrings(IModule<ModuleImpulseUnit> module, IModuleContainer moduleContainer, ItemStack stack, Player player,
          Consumer<Component> hudStringAdder) {
        if (module.isEnabled()) {
            hudStringAdder.accept(Component.translatable("hud.module.mekaarsenal.impulse_unit", mode.getTextComponent()));
        }
    }

    public enum Mode implements IIncrementalEnum<Mode>, IHasTextComponent, StringRepresentable {
        PUSH("push"),
        PULL("pull");

        public static final Codec<Mode> CODEC = StringRepresentable.fromEnum(Mode::values);
        public static final IntFunction<Mode> BY_ID = ByIdMap.continuous(Mode::ordinal, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
        public static final StreamCodec<ByteBuf, Mode> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Mode::ordinal);

        private final String name;

        Mode(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        @Override
        public Component getTextComponent() {
            return Component.translatable("module.mekaarsenal.mode." + name);
        }

        @Override
        public Mode adjust(int shift, Predicate<Mode> canAdjust) {
            return byIndex(ordinal() + shift);
        }

        @Override
        public Mode byIndex(int index) {
            return BY_ID.apply(index);
        }
    }
}
