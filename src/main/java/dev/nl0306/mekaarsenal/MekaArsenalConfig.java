package dev.nl0306.mekaarsenal;

import net.neoforged.neoforge.common.ModConfigSpec;

public class MekaArsenalConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue BARRIER_RATIO = BUILDER
          .comment("Fraction of incoming damage absorbed by each installed Barrier Unit (0..1).")
          .defineInRange("barrier.absorptionRatioPerUnit", 0.2, 0.0, 1.0);

    public static final ModConfigSpec.LongValue BARRIER_ENERGY_PER_DAMAGE = BUILDER
          .comment("Energy (FE) consumed per point of damage absorbed by the Barrier Unit.")
          .defineInRange("barrier.energyPerDamage", 2500L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue IMPULSE_RADIUS = BUILDER
          .comment("Radius of the Impulse Unit's push/pull effect.")
          .defineInRange("impulse.radius", 6.0, 1.0, 32.0);

    public static final ModConfigSpec.LongValue IMPULSE_ENERGY_PER_ENTITY = BUILDER
          .comment("Energy (J) consumed per entity affected by the Impulse Unit.")
          .defineInRange("impulse.energyPerEntity", 10000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue RESONANCE_DAMAGE_PERCENT = BUILDER
          .comment("Fraction of the target's max health dealt as armor-ignoring damage by Absolute Resonance.")
          .defineInRange("resonance.damagePercent", 0.1, 0.0, 1.0);

    public static final ModConfigSpec.LongValue RESONANCE_ENERGY_BASE = BUILDER
          .comment("Base energy (J) cost of a Resonance strike.")
          .defineInRange("resonance.energyBase", 500000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.LongValue RESONANCE_ENERGY_PER_MAX_HEALTH = BUILDER
          .comment("Additional energy (J) per point of the target's max health for a Resonance strike.")
          .defineInRange("resonance.energyPerMaxHealth", 50000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.IntValue RESONANCE_COOLDOWN_TICKS = BUILDER
          .comment("Cooldown (ticks) between Resonance strikes per player.")
          .defineInRange("resonance.cooldownTicks", 60, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue ARC_DAMAGE = BUILDER
          .comment("Damage dealt by the Arc Unit's counterattack.")
          .defineInRange("arc.damage", 6.0, 0.0, 1000.0);

    public static final ModConfigSpec.LongValue ARC_ENERGY_PER_STRIKE = BUILDER
          .comment("Energy (J) consumed per Arc Unit counterattack.")
          .defineInRange("arc.energyPerStrike", 25000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.IntValue ARC_COOLDOWN_TICKS = BUILDER
          .comment("Cooldown (ticks) between Arc Unit counterattacks per player.")
          .defineInRange("arc.cooldownTicks", 40, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.LongValue ANCHOR_ENERGY_PER_BLOCK = BUILDER
          .comment("Energy (J) consumed by the Anchor Unit per blocked knockback. 0 makes it free.")
          .defineInRange("anchor.energyPerBlock", 500L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue TURRET_RANGE = BUILDER
          .comment("Target search range of the Laser Turret.")
          .defineInRange("turret.range", 16.0, 2.0, 64.0);

    public static final ModConfigSpec.DoubleValue TURRET_DAMAGE = BUILDER
          .comment("Damage dealt by a Laser Turret shot.")
          .defineInRange("turret.damage", 12.0, 0.0, 1000.0);

    public static final ModConfigSpec.LongValue TURRET_ENERGY_PER_SHOT = BUILDER
          .comment("Energy (FE) consumed per Laser Turret shot.")
          .defineInRange("turret.energyPerShot", 5000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.LongValue TURRET_CAPACITY = BUILDER
          .comment("Internal energy (FE) capacity of the Laser Turret.")
          .defineInRange("turret.capacity", 1000000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.IntValue TURRET_COOLDOWN_TICKS = BUILDER
          .comment("Cooldown (ticks) between Laser Turret shots.")
          .defineInRange("turret.cooldownTicks", 20, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.BooleanValue TURRET_ATTACK_PLAYERS = BUILDER
          .comment("Whether turrets may also target players (respects Mekanism Security Desk of the owner).")
          .define("turret.attackPlayers", true);

    public static final ModConfigSpec.DoubleValue CHEMICAL_TURRET_RANGE = BUILDER
          .comment("Target search range of the Chemical Turret.")
          .defineInRange("chemicalTurret.range", 12.0, 2.0, 64.0);

    public static final ModConfigSpec.DoubleValue CHEMICAL_TURRET_DAMAGE = BUILDER
          .comment("Damage dealt by a Chemical Turret shot.")
          .defineInRange("chemicalTurret.damage", 4.0, 0.0, 1000.0);

    public static final ModConfigSpec.IntValue CHEMICAL_TURRET_POISON_TICKS = BUILDER
          .comment("Duration (ticks) of the poison applied by a Chemical Turret shot.")
          .defineInRange("chemicalTurret.poisonTicks", 100, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue CHEMICAL_TURRET_POISON_AMPLIFIER = BUILDER
          .comment("Amplifier of the poison applied by a Chemical Turret shot (0 = Poison I).")
          .defineInRange("chemicalTurret.poisonAmplifier", 1, 0, 4);

    public static final ModConfigSpec.LongValue CHEMICAL_TURRET_ENERGY_PER_SHOT = BUILDER
          .comment("Energy (FE) consumed per Chemical Turret shot.")
          .defineInRange("chemicalTurret.energyPerShot", 8000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.LongValue CHEMICAL_TURRET_CAPACITY = BUILDER
          .comment("Internal energy (FE) capacity of the Chemical Turret.")
          .defineInRange("chemicalTurret.capacity", 1000000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.IntValue CHEMICAL_TURRET_COOLDOWN_TICKS = BUILDER
          .comment("Cooldown (ticks) between Chemical Turret shots.")
          .defineInRange("chemicalTurret.cooldownTicks", 40, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue RESONANCE_TURRET_RANGE = BUILDER
          .comment("Target search range of the Resonance Turret.")
          .defineInRange("resonanceTurret.range", 16.0, 2.0, 64.0);

    public static final ModConfigSpec.DoubleValue RESONANCE_TURRET_DAMAGE_PERCENT = BUILDER
          .comment("Fraction of the target's max health dealt as armor-ignoring damage by a Resonance Turret shot.")
          .defineInRange("resonanceTurret.damagePercent", 0.05, 0.0, 1.0);

    public static final ModConfigSpec.LongValue RESONANCE_TURRET_ENERGY_PER_SHOT = BUILDER
          .comment("Energy (FE) consumed per Resonance Turret shot.")
          .defineInRange("resonanceTurret.energyPerShot", 50000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.LongValue RESONANCE_TURRET_CAPACITY = BUILDER
          .comment("Internal energy (FE) capacity of the Resonance Turret.")
          .defineInRange("resonanceTurret.capacity", 5000000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.IntValue RESONANCE_TURRET_COOLDOWN_TICKS = BUILDER
          .comment("Cooldown (ticks) between Resonance Turret shots.")
          .defineInRange("resonanceTurret.cooldownTicks", 100, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue RAILGUN_DAMAGE = BUILDER
          .comment("Damage dealt by a Railgun shot (ignores armor).")
          .defineInRange("railgun.damage", 25.0, 0.0, 10000.0);

    public static final ModConfigSpec.LongValue RAILGUN_ENERGY_PER_SHOT = BUILDER
          .comment("Energy (FE) consumed per Railgun shot.")
          .defineInRange("railgun.energyPerShot", 40000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.LongValue RAILGUN_CAPACITY = BUILDER
          .comment("Internal energy (FE) capacity of the Railgun.")
          .defineInRange("railgun.capacity", 2000000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.IntValue RAILGUN_COOLDOWN_TICKS = BUILDER
          .comment("Cooldown (ticks) between Railgun shots.")
          .defineInRange("railgun.cooldownTicks", 30, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue RAILGUN_RANGE = BUILDER
          .comment("Maximum Railgun beam range.")
          .defineInRange("railgun.range", 64.0, 8.0, 256.0);

    public static final ModConfigSpec.IntValue RAILGUN_MAX_TARGETS = BUILDER
          .comment("Maximum targets pierced by a single Railgun shot.")
          .defineInRange("railgun.maxTargets", 3, 1, 32);

    public static final ModConfigSpec.IntValue RAILGUN_CHARGE_TICKS = BUILDER
          .comment("Ticks of charging needed for the Railgun mega shot to reach full power.")
          .defineInRange("railgun.chargeTicks", 40, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue RAILGUN_CHARGE_MAX_MULTIPLIER = BUILDER
          .comment("Damage/energy multiplier of a fully charged Railgun mega shot (also pierces extra targets).")
          .defineInRange("railgun.chargeMaxMultiplier", 3.0, 1.0, 100.0);

    public static final ModConfigSpec.IntValue RAILGUN_CHARGE_EXTRA_TARGETS = BUILDER
          .comment("Extra targets pierced by a fully charged Railgun mega shot.")
          .defineInRange("railgun.chargeExtraTargets", 9, 0, 64);

    public static final ModConfigSpec.IntValue GAUSS_PELLETS = BUILDER
          .comment("Pellets fired per Gauss Shotgun shot.")
          .defineInRange("gauss.pellets", 8, 1, 32);

    public static final ModConfigSpec.DoubleValue GAUSS_DAMAGE_PER_PELLET = BUILDER
          .comment("Damage dealt by each Gauss Shotgun pellet (ignores armor).")
          .defineInRange("gauss.damagePerPellet", 4.0, 0.0, 1000.0);

    public static final ModConfigSpec.DoubleValue GAUSS_SPREAD = BUILDER
          .comment("Random spread applied to each Gauss Shotgun pellet.")
          .defineInRange("gauss.spread", 0.12, 0.0, 2.0);

    public static final ModConfigSpec.DoubleValue GAUSS_RANGE = BUILDER
          .comment("Maximum range of a Gauss Shotgun pellet.")
          .defineInRange("gauss.range", 24.0, 4.0, 128.0);

    public static final ModConfigSpec.LongValue GAUSS_ENERGY_PER_SHOT = BUILDER
          .comment("Energy (FE) consumed per Gauss Shotgun shot.")
          .defineInRange("gauss.energyPerShot", 12000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.LongValue GAUSS_CAPACITY = BUILDER
          .comment("Internal energy (FE) capacity of the Gauss Shotgun.")
          .defineInRange("gauss.capacity", 1000000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.IntValue GAUSS_COOLDOWN_TICKS = BUILDER
          .comment("Cooldown (ticks) between Gauss Shotgun shots.")
          .defineInRange("gauss.cooldownTicks", 25, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue DRONE_HEALTH = BUILDER
          .comment("Max health of the Turret Drone.")
          .defineInRange("drone.health", 20.0, 1.0, 1000.0);

    public static final ModConfigSpec.DoubleValue DRONE_DAMAGE = BUILDER
          .comment("Damage dealt by a Turret Drone shot.")
          .defineInRange("drone.damage", 6.0, 0.0, 1000.0);

    public static final ModConfigSpec.DoubleValue DRONE_RANGE = BUILDER
          .comment("Target search range of the Turret Drone.")
          .defineInRange("drone.range", 16.0, 2.0, 64.0);

    public static final ModConfigSpec.LongValue DRONE_ENERGY_PER_SHOT = BUILDER
          .comment("Energy (FE) consumed per Turret Drone shot (also the minimum energy required to deploy).")
          .defineInRange("drone.energyPerShot", 2000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.LongValue DRONE_CAPACITY = BUILDER
          .comment("Internal energy (FE) capacity of the Turret Drone.")
          .defineInRange("drone.capacity", 1000000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.IntValue DRONE_COOLDOWN_TICKS = BUILDER
          .comment("Cooldown (ticks) between Turret Drone shots.")
          .defineInRange("drone.cooldownTicks", 30, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue PLASMA_RIFLE_DAMAGE = BUILDER
          .comment("Damage dealt by a Plasma Rifle shot.")
          .defineInRange("plasmaRifle.damage", 9.0, 0.0, 10000.0);

    public static final ModConfigSpec.LongValue PLASMA_RIFLE_ENERGY_PER_SHOT = BUILDER
          .comment("Energy (FE) consumed per Plasma Rifle shot.")
          .defineInRange("plasmaRifle.energyPerShot", 8000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.LongValue PLASMA_RIFLE_CAPACITY = BUILDER
          .comment("Internal energy (FE) capacity of the Plasma Rifle.")
          .defineInRange("plasmaRifle.capacity", 1000000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.IntValue PLASMA_RIFLE_COOLDOWN_TICKS = BUILDER
          .comment("Cooldown (ticks) between Plasma Rifle shots.")
          .defineInRange("plasmaRifle.cooldownTicks", 8, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue PLASMA_RIFLE_RANGE = BUILDER
          .comment("Maximum Plasma Rifle beam range.")
          .defineInRange("plasmaRifle.range", 48.0, 8.0, 256.0);

    public static final ModConfigSpec.IntValue PLASMA_RIFLE_FIRE_TICKS = BUILDER
          .comment("Fire ticks applied to targets hit by the Plasma Rifle.")
          .defineInRange("plasmaRifle.fireTicks", 60, 0, Integer.MAX_VALUE);


    public static final ModConfigSpec.DoubleValue MINIGUN_DAMAGE = BUILDER
          .comment("Damage dealt by each Minigun shot.")
          .defineInRange("minigun.damage", 3.5, 0.0, 10000.0);

    public static final ModConfigSpec.LongValue MINIGUN_ENERGY_PER_SHOT = BUILDER
          .comment("Energy (FE) consumed per Minigun shot.")
          .defineInRange("minigun.energyPerShot", 900L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.LongValue MINIGUN_CAPACITY = BUILDER
          .comment("Internal energy (FE) capacity of the Minigun.")
          .defineInRange("minigun.capacity", 1500000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.IntValue MINIGUN_SPINUP_TICKS = BUILDER
          .comment("Spin-up time (ticks) before the Minigun starts firing.")
          .defineInRange("minigun.spinupTicks", 30, 0, 200);

    public static final ModConfigSpec.IntValue MINIGUN_FIRE_INTERVAL = BUILDER
          .comment("Interval (ticks) between Minigun shots while firing.")
          .defineInRange("minigun.fireInterval", 3, 1, 40);

    public static final ModConfigSpec.DoubleValue MINIGUN_RANGE = BUILDER
          .comment("Maximum Minigun beam range.")
          .defineInRange("minigun.range", 40.0, 8.0, 256.0);

    public static final ModConfigSpec.LongValue GRENADE_LAUNCHER_ENERGY_PER_SHOT = BUILDER
          .comment("Energy (FE) consumed per Grenade Launcher shot.")
          .defineInRange("grenadeLauncher.energyPerShot", 500L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.LongValue GRENADE_LAUNCHER_CAPACITY = BUILDER
          .comment("Internal energy (FE) capacity of the Grenade Launcher.")
          .defineInRange("grenadeLauncher.capacity", 500000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.IntValue GRENADE_LAUNCHER_COOLDOWN_TICKS = BUILDER
          .comment("Cooldown (ticks) between Grenade Launcher shots.")
          .defineInRange("grenadeLauncher.cooldownTicks", 18, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue GRENADE_LAUNCHER_VELOCITY = BUILDER
          .comment("Launch speed of a fired grenade (blocks per tick).")
          .defineInRange("grenadeLauncher.velocity", 1.35, 0.1, 8.0);

    public static final ModConfigSpec.DoubleValue URANIUM_ROUND_EXPLOSION = BUILDER
          .comment("Explosion radius of a Uranium capsule round (0 disables block damage).")
          .defineInRange("grenadeLauncher.uraniumExplosion", 1.8, 0.0, 8.0);

    public static final ModConfigSpec.IntValue URANIUM_ROUND_RADIATION_TICKS = BUILDER
          .comment("Duration (ticks) of the radiation zone left by a Uranium round.")
          .defineInRange("grenadeLauncher.uraniumRadiationTicks", 120, 0, 24000);

    public static final ModConfigSpec.DoubleValue FLAK_TURRET_RANGE = BUILDER
          .comment("Target search range of the Flak Turret.")
          .defineInRange("flakTurret.range", 28.0, 4.0, 128.0);

    public static final ModConfigSpec.DoubleValue FLAK_TURRET_DAMAGE = BUILDER
          .comment("Damage dealt by a Flak Turret burst to living targets.")
          .defineInRange("flakTurret.damage", 6.0, 0.0, 10000.0);

    public static final ModConfigSpec.LongValue FLAK_TURRET_ENERGY_PER_SHOT = BUILDER
          .comment("Energy (FE) consumed per Flak Turret burst.")
          .defineInRange("flakTurret.energyPerShot", 1500L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.LongValue FLAK_TURRET_CAPACITY = BUILDER
          .comment("Internal energy (FE) capacity of the Flak Turret.")
          .defineInRange("flakTurret.capacity", 1000000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.IntValue FLAK_TURRET_COOLDOWN_TICKS = BUILDER
          .comment("Cooldown (ticks) between Flak Turret bursts.")
          .defineInRange("flakTurret.cooldownTicks", 4, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue FLAK_TURRET_ROCKET_EXPLOSION = BUILDER
          .comment("Explosion radius of a Flak Turret rocket (no block damage).")
          .defineInRange("flakTurret.rocketExplosion", 1.5, 0.0, 8.0);

    public static final ModConfigSpec.LongValue BLADES_ENERGY_PER_TICK = BUILDER
          .comment("Energy (FE) consumed per tick while Wrist Energy Blades are active.")
          .defineInRange("blades.energyPerTick", 40L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue BLADES_DAMAGE_BONUS = BUILDER
          .comment("Extra melee damage dealt while Wrist Energy Blades are active.")
          .defineInRange("blades.damageBonus", 6.0, 0.0, 10000.0);

    public static final ModConfigSpec.LongValue BLADES_ENERGY_PER_HIT = BUILDER
          .comment("Energy (FE) consumed per melee hit while Wrist Energy Blades are active.")
          .defineInRange("blades.energyPerHit", 400L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.LongValue ROCKETS_ENERGY_PER_SHOT = BUILDER
          .comment("Energy (FE) consumed per Shoulder Rocket salvo.")
          .defineInRange("rockets.energyPerShot", 60000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.IntValue ROCKETS_PER_SALVO = BUILDER
          .comment("Guided rockets consumed from the player inventory per salvo.")
          .defineInRange("rockets.perSalvo", 2, 1, 8);

    public static final ModConfigSpec.IntValue ROCKETS_COOLDOWN_TICKS = BUILDER
          .comment("Cooldown (ticks) between Shoulder Rocket salvos.")
          .defineInRange("rockets.cooldownTicks", 80, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue ROCKETS_EXPLOSION_RADIUS = BUILDER
          .comment("Explosion radius of a Shoulder Rocket (small block damage).")
          .defineInRange("rockets.explosionRadius", 1.7, 0.0, 8.0);

    public static final ModConfigSpec.LongValue CELL_UNIT_ENERGY = BUILDER
          .comment("Energy (FE) capacity added to a weapon per installed Extended Cell Unit.")
          .defineInRange("cellUnit.energy", 2000000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue AMPLIFIER_UNIT_DAMAGE_PERCENT = BUILDER
          .comment("Damage increase (fraction, 0.25 = +25%) per installed Attack Amplifier Unit.")
          .defineInRange("amplifierUnit.damagePercent", 0.25, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue AMMO_POLONIUM_DOSE = BUILDER
          .comment("Radiation dose (Sv) applied to each target hit by a shot that consumed a Polonium Canister dose.")
          .defineInRange("ammoInjector.poloniumDose", 0.05, 0.0, 1000.0);

    public static final ModConfigSpec.DoubleValue AMMO_YELLOWCAKE_DOSE = BUILDER
          .comment("Radiation dose (Sv) applied to each target hit by a shot that consumed a Yellowcake Canister dose.")
          .defineInRange("ammoInjector.yellowcakeDose", 0.02, 0.0, 1000.0);

    public static final ModConfigSpec.IntValue AMMO_INCENDIARY_FIRE_TICKS = BUILDER
          .comment("Fire ticks applied to targets hit by a shot that consumed an Incendiary Canister dose.")
          .defineInRange("ammoInjector.incendiaryFireTicks", 200, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue AMMO_CRYO_TICKS = BUILDER
          .comment("Duration (ticks) of the slowdown applied by a Cryo Canister dose.")
          .defineInRange("ammoInjector.cryoTicks", 100, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue AMMO_CRYO_AMPLIFIER = BUILDER
          .comment("Amplifier of the slowdown applied by a Cryo Canister dose (0 = Slowness I).")
          .defineInRange("ammoInjector.cryoAmplifier", 2, 0, 4);

    public static final ModConfigSpec.DoubleValue KINETIC_ENERGY_PER_DAMAGE = BUILDER
          .comment("Energy (FE) generated per point of damage taken by a player wearing a Kinetic Accumulator.")
          .defineInRange("kinetic.energyPerDamage", 50.0, 0.0, 10000.0);

    public static final ModConfigSpec.LongValue CLOAK_ENERGY_PER_TICK = BUILDER
          .comment("Energy (FE) consumed per tick while the Photon Cloak is active.")
          .defineInRange("cloak.energyPerTick", 100L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.IntValue CLOAK_LOCKOUT_TICKS = BUILDER
          .comment("Ticks the Photon Cloak is disabled after taking damage from an attacker.")
          .defineInRange("cloak.lockoutTicks", 100, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue AMMO_POISON_TICKS = BUILDER
          .comment("Duration (ticks) of the poison applied by a Poison ammo dose.")
          .defineInRange("ammoInjector.poisonTicks", 100, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue AMMO_POISON_AMPLIFIER = BUILDER
          .comment("Amplifier of the poison applied by a Poison ammo dose (0 = Poison I).")
          .defineInRange("ammoInjector.poisonAmplifier", 1, 0, 4);

    public static final ModConfigSpec.DoubleValue AMMO_ACID_DAMAGE = BUILDER
          .comment("Bonus damage dealt by an Acid ammo dose.")
          .defineInRange("ammoInjector.acidDamage", 4.0, 0.0, 1000.0);

    public static final ModConfigSpec.IntValue AMMO_ACID_WEAKNESS_TICKS = BUILDER
          .comment("Duration (ticks) of the weakness applied by an Acid ammo dose.")
          .defineInRange("ammoInjector.acidWeaknessTicks", 100, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.LongValue CARTRIDGE_CAPACITY = BUILDER
          .comment("Chemical capacity (mB) of a Chemical Cartridge.")
          .defineInRange("cartridge.capacity", 2000L, 100L, Long.MAX_VALUE);

    public static final ModConfigSpec.LongValue CARTRIDGE_MILLIBUCKETS_PER_SHOT = BUILDER
          .comment("Chemical (mB) consumed from a Chemical Cartridge per shot.")
          .defineInRange("cartridge.millibucketsPerShot", 50L, 1L, Long.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue AMMO_EXPLOSIVE_POWER = BUILDER
          .comment("Explosion power of an Explosive Canister dose (blocks are never destroyed).")
          .defineInRange("ammoInjector.explosivePower", 1.5, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue TASER_DAMAGE = BUILDER
          .comment("Damage dealt by a Taser shot.")
          .defineInRange("taser.damage", 2.0, 0.0, 1000.0);

    public static final ModConfigSpec.DoubleValue TASER_RANGE = BUILDER
          .comment("Maximum range (blocks) of a Taser shot.")
          .defineInRange("taser.range", 7.0, 1.0, 64.0);

    public static final ModConfigSpec.IntValue TASER_COOLDOWN_TICKS = BUILDER
          .comment("Cooldown (ticks) between Taser shots.")
          .defineInRange("taser.cooldownTicks", 80, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue TASER_STUN_TICKS = BUILDER
          .comment("Duration (ticks) a player is knocked down by a Taser hit.")
          .defineInRange("taser.stunTicks", 60, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.BooleanValue SHOW_BARRIER_VISUAL = BUILDER
          .comment("Render the energy shield visual around players with an enabled Barrier Unit (can be disabled for performance).")
          .define("barrier.showVisual", true);

    public static final ModConfigSpec.DoubleValue AA_CANNON_TURRET_RANGE = BUILDER
          .comment("Target search range of the AA Cannon Turret.")
          .defineInRange("aaCannonTurret.range", 48.0, 4.0, 128.0);

    public static final ModConfigSpec.DoubleValue AA_CANNON_TURRET_DAMAGE = BUILDER
          .comment("Damage dealt by an AA Cannon Turret shot.")
          .defineInRange("aaCannonTurret.damage", 6.0, 0.0, 10000.0);

    public static final ModConfigSpec.LongValue AA_CANNON_TURRET_ENERGY_PER_SHOT = BUILDER
          .comment("Energy (FE) consumed per AA Cannon Turret shot.")
          .defineInRange("aaCannonTurret.energyPerShot", 1200L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.LongValue AA_CANNON_TURRET_CAPACITY = BUILDER
          .comment("Internal energy (FE) capacity of the AA Cannon Turret.")
          .defineInRange("aaCannonTurret.capacity", 200000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.IntValue AA_CANNON_TURRET_COOLDOWN_TICKS = BUILDER
          .comment("Cooldown (ticks) between AA Cannon Turret shots.")
          .defineInRange("aaCannonTurret.cooldownTicks", 15, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.LongValue SPRAYER_CAPACITY = BUILDER
          .comment("Internal energy (FE) capacity of the Chemical Sprayer.")
          .defineInRange("sprayer.capacity", 200000L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.LongValue SPRAYER_ENERGY_PER_SHOT = BUILDER
          .comment("Energy (FE) consumed per Chemical Sprayer spray.")
          .defineInRange("sprayer.energyPerShot", 800L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.IntValue SPRAYER_COOLDOWN_TICKS = BUILDER
          .comment("Cooldown (ticks) between Chemical Sprayer sprays.")
          .defineInRange("sprayer.cooldownTicks", 30, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue SPRAYER_RANGE = BUILDER
          .comment("Maximum reach (blocks) of the Chemical Sprayer gas cone.")
          .defineInRange("sprayer.range", 9.0, 1.0, 64.0);

    public static final ModConfigSpec.DoubleValue SPRAYER_DAMAGE = BUILDER
          .comment("Damage dealt by a Chemical Sprayer spray.")
          .defineInRange("sprayer.damage", 4.0, 0.0, 1000.0);

    public static final ModConfigSpec.IntValue SPRAYER_POISON_TICKS = BUILDER
          .comment("Duration (ticks) of the poison applied by the Chemical Sprayer.")
          .defineInRange("sprayer.poisonTicks", 200, 0, Integer.MAX_VALUE);








    public static final ModConfigSpec.IntValue RAILGUN_SLUG_COOLDOWN_TICKS = BUILDER
          .comment("Cooldown (ticks) after an Antimatter Slug railgun shot.")
          .defineInRange("railgunSlug.cooldownTicks", 200, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue RAILGUN_SLUG_EXPLOSION = BUILDER
          .comment("Explosion power of an Antimatter Slug impact (blocks are never destroyed).")
          .defineInRange("railgunSlug.explosion", 3.0, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue RAILGUN_SLUG_ENERGY_MULT = BUILDER
          .comment("Energy cost multiplier of an Antimatter Slug shot compared to a normal railgun shot.")
          .defineInRange("railgunSlug.energyMultiplier", 4.0, 1.0, 100.0);

    public static final ModConfigSpec.IntValue GAS_GRENADE_DURATION_TICKS = BUILDER
          .comment("Duration (ticks) of the chlorine cloud from a Gas Grenade.")
          .defineInRange("gasGrenade.durationTicks", 300, 20, 12000);

    public static final ModConfigSpec.DoubleValue GAS_GRENADE_RADIUS = BUILDER
          .comment("Effect radius (blocks) of the chlorine cloud.")
          .defineInRange("gasGrenade.radius", 4.0, 1.0, 32.0);

    public static final ModConfigSpec.DoubleValue GAS_GRENADE_DAMAGE = BUILDER
          .comment("Damage dealt per second by the chlorine cloud.")
          .defineInRange("gasGrenade.damage", 2.0, 0.0, 100.0);

    public static final ModConfigSpec.IntValue GAS_GRENADE_POISON_TICKS = BUILDER
          .comment("Duration (ticks) of the poison applied by the chlorine cloud.")
          .defineInRange("gasGrenade.poisonTicks", 200, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue SHIELD_RATIO = BUILDER
          .comment("Damage absorption ratio of one Antimatter Shield module.")
          .defineInRange("antimatterShield.ratio", 0.75, 0.0, 1.0);

    public static final ModConfigSpec.LongValue SHIELD_ENERGY_PER_DAMAGE = BUILDER
          .comment("Energy (FE) consumed per point of damage absorbed by the Antimatter Shield.")
          .defineInRange("antimatterShield.energyPerDamage", 40L, 0L, Long.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue EFFICIENCY_UNIT_REDUCTION = BUILDER
          .comment("Energy cost reduction per installed Efficiency Unit (0.1 = -10% per unit).")
          .defineInRange("efficiencyUnit.reduction", 0.10, 0.0, 1.0);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private MekaArsenalConfig() {
    }
}
