package com.denmoth.iepondered.scenes;

import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.multiblocks.MultiblockHandler;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.AutoWorkbenchLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.CrusherLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.DieselGeneratorLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.FermenterLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.MetalPressLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.SheetmetalTankLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.SiloLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.SqueezerLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.arcfurnace.ArcFurnaceLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.bottling_machine.BottlingMachineLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.mixer.MixerLogic;
import blusunrize.immersiveengineering.common.blocks.multiblocks.logic.sawmill.SawmillLogic;
import com.denmoth.iepondered.scenes.Machine.MotionElement;
import com.denmoth.ponderedlib.Actor;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

import java.lang.reflect.Field;

public class MultiblockScenes {
	static Machine build(SceneBuilder s, SceneBuildingUtil u, String id, String title, int plate, float scale, int x, int z) {
		return new Machine(new Kit(s, u, id, title, plate, scale), id, x, z, true).build();
	}

	private static CompoundTag stack(String id) {
		CompoundTag tag = new CompoundTag();
		tag.putString("id", id);
		tag.putInt("count", 1);
		return tag;
	}

	public static void cokeOven(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "coke_oven", "Processing items in the Coke Oven", 7, .75f, 3, 3);
		m.key(1, 1, 2).hand("minecraft:coal", 1, 1, 2).say("Right-click the oven to insert Coal or Logs");
		m.lit(true).idle(10).say("Over time, they will turn into Coal Coke or Charcoal");
		m.key(1, 3, 1).place("minecraft:hopper", 1, 3, 1);
		for (int i = 0; i < 3; i++)
			m.item("minecraft:coal", 1, 5.5, 1, 1, 3.8, 1).idle(10);
		m.say("Items can also be inserted...");
		m.place("conveyor_extract[facing=south]", 1, 0, 3).place("conveyor_basic[facing=south]", 1, 0, 4).place("minecraft:chest[facing=north]", 1, 0, 5);
		for (int i = 0; i < 2; i++)
			m.item("coal_coke", 1, 0, 3, 1, 0, 4.7).idle(15);
		m.focus(1, 0, 3).say("...and taken out by automated means");
		m.key(3, 0, 1).set("fluid_pump[multiblockslave=false]", 3, 0, 1).set("fluid_pump[multiblockslave=true]", 3, 1, 1).show(3, 0, 1, 3, 1, 1);
		m.pipe(4, 0, 1, Direction.EAST, Direction.WEST).place("wooden_barrel", 5, 0, 1);
		m.place("minecraft:lever[face=floor,facing=east]", 3, 0, 2).idle(5);
		m.k.toggle(m.at(3, 0, 2));
		m.flow(0x6b4a2a, 3, 0, 1, 4.6, 0, 1).idle(10).focus(3, 2, 1);
		m.say("Every recipe leaves some Creosote Oil, which has to be pumped out");
	}

	public static void blastFurnace(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "blast_furnace", "Making Steel in the Crude Blast Furnace", 5, .95f, 1, 1);
		m.key(1, 1, 2).hand("minecraft:iron_ingot", 1, 1, 2).say("The Crude Blast Furnace turns Iron into Steel");
		m.hand("coal_coke", 1, 1, 2).idle(20).lit(true).say("It only burns clean fuels, like Coal Coke or Charcoal");
		m.key(1, 1, 2).hand("ingot_steel", 1, 1, 2).say("Steel and Slag can only be taken out by hand");
		m.hand("slag", 1, 1, 2).lit(false).say("If the Slag piles up, the furnace will stop");
	}

	public static void improvedBlastFurnace(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "improved_blast_furnace", "Automating Steel with the Improved Blast Furnace", 7, .75f);
		Machine m = new Machine(k, "improved_blast_furnace", 2, 2, false).build();
		m.key(1, 3, 1).item("minecraft:iron_ingot", 1, 5.5, 1, 1, 3.8, 1).item("coal_coke", 1, 6.5, 1, 1, 3.8, 1);
		m.say("Iron and fuel are inserted from the top").lit(true);
		m.key(1, 0, -1).place("conveyor_basic[facing=north]", 1, 0, -1).place("conveyor_basic[facing=north]", 1, 0, -2);
		m.item("ingot_steel", 1, 0, -.6, 1, 0, -2.6).say("Steel is ejected at the front...");
		m.place("conveyor_basic[facing=south]", 1, 0, 3).place("conveyor_basic[facing=south]", 1, 0, 4);
		m.item("slag", 1, 0, 2.6, 1, 0, 4.6).focus(1, 0, 3).say("...and Slag at the back");
	}

	public static void preheater(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "preheater", "Speeding up the Improved Blast Furnace", 7, .75f);
		Machine m = new Machine(k, "improved_blast_furnace", 2, 2, false).ready().lit(true);
		preheater(m, -1, "east");
		m.key(-1, 1, 1).say("Blast Furnace Preheaters blow hot air into an Improved Blast Furnace");
		m.power("lv", -1, 2, 1, -1, -1);
		preheater(m, 3, "west");
		m.key(-1, 1, 1).say("One can be attached on each side, making Steel faster");
	}

	private static void preheater(Machine m, int x, String facing) {
		BlockPos pos = m.at(x, 0, 1);
		m.k.tall("blastfurnace_preheater[facing=" + facing + "]", pos.getX(), pos.getY(), pos.getZ(), 3);
		m.show(x, 0, 1, x, 2, 1).idle(15);
	}

	public static void alloySmelter(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "alloy_smelter", "Combining metals in the Alloy Kiln", 5, 1, 1, 1);
		m.key(.5, .5, 1).hand("minecraft:copper_ingot", 0, 1, 1).idle(25).hand("ingot_nickel", 0, 1, 1);
		m.say("The Alloy Kiln combines two metals into an Alloy");
		m.hand("minecraft:coal", 0, 1, 1).idle(20).lit(true).say("It burns any ordinary fuel");
		m.key(.5, .5, 1).hand("ingot_constantan", 0, 1, 1).lit(false).say("Once finished, the result can be taken out by hand");
	}

	public static void crusher(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "crusher", "Processing items in the Crusher", 7, .8f, 1, 2);
		m.power("lv", 4, 1, 1, 5, 3);
		MotionElement drums = m.run((CrusherLogic.State state, int age, PonderLevel level) -> spinDrums(state, age * 18 % 360));
		m.key(2, 2, 1).item("minecraft:raw_iron", 2, 5, 1, 2, 2, 1).idle(15).item("minecraft:raw_iron", 2, 5, 1, 2, 2, 1);
		m.say("Items thrown into the top will be crushed");
		for (int x = 2; x < 5; x++)
			m.place("conveyor_basic[facing=east]", x, 0, 3);
		m.key(2, 0, 3).item("dust_iron", 2, 0, 2.5, 2, 0, 3, 4.6, 0, 3).idle(20).item("dust_iron", 2, 0, 2.5, 2, 0, 3, 4.6, 0, 3);
		m.say("The results come out at the front");
		Vec3 top = m.at(2, 2, 1).getBottomCenter();
		Actor zombie = Actor.zombie(m.k, top.x, top.z, 180);
		zombie.then(e -> e.setPos(top.add(0, 2.5, 0))).go(top.x, top.y + .3, top.z, .2);
		m.idle(15);
		zombie.go(top.x, top.y - 1.4, top.z, .012);
		m.key(2, 3, 1).talk("Anything alive that falls in will be crushed as well");
		for (int i = 0; i < 5; i++) {
			zombie.hurt();
			m.idle(16);
		}
		zombie.die();
		m.idle(30);
		m.redstone(0, 1, 2, drums);
	}

	private static final Field DRUM_ANGLE = ObfuscationReflectionHelper.findField(CrusherLogic.State.class, "barrelAngle");

	static void spinDrums(CrusherLogic.State state, float angle) {
		try {
			DRUM_ANGLE.setFloat(state, angle);
		} catch (IllegalAccessException e) {
			throw new IllegalStateException(e);
		}
	}

	/** Belts on scaffolding, at the height most machines take items from. */
	private static void belt(Machine m, int x, int z, String facing) {
		m.set("steel_scaffolding_standard", x, 0, z).set("conveyor_basic[facing=" + facing + "]", x, 1, z);
		m.show(x, 0, z, x, 1, z).idle(5);
	}

	private static MotionElement press(Machine m, CompoundTag pressing) {
		return m.run((MetalPressLogic.State state, int age, PonderLevel level) -> {
			pressing.getList("processor", Tag.TAG_COMPOUND).getCompound(0).putInt("process_processTick", age % 120);
			state.readSyncNBT(pressing, level.registryAccess());
		});
	}

	/** What a machine working on the belt has in the works, the way IE syncs it. */
	private static ListTag process(String recipe, String input, float turnsInto) {
		CompoundTag item = stack(input);
		item.putByte("Slot", (byte) 0);
		ListTag items = new ListTag();
		items.add(item);
		CompoundTag process = new CompoundTag();
		process.putString("recipe", "immersiveengineering:" + recipe);
		process.putInt("numInputs", 1);
		process.putFloat("process_transformationPoint", turnsInto);
		process.put("Items", items);
		ListTag processes = new ListTag();
		processes.add(process);
		return processes;
	}

	private static ListTag plate() {
		return process("metalpress/plate_iron", "minecraft:iron_ingot", .5f);
	}

	/** Sets a metal press going. */
	static void stamp(Machine m) {
		CompoundTag pressing = new CompoundTag();
		pressing.put("mold", stack("immersiveengineering:mold_plate"));
		pressing.put("processor", plate());
		press(m, pressing);
	}

	public static void metalPress(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "metal_press", "Processing items in the Metal Press", 7, .8f, 2, 3);
		m.power("lv", 1, 2, 0, 3, 1);
		m.key(1, 1, 0).hand("mold_plate", 1, 1, 0);
		CompoundTag pressing = new CompoundTag();
		pressing.put("mold", stack("immersiveengineering:mold_plate"));
		pressing.put("processor", new ListTag());
		MotionElement press = press(m, pressing);
		m.say("A Mold decides what the press will make");
		belt(m, -1, 0, "east");
		belt(m, 3, 0, "east");
		s.addInstruction(scene -> {
			pressing.put("processor", plate());
			press.restart();
		});
		m.key(1, 1, 0).say("Items on the belt will be pressed as they pass through");
		m.idle(60).redstone(1, 0, 0, press);
	}

	private static MotionElement pump(Machine m) {
		return m.run((SqueezerLogic.State state, int age, PonderLevel level) ->
				state.animation_piston = .34f + .34f * Mth.cos(age * .12f));
	}

	/** Turns the scene around and runs a belt into the machine's back. */
	private static void feed(Machine m, String... items) {
		m.k.s.rotateCameraY(180);
		m.idle(25);
		belt(m, 0, -2, "south");
		belt(m, 0, -1, "south");
		m.key(0, 1, -1);
		for (String item : items)
			m.item(item, 0, 1, -2.4, 0, 1, -.2).idle(12);
	}

	private static void fromFront(Machine m) {
		m.k.s.rotateCameraY(180);
		m.idle(25);
	}

	/** A pipe and a barrel for what comes out of the side. */
	private static Machine drain(Machine m, int fluid) {
		m.key(3, 0, 1).pipe(3, 0, 1, Direction.EAST, Direction.WEST).place("wooden_barrel", 4, 0, 1);
		return m.flow(fluid, 2.6, 0, 1, 4, 0, 1).idle(15);
	}

	private static void bubble(Machine m, int age, PonderLevel level) {
		if (age % 3 != 0)
			return;
		Vec3 at = m.at(age % 2, 2, age / 6 % 2).getBottomCenter().add(Math.random() * .6 - .3, 1, Math.random() * .6 - .3);
		level.addParticle(ParticleTypes.BUBBLE_POP, at.x, at.y, at.z, 0, .04, 0);
		if (age % 12 == 0)
			level.addParticle(ParticleTypes.WHITE_SMOKE, at.x, at.y, at.z, 0, .03, 0);
	}

	public static void squeezer(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "squeezer", "Processing items in the Industrial Squeezer", 7, .75f, 2, 2);
		m.power("lv", 0, 1, 2, -1, 3);
		MotionElement piston = pump(m);
		feed(m, "seed", "seed", "seed");
		m.say("Seeds and other items are inserted at the back");
		fromFront(m);
		drain(m, 0xb8a53c).say("The oil pressed out of them flows out of the side");
		m.redstone(2, 1, 2, piston);
	}

	public static void fermenter(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "fermenter", "Processing items in the Industrial Fermenter", 7, .75f, 2, 2);
		m.power("lv", 0, 1, 2, -1, 3);
		feed(m, "minecraft:potato", "minecraft:sugar_cane", "minecraft:apple");
		m.say("Crops are inserted at the back");
		fromFront(m);
		m.run((FermenterLogic.State state, int age, PonderLevel level) -> bubble(m, age, level));
		drain(m, 0xd8d8e8).say("They ferment into Ethanol, which flows out of the side");
		m.redstone(2, 1, 2);
	}

	public static void mixer(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "mixer", "Mixing fluids in the Mixer", 7, .75f, 2, 2);
		m.power("lv", 0, 1, 2, -1, 3);
		m.key(-1, 0, 1).pipe(-1, 0, 1, Direction.EAST, Direction.WEST).place("wooden_barrel", -2, 0, 1).flow(0x3f76e4, -2, 0, 1, -.4, 0, 1);
		m.run((MixerLogic.State state, int age, PonderLevel level) -> {
			if (age < 40)
				state.tank.fill(new FluidStack(Fluids.WATER, 100), FluidAction.EXECUTE);
		});
		m.say("Fluids are supplied from the side...");
		m.key(1, 2, 0).item("minecraft:sand", 1, 4, 0, 1, 1.6, 0).idle(10).item("minecraft:gravel", 1, 4, 0, 1, 1.6, 0);
		MotionElement agitator = m.run((MixerLogic.State state, int age, PonderLevel level) -> {
			state.isActive = true;
			state.animation_agitator = age * 9 % 360;
		});
		m.say("...and items are added at the back");
		m.key(1, 0, 3).pipe(1, 0, 3, Direction.NORTH, Direction.SOUTH).place("wooden_barrel", 1, 0, 4).flow(0x9a9a9a, 1, 0, 2.6, 1, 0, 4).say("Once mixed, the fluid flows out of the front");
		m.redstone(2, 1, 2, agitator);
	}

	public static void sawmill(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "sawmill", "Processing wood in the Sawmill", 7, .8f, 1, 2);
		m.power("lv", 2, 1, 0, 4, -1);
		m.key(3, 1, 1).hand("sawblade", 3, 1, 1).idle(20);
		CompoundTag sawing = new CompoundTag();
		sawing.put("sawblade", stack("immersiveengineering:sawblade"));
		MotionElement blade = m.run((SawmillLogic.State state, int age, PonderLevel level) -> {
			if (age == 0)
				state.sawblade = Kit.stack("sawblade");
			state.animation_bladeRotation = age * 36 % 360;
		});
		m.say("The Sawmill needs a Sawblade to cut planks");
		belt(m, -1, 1, "east");
		belt(m, 5, 1, "east");
		MotionElement logs = m.run((SawmillLogic.State state, int age, PonderLevel level) -> {
			int tick = age % 80;
			CompoundTag process = new CompoundTag();
			process.put("input", stack("minecraft:oak_log"));
			process.putInt("processTick", tick);
			process.putBoolean("stripped", tick > 25);
			process.putBoolean("sawed", tick > 50);
			ListTag processes = new ListTag();
			processes.add(process);
			sawing.put("processes", processes);
			state.readSyncNBT(sawing, level.registryAccess());
		});
		m.key(1, 1, 1).say("Logs are stripped first, then cut into planks");
		m.key(3, 0, 3).item("dust_wood", 3, 0, 2.5, 3, 0, 3.6).say("Sawdust comes out at the front");
		m.redstone(0, 1, 2, blade, logs);
	}

	public static void assembler(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "assembler", "Automating crafting with the Assembler", 7, .75f, 2, 2);
		m.power("lv", 1, 2, 1, 3, 3);
		m.key(1, 2, 1).hand(null, 1, 2, 1).say("Right-click it to set up to three recipes");
		belt(m, 1, 3, "north");
		m.key(1, 1, 3).item("minecraft:iron_ingot", 1, 1, 3.4, 1, 1, 2).idle(15).item("minecraft:stick", 1, 1, 3.4, 1, 1, 2);
		m.say("Deliver the ingredients to the input...");
		belt(m, 1, -1, "north");
		for (int i = 0; i < 3; i++)
			m.k.puff(ParticleTypes.CRIT, m.at(1, 2, 1).getBottomCenter().add(0, 1, 0), Vec3.ZERO, 3, 12).idle(8);
		s.rotateCameraY(180);
		m.idle(25);
		for (int i = 0; i < 2; i++)
			m.item("minecraft:iron_pickaxe", 1, 1, 0, 1, 1, -1.6).idle(15);
		m.focus(1, 2, -1).say("...and the crafted items come out the other side");
	}

	public static void autoWorkbench(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "auto_workbench", "Using the Automated Engineer's Workbench", 7, .8f, 2, 2);
		m.power("lv", 0, 1, 2, -1, 3);
		m.key(1, 1, 2).hand("blueprint", 1, 1, 2).say("Insert an Engineer's Blueprint and pick an item to make");
		belt(m, -1, 2, "east");
		m.key(-1, 1, 2).item("minecraft:iron_ingot", -1.3, 1, 2, 0, 1, 2).idle(15).item("minecraft:copper_ingot", -1.3, 1, 2, 0, 1, 2);
		m.say("Deliver the materials to its input...");
		CompoundTag crafting = new CompoundTag();
		crafting.put("blueprint", stack("immersiveengineering:blueprint"));
		crafting.put("processor", process("blueprint/component_iron", "minecraft:iron_ingot", .4375f));
		MotionElement hands = m.run((AutoWorkbenchLogic.State state, int age, PonderLevel level) -> {
			crafting.getList("processor", Tag.TAG_COMPOUND).getCompound(0).putInt("process_processTick", age % 180);
			state.readSyncNBT(crafting, level.registryAccess());
		});
		m.idle(160);
		belt(m, 3, 1, "east");
		m.focus(3, 1, 1).item("component_iron", 2.4, 1, 1, 3.6, 1, 1).say("...and the finished items leave on the belt");
		m.redstone(1, 0, 2, hands);
	}

	public static void bottlingMachine(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "bottling_machine", "Filling items in the Bottling Machine", 7, .8f, 2, 2);
		m.power("lv", 2, 1, 0, 3, -1);
		m.key(-1, 0, 0).pipe(-1, 0, 0, Direction.EAST, Direction.WEST).place("wooden_barrel", -2, 0, 0).flow(0x3f76e4, -2, 0, 0, -.4, 0, 0);
		m.run((BottlingMachineLogic.State state, int age, PonderLevel level) ->
				state.tank.setFluid(new FluidStack(Fluids.WATER, Math.min(8000, 1 + age * 100))));
		m.say("Fluids are supplied to the tank...");
		belt(m, -1, 1, "east");
		belt(m, 3, 1, "east");
		for (int i = 0; i < 2; i++)
			m.focus(1, 1, 1).item("minecraft:bucket", -1.3, 1, 1, 1, 1, 1).idle(40).item("minecraft:water_bucket", 1, 1, 1, 3.6, 1, 1);
		m.say("...and containers are filled as they pass through");
		m.redstone(1, 0, 1);
	}

	public static void refinery(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "refinery", "Refining fluids in the Refinery", 9, .62f, 2, 3);
		m.power("lv", 2, 1, 0, 4, -1);
		m.key(5, 0, 1).pipe(-1, 0, 1, Direction.EAST, Direction.WEST).place("wooden_barrel", -2, 0, 1).pipe(5, 0, 1, Direction.EAST, Direction.WEST).place("wooden_barrel", 6, 0, 1);
		m.flow(0xb8a53c, -2, 0, 1, -.4, 0, 1).flow(0xd8d8e8, 6, 0, 1, 4.4, 0, 1);
		m.say("Fluids are supplied from both sides...");
		for (int x = 0; x < 5; x += 4) {
			Vec3 vent = m.at(x, 3, 0).getBottomCenter();
			m.k.puff(ParticleTypes.CLOUD, vent, new Vec3(0, .04, 0), .2f, 120);
		}
		m.focus(2, 0, 3).pipe(2, 0, 3, Direction.NORTH, Direction.SOUTH).place("wooden_barrel", 2, 0, 4).flow(0xc8a030, 2, 0, 2.6, 2, 0, 4).say("...and refined into a new one, such as Biodiesel");
		m.key(2, 1, 2).hand("plate_copper", 2, 1, 2).say("Many recipes require a Catalyst, which is not consumed");
		m.redstone(4, 1, 2);
	}

	public static void dieselGenerator(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "diesel_generator", "Generating energy with the Diesel Generator", 7, .75f, 2, 1);
		m.key(3, 0, 4).place("metal_barrel", 3, 0, 4).say("The Diesel Generator burns Biodiesel and similar fuels");
		MotionElement fan = m.run((DieselGeneratorLogic.State state, int age, PonderLevel level) ->
				state.animation_fanRotation = (state.animation_fanRotation + Math.min(18, age * .3f)) % 360);
		Vec3 exhaust = m.at(2, 3, 2).getBottomCenter();
		s.effects().emitParticles(exhaust, s.effects().simpleParticleEmitter(ParticleTypes.CAMPFIRE_COSY_SMOKE,
				new Vec3(0, .06, 0)), .2f, 120);
		m.key(1, 2, 0);
		for (int x = 0; x < 3; x++)
			m.place("connector_hv[facing=down]", x, 3, 0);
		m.place("capacitor_hv", 4, 0, 0).place("connector_hv[facing=down]", 4, 1, 0);
		m.k.wire(Kit.wireFor("hv"), m.at(2, 3, 0), m.at(4, 1, 0));
		m.say("Up to three HV Connectors on top will carry its energy away");
		m.place("minecraft:lever[face=wall,facing=east]", 3, 1, 2).key(3, 1, 2);
		m.k.toggle(m.at(3, 1, 2));
		m.run(fan, false);
		m.k.sayShared("redstone");
	}

	public static void arcFurnace(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "arcfurnace", "Processing items in the Arc Furnace", 9, .56f, 2, 2);
		m.key(2, 4, 2).hand("graphite_electrode", 2, 4, 2).idle(20);
		CompoundTag smelting = new CompoundTag();
		smelting.putByte("electrodeMask", (byte) 7);
		m.run((ArcFurnaceLogic.State state, int age, PonderLevel level) -> {
			if (age == 0)
				state.readSyncNBT(smelting, level.registryAccess());
		});
		m.say("The Arc Furnace requires three Graphite Electrodes, which wear out over time");
		s.rotateCameraY(180);
		m.idle(25);
		for (int x = 1; x < 4; x++)
			m.place("connector_hv[facing=south]", x, 1, -1);
		m.place("capacitor_hv", 5, 0, -2).place("connector_hv[facing=down]", 5, 1, -2);
		m.k.wire(Kit.wireFor("hv"), m.at(5, 1, -2), m.at(3, 1, -1));
		m.idle(15).key(2, 1, -1).say("Energy is supplied through the ports at the back");
		s.rotateCameraY(180);
		m.idle(25);
		MotionElement arc = m.run((ArcFurnaceLogic.State state, int age, PonderLevel level) -> {
			if (age == 0) {
				CompoundTag active = smelting.copy();
				active.putBoolean("active", true);
				state.readSyncNBT(active, level.registryAccess());
			}
			int cycle = age % 120;
			state.pouringMetal = cycle >= 60 && cycle < 100 ? 100 - cycle : 0;
		});
		m.key(2, 4, 2);
		for (int i = 0; i < 4; i++)
			m.item(i % 2 == 0 ? "minecraft:iron_ingot" : "dust_coke", 2, 7, 2, 2, 4, 2).idle(6);
		m.say("Ingredients are inserted from the top");
		m.key(2, 0, 4).say("Molten metal pours into the tray at the front, ready to be taken out");
		m.redstone(0, 1, 4, arc);
	}

	public static void lightningRod(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "lightning_rod", "Generating energy with the Lightning Rod", 7, .75f, 2, 2);
		strike(m, 3);
		m.key(1, 2, 1).say("The Lightning Rod turns lightning strikes into energy");
		m.key(1, 5, 1);
		for (int y = 3; y < 6; y++)
			m.place("steel_fence", 1, y, 1);
		m.say("Steel Fences on top will attract lightning more often");
		strike(m, 6);
		m.idle(30);
	}

	private static void strike(Machine m, int y) {
		Vec3 at = m.at(1, y, 1).getBottomCenter();
		m.k.s.world().createEntity(level -> {
			LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
			bolt.setVisualOnly(true);
			bolt.setSilent(true);
			bolt.moveTo(at);
			return bolt;
		});
	}

	public static void tank(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "sheetmetal_tank", "Storing fluids in the Fluid Tank", 7, .65f, 2, 2);
		m.key(1, 4, 1).pipe(1, 5, 1, Direction.DOWN, Direction.EAST).pipe(2, 5, 1, Direction.WEST, Direction.EAST);
		m.run((SheetmetalTankLogic.State state, int age, PonderLevel level) ->
				state.tank.setFluid(new FluidStack(Fluids.WATER, Math.min(400_000, 1 + age * 3000))));
		m.say("The Tank stores up to 512 Buckets of fluid");
		m.key(1, 0, 2).pipe(1, 0, 2, Direction.NORTH, Direction.SOUTH).place("wooden_barrel", 1, 0, 3);
		m.place("minecraft:lever[face=wall,facing=east]", 2, 0, 1).idle(5);
		m.k.toggle(m.at(2, 0, 1));
		m.run((SheetmetalTankLogic.State state, int age, PonderLevel level) ->
				state.tank.setFluid(new FluidStack(Fluids.WATER, Math.max(250_000, 400_000 - age * 1000))));
		m.say("When powered by Redstone, it empties itself into adjacent pipes and containers");
	}

	public static void silo(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = build(s, u, "silo", "Storing items in the Item Silo", 7, .55f, 2, 2);
		m.key(1, 6, 1).place("minecraft:hopper", 1, 7, 1);
		for (int i = 0; i < 3; i++)
			m.item("minecraft:cobblestone", 1, 10, 1, 1, 7.8, 1).idle(8);
		m.run((SiloLogic.State state, int age, PonderLevel level) -> {
			state.identStack = new ItemStack(Items.COBBLESTONE);
			state.storageAmount = Math.min(20_736, 64 + age * 160);
		});
		m.say("The Silo stores a large amount of one kind of item");
		m.place("conveyor_basic[facing=south]", 1, 0, 2).place("conveyor_basic[facing=south]", 1, 0, 3);
		m.place("minecraft:lever[face=wall,facing=east]", 2, 0, 1).key(1, 0, 2).idle(5);
		m.k.toggle(m.at(2, 0, 1));
		for (int i = 0; i < 3; i++)
			m.item("minecraft:cobblestone", 1, 0, 1.6, 1, 0, 3.6).idle(8);
		m.say("When powered by Redstone, items are put out at the bottom");
	}

	public static void bucketWheel(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "bucket_wheel", "Building the Bucket Wheel", 9, .58f);
		Machine wheel = new Machine(k, "bucket_wheel", 1, 4, true);
		k.key(4, 4, 4).talkShared("pattern");
		for (int y = 0; y < 7; y++)
			wheel.show(0, y, 0, 6, y, 0).idle(8);
		k.idle(40).key(4, 4, 4).outline(PonderPalette.GREEN, 4, 4, 4, 60).hammer(4, 4, 4).talkShared("form").idle(45);
		FormedElement formed = FormedElement.wheel(new BlockPos(4, 4, 4));
		s.world().setBlocks(u.select().fromTo(1, 1, 4, 7, 7, 4), Blocks.AIR.defaultBlockState(), false);
		k.fadeIn(0, formed);
		s.effects().indicateSuccess(new BlockPos(4, 4, 4));
		k.idle(30);
		s.addInstruction(scene -> formed.digging = true);
		k.key(4, 4, 4).say("The Bucket Wheel is the digging part of an Excavator. It does nothing on its own");
	}

	public static void excavator(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "excavator", "Mining veins with the Excavator", 9, .56f);
		BlockPos origin = new BlockPos(3, 1, 0), hit = new BlockPos(4, 4, 7);
		// a trench for the wheel to reach into, with the machine standing on its banks
		k.fill("minecraft:stone", 2, 1, 1, 6, 1, 8).fill("minecraft:grass_block", 2, 2, 1, 6, 2, 8).fill("minecraft:iron_ore", 3, 1, 2, 5, 1, 4);
		k.fill("minecraft:air", 4, 1, 0, 4, 2, 6);
		for (int z = 2; z < 5; z++)
			k.set(z == 3 ? "minecraft:iron_ore" : "minecraft:stone", 4, 0, z);
		k.show(2, 1, 1, 6, 2, 8).idle(15);
		if (Minecraft.getInstance().level != null)
			MultiblockHandler.getByUniqueName(IEApi.ieLoc("excavator_demo")).getStructure(Minecraft.getInstance().level)
					.forEach(b -> k.set(b.state(), origin.offset(b.pos())));
		k.key(4, 4, 5).talkShared("pattern");
		for (int z = 7; z > 1; z--)
			k.show(new BlockPos(3, 3, z), new BlockPos(3, 5, z)).show(new BlockPos(5, 3, z), new BlockPos(5, 5, z)).idle(6);
		k.show(4, 3, 7, 4, 5, 7).idle(50);
		k.key(4, 6, 3).show(4, 1, 0, 4, 7, 6).idle(10);
		k.say("The Bucket Wheel goes in between its arms, and reaches into the ground");
		s.rotateCameraY(90);
		k.idle(25).key(4, 4, 7).outline(PonderPalette.GREEN, 4, 4, 7, 60).hammer(4, 4, 7).talkShared("form").idle(45);
		FormedElement machine = new FormedElement(new BlockPos(3, 3, 2));
		s.world().setBlocks(u.select().fromTo(3, 3, 0, 5, 7, 7), Blocks.AIR.defaultBlockState(), false);
		s.world().setBlocks(u.select().fromTo(4, 1, 0, 4, 2, 6), Blocks.AIR.defaultBlockState(), false);
		k.fadeIn(0, machine);
		s.effects().indicateSuccess(hit);
		k.idle(40).place("connector_hv[facing=west]", 6, 4, 6).place("capacitor_hv", 8, 1, 6).place("connector_hv[facing=down]", 8, 2, 6);
		k.wire(Kit.wireFor("hv"), new BlockPos(8, 2, 6), new BlockPos(6, 4, 6));
		k.idle(10).key(6, 4, 6).sayShared("power");
		s.addInstruction(scene -> machine.digging = true);
		k.key(4, 4, 7);
		k.talk("Over a mineral vein, the wheel digs up its ores and puts them out at the back");
		for (int i = 0; i < 6; i++) {
			k.drop(i % 2 == 0 ? "minecraft:raw_iron" : "minecraft:cobblestone", new Vec3(4.5, 4.4, 8.3), new Vec3(0, .05, .02), 90);
			k.puff(ParticleTypes.CLOUD, new Vec3(4.5, 1.3, 3.5), Vec3.ZERO, 1, 10).idle(18);
		}
		s.rotateCameraY(-90);
		k.idle(25).key(4, 1, 1).say("Veins deplete over time. Use Survey Tools to find new ones");
	}

}
