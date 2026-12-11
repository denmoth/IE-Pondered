package com.denmoth.iepondered.scenes;

import blusunrize.immersiveengineering.api.wires.WireType;
import com.denmoth.ponderedlib.Actor;
import com.mojang.math.Transformation;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Building parts, redstone components and what else is found around a workshop. */
public class WorkshopScenes {
	private static final String LEVER = "minecraft:lever[face=floor,facing=east]", RS = "connector_redstone[facing=down]";

	private static BlockPos at(int x, int y, int z) {
		return new BlockPos(x, y, z);
	}

	public static void posts(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "posts", "Holding up Wires and lamps with Posts", 9, .58f);
		k.post("treated", 6, 4).key(6, 3, 4).say("Posts are four blocks tall and easy to climb");
		k.key(6, 4, 4).hammer(6, 4, 4).idle(15);
		for (Direction arm : new Direction[]{Direction.EAST, Direction.WEST})
			k.arm("treated", at(6, 4, 4), arm);
		k.say("Right-click the top with a Hammer to attach arms");
		k.key(5, 3, 4).place("electric_lantern[facing=up,active=false]", 5, 3, 4).place("connector_lv_relay[facing=down]", 5, 5, 4);
		k.post("treated", 2, 4, Direction.EAST).place("connector_lv_relay[facing=down]", 3, 5, 4).place("electric_lantern[facing=up,active=false]", 3, 3, 4);
		BlockPos from = EnergyScenes.source(k, "lv", 8, 4);
		k.wire(WireType.COPPER, from, at(5, 5, 4));
		k.idle(8).wire(WireType.COPPER, at(5, 5, 4), at(3, 5, 4));
		k.idle(8).wire(WireType.COPPER, at(5, 5, 4), at(5, 3, 4));
		k.wire(WireType.COPPER, at(3, 5, 4), at(3, 3, 4));
		k.idle(20).lit(at(5, 3, 4), true).lit(at(3, 3, 4), true);
		k.say("Lamps hang below the arms, while Connectors and Relays stand on top");
		k.key(2, 2, 4).place("post_transformer[facing=west]", 3, 2, 4).focus(3, 2, 4).say("Transformers for low and medium voltage can be mounted on a Post, too");
	}

	public static void wallmounts(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "wallmounts", "Attaching things to walls with Wallmounts", 5, 1);
		k.fill("minecraft:stone_bricks", 0, 1, 3, 4, 3, 3);
		for (int y = 1; y < 4; y++)
			k.show(0, y, 3, 4, y, 3).idle(4);
		k.place("treated_wallmount[facing=south,orientation=side_up]", 3, 2, 2).place("connector_lv_relay[facing=down]", 3, 3, 2);
		k.key(3, 2, 2).say("Wallmounts hold up whatever is placed on them");
		k.place("treated_wallmount[facing=south,orientation=side_up]", 1, 2, 2).key(1, 2, 2).hammer(1, 2, 2).idle(20);
		k.swap("treated_wallmount[facing=south,orientation=side_down]", 1, 2, 2).place("electric_lantern[facing=up,active=false]", 1, 1, 2);
		k.wire(WireType.COPPER, at(3, 3, 2), at(1, 1, 2));
		k.wire(WireType.COPPER, EnergyScenes.source(k, "lv", 4, 0), at(3, 3, 2));
		k.idle(20).lit(at(1, 1, 2), true).say("Sneak and Right-click with a Hammer to flip them for things that hang below");
	}

	public static void lamps(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "lamps", "Lighting with Lanterns and Cage Lamps", 5, 1);
		k.fill("treated_wood_horizontal", 0, 1, 3, 4, 3, 3).show(0, 1, 3, 4, 3, 3).idle(10);
		k.place("lantern[facing=north]", 3, 2, 2).key(3, 2, 2).hand("screwdriver", 3, 2, 2).say("Lanterns need nothing to shine. A Screwdriver changes how bright they are");
		k.place("cagelamp[facing=north,active=false]", 1, 2, 2).place(LEVER, 1, 1, 2).idle(10).toggle(at(1, 1, 2)).set("cagelamp[facing=north,active=true]", 1, 2, 2);
		k.key(1, 2, 2).say("Cage Lamps light up when powered by Redstone");
		k.key(1, 2, 2).hand("screwdriver", 1, 2, 2).idle(15).set("cagelamp[facing=north,active=false]", 1, 2, 2).say("Sneak and Right-click with a Screwdriver to invert that");
	}

	public static void turntable(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "turntable", "Rotating blocks with the Turntable", 5, 1);
		k.place("turntable[facing=up]", 2, 1, 2).place("minecraft:carved_pumpkin[facing=north]", 2, 2, 2).place(LEVER, 1, 1, 2).idle(5);
		k.key(2, 2, 2).talk("Powered by Redstone, the Turntable rotates the block in front of it");
		for (int i = 0; i < 4; i++) {
			k.idle(15).toggle(at(1, 1, 2)).set("minecraft:carved_pumpkin[facing=" + new String[]{"east", "south", "west", "north"}[i] + "]", 2, 2, 2);
			k.idle(12).toggle(at(1, 1, 2));
		}
		k.key(2, 1, 2).place(LEVER, 2, 1, 1).say("It turns differently depending on the side the signal comes from");
		k.key(2, 1, 2).hammer(2, 1, 2).idle(10).toggle(at(2, 1, 1)).set("minecraft:carved_pumpkin[facing=south]", 2, 2, 2);
		k.say("Sneak and Right-click a side with a Hammer to set how far it turns");
	}

	public static void craftingTable(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "craftingtable", "Using the Engineer's Crafting Table", 5, 1);
		k.place("craftingtable[facing=north]", 2, 1, 2).key(2, 1, 2);
		Actor actor = Actor.everywhere() ? Actor.player(k, 2.2, 1, .7, 0) : null;
		for (String item : new String[]{"plate_iron", "minecraft:copper_ingot", "plate_iron"}) {
			k.item(item, 2, 3.4, 2, 2, 1.9, 2).idle(8);
			if (actor != null)
				actor.swing();
		}
		k.say("The Engineer's Crafting Table keeps its ingredients when closed");
		k.key(2, 1, 2).hand("component_iron", 2, 1, 2).say("It also has a drawer for spare parts");
	}

	public static void circuits(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "circuits", "Building logic with the Logic Unit", 7, .85f);
		k.set("circuit_table[facing=north,multiblockslave=false]", 4, 1, 5).set("circuit_table[facing=north,multiblockslave=true]", 5, 1, 5).show(4, 1, 5, 5, 1, 5).idle(8);
		k.key(4, 1, 5);
		for (String item : new String[]{"electron_tube", "circuit_board", "wire_copper"})
			k.item(item, 4.5, 3.4, 5, 4.5, 2, 5).idle(8);
		k.say("The Circuit Workbench turns Vacuum Tubes, a Circuit Backplane and wire into a Logic Circuit");
		k.key(5, 1, 5).place("connector_lv[facing=north]", 5, 1, 6);
		k.wire(WireType.COPPER, EnergyScenes.source(k, "lv", 2, 6), at(5, 1, 6));
		k.idle(15).say("It needs energy for soldering, supplied from the back");
		k.key(3, 1, 2).place("logic_unit[facing=north]", 3, 1, 2).idle(8).hand("logic_circuit", 3, 1, 2).say("Logic Circuits are put to work in a Logic Unit, which holds up to ten");
		k.place("connector_bundled[facing=west]", 4, 1, 2).place(RS, 6, 1, 1).place(RS, 6, 1, 3).place(LEVER, 6, 1, 0).place(LEVER, 6, 1, 4);
		k.place("connector_bundled[facing=east]", 2, 1, 2).place(RS, 0, 1, 2).place("minecraft:redstone_lamp", 0, 1, 1);
		WireElement[] in = {k.wire(WireType.REDSTONE, at(6, 1, 1), at(4, 1, 2)), k.wire(WireType.REDSTONE, at(6, 1, 3), at(4, 1, 2))};
		WireElement out = k.wire(WireType.REDSTONE, at(2, 1, 2), at(0, 1, 2));
		k.live(in[0], false).live(in[1], false).live(out, false).idle(15);
		k.key(4, 1, 2).say("Signals reach it through a Redstone Interface Connector, which carries all 16 colors at once");
		k.key(3, 1, 2).talk("Each circuit combines two signals into a new one. This one needs both to be on");
		k.idle(20).toggle(at(6, 1, 0)).live(in[0], true).idle(30).toggle(at(6, 1, 4)).live(in[1], true).idle(10).live(out, true).swap("minecraft:redstone_lamp[lit=true]", 0, 1, 1).idle(70);
	}

	public static void machineInterface(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "machine_interface", "Watching machines with the Machine Interface", 7, .85f);
		Machine press = new Machine(k, "metal_press", 2, 3, true).ready();
		press.place("connector_lv[facing=down]", 1, 3, 0);
		k.wire(WireType.COPPER, EnergyScenes.source(k, "lv", 6, 5), press.at(1, 3, 0));
		k.idle(15);
		MultiblockScenes.stamp(press);
		k.key(3, 1, 2).place("machine_interface[facing=south]", 3, 1, 2).say("Placed against the Redstone panel of a machine, the Machine Interface keeps an eye on it");
		k.place("connector_bundled[facing=east]", 2, 1, 2).place(RS, 0, 1, 2).place("minecraft:redstone_lamp", 0, 1, 1);
		WireElement wire = k.wire(WireType.REDSTONE, at(2, 1, 2), at(0, 1, 2));
		k.live(wire, false).idle(15).key(3, 1, 2).hand(null, 3, 1, 2).idle(15).live(wire, true).swap("minecraft:redstone_lamp[lit=true]", 0, 1, 1);
		k.say("It is given conditions, such as a lack of energy, and gives off a signal of a chosen color for each");
		k.key(3, 1, 2).say("A signal sent back to it can stop the machine");
	}

	public static void electromagnet(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "electromagnet", "Collecting items with the Electromagnet", 7, .85f);
		k.place("electromagnet[facing=north]", 3, 1, 5).place("connector_lv[facing=west]", 4, 1, 5);
		BlockPos from = EnergyScenes.source(k, "lv", 6, 6);
		int[][] spots = {{1, 1}, {5, 2}, {3, 0}, {0, 3}};
		for (int[] spot : spots)
			k.drop("minecraft:iron_nugget", new Vec3(spot[0] + .5, 2.5, spot[1] + .5), Vec3.ZERO, 45);
		k.idle(25).wire(WireType.COPPER, from, at(4, 1, 5));
		k.idle(20).key(3, 1, 5);
		for (int[] spot : spots)
			k.item("minecraft:iron_nugget", spot[0], 1, spot[1], 3, 1.1, 4);
		k.say("Supplied with energy, the Electromagnet pulls in items up to 6 blocks in front of it");
		k.place(LEVER, 2, 1, 5).toggle(at(2, 1, 5)).key(3, 1, 5).drop("minecraft:iron_nugget", new Vec3(2.5, 3, 1.5), Vec3.ZERO, 100).say("When powered by Redstone, it will stop");
	}

	public static void components(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "components", "Building blocks of large machines", 9, .6f);
		String[] blocks = {"rs_engineering", "light_engineering", "heavy_engineering", "generator", "radiator", "coil_lv", "coil_mv", "coil_hv"};
		k.key(4, 1, 2);
		for (int i = 0; i < blocks.length; i++)
			k.place(blocks[i], 7 - i % 4 * 2, 1, 1 + i / 4 * 2);
		k.say("These blocks do nothing by themselves. They are parts of Multiblocks");
		k.hide(0, 1, 0, 8, 1, 4).idle(15);
		Machine press = new Machine(k, "metal_press", 6, 4, true);
		press.show(0, 0, 0, 2, 2, 0).idle(10);
		BlockPos panel = press.at(1, 0, 0);
		k.key(panel.getX(), 1, 4).outline(PonderPalette.RED, panel.getX(), panel.getY(), panel.getZ(), 90).say("The Redstone Engineering Block becomes the panel a signal stops the machine at");
		k.key(panel.getX(), 3, 4).outline(PonderPalette.BLUE, panel.getX(), 3, 4, 90).say("Heavy and Light Engineering Blocks hold the machinery. One of them usually takes in the energy");
		k.hide(6, 1, 4, 8, 3, 4).idle(15);
		Machine diesel = new Machine(k, "diesel_generator", 5, 3, true);
		diesel.show(0, 0, 0, 2, 2, 4).idle(10);
		k.key().focus(diesel.at(1, 1, 4).getCenter()).say("Generator and Radiator Blocks make up a Diesel Generator...");
		k.hide(5, 1, 3, 7, 3, 7).idle(15);
		Machine rod = new Machine(k, "lightning_rod", 1, 3, true);
		rod.show(0, 0, 0, 2, 2, 2).idle(10);
		k.focus(rod.at(1, 1, 1).getCenter()).say("...and Coil Blocks a Lightning Rod");
	}

	public static void basicEngineering(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "basic_engineering", "Using Basic Engineering Blocks", 5, 1);
		k.place("basic_engineering", 2, 1, 2).key(2, 1, 2).say("The Basic Engineering Block is a crafting ingredient");
		k.key(2, 1, 2);
		String[] made = {"capacitor_lv", "sorter", "item_batcher", "turntable", "logic_unit", "cloche"};
		k.talk("Accumulators, Routers and many other devices are built around it");
		for (String item : made) {
			k.drop(item, new Vec3(2.5, 2.2, 2.5), new Vec3((Math.random() - .5) * .25, .2, -.12 * Math.random()), 120);
			k.idle(12);
		}
		k.idle(50);
	}

	public static void switchboard(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "switchboard", "Linking Redstone networks with the Switchboard", 7, .85f);
		k.place("redstone_switchboard[facing=north]", 3, 1, 3).place(RS, 0, 1, 3).place(LEVER, 0, 1, 2).place(RS, 6, 1, 3).place("minecraft:redstone_lamp", 6, 1, 2);
		k.nbt(at(0, 1, 3), tag -> {
			tag.putInt("ioMode", 1);
			tag.putInt("redstoneChannel", 11);
		});
		k.nbt(at(6, 1, 3), tag -> {
			tag.putInt("ioMode", 2);
			tag.putInt("redstoneChannel", 14);
		});
		WireElement in = k.wire(WireType.REDSTONE, at(0, 1, 3), 0, at(3, 1, 3), 1), out = k.wire(WireType.REDSTONE, at(3, 1, 3), 0, at(6, 1, 3), 0);
		k.live(in, false).live(out, false).idle(15).key(3, 1, 3).say("The Redstone Switchboard links two networks of Redstone Wires");
		k.key(3, 1, 3).hand("screwdriver", 3, 1, 3).idle(20).toggle(at(0, 1, 2)).live(in, true).live(out, true).swap("minecraft:redstone_lamp[lit=true]", 6, 1, 2);
		k.say("A Screwdriver opens its panel, where any color of one can be linked to any color of the other");
		k.key(3, 1, 3).hand("screwdriver", 3, 1, 3).idle(15).live(out, false).set("minecraft:redstone_lamp", 6, 1, 2).say("Signals can be inverted on the way. They only ever go one way");
	}

	public static void chutes(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "chutes", "Dropping items through Chutes", 5, .9f);
		k.place("crate", 2, 1, 2);
		for (int y = 2; y < 5; y++)
			k.place("chute_steel", 2, y, 2);
		k.key(2, 3, 2);
		for (int i = 0; i < 4; i++)
			k.item("minecraft:iron_ingot", 2, 6.5, 2, 2, 2, 2).idle(8);
		k.say("Chutes let items and small creatures fall straight down, into an inventory below");
		k.hide(2, 1, 2, 2, 1, 2).idle(15);
		k.set("chute_steel", 1, 2, 2).key(2, 2, 2).hammer(2, 2, 2).idle(20);
		k.nbt(at(2, 2, 2), tag -> {
			tag.putBoolean("diagonal", true);
			tag.putInt("facing", Direction.WEST.ordinal());
		});
		k.place("crate", 1, 1, 2).idle(10);
		k.say("Sneak and Right-click with a Hammer to lead one to the side");
	}

	public static void hatch(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "hatch", "Taking out items with the Item Hatch", 5, 1);
		k.place("reinforced_crate", 2, 1, 2).place("reinforced_crate", 2, 2, 2).place("hatch[facing=north]", 2, 1, 1);
		k.key(2, 1, 1).hand(null, 2, 1, 1).idle(10);
		Actor actor = Actor.everywhere() ? Actor.player(k, 3.6, 1, .2, 30) : null;
		if (actor != null)
			actor.swing().hold(Kit.stack("plate_steel"));
		k.drop("plate_steel", new Vec3(2.5, 1.5, .8), new Vec3(0, .1, -.08), 100).say("Right-click an Item Hatch to take a stack out of the inventory behind it");
		k.key(2, 1, 1).say("It works on machines as well, such as the Item Silo");
	}

	public static void stripCurtain(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "strip_curtain", "Sensing with Strip Curtains", 5, 1);
		for (int x = 0; x < 5; x++)
			k.place("conveyor_basic[facing=east]", x, 1, 2);
		k.fill("treated_wood_horizontal", 2, 1, 3, 2, 3, 3).show(2, 1, 3, 2, 3, 3).set("treated_wood_horizontal", 2, 1, 3);
		k.place("strip_curtain[ceiling_attached=true,facing=east]", 2, 2, 2).place("minecraft:redstone_lamp", 2, 3, 2).idle(5);
		k.key(2, 2, 2).say("Strip Curtains block the view, but nothing that moves");
		k.key(2, 2, 2).item("minecraft:iron_ingot", 0, 1, 2, 4.6, 1, 2).idle(26).swap("minecraft:redstone_lamp[lit=true]", 2, 3, 2);
		k.talk("They give off a Redstone signal while something passes through");
		k.idle(20).set("minecraft:redstone_lamp", 2, 3, 2).idle(60);
	}

	public static void gunpowderBarrel(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "gunpowder_barrel", "Blasting rock with Gunpowder Barrels", 7, .75f);
		k.fill("minecraft:stone", 1, 1, 3, 5, 4, 6).fill("minecraft:iron_ore", 4, 2, 3, 4, 2, 4).fill("minecraft:air", 3, 2, 3, 3, 2, 3).show(1, 1, 3, 5, 4, 6).idle(15);
		k.key(3, 2, 3).place("gunpowder_barrel", 3, 2, 3).say("The Gunpowder Barrel has to be set into rock to break it");
		k.key(3, 2, 3).hand("minecraft:flint_and_steel", 3, 2, 3).idle(25);
		k.puff(ParticleTypes.SMOKE, new Vec3(3.5, 3.1, 2.9), new Vec3(0, .05, 0), 2, 20).idle(25);
		k.puff(ParticleTypes.EXPLOSION, new Vec3(3.5, 2.5, 3.5), Vec3.ZERO, 4, 4);
		for (int x = 2; x < 5; x++)
			for (int y = 1; y < 4; y++)
				for (int z = 3; z < 5; z++)
					if (Math.abs(x - 3) + Math.abs(y - 2) + z - 3 < 3)
						if (x == 3 && y == 2 && z == 3)
							k.broken(x, y, z, null);
						else
							k.broken(x, y, z, x == 4 && y == 2 ? "minecraft:raw_iron" : "minecraft:cobblestone");
		k.idle(20).key(3, 2, 3).say("It blasts a regular hole, and destroys none of the items");
	}

	public static void structural(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "structural", "Decorating with ropes and cables", 7, .8f);
		k.fill("steel_scaffolding_standard", 5, 1, 4, 5, 3, 4).fill("steel_scaffolding_standard", 1, 1, 4, 1, 3, 4).show(1, 1, 4, 5, 3, 4).idle(10);
		k.place("connector_structural[facing=down]", 5, 4, 4).place("connector_structural[facing=down]", 1, 4, 4);
		k.key(5, 4, 4).hand("wirecoil_structure_steel", 5, 4, 4).idle(10);
		k.live(k.wire(WireType.STRUCTURE_STEEL, at(5, 4, 4), at(1, 4, 4)), false).say("Structural Connectors take ropes and steel cables, just for the look of it");
		k.key(3, 5, 1).place("connector_structural[facing=down]", 4, 1, 1).place("balloon", 3, 5, 1);
		k.live(k.wire(WireType.STRUCTURE_ROPE, at(4, 1, 1), at(3, 5, 1)), false).idle(10).say("Ropes can also be tied to a Balloon");
	}

	public static void feedthrough(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "feedthrough", "Leading Wires through walls", 7, .8f);
		k.fill("minecraft:bricks", 3, 1, 1, 3, 3, 5);
		for (int y = 1; y < 4; y++)
			k.show(3, y, 1, 3, y, 5).idle(4);
		k.place("connector_lv[facing=west]", 4, 2, 3).place("connector_lv[facing=east]", 2, 2, 3).idle(5);
		k.key(2, 2, 3).hammer(2, 2, 3).idle(20);
		// the wall block in the middle keeps its looks, the insulators reach out of it on both sides
		for (int x = 2; x < 5; x++) {
			int offset = x - 3;
			k.set("feedthrough[facing=east]", x, 2, 3).nbt(at(x, 2, 3), tag -> {
				tag.putString("wire", WireType.COPPER.getUniqueName());
				tag.putInt("offset", offset);
				tag.put("middle", NbtUtils.writeBlockState(Blocks.BRICKS.defaultBlockState()));
			});
		}
		s.effects().indicateSuccess(at(3, 2, 3));
		k.idle(10).say("Right-click a Connector on either side of a wall with a Hammer to merge them into a Feedthrough Insulator");
		BlockPos from = EnergyScenes.source(k, "lv", 6, 3), lamp = k.lampPost(0, 6, Direction.NORTH);
		k.key(2, 2, 3).wire(WireType.COPPER, from, 0, at(4, 2, 3), 1);
		k.wire(WireType.COPPER, at(2, 2, 3), 0, lamp, 0);
		k.idle(20).lit(lamp, true).say("Each side takes a single Wire");
	}

	public static void cushion(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "cushion", "Landing safely on Jump Cushions", 5, .8f);
		s.setSceneOffsetY(-1);
		k.fill("treated_wood_horizontal", 3, 1, 3, 4, 4, 4).show(3, 1, 3, 4, 4, 4).place("cushion", 2, 1, 2).place("cushion", 2, 1, 1).place("cushion", 1, 1, 2).place("cushion", 1, 1, 1);
		Actor actor = Actor.player(k, 3.5, 5, 3.4, 135);
		k.idle(15).key(2, 1, 2).talk("Falling onto a Jump Cushion does no harm, from any height");
		actor.go(2.6, 5, 2.6, .12);
		k.idle(16);
		actor.go(2, 2, 2, .3);
		k.idle(22);
		k.puff(ParticleTypes.CLOUD, new Vec3(2, 2, 2), Vec3.ZERO, 4, 3).idle(70);
	}

	public static void shelf(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = MultiblockScenes.build(s, u, "shelf", "Storing Crates on the Crate Storage Shelf", 7, .75f, 1, 3);
		m.key(1, 2, 1).hand("crate", 1, 2, 1).idle(10);
		// the shelf cannot find its own contents in a scene, so they are put on it one by one
		BlockPos far = m.at(0, 0, 0).offset(1, 0, 1);
		for (int i : new int[]{0, 8, 4, 2, 16, 10, 18, 12, 6, 14, 20}) {
			Vec3 at = new Vec3(far.getX() - 1.0625 - i % 8 / 2 * .875, far.getY() + .9375 + i / 8, far.getZ() - 1.75);
			String block = i % 3 == 0 ? "reinforced_crate" : "crate";
			s.world().createEntity(level -> {
				Display.BlockDisplay crate = new Display.BlockDisplay(EntityType.BLOCK_DISPLAY, level);
				CompoundTag tag = crate.saveWithoutId(new CompoundTag());
				tag.put("block_state", NbtUtils.writeBlockState(Kit.state(block)));
				CompoundTag bright = new CompoundTag();
				bright.putInt("sky", 15);
				bright.putInt("block", 15);
				tag.put("brightness", bright);
				Transformation.CODEC.encodeStart(NbtOps.INSTANCE, new Transformation(null, null, new Vector3f(.75f), null))
						.ifSuccess(scaled -> tag.put("transformation", scaled));
				crate.load(tag);
				crate.setPos(at);
				return crate;
			});
			m.idle(5);
		}
		m.say("Right-click empty spaces with Crates or Shulker Boxes to store them on the shelf");
		m.key(1, 2, 1).hand(null, 1, 2, 1).say("Their contents are accessed from the shelf, one board at a time");
		m.key(1, 4, 1).place("minecraft:hopper", 1, 4, 1);
		for (int i = 0; i < 3; i++)
			m.item("minecraft:iron_ingot", 1, 6.5, 1, 1, 4.8, 1).idle(8);
		m.say("Hoppers and belts fill and empty every Crate in line with them");
	}

	public static void radioTower(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = MultiblockScenes.build(s, u, "radio_tower", "Sending Redstone signals with the Radio Tower", 9, .28f, 2, 2);
		s.setSceneOffsetY(-6);
		Vec3 top = m.at(2, 12, 2).getCenter();
		m.k.glow(400, (brush, time) -> {
			for (int wave = 0; wave < 3; wave++) {
				double r = (time / 20 + wave * 1.3) % 4 + 3;
				int color = (int) (200 * (1 - (r - 3) / 4)) << 24 | 0xff4040;
				for (int i = 0; i < 24; i++)
					brush.line(top.add(Math.cos(i * .2618) * r, 0, Math.sin(i * .2618) * r), top.add(Math.cos((i + 1) * .2618) * r, 0, Math.sin((i + 1) * .2618) * r), .08, color);
			}
		});
		m.key(2, 12, 2).say("The Radio Tower broadcasts Redstone signals to other towers tuned to its frequency");
		m.key(2, 2, 5).place("connector_lv[facing=down]", 1, 2, 5).place("connector_bundled[facing=down]", 2, 2, 5);
		m.say("It is supplied with energy on the left, while signals go in and out in the middle");
		m.key(2, 12, 2).say("Anything around that is taller will shorten its range");
	}

	public static void observer(SceneBuilder s, SceneBuildingUtil u) {
		Machine m = MultiblockScenes.build(s, u, "chunk_loader", "Keeping machines running with the Resonanz Observer", 7, .62f, 2, 2);
		m.key(1, 3, 1).say("The Resonanz Observer keeps its surroundings running while nobody is near");
		m.key(-1, 1, 1).set("steel_scaffolding_standard", -1, 0, 1).set("conveyor_basic[facing=east]", -1, 1, 1).show(-1, 0, 1, -1, 1, 1);
		for (int i = 0; i < 3; i++)
			m.item("minecraft:paper", -1.3, 1, 1, 0, 1, 1).idle(10);
		m.say("It records what it sees on paper, supplied from the left...");
		m.place("connector_lv[facing=west]", 3, 1, 1).place("capacitor_lv", 3, 0, 3).place("connector_lv[facing=down]", 3, 1, 3);
		m.k.wire(WireType.COPPER, m.at(3, 1, 3), m.at(3, 1, 1));
		m.focus(3, 1, 1).say("...and takes energy from the right");
		m.redstone(0, 1, 2);
	}
}
