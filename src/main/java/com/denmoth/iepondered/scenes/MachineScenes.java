package com.denmoth.iepondered.scenes;

import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.common.blocks.metal.ClocheBlockEntity;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

public class MachineScenes {
	private static final String LV = "connector_lv[facing=down]";

	public static void externalHeater(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "external_heater", "Heating Furnaces with the External Heater", 5, 1);
		k.place("minecraft:furnace[facing=north,lit=false]", 3, 1, 2).place("furnace_heater[facing=up,active=false]", 2, 1, 2).idle(5);
		k.key(2, 1, 2).say("External Heaters can power adjacent Furnaces without any fuel");
		k.place(LV, 2, 2, 2);
		BlockPos from = EnergyScenes.source(k, "lv", 2, 4);
		k.wire(WireType.COPPER, from, new BlockPos(2, 2, 2));
		k.idle(15).set("furnace_heater[facing=up,active=true]", 2, 1, 2).set("minecraft:furnace[facing=north,lit=true]", 3, 1, 2);
		k.key(2, 2, 2).say("They will only run while supplied with energy");
		k.place("minecraft:furnace[facing=north,lit=true]", 1, 1, 2).key(3, 1, 2).say("When fully heated, Furnaces smelt faster as well");
		k.place("minecraft:lever[face=floor,facing=east]", 2, 1, 1).toggle(new BlockPos(2, 1, 1)).key(2, 1, 2);
		k.say("When powered by Redstone, they will not speed up smelting");
	}

	public static void lantern(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "electric_lantern", "Lighting an area with Powered Lanterns", 9, .58f);
		BlockPos from = EnergyScenes.source(k, "lv", 8, 4), last = from;
		k.key(5, 3, 4);
		for (int x = 5; x >= 1; x -= 2) {
			BlockPos lamp = k.lampPost(x, 5, Direction.NORTH);
			k.wire(WireType.COPPER, last, lamp);
			last = lamp;
			k.idle(20).lit(lamp, true);
			if (x == 5)
				k.say("Powered Lanterns attach directly to low voltage Wires").key(3, 3, 4);
		}
		k.focus(3, 3, 4).say("Several of them can be chained together");
		k.key(3, 3, 4).hammer(3, 3, 4).say("A Hammer flips them upside down, to stand or to hang");
		k.key(3, 3, 4).say("They prevent monsters from spawning within 32 blocks");
	}

	public static void floodlight(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "floodlight", "Lighting an area with the Floodlight", 9, .58f);
		k.fill("steel_scaffolding_standard", 6, 1, 6, 6, 4, 6).show(6, 1, 6, 6, 4, 6).idle(8).place("floodlight[facing=down,active=false]", 6, 5, 6);
		BlockPos light = new BlockPos(6, 5, 6), from = EnergyScenes.source(k, "lv", 8, 3);
		k.wire(WireType.COPPER, from, light);
		k.place("minecraft:lever[face=wall,facing=north]", 6, 4, 5).idle(15).toggle(new BlockPos(6, 4, 5)).set("floodlight[facing=down,active=true]", 6, 5, 6);
		float[] turn = {0, 0};
		s.addInstruction(scene -> turn[0] = turn[1] = 0);
		k.glow(-1, (brush, time) -> {
			turn[1] += (turn[0] - turn[1]) * .04f;
			Vec3 lamp = new Vec3(6.5, 5.5, 6.5);
			Vec3[] foot = new Vec3[5];
			for (int i = 0; i < 5; i++) {
				double a = Math.PI / 2 * i + .785;
				foot[i] = new Vec3(Math.cos(a) * 1.8, 0, Math.sin(a) * 1.8).add(0, -4.45, -4.2).yRot(turn[1]).add(lamp);
			}
			for (int i = 0; i < 4; i++)
				brush.quad(lamp, foot[i], foot[i + 1], lamp, 0x38ffd850);
			brush.quad(foot[0], foot[1], foot[2], foot[3], 0x60ffd850);
		});
		k.key(6, 5, 6).say("Given energy and a Redstone signal, Floodlights cast a wide cone of light up to 32 blocks far");
		k.key(6, 5, 6).hammer(6, 5, 6).idle(10);
		s.addInstruction(scene -> turn[0] = 1.1f);
		k.nbt(light, tag -> tag.putFloat("rotY", 60)).say("Use a Hammer on their top to turn them, or on their sides to tilt them");
	}

	public static void survey(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "survey", "Finding mineral veins", 5, 1);
		for (int x = 1; x < 4; x++)
			for (int z = 1; z < 4; z++)
				k.set("minecraft:stone", x, 1, z);
		k.show(1, 1, 1, 3, 1, 3).idle(10);
		k.key(2, 1, 2).hand("survey_tools", 2, 1, 2).say("Use Survey Tools on natural ground to search for mineral veins");
		k.key(1, 1, 1).hand("survey_tools", 1, 1, 1).idle(20).hand("survey_tools", 3, 1, 3).say("Taking samples in different spots will narrow down the location");
	}

	public static void sampleDrill(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "sample_drill", "Analyzing veins with the Core Sample Drill", 5, .9f);
		k.tall("sample_drill[facing=north]", 2, 1, 2, 3).show(2, 1, 2, 2, 3, 2).idle(10);
		k.key(2, 2, 2).say("Core Sample Drills reveal the minerals underneath");
		k.place("connector_lv[facing=west]", 3, 1, 2);
		k.wire(WireType.COPPER, EnergyScenes.source(k, "lv", 4, 4), new BlockPos(3, 1, 2));
		k.hand(null, 2, 2, 2).idle(10);
		k.nbt(new BlockPos(2, 1, 2), tag -> {
			tag.putBoolean("isRunning", true);
			tag.putInt("process", 60);
		});
		k.key(2, 1, 2).say("Once supplied with energy, Right-click to start drilling");
		k.key(2, 2, 2).hand("coresample", 2, 2, 2).say("When finished, Right-click again to take the Core Sample");
	}

	public static void chargingStation(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "charging_station", "Charging items in the Charging Station", 5, 1.1f);
		k.place("charging_station[facing=north]", 2, 1, 2).idle(5).key(2, 1, 2).hand("powerpack", 2, 1, 2).idle(10);
		k.nbt(new BlockPos(2, 1, 2), tag -> {
			CompoundTag item = new CompoundTag();
			item.putString("id", "immersiveengineering:powerpack");
			item.putInt("count", 1);
			tag.put("inventory", item);
		});
		k.say("Charging Stations recharge items that store energy");
		k.place("connector_lv[facing=north]", 2, 1, 3);
		k.wire(WireType.COPPER, EnergyScenes.source(k, "lv", 4, 4), new BlockPos(2, 1, 3));
		k.idle(10).key(2, 1, 3).say("Energy is supplied from the back or the bottom");
		k.place("minecraft:comparator[facing=west,powered=true]", 3, 1, 2).place("minecraft:redstone_lamp[lit=true]", 4, 1, 2);
		k.key(3, 1, 2).say("Comparators can read the charge of the item");
	}

	public static void cloche(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "cloche", "Growing plants in the Garden Cloche", 5, .95f);
		BlockPos pos = new BlockPos(2, 1, 2);
		k.tall("cloche[facing=north]", 2, 1, 2, 3).show(2, 1, 2, 2, 3, 2).idle(10);
		k.key(2, 2, 2).hand("minecraft:dirt", 2, 2, 2).idle(25).hand("minecraft:wheat_seeds", 2, 2, 2);
		s.world().modifyBlockEntity(pos, ClocheBlockEntity.class, be -> {
			be.getInventory().set(0, Kit.stack("minecraft:dirt"));
			be.getInventory().set(1, Kit.stack("minecraft:wheat_seeds"));
			be.renderGrowth = 0;
		});
		k.say("Insert Seeds and the Soil they grow on");
		k.place(LV, 2, 4, 2);
		k.wire(WireType.COPPER, EnergyScenes.source(k, "lv", 0, 4), new BlockPos(2, 4, 2));
		k.flow(0x3f76e4, 4, 1, 2, 2.4, 1, 2);
		k.pipe(new BlockPos(3, 1, 2), Direction.EAST, Direction.WEST).show(3, 1, 2, 3, 1, 2).place("wooden_barrel", 4, 1, 2);
		s.world().modifyBlockEntity(pos, ClocheBlockEntity.class, be -> be.renderActive = true);
		k.key(2, 2, 2).say("With energy and water, the plant will grow and be harvested automatically");
		k.key(2, 2, 2).hand("fertilizer", 2, 2, 2).say("Adding Fertilizer makes it grow faster");
	}

	public static void hammerUses(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "hammer_uses", "Using the Engineer's Hammer", 7, .85f);
		Machine kiln = new Machine(k, "alloy_smelter", 4, 4, true);
		kiln.build();
		k.place("conveyor_basic[facing=east]", 1, 1, 1).idle(5).key(1, 1, 1).hammer(1, 1, 1).idle(15);
		k.set("conveyor_basic[facing=south]", 1, 1, 1).say("It can rotate many blocks...");
		k.place("capacitor_lv", 3, 1, 1).idle(5).focus(3, 1, 1).hammer(3, 1, 1).idle(15);
		k.nbt(new BlockPos(3, 1, 1), tag -> tag.putInt("sideConfig_" + Direction.NORTH.ordinal(), 2));
		k.say("...and configure the sides of others");
	}

	public static void screwdriverUses(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "screwdriver_uses", "Using the Engineer's Screwdriver", 5, 1);
		k.place("minecraft:lever[face=floor,facing=east]", 2, 1, 1);
		k.place("redstone_breaker[facing=down]", 2, 1, 2).place("electric_lantern[facing=down,active=true]", 0, 1, 2).idle(5);
		BlockPos from = EnergyScenes.source(k, "lv", 4, 2);
		k.wire(WireType.COPPER, from, 0, new BlockPos(2, 1, 2), 1);
		k.wire(WireType.COPPER, new BlockPos(0, 1, 2), 0, new BlockPos(2, 1, 2), 0);
		k.idle(20).key(2, 1, 2).hand("screwdriver", 2, 1, 2).idle(15).set("electric_lantern[facing=down,active=false]", 0, 1, 2);
		k.say("Screwdrivers invert the Redstone control of machines");
		k.toggle(new BlockPos(2, 1, 1)).set("electric_lantern[facing=down,active=true]", 0, 1, 2).idle(40);
	}
}
