package com.denmoth.iepondered.scenes;

import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.IEApiDataComponents;
import blusunrize.immersiveengineering.api.wires.WireType;
import com.denmoth.ponderedlib.Actor;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.function.Supplier;

public class ToolScenes {
	private static final Vec3 UP = new Vec3(0, .04, 0);

	private static BlockPos at(int x, int y, int z) {
		return new BlockPos(x, y, z);
	}

	private static ItemStack shaded(String id, String shader) {
		ItemStack stack = Kit.stack(id);
		stack.set(IEApiDataComponents.ATTACHED_SHADER, IEApi.ieLoc(shader));
		return stack;
	}

	/** Roughly where a tool held by an actor facing east or west points out. */
	private static Supplier<Vec3> muzzle(Actor actor, Actor target) {
		return () -> {
			Vec3 from = actor.feet().add(0, 1.25, 0);
			return from.add(target.chest().subtract(from).normalize().scale(1.1));
		};
	}

	private static void workbenchBlock(Kit k, int x, int z) {
		k.set("workbench[facing=north,multiblockslave=false]", x, 1, z).set("workbench[facing=north,multiblockslave=true]", x + 1, 1, z);
		k.show(x, 1, z, x + 1, 1, z).idle(8);
	}

	public static void workbench(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "workbench", "Using the Engineer's Workbench", 5, 1);
		workbenchBlock(k, 2, 2);
		Actor engineer = Actor.player(k, 1.1, 1, 1.6, -70);
		k.idle(10).key(2, 2, 2).hand("blueprint", 2, 1, 2);
		engineer.hold(Kit.stack("blueprint")).swing();
		k.idle(25).item("plate_iron", 2, 3.2, 2, 2, 2, 2).idle(10).item("minecraft:copper_ingot", 2, 3.2, 2, 2, 2, 2).idle(25);
		k.item("component_iron", 2.6, 2, 2, 2.6, 2.1, 2, 2.4, 1.6, .4).say("With an Engineer's Blueprint, the Workbench makes machine parts and cartridges");
		engineer.hold(Kit.stack("drill"));
		k.key(2, 2, 2).hand("drillhead_steel", 2, 1, 2).idle(25);
		engineer.swing().hold(Kit.fitted("drill", "drillhead_steel"));
		k.puff(ParticleTypes.CRIT, engineer.chest(), Vec3.ZERO, 4, 4).say("It also fits tools and weapons with parts and upgrades");
		k.key(2, 2, 2).hand("maintenance_kit", 2, 1, 2).say("A Maintenance Kit does the same on the go");
	}

	public static void shaders(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "shaders", "Changing the look of items with Shaders", 5, 1.15f);
		Actor engineer = Actor.player(k, 3.5, 1, 2.5, 90);
		engineer.hold(Kit.stack("railgun"));
		k.idle(20).key(3, 1, 2).focus(new Vec3(3.2, 2.2, 2.2)).talk("Shaders give weapons and tools a new look. They have no other effect");
		for (String shader : new String[]{"sunstrike", "glacis", "transpride", "phoenix"}) {
			k.idle(22);
			engineer.hold(shaded("railgun", shader));
		}
		k.idle(30);
		workbenchBlock(k, 0, 4);
		k.key(1, 1, 4).hand("shader_sunstrike", 1, 1, 4).say("To apply one, put the item in an Engineer's Workbench and add the Shader");
		k.hide(0, 1, 4, 1, 1, 4).idle(10).place("balloon", 1, 1, 1).idle(5);
		k.key(1, 1, 1).hand("shader_phoenix", 1, 1, 1).idle(15);
		k.nbt(at(1, 1, 1), tag -> {
			CompoundTag shader = new CompoundTag();
			shader.putString("IE:Shader", "immersiveengineering:phoenix");
			shader.putString("IE:ShaderType", "immersiveengineering:balloon");
			tag.put("shader", shader);
		});
		k.say("Balloons, Banners and Minecarts only need a Right-click");
		k.key(3, 1, 2).focus(new Vec3(3.2, 2.2, 2.2));
		engineer.look(135).hold(Kit.stack("shader_bag_epic"));
		k.idle(20).talk("Shader Grabbags hold a random one. They are found in chests, bought from villagers or dropped by bosses");
		k.idle(50);
		engineer.swing().hold(Kit.stack("shader_phoenix"));
		k.puff(ParticleTypes.FIREWORK, new Vec3(3.2, 2.2, 2.2), Vec3.ZERO, 5, 4).idle(80);
	}

	public static void toolbox(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "toolbox", "Carrying supplies in the Engineer's Toolbox", 5, 1.1f);
		Actor engineer = Actor.player(k, 3.5, 1, 2.5, 135);
		engineer.hold(Kit.stack("toolbox"));
		k.idle(15).key(3, 2, 2).say("The Engineer's Toolbox holds tools, wiring, food and other essentials");
		k.key(2, 1, 1);
		engineer.sneak(true);
		k.idle(10);
		engineer.swing().hold(ItemStack.EMPTY);
		k.place("toolbox_block[facing=north]", 2, 1, 1).say("Sneak and Right-click to place it on the ground");
		engineer.sneak(false);
		k.key(2, 1, 1).hand(null, 2, 1, 1).idle(10);
		for (String item : new String[]{"hammer", "wirecoil_copper", "minecraft:bread", "minecraft:iron_pickaxe"})
			k.item(item, 2, 2.6, 1, 2, 1.3, 1).idle(10);
		k.say("Right-click it to look inside");
		engineer.sneak(true);
		k.key(2, 1, 1).hand(null, 2, 1, 1).idle(15).hide(2, 1, 1, 2, 1, 1);
		engineer.swing().hold(Kit.stack("toolbox"));
		k.say("Sneak and Right-click again to pick it up with everything in it");
	}

	public static void wirecutter(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "wirecutter", "Removing Wires with Wire Cutters", 7, .85f);
		k.place("minecraft:oak_fence", 3, 1, 3).place("connector_lv_relay[facing=down]", 3, 2, 3);
		int[][] ends = {{6, 3}, {0, 1}, {0, 5}};
		WireElement[] wires = new WireElement[3];
		for (int i = 0; i < 3; i++) {
			k.place("connector_lv_relay[facing=down]", ends[i][0], 1, ends[i][1]);
			wires[i] = k.wire(WireType.COPPER, at(ends[i][0], 1, ends[i][1]), at(3, 2, 3));
			k.live(wires[i], false);
		}
		Actor engineer = Actor.player(k, 2.5, 1, .5, 0).hold(Kit.stack("wirecutter"));
		k.idle(20).key(3, 2, 3);
		engineer.walk(2.8, 1, 2).look(-20);
		k.hand("wirecutter", 3, 2, 3).idle(8);
		engineer.swing();
		for (WireElement wire : wires)
			k.visible(wire, false);
		for (int i = 0; i < 3; i++)
			k.item("wirecoil_copper", 3, 2.4, 3, 3 + (i - 1), 1, 2.2);
		k.say("Right-click a Connector to remove every Wire attached to it");
		for (int i = 0; i < 2; i++)
			k.visible(wires[i], true);
		k.key(5, 2, 3).focus(new Vec3(5, 2, 3.5)).hand("wirecutter", 5, 1, 3);
		engineer.walk(4.8, 1, 2).look(0);
		engineer.swing();
		k.idle(5).visible(wires[0], false).item("wirecoil_copper", 4.5, 2, 3, 4.5, 1, 2.4);
		k.say("Right-click a single Wire to cut only that one");
	}

	public static void voltmeter(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "voltmeter", "Measuring with the Multimeter", 7, .85f);
		BlockPos from = EnergyScenes.source(k, "lv", 6, 3);
		k.place("furnace_heater[facing=up,active=true]", 0, 1, 3).place("minecraft:furnace[facing=north,lit=true]", 0, 1, 2).place(EnergyScenes.LV, 0, 2, 3);
		k.wire(WireType.COPPER, from, at(0, 2, 3));
		Actor engineer = Actor.player(k, 4.8, 1, 1.5, -40).hold(Kit.stack("voltmeter"));
		k.idle(15).key(6, 1, 3).hand("voltmeter", 6, 2, 3);
		engineer.swing();
		k.say("The Multimeter shows how much energy a block has stored");
		k.key(6, 2, 3).hand("voltmeter", 6, 2, 3);
		engineer.swing().sneak(true);
		k.idle(25);
		engineer.sneak(false).walk(1.6, 1, 1.5).look(40).sneak(true).swing();
		k.hand("voltmeter", 0, 2, 3).focus(0, 2, 3).say("Sneak and Right-click two Connectors to find out how much is lost between them");
		engineer.sneak(false);
		k.place("minecraft:redstone_block", 3, 1, 5).place("minecraft:redstone_wire[power=15]", 2, 1, 5).key(2, 1, 5).say("It can also read the strength of a Redstone signal");
	}

	/** Digs out part of a wall; ores and the like are given by their place in it. */
	private static void dig(Kit k, Actor actor, int x1, int y1, int x2, int y2, int z, Map<BlockPos, String> drops) {
		actor.arms(-62, 0, -50, 0);
		Vec3 tip = new Vec3((x1 + x2 + 1) / 2d, (y1 + y2 + 1) / 2d, z - .1);
		k.puff(ParticleTypes.CRIT, tip, Vec3.ZERO, 3, 24).idle(25);
		for (BlockPos pos : BlockPos.betweenClosed(x1, y1, z, x2, y2, z))
			k.broken(pos.getX(), pos.getY(), pos.getZ(), drops.getOrDefault(pos, "minecraft:cobblestone"));
		actor.relax();
		k.idle(20);
	}

	public static void drill(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "drill", "Digging with the Mining Drill", 7, .72f);
		k.fill("minecraft:stone", 0, 1, 4, 6, 4, 6).fill("minecraft:iron_ore", 4, 2, 4, 4, 2, 4).fill("minecraft:obsidian", 1, 1, 5, 3, 1, 5).fill("minecraft:diamond_ore", 2, 2, 5, 2, 2, 5);
		k.show(0, 1, 4, 6, 4, 6);
		Actor engineer = Actor.player(k, 5, 1, .5, 0).hold(Kit.stack("drill"));
		Vec3 tool = new Vec3(4.7, 2.2, .5);
		k.idle(20).key().focus(tool).hand("drillhead_iron", 4, 2, 0).idle(30);
		engineer.hold(Kit.fitted("drill", "drillhead_iron"));
		k.say("The Mining Drill needs a Drill Head, fitted in an Engineer's Workbench");
		k.place("metal_barrel", 6, 1, 1).key(6, 1, 1).hand("drill", 6, 1, 1);
		engineer.look(-70).swing();
		k.say("It runs on Biodiesel and can be filled from a Barrel or Tank");
		engineer.look(0).walk(5, 1, 2.6);
		k.key(5, 2, 4).outline(PonderPalette.WHITE, u.select().fromTo(4, 1, 4, 5, 2, 4), 60).talk("An Iron Drill Head digs 2 by 2 blocks at once, and mines like an iron pickaxe");
		k.idle(45);
		dig(k, engineer, 4, 1, 5, 2, 4, Map.of(at(4, 2, 4), "minecraft:raw_iron"));
		k.idle(30);
		engineer.walk(2.5, 1, 2.2).look(0);
		k.key().focus(new Vec3(2.3, 2.2, 2.2)).hand("drillhead_steel", 2, 2, 2).idle(20);
		engineer.hold(Kit.fitted("drill", "drillhead_steel"));
		k.focus(2, 2, 4).outline(PonderPalette.WHITE, u.select().fromTo(1, 1, 4, 3, 3, 4), 60).talk("A Steel Drill Head digs 3 by 3, and mines like a diamond one");
		k.idle(45);
		dig(k, engineer, 1, 1, 3, 3, 4, Map.of());
		engineer.go(2.5, 1, 3.3, .1);
		k.idle(15);
		dig(k, engineer, 1, 1, 3, 3, 5, Map.of(at(2, 2, 5), "minecraft:diamond",
				at(1, 1, 5), "minecraft:obsidian", at(2, 1, 5), "minecraft:obsidian", at(3, 1, 5), "minecraft:obsidian"));
		k.idle(20).key(2, 2, 4).say("Sneak to dig just a single block");
	}

	public static void buzzsaw(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "buzzsaw", "Felling trees with the Buzzsaw", 7, .6f);
		String leaves = "minecraft:oak_leaves[persistent=true]";
		k.set("minecraft:grass_block", 3, 0, 4).fill(leaves, 1, 4, 2, 5, 5, 6).fill(leaves, 2, 6, 3, 4, 7, 5).fill("minecraft:oak_log", 3, 1, 4, 3, 6, 4);
		k.show(3, 1, 4, 3, 3, 4).idle(5).show(1, 4, 2, 5, 7, 6);
		Actor engineer = Actor.player(k, 3.5, 1, .5, 0).hold(Kit.stack("buzzsaw"));
		k.idle(20).key().focus(new Vec3(3.2, 2.2, .5)).hand("sawblade", 3, 2, 0).idle(30);
		engineer.hold(Kit.fitted("buzzsaw", "sawblade"));
		k.say("The Buzzsaw needs a Sawblade, fitted in an Engineer's Workbench, and Biodiesel");
		engineer.walk(3.5, 1, 2.7).arms(-62, 0, -50, 0);
		k.key(3, 1, 4).puff(ParticleTypes.CRIT, new Vec3(3.5, 1.8, 3.9), Vec3.ZERO, 3, 30).idle(32);
		k.talk("It fells whole trees at once");
		for (int y = 1; y < 8; y++) {
			for (BlockPos pos : BlockPos.betweenClosed(1, y, 2, 5, y, 6)) {
				boolean log = pos.getX() == 3 && pos.getZ() == 4 && y < 7;
				boolean leaf = y > 3 && (y < 6 || pos.getX() > 1 && pos.getX() < 5 && pos.getZ() > 2 && pos.getZ() < 6);
				if (log || leaf)
					k.broken(pos.getX(), y, pos.getZ(), log ? "minecraft:oak_log" : null);
			}
			k.idle(3);
		}
		k.puff(ParticleTypes.CLOUD, new Vec3(3.5, 1.2, 4.5), Vec3.ZERO, 2, 4);
		engineer.relax();
		k.idle(90);
	}

	public static void blades(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "buzzsaw_blades", "Choosing a blade for the Buzzsaw", 7, .8f);
		Actor engineer = Actor.player(k, 3.5, 1, .5, 0).hold(Kit.fitted("buzzsaw", "sawblade"));
		Vec3 tool = new Vec3(3.2, 2.2, .5);
		k.idle(20).key().focus(tool).say("The blade in a Buzzsaw decides what it can cut");
		String[] rock = {"minecraft:stone", "minecraft:gold_ore", "minecraft:glass"}, metal = {"sheetmetal_steel", "capacitor_lv", "minecraft:iron_block"};
		for (int i = 0; i < 3; i++)
			k.fill(rock[i], 5 - i * 2, 1, 4, 5 - i * 2, 2, 4).show(5 - i * 2, 1, 4, 5 - i * 2, 2, 4);
		k.key().focus(tool).hand("rockcutter", 3, 2, 0).idle(20);
		engineer.hold(Kit.fitted("buzzsaw", "rockcutter"));
		k.talk("A Rockcutter Blade cuts out stone, ores and even glass in one piece").pointAt(new Vec3(3.5, 2, 4));
		cut(k, engineer, rock);
		k.key(3, 1, 2).say("They drop themselves, as if mined with Silk Touch");
		engineer.walk(3.5, 1, .5).look(0);
		for (int i = 0; i < 3; i++)
			k.fill(metal[i], 5 - i * 2, 1, 4, 5 - i * 2, 2, 4).show(5 - i * 2, 1, 4, 5 - i * 2, 2, 4);
		k.key().focus(tool).hand("grindingdisk", 3, 2, 0).idle(20);
		engineer.hold(Kit.fitted("buzzsaw", "grindingdisk"));
		k.talk("A Grinding Disk quickly takes apart metal blocks and machines").pointAt(new Vec3(3.5, 2, 4));
		cut(k, engineer, metal);
		engineer.walk(3.5, 1, 1.5).look(0);
		k.place("minecraft:weathered_copper", 4, 1, 4).place("minecraft:oak_log", 2, 1, 4).key(4, 1, 4).hand(null, 4, 1, 4).idle(10);
		k.puff(ParticleTypes.SCRAPE, new Vec3(4.5, 1.6, 3.9), Vec3.ZERO, 3, 8).swap("minecraft:copper_block", 4, 1, 4).talk("It also grinds the patina off copper and strips logs");
		k.idle(45).hand(null, 2, 1, 4).idle(10).swap("minecraft:stripped_oak_log", 2, 1, 4).idle(50);
		k.key().focus(new Vec3(3.2, 2.2, 1.5)).say("On anything else, the disk wears out very quickly");
	}

	private static void cut(Kit k, Actor engineer, String[] columns) {
		for (int i = 0; i < 3; i++) {
			int x = 5 - i * 2;
			engineer.walk(x + .5, 1, 2.5).look(0).arms(-62, 0, -50, 0);
			k.idle(4).puff(ParticleTypes.CRIT, new Vec3(x + .5, 2, 3.9), Vec3.ZERO, 3, 12).idle(12);
			for (int y = 2; y > 0; y--)
				k.broken(x, y, 4, columns[i]);
			engineer.relax();
			k.idle(4);
		}
		k.idle(25);
	}

	private static Kit range(SceneBuilder s, SceneBuildingUtil u, String id, String title) {
		Kit k = new Kit(s, u, id, title, 7, .85f);
		k.fill("treated_wood_horizontal", 0, 1, 6, 0, 1, 6);
		return k;
	}

	public static void revolver(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = range(s, u, "revolver", "Fighting with the Revolver");
		Actor engineer = Actor.player(k, 6, 1, 3.5, 90).hold(Kit.stack("revolver"));
		k.idle(15).key(5, 2, 3).focus(new Vec3(5.8, 2.3, 3.4)).hand("bullet_casull", 6, 2, 3).say("Sneak and Right-click the Revolver to load it with cartridges");
		Actor zombie = Actor.zombie(k, -.5, 3.5, -90);
		zombie.go(2, 1, 3.5, .05);
		k.idle(30).key(3, 2, 3).talk("There are many kinds of them, made from Blueprints in the Engineer's Workbench");
		for (int i = 0; i < 4; i++) {
			DefenseScenes.shot(k, muzzle(engineer, zombie), zombie);
			if (i == 3)
				zombie.die();
			k.idle(16);
		}
		k.idle(50).key(3, 2, 3);
		Actor[] more = {Actor.zombie(k, -.5, 1.5, -90), Actor.zombie(k, -.5, 3.5, -90), Actor.zombie(k, -.5, 5.5, -90)};
		for (Actor other : more)
			other.go(3, 1, other.feet().z, .03);
		k.say("Its shots attract monsters nearby");
	}

	public static void speedloader(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = range(s, u, "speedloader", "Reloading with the Speedloader");
		Actor engineer = Actor.player(k, 6, 1, 3.5, 90).hold(Kit.stack("speedloader"));
		Vec3 hand = new Vec3(5.6, 2.2, 3.3);
		k.idle(15).key().focus(hand);
		for (int i = 0; i < 8; i++)
			k.item("bullet_casull", 5, 3.2, 2.8, 5.1, 2, 2.8).idle(5);
		k.say("The Speedloader holds eight cartridges, put in ahead of time");
		engineer.hold(Kit.stack("revolver"));
		Actor[] foes = {Actor.zombie(k, -.5, 2.5, -90).go(2, 1, 2.5, .05), Actor.zombie(k, -.5, 4.5, -90).go(1.5, 1, 4.5, .04)};
		k.key().focus(hand).talk("Keep it in your inventory while you shoot...");
		k.idle(45);
		for (int i = 0; i < 8; i++) {
			DefenseScenes.shot(k, muzzle(engineer, foes[i / 4]), foes[i / 4]);
			if (i % 4 == 3)
				foes[i / 4].die();
			k.idle(10);
		}
		k.idle(25).key().focus(hand).hand("speedloader", 5, 2, 3);
		engineer.arms(-40, -15, -60, 30);
		for (int i = 0; i < 8; i++)
			k.drop("empty_casing", hand, new Vec3(-.02 + i * .005, .12, -.06 + (i % 3) * .02), 60);
		k.talk("...and once the Revolver is empty, the next shot loads all eight at once");
		k.idle(60);
		engineer.relax();
		Actor last = Actor.zombie(k, -.5, 3.5, -90).go(2.5, 1, 3.5, .08);
		k.idle(40);
		for (int i = 0; i < 3; i++) {
			DefenseScenes.shot(k, muzzle(engineer, last), last);
			k.idle(10);
		}
		last.die();
		k.idle(40);
	}

	/** The trail of a railgun. */
	static void rail(Kit k, Vec3 tip, Vec3 end) {
		k.glow(10, (brush, time) -> {
			int fade = (int) (255 * (1 - time / 10)) << 24;
			brush.line(tip, end, .05, fade | 0xc0f0ff);
			brush.line(tip, end, .14, fade / 2 & 0xff000000 | 0x3090ff);
		});
	}

	public static void railgun(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = range(s, u, "railgun", "Fighting with the Railgun");
		Actor engineer = Actor.player(k, 6, 1, 3.5, 90).hold(Kit.stack("railgun"));
		Actor[] row = {Actor.zombie(k, 2, 3.5, -90), Actor.zombie(k, .5, 3.5, -90)};
		k.idle(20).key(5, 2, 3).focus(new Vec3(5.8, 2.3, 3.4)).hand("stick_steel", 6, 2, 3).say("The Railgun fires metal rods and other projectiles straight from your inventory");
		k.key(5, 2, 3).focus(new Vec3(5.8, 2.3, 3.4)).talk("Hold Right-click to charge it, then release to fire");
		k.puff(ParticleTypes.ELECTRIC_SPARK, new Vec3(5, 2.2, 3.4), Vec3.ZERO, 2, 45).idle(50);
		rail(k, new Vec3(5, 2.2, 3.5), new Vec3(-1, 2.2, 3.5));
		k.puff(ParticleTypes.EXPLOSION, new Vec3(2, 2, 3.5), Vec3.ZERO, 1, 2);
		for (Actor zombie : row)
			zombie.die();
		k.idle(60).key(5, 2, 3).focus(new Vec3(5.8, 2.3, 3.4));
		engineer.wear(EquipmentSlot.CHEST, Kit.stack("powerpack"));
		k.say("It takes a lot of energy. An Accumulator Backpack will keep it charged");
	}

	public static void chemthrower(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = range(s, u, "chemthrower", "Spraying fluids with the Chemical Thrower");
		k.place("metal_barrel", 5, 1, 1);
		Actor engineer = Actor.player(k, 6, 1, 3.5, 90).hold(Kit.stack("chemthrower"));
		k.idle(15).key(5, 1, 1).hand("chemthrower", 5, 1, 1).say("The Chemical Thrower sprays any fluid it is filled with");
		k.fill("minecraft:fire", 1, 1, 2, 2, 1, 4).show(1, 1, 2, 2, 1, 4).idle(15);
		Supplier<Vec3> hose = () -> new Vec3(5, 2.1, 3.5), fire = () -> new Vec3(2, 1.2, 3.5);
		k.key(2, 1, 3).talk("Water will put out fires");
		DefenseScenes.spray(k, hose, fire, 0x3f76e4, false, 45);
		k.fill("minecraft:air", 1, 1, 2, 2, 1, 4);
		k.puff(ParticleTypes.CLOUD, new Vec3(2, 1.3, 3.5), UP, 3, 10).idle(50);
		Actor zombie = Actor.zombie(k, 0, 3.5, -90);
		zombie.go(2, 1, 3.5, .04);
		k.idle(25).key(2, 2, 3).talk("Sneak and Right-click to toggle the pilot light, which ignites flammable fluids");
		k.idle(20);
		zombie.burn();
		DefenseScenes.spray(k, hose, zombie::chest, 0xc8a030, true, 60);
		zombie.die();
		k.idle(40);
	}

	public static void skyhook(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "skyhook", "Travelling along Wires with the Skyhook", 9, .58f);
		k.post("treated", 8, 4).place("connector_lv_relay[facing=down]", 8, 5, 4);
		k.fill("minecraft:oak_fence", 3, 1, 4, 3, 3, 4).show(3, 1, 4, 3, 3, 4).place("connector_lv_relay[facing=down]", 3, 4, 4);
		for (int z = 0; z < 9; z += 8)
			k.fill("minecraft:oak_fence", 0, 1, z, 0, 2, z).show(0, 1, z, 0, 2, z).place("connector_lv_relay[facing=down]", 0, 3, z);
		WireElement[] wires = {
				k.wire(WireType.COPPER, at(8, 5, 4), at(3, 4, 4)),
				k.wire(WireType.COPPER, at(3, 4, 4), at(0, 3, 0)),
				k.wire(WireType.COPPER, at(3, 4, 4), at(0, 3, 8))
		};
		for (WireElement wire : wires)
			k.live(wire, false);
		k.fill("minecraft:oak_planks", 7, 1, 4, 7, 2, 4).show(7, 1, 4, 7, 2, 4);
		Actor engineer = Actor.player(k, 7.4, 3, 4.3, 90).hold(Kit.stack("skyhook"));
		k.idle(20).key(7, 5, 4);
		engineer.arms(-175, 8, 0, -8).carried(true);
		k.say("The Skyhook rides along Wires. Hold Right-click near one to grab on");
		k.key(5, 4, 4).talk("It slides downhill by itself, and the button can be let go of");
		engineer.go(6, 2.6, 4.3, .09);
		k.idle(16);
		engineer.go(4.4, 2.1, 4.3, .09);
		k.idle(75).key(5, 4, 4).talk("To climb uphill or move along a level Wire, walk in that direction");
		engineer.look(-90).go(6, 2.6, 4.3, .05);
		k.idle(85).key(3, 4, 4).talk("Where several Wires meet, it takes the one you are looking along");
		engineer.look(90).go(4, 2, 4.3, .09);
		k.idle(24);
		engineer.look(37).go(3.2, 1.9, 4.6, .09);
		k.idle(12);
		engineer.go(1.6, 1.4, 6.8, .09);
		k.idle(65).key().focus(new Vec3(1.6, 2.5, 6.8));
		engineer.sneak(true).relax().carried(false).go(1.6, 1, 6.8, .2);
		k.talk("Sneak to let go").pointAt(new Vec3(1.6, 2.5, 6.8));
		k.idle(20);
		engineer.sneak(false);
		k.idle(45);
		BlockPos from = EnergyScenes.source(k, "lv", 8, 1);
		k.wire(WireType.COPPER, from, at(8, 5, 4));
		k.idle(20);
		for (WireElement wire : wires)
			k.live(wire, true);
		k.key(1, 3, 7);
		engineer.arms(-175, 8, 0, -8);
		k.talk("Holding onto a bare Wire with energy in it will give a shock. Insulated Wires are safe");
		for (int i = 0; i < 5; i++) {
			k.bolt(() -> new Vec3(1.5, 3.3, 6.9), engineer::chest);
			engineer.hurt();
			k.idle(18);
		}
		engineer.relax();
		k.idle(40);
	}

	public static void powerpack(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "powerpack", "Carrying energy in the Accumulator Backpack", 7, .9f);
		Actor engineer = Actor.player(k, 4.5, 1, 2.5, -45);
		k.idle(15).key(4, 2, 2).focus(new Vec3(4.5, 2.2, 2.5)).hand("capacitor_lv", 4, 2, 2).idle(25);
		engineer.wear(EquipmentSlot.CHEST, Kit.stack("powerpack"));
		k.say("The Accumulator Backpack carries energy in an Accumulator fitted at the Engineer's Workbench");
		engineer.look(135).hold(Kit.stack("railgun"));
		k.puff(ParticleTypes.ELECTRIC_SPARK, new Vec3(4.2, 2, 2.2), Vec3.ZERO, 1, 60).say("It charges powered tools and armor in use");
		k.key(1, 1, 3).place("charging_station[facing=north]", 1, 1, 3).place("connector_lv[facing=north]", 1, 1, 4);
		k.wire(WireType.COPPER, EnergyScenes.source(k, "lv", 4, 6), at(1, 1, 4));
		engineer.wear(EquipmentSlot.CHEST, Kit.stack("minecraft:air"));
		k.nbt(at(1, 1, 3), tag -> {
			CompoundTag item = new CompoundTag();
			item.putString("id", "immersiveengineering:powerpack");
			item.putInt("count", 1);
			tag.put("inventory", item);
		});
		k.say("The pack itself is recharged in a Charging Station");
	}

	public static void faraday(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "faraday_suit", "Protecting yourself with the Faraday Suit", 7, .85f);
		BlockPos from = EnergyScenes.source(k, "lv", 6, 3);
		k.place("furnace_heater[facing=up,active=true]", 0, 1, 3).place("minecraft:furnace[facing=north,lit=true]", 0, 1, 2).place(EnergyScenes.LV, 0, 2, 3);
		k.wire(WireType.COPPER, from, at(0, 2, 3));
		Actor engineer = Actor.player(k, 3.5, 1, 1, 135);
		k.idle(20).key(3, 1, 1).focus(new Vec3(3.4, 2, 1)).talk("Wearing every piece of the Faraday Suit protects from electricity");
		String[] parts = {"helmet", "chestplate", "leggings", "boots"};
		EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		for (int i = 0; i < 4; i++) {
			engineer.wear(slots[i], Kit.stack("armor_faraday_" + parts[i]));
			k.idle(16);
		}
		k.idle(25);
		engineer.walk(3.5, 1, 3.2);
		k.key(3, 2, 3).focus(new Vec3(3.4, 2.4, 3.2)).talk("Bare Wires will do no harm...");
		for (int i = 0; i < 4; i++)
			k.bolt(() -> new Vec3(3.5, 2.4, 3.5), engineer::chest).idle(18);
		engineer.walk(2.5, 1, 1);
		k.set("tesla_coil[facing=up,multiblockslave=false]", 5, 1, 1).set("tesla_coil[facing=up,multiblockslave=true]", 5, 2, 1).show(5, 1, 1, 5, 2, 1).idle(5);
		k.set("capacitor_hv", 6, 1, 1).nbt(at(6, 1, 1), tag -> tag.putInt("sideConfig_" + Direction.WEST.ordinal(), 2)).show(6, 1, 1, 6, 1, 1).idle(10);
		engineer.look(-90);
		k.key(5, 2, 1).focus(new Vec3(4, 2, 1)).talk("...and neither will a Tesla Coil in its low power mode");
		for (int i = 0; i < 4; i++)
			k.bolt(() -> new Vec3(5.5, 3, 1.5), engineer::chest).idle(18);
		k.key(5, 2, 1).focus(new Vec3(4, 2, 1)).talk("At full power, however, strikes get through, and each one wears the suit down");
		for (int i = 0; i < 3; i++) {
			k.bolt(() -> new Vec3(5.5, 3, 1.5), engineer::chest).bolt(() -> new Vec3(5.5, 2.8, 1.5), engineer::chest);
			k.puff(ParticleTypes.CRIT, new Vec3(2.5, 2, 1), Vec3.ZERO, 5, 4);
			engineer.hurt();
			k.idle(22);
		}
		k.idle(20);
	}
}
