package dev.nl0306.mekaarsenal.content.turret;

import dev.nl0306.mekaarsenal.registries.MekaArsenalMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public class TurretMenu extends AbstractContainerMenu {

    public static final int DATA_SIZE = 7;

    private final ContainerData data;

    public TurretMenu(int id, Inventory inventory, BlockPos pos) {
        this(id, inventory, inventory.player.level().getBlockEntity(pos) instanceof AbstractTurretBlockEntity turret
              ? turret.createData() : new SimpleContainerData(DATA_SIZE));
    }

    private TurretMenu(int id, Inventory inventory, ContainerData data) {
        super(MekaArsenalMenus.TURRET.get(), id);
        this.data = data;
        this.addDataSlots(data);
    }

    public TurretMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainerData(DATA_SIZE));
    }

    public long getEnergy() {
        return data.get(0);
    }

    public long getMaxEnergy() {
        return data.get(1);
    }

    public int getTierOrdinal() {
        return data.get(2);
    }

    public double getRange() {
        return data.get(3) / 10.0;
    }

    public double getDamage() {
        return data.get(4) / 10.0;
    }

    public long getEnergyCost() {
        return data.get(5);
    }

    public boolean isActive() {
        return data.get(6) == 1;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
