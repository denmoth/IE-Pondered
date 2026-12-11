package com.denmoth.iepondered.scenes;

import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.CrusherLogic;
import com.denmoth.ponderedlib.Actor;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public class EnergyScenes {
	// "down" is the side a connector is attached by
	static final String LV = "connector_lv[facing=down]", HEATER = "furnace_heater[facing=up,active=";
	private static final String LEVER = "minecraft:lever[face=floor,facing=east]", RS = "connector_redstone[facing=down]";

	private static BlockPos at(int x, int y, int z) {
		return new BlockPos(x, y, z);
	}

	/** An accumulator with a connector on top, to stand for wherever the energy comes from. */
	static BlockPos source(Kit k, String tier, int x, int z) {
		k.place("capacitor_" + tier, x, 1, z).place("connector_" + tier + "[facing=down]", x, 2, z);
		return at(x, 2, z);
	}

	/** A heater with a furnace on either side, going with its energy. */
	private static void heat(Kit k, boolean on) {
		k.set(HEATER + on + "]", 1, 1, 3);
		for (int z = 2; z < 5; z += 2)
			k.set("minecraft:furnace[facing=west,lit=" + on + "]", 1, 1, z);
	}

	public static void wiring(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "wiring", "Transferring energy using Wires", 7, .85f);
		heat(k, false);
		BlockPos from = source(k, "lv", 6, 3), to = at(1, 2, 3);
		k.show(1, 1, 2, 1, 1, 4).idle(5).place(LV, 1, 2, 3);
		k.key(6, 2, 3).say("Connectors allow blocks to exchange energy over Wires");
		k.key(6, 2, 3);
		Actor engineer = Actor.everywhere() ? Actor.player(k, 5.5, 1, 2, 0).hold(Kit.stack("wirecoil_copper")).look(-45) : null;
		k.idle(8).hand("wirecoil_copper", 6, 2, 3);
		if (engineer != null)
			engineer.swing();
		k.idle(12);
		if (engineer != null)
			engineer.walk(2.2, 1, 2).look(45);
		k.hand("wirecoil_copper", 1, 2, 3);
		if (engineer != null)
			engineer.swing();
		WireElement wire = k.wire(WireType.COPPER, from, to);
		k.idle(20);
		heat(k, true);
		k.focus(4, 2, 3).say("Right-click two Connectors with a Wire Coil to link them together");
		if (engineer != null)
			engineer.leave();
		k.key(4, 2, 3).place("minecraft:oak_planks", 4, 1, 3).place("minecraft:oak_planks", 4, 2, 3).idle(4).visible(wire, false);
		heat(k, false);
		k.item("wirecoil_copper", 4, 2.6, 2.2, 4, 1, 1.4).say("Blocks in its path will break the Wire");
		s.world().destroyBlock(at(4, 2, 3));
		s.world().destroyBlock(at(4, 1, 3));
		k.hide(4, 1, 3, 4, 2, 3).idle(15).visible(wire, true);
		heat(k, true);
		k.key(4, 2, 3).talk("Wires can only carry so much energy. When overloaded, they will burn up");
		k.idle(45);
		for (int x = 2; x < 6; x++)
			k.puff(ParticleTypes.FLAME, new Vec3(x + .5, 2.3, 3.5), Vec3.ZERO, 1, 15).puff(ParticleTypes.SMOKE, new Vec3(x + .5, 2.4, 3.5), new Vec3(0, .05, 0), 1, 25);
		k.idle(15).visible(wire, false);
		heat(k, false);
		k.idle(60);
	}

	public static void relays(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "relays", "Extending Wires using Relays", 9, .58f);
		BlockPos from = source(k, "lv", 8, 5);
		for (int x = 5; x > 0; x -= 4)
			k.post("treated", x, 5).place("connector_lv_relay[facing=down]", x, 5, 5);
		k.key(5, 5, 5).wire(WireType.COPPER, from, at(5, 5, 5));
		k.idle(10).wire(WireType.COPPER, at(5, 5, 5), at(1, 5, 5));
		k.idle(15).say("Relays hold up Wires without using any of the energy");
		k.key(1, 5, 5);
		for (int[] l : new int[][]{{0, 2}, {3, 2}, {1, 8}}) {
			k.place("electric_lantern[facing=down,active=false]", l[0], 1, l[1]);
			k.wire(WireType.COPPER, at(1, 5, 5), at(l[0], 1, l[1]));
			k.idle(15).lit(at(l[0], 1, l[1]), true);
		}
		k.say("Any number of Wires can meet at a single Relay");
		String[] tiers = {"lv", "mv", "hv"}, coils = {"wirecoil_copper", "wirecoil_electrum", "wirecoil_steel"};
		k.key(5, 2, 0);
		for (int i = 0; i < 3; i++)
			k.place("treated_wood_horizontal", 7 - 2 * i, 1, 0).place("connector_" + tiers[i] + "_relay[facing=down]", 7 - 2 * i, 2, 0);
		for (int i = 0; i < 3; i++)
			k.hand(coils[i], 7 - 2 * i, 2, 0);
		k.say("Like Connectors, each Relay only takes Wires of its own voltage");
		k.key(3, 2, 0).say("Wires of low and medium voltage reach 16 blocks far, high voltage reaches 32");
	}

	public static void voltage(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "voltage", "Understanding Voltage Tiers", 9, .58f);
		BlockPos low = source(k, "lv", 8, 1);
		k.post("treated", 1, 1, Direction.EAST).set("electric_lantern[facing=up,active=false]", 2, 3, 1).show(2, 3, 1, 2, 3, 1);
		k.key(2, 3, 1).wire(WireType.COPPER, low, at(2, 3, 1));
		k.idle(20).lit(at(2, 3, 1), true).say("Copper Wires carry low voltage, enough for lamps and small devices...");

		BlockPos medium = source(k, "mv", 8, 4);
		Machine press = new Machine(k, "metal_press", 1, 4, true).ready();
		press.place("connector_mv[facing=down]", 1, 3, 0);
		k.key(2, 2, 4).wire(WireType.ELECTRUM, medium, press.at(1, 3, 0));
		k.idle(20);
		MultiblockScenes.stamp(press);
		k.say("...Electrum Wires carry medium voltage for proper machines...");

		BlockPos high = source(k, "hv", 8, 7);
		Machine crusher = new Machine(k, "crusher", 0, 6, true).ready();
		crusher.place("connector_hv[facing=down]", 4, 2, 1);
		k.key(2, 3, 7).wire(WireType.STEEL, high, crusher.at(4, 2, 1));
		k.idle(20);
		crusher.run((CrusherLogic.State state, int age, PonderLevel level) -> MultiblockScenes.spinDrums(state, age * 18 % 360));
		for (int i = 0; i < 3; i++)
			crusher.item("minecraft:raw_iron", 2, 5, 1, 2, 2, 1).idle(12);
		k.say("...and Steel Wires carry high voltage for the most demanding ones");
		k.key(8, 2, 4).say("Every tier carries four times as much energy as the one before");
		k.key(8, 2, 1).hand("wirecoil_steel", 8, 2, 1).say(PonderPalette.RED, "Connectors only accept Wires of their own tier");
	}

	/** Energy of the higher voltage comes in at the left; the transformer's point 0 is the one for the lower. */
	private static WireElement transformer(Kit k, String block, String tier, WireType wire) {
		BlockPos from = source(k, tier, 6, 3);
		k.tall(block + "[facing=south]", 3, 1, 3, 3).show(3, 1, 3, 3, 3, 3).idle(15);
		k.wire(wire, from, 0, at(3, 1, 3), 1);
		BlockPos lamp = k.lampPost(0, 5, Direction.NORTH);
		WireElement low = k.wire(WireType.COPPER, at(3, 1, 3), 0, lamp, 0);
		k.idle(20).lit(lamp, true);
		return low;
	}

	public static void transformerMv(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "transformer_mv", "Connecting voltage tiers with Transformers", 7, .75f);
		k.key(3, 1, 2);
		transformer(k, "transformer", "mv", WireType.ELECTRUM);
		k.say("Transformers convert between low and medium voltage, in either direction");
		k.key(3, 2, 2).say("Each side takes a single Wire");
	}

	public static void transformerHv(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "transformer_hv", "Reaching high voltage with HV Transformers", 7, .75f);
		k.key(3, 1, 2);
		WireElement low = transformer(k, "transformer_hv", "hv", WireType.STEEL);
		k.say("HV Transformers convert high voltage to low voltage...");
		k.key(3, 3, 3).visible(low, false).hide(0, 1, 4, 0, 4, 5).idle(15);
		k.set(HEATER + "false]", 0, 1, 1).set("minecraft:furnace[facing=north,lit=false]", 1, 1, 1).show(0, 1, 1, 1, 1, 1).place("connector_mv[facing=down]", 0, 2, 1);
		k.wire(WireType.ELECTRUM, at(3, 1, 3), 0, at(0, 2, 1), 0);
		k.idle(20).set(HEATER + "true]", 0, 1, 1).set("minecraft:furnace[facing=north,lit=true]", 1, 1, 1);
		k.say("...or to medium voltage, and back again");
	}

	public static void currentTransformer(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "current_transformer", "Measuring energy with the Current Transformer", 5, .95f);
		k.set("current_transformer[facing=north,multiblockslave=false]", 2, 1, 2).set("current_transformer[facing=north,multiblockslave=true]", 2, 2, 2);
		BlockPos from = source(k, "lv", 4, 2), lamp = at(0, 1, 2);
		k.place("electric_lantern[facing=down,active=false]", 0, 1, 2).show(2, 1, 2, 2, 2, 2).idle(15);
		k.key(2, 2, 2).wire(WireType.COPPER, from, 0, at(2, 1, 2), 0);
		k.wire(WireType.COPPER, at(2, 1, 2), 1, lamp, 0);
		k.idle(20).lit(lamp, true).say("The Current Transformer measures the energy passing through a Wire");
		k.key(2, 2, 2).hand(null, 2, 2, 2).say("Right-click it to see the average transfer");
		k.place("minecraft:comparator[facing=south,powered=true]", 2, 1, 1).place("minecraft:redstone_lamp[lit=true]", 2, 1, 0);
		k.key(2, 1, 1).say("Comparators can read how heavily the Wire is loaded");
	}

	public static void capacitors(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "capacitors", "Storing energy in Accumulators", 7, .9f);
		BlockPos block = at(3, 1, 3);
		k.place("capacitor_lv", 3, 1, 3).idle(5).key(3, 1, 3).talk("Accumulators store energy. The higher their tier, the more they hold");
		for (String tier : new String[]{"mv", "hv", "lv"})
			k.idle(28).swap("capacitor_" + tier, 3, 1, 3);
		k.idle(25).key(3, 1, 3).hammer(3, 1, 3).idle(10);
		side(k, block, Direction.WEST, 1);
		k.idle(10).say("The Engineer's Hammer configures each of their sides");
		k.key().focus(new Vec3(3, 1.8, 3.2)).talk("Blue sides will accept energy...").colored(PonderPalette.INPUT);
		k.idle(55);
		BlockPos from = source(k, "lv", 0, 4);
		k.place("connector_lv[facing=east]", 2, 1, 3);
		WireElement in = k.wire(WireType.COPPER, from, at(2, 1, 3));
		k.idle(40);
		side(k, block, Direction.NORTH, 2);
		k.focus(new Vec3(3.2, 1.8, 3)).talk("...and orange sides will give it out").colored(PonderPalette.OUTPUT);
		k.idle(55).place("connector_lv[facing=south]", 3, 1, 2);
		BlockPos lamp = k.lampPost(6, 1, Direction.WEST);
		WireElement out = k.wire(WireType.COPPER, at(3, 1, 2), lamp);
		k.idle(20).lit(lamp, true).idle(40);
		k.key(3, 1, 3).visible(in, false);
		k.say("What they have stored keeps machines running while nothing is coming in");
	}

	private static void side(Kit k, BlockPos pos, Direction side, int mode) {
		k.nbt(pos, tag -> tag.putInt("sideConfig_" + side.ordinal(), mode));
	}

	public static void creativeCapacitor(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "capacitor_creative", "Creative Accumulators", 7, .8f);
		BlockPos block = at(3, 1, 3);
		k.place("capacitor_creative", 3, 1, 3).idle(5);
		side(k, block, Direction.NORTH, 2);
		k.place("connector_hv[facing=south]", 3, 1, 2);
		k.set(HEATER + "false]", 0, 1, 1).set("minecraft:furnace[facing=north,lit=false]", 1, 1, 1).show(0, 1, 1, 1, 1, 1).place("connector_hv[facing=down]", 0, 2, 1);
		k.wire(WireType.STEEL, at(3, 1, 2), at(0, 2, 1));
		k.idle(20).set(HEATER + "true]", 0, 1, 1).set("minecraft:furnace[facing=north,lit=true]", 1, 1, 1);
		k.key(3, 1, 3).say("Creative Accumulators are a bottomless source of energy");
		k.key(3, 1, 3).hammer(3, 1, 3).idle(10);
		side(k, block, Direction.WEST, 2);
		k.place("connector_lv[facing=east]", 2, 1, 3);
		BlockPos lamp = k.lampPost(0, 5, Direction.NORTH);
		k.wire(WireType.COPPER, at(2, 1, 3), lamp);
		k.idle(15).lit(lamp, true).say("As with other Accumulators, the Hammer configures their sides");
		side(k, block, Direction.EAST, 1);
		k.key(4, 1, 3).place("connector_lv[facing=west]", 4, 1, 3);
		BlockPos from = source(k, "lv", 6, 3);
		k.wire(WireType.COPPER, from, at(4, 1, 3));
		k.say("Any energy pushed into them will be voided");
	}

	public static void breakers(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "breakers", "Controlling Wires using Breaker Switches", 7, .8f);
		BlockPos from = source(k, "lv", 6, 3), lamp = k.lampPost(0, 5, Direction.NORTH);
		k.place("breaker_switch[facing=down,active=false]", 3, 1, 3).idle(5);
		WireElement in = k.wire(WireType.COPPER, from, 0, at(3, 1, 3), 1), out = k.wire(WireType.COPPER, at(3, 1, 3), 0, lamp, 0);
		k.live(in, false).live(out, false);
		k.key(3, 1, 3).say("Breaker Switches interrupt the Wires attached to them");
		k.key(3, 1, 3).hand(null, 3, 1, 3).idle(10).set("breaker_switch[facing=down,active=true]", 3, 1, 3).live(in, true).live(out, true).lit(lamp, true);
		k.say("Right-click the switch to let the energy through");
		k.key(3, 1, 3).visible(in, false).visible(out, false).hide(3, 1, 3, 3, 1, 3).hide(0, 1, 4, 0, 4, 5).idle(15);
		k.swap("capacitor_hv", 6, 1, 3).swap("connector_hv[facing=down]", 6, 2, 3);
		k.set(HEATER + "true]", 0, 1, 3).set("minecraft:furnace[facing=north,lit=true]", 0, 1, 2).show(0, 1, 2, 0, 1, 3).place("connector_hv[facing=down]", 0, 2, 3);
		k.place("redstone_breaker[facing=down]", 3, 1, 3);
		WireElement inHv = k.wire(WireType.STEEL, from, 0, at(3, 1, 3), 1), outHv = k.wire(WireType.STEEL, at(3, 1, 3), 0, at(0, 2, 3), 0);
		k.idle(15).say("The Redstone Breaker withstands even high voltage, but cannot be switched by hand");
		k.place(LEVER, 3, 1, 2).toggle(at(3, 1, 2)).live(inHv, false).live(outHv, false);
		k.set(HEATER + "false]", 0, 1, 3).set("minecraft:furnace[facing=north,lit=false]", 0, 1, 2);
		k.key(3, 1, 3).say("A Redstone signal cuts the connection instead");
	}

	/** A dynamo on a tower, with a lamp to show it runs; returns the lamp. */
	private static BlockPos tower(Kit k) {
		k.fill("minecraft:cobblestone", 3, 1, 5, 5, 1, 7).fill("treated_wood_horizontal", 3, 2, 5, 5, 4, 7).fill("treated_wood_packaged", 3, 5, 5, 5, 5, 7);
		for (int y = 1; y < 6; y++)
			k.show(3, y, 5, 5, y, 7).idle(4);
		k.place("dynamo[facing=north]", 4, 6, 5).place(LV, 4, 7, 5);
		BlockPos lamp = k.lampPost(0, 8, Direction.NORTH);
		k.live(k.wire(WireType.COPPER, at(4, 7, 5), lamp), false);
		return lamp;
	}

	public static void windmill(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "windmill", "Generating energy with Windmills", 9, .48f);
		BlockPos lamp = tower(k);
		k.key(4, 6, 5).say("Kinetic Dynamos turn rotation into energy");
		RotorElement bare = k.fadeIn(15, RotorElement.windmill(at(4, 6, 4), 0));
		k.idle(20).lit(lamp, true).key(4, 6, 4).say("They can be driven by a Windmill attached to their front");
		k.key(4, 6, 4).hand("windmill_sail", 4, 6, 4).talk("Up to eight Windmill Sails make it spin faster");
		RotorElement last = bare;
		for (int sails = 2; sails <= 8; sails += 2) {
			RotorElement next = RotorElement.windmill(at(4, 6, 4), sails);
			k.idle(20).visible(last, false);
			RotorElement before = last;
			s.addInstruction(scene -> next.follow(before));
			k.fadeIn(0, next);
			last = next;
		}
		RotorElement mill = last;
		k.idle(40);
		for (int x = 3; x < 8; x += 2) {
			k.fill("minecraft:spruce_log", x, 1, 1, x, 4, 1);
			k.fill("minecraft:spruce_leaves[persistent=true]", x - 1, 4, 0, x + 1, 6, 2).fill("minecraft:spruce_leaves[persistent=true]", x, 7, 1, x, 8, 1);
			k.show(x - 1, 1, 0, x + 1, 8, 2).idle(6);
		}
		s.addInstruction(scene -> mill.speed = .8f);
		k.key(4, 6, 2).say(PonderPalette.RED, "It needs open space in front. Anything in the way of the wind will slow it down");
		k.hide(2, 1, 0, 8, 8, 2).idle(15);
		s.addInstruction(scene -> mill.speed = 3);
		k.key(4, 6, 4).say("The height it is built at makes no difference");
		rain(k, 130);
		s.addInstruction(scene -> mill.speed = 6);
		k.key(4, 6, 4).say(PonderPalette.BLUE, "Rain and thunderstorms bring stronger winds");
	}

	private static void rain(Kit k, int ticks) {
		RandomSource random = RandomSource.create();
		k.s.effects().emitParticles(new Vec3(4.5, 11, 4.5), (level, x, y, z) -> level.addParticle(ParticleTypes.FALLING_WATER,
				random.nextDouble() * 9, 11 + random.nextDouble(), random.nextDouble() * 9, 0, -.4, 0), 5, ticks);
	}

	public static void waterWheel(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "water_wheel", "Generating energy with Water Wheels", 9, .55f);
		String stone = "minecraft:stone_bricks", mossy = "minecraft:mossy_stone_bricks";
		k.fill(stone, 0, 1, 1, 8, 1, 1).fill(stone, 0, 1, 5, 8, 1, 5).fill(mossy, 8, 1, 2, 8, 1, 4);
		k.fill(stone, 8, 2, 1, 8, 5, 5).fill(stone, 8, 6, 1, 8, 6, 1).fill(stone, 8, 6, 5, 8, 6, 5).fill(stone, 7, 2, 5, 7, 6, 5);
		k.fill(stone, 4, 2, 5, 4, 3, 5);
		k.show(0, 1, 1, 8, 1, 5).idle(10).show(7, 2, 1, 8, 6, 5).show(4, 2, 5, 4, 3, 5).idle(10);
		k.place("dynamo[facing=north]", 4, 4, 5).place(LV, 4, 5, 5);
		BlockPos lamp = k.lampPost(0, 8, Direction.NORTH);
		WireElement wire = k.wire(WireType.COPPER, at(4, 5, 5), lamp);
		k.live(wire, false);
		RotorElement wheel = k.fadeIn(15, RotorElement.waterWheel(at(4, 4, 4)));
		s.addInstruction(scene -> wheel.speed = 0);
		k.idle(20).key(4, 4, 4).say("A Water Wheel can drive a Kinetic Dynamo as well");
		k.key(6, 4, 3).fill("minecraft:water", 8, 6, 2, 8, 6, 4).fill("minecraft:water[level=1]", 7, 6, 2, 7, 6, 4);
		for (int y = 5; y > 0; y--) {
			k.fill("minecraft:water[level=8]", 7, y, 2, 7, y, 4).idle(3);
		}
		s.addInstruction(scene -> wheel.speed = -2);
		for (int x = 6; x >= 0; x--)
			k.fill("minecraft:water[level=" + (7 - x) + "]", x, 1, 2, x, 1, 4).idle(3);
		k.live(wire, true).lit(lamp, true);
		k.say("It turns with the water flowing around it. The more water, the faster it spins");
		k.key(4, 4, 2);
		RotorElement[] more = new RotorElement[2];
		for (int i = 0; i < 2; i++) {
			RotorElement next = more[i] = RotorElement.waterWheel(at(4, 4, 3 - i));
			s.addInstruction(scene -> {
				next.speed = -2;
				next.follow(wheel);
				next.speed = -2;
			});
			k.fadeIn(10, next);
			k.idle(15);
		}
		k.say("Up to three Water Wheels in a row can share a single Dynamo");
	}

	public static void thermoelectric(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "thermoelectric", "Generating energy from heat", 7, .85f);
		// walls keep the fluids in place
		for (int[] w : new int[][]{{2, 2}, {2, 4}, {1, 3}, {4, 2}, {4, 4}, {5, 3}})
			k.set("minecraft:stone_bricks", w[0], 1, w[1]);
		k.set("minecraft:lava", 4, 1, 3).set("minecraft:water", 2, 1, 3);
		k.place("thermoelectric_generator", 3, 1, 3).place(LV, 3, 2, 3);
		BlockPos lamp = k.lampPost(0, 6, Direction.NORTH);
		WireElement wire = k.wire(WireType.COPPER, at(3, 2, 3), lamp);
		k.live(wire, false).key(3, 1, 3).say("Thermoelectric Generators require no fuel");
		s.world().showSection(u.select().fromTo(4, 1, 2, 5, 1, 4), Direction.WEST);
		k.idle(15).key(4, 1, 3).say("Something hot on one side...");
		s.world().showSection(u.select().fromTo(1, 1, 2, 2, 1, 4), Direction.EAST);
		k.idle(15).live(wire, true).lit(lamp, true).focus(2, 1, 3).say("...and something cold on the opposite side will generate energy");
		k.key(2, 1, 3).swap("minecraft:blue_ice", 2, 1, 3).say("The greater the difference in temperature, the greater the output");
	}

	/** A bare wire across the plate, overhead. */
	static void bareLine(Kit k) {
		k.place("minecraft:oak_planks", 6, 1, 3).place("capacitor_lv", 6, 2, 3).place(LV, 6, 3, 3);
		k.place("minecraft:oak_fence", 0, 1, 3).place("minecraft:oak_fence", 0, 2, 3).place("connector_lv_relay[facing=down]", 0, 3, 3);
		k.wire(WireType.COPPER, at(6, 3, 3), at(0, 3, 3));
		k.idle(15);
	}

	public static void insulatedWires(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "insulated_wires", "Protecting yourself from Wires", 7, .68f);
		BlockPos from = source(k, "lv", 6, 3), to = at(0, 2, 3);
		k.place("minecraft:furnace[facing=north,lit=true]", 0, 1, 2).place(HEATER + "true]", 0, 1, 3).place(LV, 0, 2, 3);
		WireElement bare = k.wire(WireType.COPPER, from, to);
		k.idle(20).key(3, 2, 3);
		Actor engineer = Actor.player(k, 3.5, 1, .2, 0);
		engineer.walk(3.5, 1, 3);
		k.talk("Bare Wires will shock anyone who touches them");
		for (int i = 0; i < 4; i++) {
			k.bolt(() -> new Vec3(3.5, 2.3, 3.5), engineer::chest);
			engineer.hurt();
			k.idle(13);
		}
		engineer.walk(3.5, 1, 1);
		engineer.look(0);
		k.idle(35).key(3, 2, 3).hand("wirecoil_copper_ins", 3, 2, 3).visible(bare, false).idle(10);
		WireElement safe = k.wire(WireType.COPPER_INSULATED, from, to);
		k.idle(20);
		engineer.walk(3.5, 1, 3.4);
		k.say("Insulated Wires are safe to touch");
		engineer.walk(3.5, 1, 1);
		k.key(3, 5, 3).visible(safe, false).hide(0, 1, 2, 0, 2, 3).hide(6, 1, 3, 6, 2, 3).idle(15);
		for (int x = 6; x >= 0; x -= 6)
			k.hide(x, 1, 3, x, 2, 3).idle(x == 0 ? 15 : 0).post("steel", x, 3).place("connector_hv_relay[facing=down]", x, 5, 3);
		k.wire(WireType.STEEL, source(k, "hv", 6, 6), at(6, 5, 3));
		k.idle(15).wire(WireType.STEEL, at(6, 5, 3), at(0, 5, 3));
		engineer.walk(3.5, 1, 4);
		k.say("High voltage Wires cannot be insulated. Hang them where no one can reach them");
	}

	public static void redstoneWiring(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "redstone_wiring", "Transferring Redstone signals using Wires", 7, .85f);
		k.place(LEVER, 6, 1, 1).place(RS, 6, 1, 2).place(RS, 0, 1, 2).place("minecraft:redstone_lamp", 0, 1, 1);
		k.nbt(at(6, 1, 2), tag -> tag.putInt("ioMode", 1)).nbt(at(0, 1, 2), tag -> tag.putInt("ioMode", 1));
		WireElement wire = k.wire(WireType.REDSTONE, at(6, 1, 2), at(0, 1, 2));
		k.live(wire, false).idle(15).key(3, 2, 2).toggle(at(6, 1, 1)).live(wire, true);
		k.say("Redstone Wires carry a signal over long distances without it growing weaker");
		k.key(0, 1, 2).hand("screwdriver", 0, 1, 2).idle(15).nbt(at(0, 1, 2), tag -> tag.putInt("ioMode", 2)).idle(5).swap("minecraft:redstone_lamp[lit=true]", 0, 1, 1);
		k.say("A Screwdriver switches each Connector between taking a signal in and giving it out");
		k.toggle(at(6, 1, 1)).live(wire, false).set("minecraft:redstone_lamp", 0, 1, 1);
		k.place(LEVER, 6, 1, 5).place(RS, 6, 1, 4).place(RS, 0, 1, 4).place("minecraft:redstone_lamp", 0, 1, 5);
		k.nbt(at(6, 1, 4), tag -> tag.putInt("ioMode", 1)).nbt(at(0, 1, 4), tag -> tag.putInt("ioMode", 2));
		WireElement left = k.wire(WireType.REDSTONE, at(6, 1, 4), at(6, 1, 2)), right = k.wire(WireType.REDSTONE, at(0, 1, 2), at(0, 1, 4));
		k.live(left, false).live(right, false).idle(15);
		k.key(6, 1, 4).hand("screwdriver", 6, 1, 4).idle(15).nbt(at(6, 1, 4), tag -> tag.putInt("redstoneChannel", 11));
		k.nbt(at(0, 1, 4), tag -> tag.putInt("redstoneChannel", 11));
		k.say("It also sets the Connector to one of 16 colors");
		k.key(3, 2, 2).toggle(at(6, 1, 5)).live(left, true).live(wire, true).live(right, true).swap("minecraft:redstone_lamp[lit=true]", 0, 1, 5);
		k.say("Signals of different colors share the same Wires without mixing");
	}

	public static void redstoneDevices(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "redstone_devices", "Devices for Redstone Wires", 7, .85f);
		k.place("minecraft:barrel", 6, 1, 3).place("connector_probe[facing=east]", 5, 1, 3).place(RS, 1, 1, 3).place("minecraft:redstone_lamp", 1, 1, 2);
		k.nbt(at(1, 1, 3), tag -> tag.putInt("ioMode", 2));
		WireElement wire = k.wire(WireType.REDSTONE, at(5, 1, 3), at(1, 1, 3));
		k.live(wire, false).idle(10).key(5, 1, 3);
		for (int i = 0; i < 2; i++)
			k.item("minecraft:iron_ingot", 6, 4, 3, 6, 1.8, 3).idle(10);
		k.idle(15).live(wire, true).swap("minecraft:redstone_lamp[lit=true]", 1, 1, 2);
		k.say("The Redstone Probe Connector reads containers and machines, like a Comparator");
		k.key(1, 1, 5).place("siren[facing=down]", 1, 1, 5);
		k.wire(WireType.REDSTONE, at(1, 1, 3), at(1, 1, 5));
		k.idle(15);
		k.puff(ParticleTypes.NOTE, new Vec3(1.5, 2.2, 5.5), new Vec3(1, 0, 0), .25f, 60).say("The Warning Siren sounds an alarm and sends villagers home");
		k.key(5, 1, 3).hide(5, 1, 3, 6, 1, 3).hide(1, 1, 5, 1, 1, 5).visible(wire, false).idle(15).set("redstone_timer[facing=down]", 5, 1, 3).show(5, 1, 3, 5, 1, 3).idle(10);
		k.talk("The Redstone Timer gives off a signal at regular intervals");
		k.visible(wire, true);
		for (int i = 0; i < 5; i++)
			k.live(wire, i % 2 == 0).set("minecraft:redstone_lamp[lit=" + (i % 2 == 0) + "]", 1, 1, 2).idle(20);
		k.key(3, 1, 5).place("redstone_state_cell[facing=down]", 3, 1, 5);
		k.wire(WireType.REDSTONE, at(5, 1, 3), at(3, 1, 5));
		k.idle(15).live(wire, true).say("The Redstone State Cell remembers a signal until another one resets it");
	}
}
