package com.denmoth.iepondered.scenes;

import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.common.blocks.metal.TeslaCoilBlockEntity;
import blusunrize.immersiveengineering.common.blocks.metal.TurretBlockEntity;
import blusunrize.immersiveengineering.common.blocks.metal.TurretGunBlockEntity;
import blusunrize.immersiveengineering.common.entities.FluorescentTubeEntity;
import com.denmoth.ponderedlib.Actor;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Field;
import java.util.function.Supplier;

public class DefenseScenes {
	private static final String LEVER = "minecraft:lever[face=floor,facing=east]";
	private static final Field TARGET = ObfuscationReflectionHelper.findField(TurretBlockEntity.class, "target");

	static void faraday(Actor actor) {
		actor.wear(EquipmentSlot.HEAD, Kit.stack("armor_faraday_helmet")).wear(EquipmentSlot.CHEST, Kit.stack("armor_faraday_chestplate"))
				.wear(EquipmentSlot.LEGS, Kit.stack("armor_faraday_leggings")).wear(EquipmentSlot.FEET, Kit.stack("armor_faraday_boots"));
	}

	private static void strike(Kit k, Vec3 coil, Actor victim) {
		k.bolt(() -> coil, victim::chest);
		k.puff(ParticleTypes.ELECTRIC_SPARK, coil, Vec3.ZERO, 3, 4);
	}

	public static void teslaCoil(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "tesla_coil", "Defending an area with the Tesla Coil", 9, .62f);
		BlockPos pos = new BlockPos(5, 1, 5);
		Vec3 coil = new Vec3(5.5, 3, 5.5);
		k.set("tesla_coil[facing=up,multiblockslave=false]", 5, 1, 5).set("tesla_coil[facing=up,multiblockslave=true]", 5, 2, 5).show(5, 1, 5, 5, 2, 5).idle(10);
		k.key(5, 2, 5).place("connector_hv[facing=south]", 5, 1, 4);
		BlockPos from = EnergyScenes.source(k, "hv", 8, 1);
		k.wire(WireType.STEEL, from, new BlockPos(5, 1, 4));
		k.idle(20).say("The Tesla Coil consumes a large amount of energy");
		k.place(LEVER, 4, 1, 5);
		for (int[] t : new int[][]{{7, 7}, {2, 8}})
			s.world().createEntity(level -> {
				FluorescentTubeEntity tube = new FluorescentTubeEntity(level, Kit.stack("fluorescent_tube"), 45);
				tube.moveTo(t[0] + .5, 1, t[1] + .5);
				return tube;
			});
		k.idle(10).key(5, 2, 5).toggle(new BlockPos(4, 1, 5));
		s.world().modifyBlockEntity(pos, TeslaCoilBlockEntity.class, be -> {
			be.energyStorage.setStoredEnergy(1000);
			((PonderLevel) be.getLevel()).getEntityList()
					.forEach(e -> {
						if (e instanceof FluorescentTubeEntity tube)
							tube.onHit(be, false);
					});
		});
		k.talk("A Redstone signal will arm it. Fluorescent Tubes nearby light up as well");
		for (Vec3 ground : new Vec3[]{new Vec3(2.5, 1, 3.5), new Vec3(7.5, 1, 3), new Vec3(4, 1, 8)})
			k.bolt(() -> coil, () -> ground).idle(30);
		k.key(3, 2, 3);
		Actor[] mob = {Actor.zombie(k, .5, .5, -45), Actor.zombie(k, -.5, 3.5, -90), Actor.zombie(k, 3, -.5, 0)};
		mob[0].go(3, 1, 3, .04);
		mob[1].go(2.5, 1, 4.5, .04);
		mob[2].go(4.5, 1, 2.5, .04);
		k.idle(25).talk("Any creature within 6 blocks will be struck, including its owner");
		for (int round = 0; round < 2; round++)
			for (Actor zombie : mob) {
				strike(k, coil, zombie);
				if (round == 0)
					zombie.hurt();
				else
					zombie.die();
				k.idle(18);
			}
		k.idle(30).key(5, 2, 5).hand("screwdriver", 5, 2, 5).toggle(new BlockPos(4, 1, 5)).say("While it is off, Sneak and Right-click with a Screwdriver to halve its range and energy use");
		k.toggle(new BlockPos(4, 1, 5));
		Actor engineer = Actor.player(k, 0, 1, 2, -90);
		faraday(engineer);
		k.key(3, 2, 3);
		engineer.walk(3.2, 1, 3.6);
		k.talk("In this mode, a full Faraday Suit protects from its discharges");
		for (int i = 0; i < 4; i++) {
			strike(k, coil, engineer);
			k.idle(22);
		}
	}

	private static final BlockPos TURRET = new BlockPos(3, 1, 4);

	private static Kit turret(Kit k, String id) {
		k.set(id + "[facing=north,multiblockslave=false]", 3, 1, 4).set(id + "[facing=north,multiblockslave=true]", 3, 2, 4);
		k.show(3, 1, 4, 3, 2, 4).idle(10).place("connector_lv[facing=west]", 4, 1, 4);
		BlockPos from = EnergyScenes.source(k, "lv", 6, 4);
		k.wire(WireType.COPPER, from, new BlockPos(4, 1, 4));
		k.place(LEVER, 2, 1, 4).idle(10).toggle(new BlockPos(2, 1, 4));
		return k.key(3, 2, 4);
	}

	private static Vec3 muzzle(Actor target) {
		Vec3 gun = new Vec3(3.5, 2.375, 4.5);
		return gun.add(target.chest().subtract(gun).normalize());
	}

	/** Makes the turret follow its target; null to let go. */
	private static void aim(Kit k, Actor target) {
		k.s.world().modifyBlockEntity(TURRET, TurretBlockEntity.class, be -> {
			try {
				TARGET.set(be, target == null ? null : target.body());
			} catch (IllegalAccessException e) {
				throw new IllegalStateException(e);
			}
		});
	}

	private static void shoot(Kit k, Actor target) {
		k.s.world().modifyBlockEntity(TURRET, TurretGunBlockEntity.class, be -> be.cycleRender = 5);
		shot(k, () -> muzzle(target), target);
	}

	/** One bullet, flash included. */
	static void shot(Kit k, Supplier<Vec3> from, Actor target) {
		k.tracer(from, target::chest, 0xffb020);
		k.s.addInstruction(scene -> {
			Vec3 at = from.get();
			for (int i = 0; i < 4; i++)
				scene.getWorld().addParticle(i < 2 ? ParticleTypes.FLAME : ParticleTypes.SMOKE, at.x, at.y, at.z, 0, .02 * i, 0);
		});
		target.hurt();
	}

	public static void turretGun(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = turret(new Kit(s, u, "turret_gun", "Defending an area with the Gun Turret", 7, .8f), "turret_gun");
		Actor first = Actor.zombie(k, 5.5, -.5, 0), second = Actor.zombie(k, -.5, 1.5, -90);
		k.talk("Given energy and a Redstone signal, Turrets attack nearby enemies");
		first.go(4.5, 1, 1.5, .03);
		second.go(1.5, 1, 2, .025);
		aim(k, first);
		k.idle(25);
		for (Actor target : new Actor[]{first, second}) {
			aim(k, target);
			k.idle(8);
			for (int i = 0; i < 4; i++) {
				shoot(k, target);
				if (i == 3)
					target.die();
				k.idle(9);
			}
		}
		aim(k, null);
		k.idle(20).set("minecraft:hopper[facing=north]", 3, 1, 5).set("minecraft:chest[facing=north]", 3, 2, 5);
		k.key(3, 1, 5).show(3, 1, 5, 3, 2, 5).idle(5).hand("bullet_casull", 3, 2, 5).say("The Gun Turret has to be supplied with cartridges through its back or bottom");
		k.key(3, 2, 4).hand(null, 3, 2, 4).say("Its owner can Right-click it to choose which targets to attack");
	}

	/** A jet from a chemthrower. */
	static void spray(Kit k, Supplier<Vec3> from, Supplier<Vec3> to, int rgb, boolean burning, int ticks) {
		k.glow(ticks + 8, (brush, time) -> {
			Vec3 a = from.get(), b = to.get();
			for (int i = 0; i < 40; i++) {
				double left = time / 8 - i / 5d, way = ((left % 1) + 1) % 1;
				// nothing comes out before its time or once the jet has been shut off
				if (left < 0 && time < 8 && way > time / 8 || time > ticks && way < (time - ticks) / 8)
					continue;
				double wide = .03 + way * .22, turn = i * 2.4;
				brush.box(a.lerp(b, Math.min(1, way + i * .003)).add(Math.cos(turn) * wide, Math.sin(turn * 1.7) * wide - way * way * .25, Math.sin(turn) * wide),
						.05, .05, .05, 0xd8000000 | rgb);
			}
		});
		for (int i = 0; i < ticks; i++) {
			if (burning)
				k.s.addInstruction(scene -> {
					Vec3 at = from.get(), way = to.get().subtract(at).normalize().scale(.25);
					for (int n = 0; n < 2; n++)
						scene.getWorld().addParticle(ParticleTypes.FLAME, at.x, at.y, at.z, way.x + (Math.random() - .5) * .06,
								way.y + (Math.random() - .5) * .06, way.z + (Math.random() - .5) * .06);
				});
			k.idle(1);
		}
	}

	public static void turretChem(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = turret(new Kit(s, u, "turret_chem", "Defending an area with the Chemthrower Turret", 7, .8f), "turret_chem");
		k.pipe(new BlockPos(3, 1, 5), Direction.NORTH, Direction.SOUTH).show(3, 1, 5, 3, 1, 5).place("metal_barrel", 3, 1, 6);
		k.idle(5).key(3, 1, 5).flow(0xc8a030, 3, 1, 6, 3, 1, 4.3);
		k.say("The Chemthrower Turret is supplied with fluid through its back or bottom");
		Actor first = Actor.zombie(k, 4.5, -.5, 0);
		first.go(4, 1, 1, .04);
		aim(k, first);
		k.idle(25).key(3, 2, 4).talk("It sprays the fluid at nearby enemies");
		spray(k, () -> muzzle(first), first::chest, 0xc8a030, false, 60);
		k.idle(25).key(3, 2, 4).hand(null, 3, 2, 4).idle(30).talk("In its menu, flammable fluids can be set to ignite");
		Actor second = Actor.zombie(k, -.5, 1.5, -90);
		second.go(1.5, 1, 1.5, .04);
		first.burn();
		spray(k, () -> muzzle(first), first::chest, 0xc8a030, true, 30);
		first.die();
		aim(k, second);
		second.burn();
		spray(k, () -> muzzle(second), second::chest, 0xc8a030, true, 40);
		second.die();
		aim(k, null);
		k.idle(40);
	}

	public static void razorWire(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "razor_wire", "Defending an area with Razor Wire", 7, .85f);
		for (int x = 0; x < 7; x++)
			k.place("razor_wire[facing=north]", x, 1, 3);
		k.key(3, 1, 3);
		Actor zombie = Actor.zombie(k, 3.5, .2, 0);
		zombie.go(3.5, 1, 2.6, .06);
		k.idle(40);
		zombie.go(3.5, 1, 3.6, .008);
		k.talk("Razor Wire slows down and hurts anyone who tries to get through");
		for (int i = 0; i < 4; i++) {
			zombie.hurt();
			k.idle(25);
		}
		k.key(6, 1, 3);
		BlockPos from = EnergyScenes.source(k, "lv", 6, 6);
		k.wire(WireType.COPPER, from, new BlockPos(5, 1, 3));
		k.idle(20).talk("Low voltage Wires will electrify it, making it hurt even more");
		for (int i = 0; i < 3; i++) {
			k.bolt(() -> new Vec3(4.5, 1.4, 3.5), zombie::chest).bolt(() -> new Vec3(2.5, 1.4, 3.5), zombie::chest);
			zombie.hurt();
			k.idle(16);
		}
		zombie.die();
		k.idle(60).key(2, 1, 3).hand("wirecutter", 2, 1, 3).idle(15);
		s.world().destroyBlock(new BlockPos(2, 1, 3));
		k.say("It can only be removed safely with Wire Cutters");
	}
}
