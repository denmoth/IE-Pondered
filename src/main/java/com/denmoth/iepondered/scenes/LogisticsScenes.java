package com.denmoth.iepondered.scenes;

import blusunrize.immersiveengineering.api.wires.WireType;
import com.denmoth.ponderedlib.Glow;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

public class LogisticsScenes {
	// on screen, belts run from the right (west) to the left (east)
	private static final String BELT = "conveyor_basic[facing=east]";

	private static void conveyor(Kit k, int x, int y, int z, String key, int value) {
		k.nbt(new BlockPos(x, y, z), tag -> {
			CompoundTag belt = tag.getCompound("conveyorBeltSubtypeNBT");
			belt.putInt(key, value);
			tag.put("conveyorBeltSubtypeNBT", belt);
		});
	}

	public static void conveyorBasic(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "conveyor_basic", "Moving items using Conveyor Belts", 5, 1);
		String south = "conveyor_basic[facing=south]";
		for (int x = 0; x < 3; x++)
			k.place(BELT, x, 1, 1);
		k.place(south, 3, 1, 1).place(south, 3, 1, 2).place("minecraft:chest[facing=north]", 3, 1, 3).idle(5);
		k.key(1, 1, 1).item("minecraft:iron_ingot", 0, 1, 1, 3, 1, 1, 3, 1, 2.6).idle(15);
		k.say("Conveyor Belts transport items and entities without using energy");
		k.key(3, 1, 3).item("minecraft:iron_ingot", 0, 1, 1, 3, 1, 1, 3, 1, 2.6).idle(20);
		k.say("Items will be inserted into inventories at their end");
		k.hide(3, 1, 1, 3, 1, 3).idle(15);
		k.place("minecraft:oak_planks", 3, 1, 1).place(BELT, 3, 2, 1).place(BELT, 4, 2, 1);
		k.key(2, 1, 1).hammer(2, 1, 1).idle(10);
		conveyor(k, 2, 1, 1, "direction", 1);
		k.item("minecraft:iron_ingot", 0, 1, 1, 1.5, 1, 1, 2.5, 2, 1, 4.6, 2, 1).say("Sneak and Right-click with a Hammer to make them slope up or down");
		k.key(1, 1, 1).hand("minecraft:blue_dye", 1, 1, 1).idle(10);
		for (int x = 0; x < 3; x++)
			conveyor(k, x, 1, 1, "dyeColour", 11);
		k.say("Conveyor Belts can be dyed for aesthetic purposes");
	}

	public static void conveyorExtractDrop(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "conveyor_extract_drop", "Extracting and dropping items", 5, 1);
		k.place("minecraft:oak_planks", 1, 1, 2).place("minecraft:oak_planks", 2, 1, 2);
		k.place("minecraft:chest[facing=north]", 0, 1, 2).set("minecraft:chest[facing=north]", 0, 2, 2).show(0, 2, 2, 0, 2, 2);
		k.place("conveyor_extract[facing=east]", 1, 2, 2).place(BELT, 2, 2, 2).idle(5);
		k.key(1, 2, 2).item("minecraft:redstone", 1, 2, 2, 2.8, 2, 2).say("Extracting Conveyor Belts pull items out of the inventory behind them");
		k.key(1, 2, 2).hand("screwdriver", 1, 2, 2).say("Their speed can be adjusted using a Screwdriver");
		k.place("conveyor_dropper[facing=east]", 3, 2, 2).place("minecraft:chest[facing=north]", 3, 1, 2);
		k.key(3, 2, 2).item("minecraft:redstone", 1, 2, 2, 3, 2, 2, 3, 1.4, 2).idle(20);
		k.say("Dropping Conveyor Belts drop items into whatever is below");
		k.place("minecraft:lever[face=floor,facing=east]", 3, 1, 1).toggle(new BlockPos(3, 1, 1));
		k.key(3, 2, 2).say("When powered by Redstone, their hatch will close");
	}

	public static void conveyorVertical(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "conveyor_vertical", "Lifting items using Vertical Conveyor Belts", 5, .95f);
		k.place(BELT, 0, 1, 2).place(BELT, 1, 1, 2);
		k.fill("minecraft:oak_planks", 3, 1, 2, 4, 2, 2).set("crate", 4, 3, 2).fill("conveyor_vertical[facing=east]", 2, 1, 2, 2, 3, 2).set(BELT, 3, 3, 2);
		k.show(3, 1, 2, 4, 2, 2).idle(8);
		for (int y = 1; y < 4; y++)
			k.show(2, y, 2, 2, y, 2).idle(5);
		k.show(3, 3, 2, 4, 3, 2).idle(10).key(2, 2, 2);
		k.talk("Vertical Conveyor Belts carry items straight up");
		for (int i = 0; i < 4; i++)
			k.item("minecraft:gold_ingot", 0, 1, 2, 2.2, 1, 2, 2.2, 3.05, 2, 3.9, 3, 2).idle(25);
		k.key(3, 3, 2).say("At the top, items move on to the next belt or inventory");
	}

	public static void conveyorSplitter(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "conveyor_splitter", "Splitting items between Conveyor Belts", 5, 1);
		k.place(BELT, 0, 1, 2).place(BELT, 1, 1, 2).place("conveyor_splitter[facing=east]", 2, 1, 2);
		k.place("conveyor_basic[facing=north]", 2, 1, 1).place("conveyor_basic[facing=south]", 2, 1, 3).idle(5);
		k.key(2, 1, 2);
		for (int i = 0; i < 4; i++)
			k.item("minecraft:copper_ingot", 0, 1, 2, 2, 1, 2, 2, 1, i % 2 == 0 ? .4 : 3.6).idle(15);
		k.say("Splitting Conveyor Belts alternate items between both sides");
	}

	public static void conveyorRedstone(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "conveyor_redstone", "Controlling Conveyor Belts using Redstone", 5, 1);
		k.place(BELT, 0, 1, 2).place(BELT, 1, 1, 2).place("conveyor_redstone[facing=east]", 2, 1, 2).place(BELT, 3, 1, 2).place(BELT, 4, 1, 2);
		k.place("minecraft:lever[face=floor,facing=east]", 2, 1, 1).idle(5);
		k.key(2, 1, 2).item("minecraft:iron_ingot", 0, 1, 2, 4.6, 1, 2).idle(40);
		k.toggle(new BlockPos(2, 1, 1)).say("When powered by Redstone, this Conveyor Belt will stop");
	}

	public static void itemRouter(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "item_router", "Sorting items using the Item Router", 5, 1);
		k.place(BELT, 0, 1, 2).place(BELT, 1, 1, 2).place("sorter", 2, 1, 2);
		k.place("minecraft:chest[facing=north]", 2, 1, 1).place("minecraft:chest[facing=north]", 3, 1, 2).place("minecraft:chest[facing=north]", 2, 1, 3).idle(5);
		k.key(2, 1, 2).say("Item Routers distribute items to adjacent inventories");
		k.key(2, 1, 1).hand("minecraft:iron_ingot", 2, 1, 1).idle(20);
		k.item("minecraft:iron_ingot", 0, 1, 2, 2, 1, 2, 2, 1, 1).idle(25).item("minecraft:iron_ingot", 0, 1, 2, 2, 1, 2, 2, 1, 1);
		k.say("With filters set, items go to the matching side first");
		k.key(3, 1, 2).item("minecraft:gold_ingot", 0, 1, 2, 3, 1, 2).idle(20);
		k.say("Anything else goes to the sides without a filter");
	}

	public static void fluidRouter(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "fluid_router", "Sorting fluids using the Fluid Router", 5, 1);
		k.pipe(0, 1, 2).pipe(1, 1, 2).show(0, 1, 2, 1, 1, 2).idle(5).place("fluid_sorter", 2, 1, 2);
		k.place("wooden_barrel", 2, 1, 1).place("metal_barrel", 3, 1, 2).idle(5);
		k.flow(0x3f76e4, 0, 1, 2, 1.5, 1, 2);
		k.key(2, 1, 2).say("Fluid Routers distribute fluids to adjacent containers");
		k.key(3, 1, 2).hand("minecraft:lava_bucket", 3, 1, 2).say("Filters are set by clicking their slots with a filled Bucket");
	}

	public static void itemBatcher(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "item_batcher", "Batching items using the Item Batcher", 5, 1);
		k.place(BELT, 0, 1, 2).place(BELT, 1, 1, 2).place("item_batcher[facing=east]", 2, 1, 2).place(BELT, 3, 1, 2).place(BELT, 4, 1, 2).idle(5);
		k.key(2, 1, 2).hand("minecraft:iron_ingot", 2, 1, 2).say("Item Batchers collect the items set in their filters...");
		k.key(2, 1, 2).item("minecraft:iron_ingot", 0, 1, 2, 2, 1, 2).idle(20).item("minecraft:redstone", 0, 1, 2, 2, 1, 2).idle(35);
		k.item("minecraft:iron_ingot", 2, 1, 2, 4.6, 1, 2).idle(5).item("minecraft:redstone", 2, 1, 2, 4.6, 1, 2);
		k.say("...and release them once the batch is complete");
	}

	public static void crates(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "crates", "Storing items in Crates", 5, 1);
		k.place("crate", 1, 1, 2).idle(5).key(1, 1, 2).say("Crates hold as many items as a Chest");
		k.key(1, 1, 2).hammer(1, 1, 2).say("Hold Right-click with a Hammer to seal them");
		s.world().destroyBlock(new BlockPos(1, 1, 2));
		k.idle(20).place("crate", 2, 1, 1).key(2, 1, 1).say("Sealed Crates keep their contents when broken");
		k.place("reinforced_crate", 3, 1, 2).place("minecraft:tnt", 3, 1, 1).idle(20);
		s.effects().emitParticles(new Vec3(3, 1.5, 1.5), s.effects().simpleParticleEmitter(ParticleTypes.EXPLOSION, Vec3.ZERO), 3, 3);
		k.set("minecraft:air", 3, 1, 1);
		s.world().destroyBlock(new BlockPos(2, 1, 1));
		k.idle(15).key(3, 1, 2).say("Reinforced Crates will withstand explosions");
	}

	public static void fluidPipes(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "fluid_pipes", "Moving fluids using Fluid Pipes", 5, 1);
		k.place("wooden_barrel", 0, 1, 2);
		for (int x = 1; x < 4; x++)
			k.pipe(x, 1, 2).show(x, 1, 2, x, 1, 2).idle(5);
		k.place("wooden_barrel", 4, 1, 2).idle(5);
		Glow stream = k.flow(0x3f76e4, 0, 1, 2, 4, 1, 2);
		k.key(2, 1, 2).say("Fluid Pipes connect containers and machines");
		k.key(2, 1, 2).hammer(2, 1, 2).idle(10);
		k.visible(stream, false).pipe(new BlockPos(2, 1, 2), Direction.EAST).pipe(new BlockPos(1, 1, 2), Direction.WEST);
		k.say("A Hammer can separate and reconnect them");
		k.pipe(1, 1, 2).swap("pipe_valve[facing=east]", 2, 1, 2).idle(10).visible(stream, true);
		k.key(2, 1, 2).say("Pipe Valves only allow fluids to pass in one direction");
		k.place("minecraft:lever[face=floor,facing=east]", 2, 1, 1).toggle(new BlockPos(2, 1, 1)).visible(stream, false);
		k.say("When powered by Redstone, the valve will close");
		k.hide(4, 1, 2, 4, 1, 2).idle(15).pipe(3, 1, 2).place("fluid_placer", 4, 1, 2).idle(5);
		k.toggle(new BlockPos(2, 1, 1)).visible(stream, true).idle(20).place("minecraft:water", 4, 1, 1).place("minecraft:water", 4, 1, 3);
		k.key(4, 1, 2).say("Fluid Outlets pour the fluid out into the world");
	}

	public static void fluidPump(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "fluid_pump", "Pumping fluids with the Fluid Pump", 5, 1);
		BlockPos pump = new BlockPos(2, 1, 2);
		k.place("wooden_barrel", 1, 1, 2).set("fluid_pump[multiblockslave=false]", 2, 1, 2).set("fluid_pump[multiblockslave=true]", 2, 2, 2).show(2, 1, 2, 2, 2, 2).idle(10);
		k.pipe(3, 1, 2).show(3, 1, 2, 3, 1, 2).place("wooden_barrel", 4, 1, 2).idle(5);
		Glow stream = k.flow(0x3f76e4, 2.4, 1, 2, 4, 1, 2);
		k.key(2, 2, 2).say("Fluid Pumps move fluids from one side to another");
		k.key(2, 1, 2).hammer(2, 1, 2).idle(10);
		k.nbt(pump, tag -> tag.putIntArray("sideConfig", new int[]{0, 0, 0, 0, 1, 2}));
		k.say(PonderPalette.INPUT, "Use a Hammer to set which sides are input and which are output");
		k.visible(stream, false).hide(1, 1, 2, 1, 1, 2).idle(15).place("minecraft:water", 1, 1, 2).idle(10);
		k.key(1, 1, 2).say("They can also draw fluids directly from the world");
		k.place("minecraft:lever[face=floor,facing=east]", 2, 1, 1).toggle(new BlockPos(2, 1, 1)).key(2, 1, 2);
		k.say("Pumps run only while powered by Redstone");
		k.visible(stream, true).place("connector_lv[facing=down]", 2, 3, 2);
		k.wire(WireType.COPPER, EnergyScenes.source(k, "lv", 2, 4), new BlockPos(2, 3, 2));
		k.idle(15).key(2, 3, 2).say("Supplied with energy, they will pump much faster");
	}

	public static void barrels(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "barrels", "Storing fluids in Barrels", 5, 1);
		k.place("wooden_barrel", 3, 1, 2).idle(5).key(3, 1, 2).hand("minecraft:water_bucket", 3, 1, 2).say("Barrels hold up to 12 Buckets of fluid");
		k.place("metal_barrel", 1, 1, 2).idle(5).key(1, 1, 2).hand("minecraft:lava_bucket", 1, 1, 2);
		k.say("Metal Barrels can also hold hot fluids and gases");
		k.key(3, 1, 2).hammer(3, 1, 2).say("A Hammer configures whether fluids enter or leave through the top and bottom");
	}
}
