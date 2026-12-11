package com.denmoth.iepondered.scenes;

import blusunrize.immersiveengineering.api.wires.WireType;
import com.denmoth.ponderedlib.Actor;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Equipment that is worn, and what the Engineer's Workbench can add to tools and weapons. */
public class UpgradeScenes {
	private final Kit k;
	private final ItemStack tool;
	private final Actor actor;

	private UpgradeScenes(SceneBuilder s, SceneBuildingUtil u, String id, String title, ItemStack tool) {
		this.tool = tool;
		k = new Kit(s, u, id, title, 7, .9f);
		k.set("workbench[facing=north,multiblockslave=false]", 4, 1, 5).set("workbench[facing=north,multiblockslave=true]", 5, 1, 5).show(4, 1, 5, 5, 1, 5);
		actor = Actor.player(k, 5, 1, 3, 90).hold(tool);
		k.idle(20);
	}

	private Vec3 tip() {
		return new Vec3(4.6, 2.2, 2.9);
	}

	/** Fits an upgrade to the tool in hand. */
	private void fit(String upgrade) {
		k.key().focus(tip()).hand("toolupgrade_" + upgrade, 4, 2, 2).idle(15);
		actor.swing().hold(Kit.upgraded(tool, upgrade));
		k.puff(ParticleTypes.CRIT, tip(), Vec3.ZERO, 4, 3).idle(5);
	}

	private Actor foe(double z) {
		return Actor.zombie(k, -.5, z, -90).go(1.8, 1, z, .07);
	}

	public static void drill(SceneBuilder s, SceneBuildingUtil u) {
		UpgradeScenes t = new UpgradeScenes(s, u, "drill_upgrades", "Upgrading the Mining Drill", Kit.fitted("drill", "drillhead_steel"));
		t.fit("drill_waterproof");
		t.k.fill("minecraft:water", 1, 1, 4, 6, 3, 4).show(1, 1, 4, 6, 3, 4);
		t.k.puff(ParticleTypes.BUBBLE, t.tip(), new Vec3(0, .05, 0), 2, 60).say("The Pressurized Air Tank lets the drill work underwater, and at full speed");
		t.k.hide(1, 1, 4, 6, 3, 4).idle(15).fill("minecraft:air", 1, 1, 4, 6, 3, 4);
		t.fit("drill_lube");
		t.k.say("The Advanced Lubrication System makes Drill Heads last longer. It fits the Buzzsaw as well");
		t.fit("drill_damage");
		t.k.talk("Additional Augers make the drill faster and deadlier. Up to three can be added").pointAt(t.tip());
		t.k.fill("minecraft:stone", 2, 1, 3, 3, 2, 3);
		t.k.show(2, 1, 3, 3, 2, 3).idle(30);
		for (int x = 3; x > 1; x--) {
			t.k.puff(ParticleTypes.CRIT, new Vec3(x + 1, 2, 3), Vec3.ZERO, 4, 8).idle(10);
			for (int y = 1; y < 3; y++)
				t.k.broken(x, y, 3, "minecraft:cobblestone");
		}
		t.k.idle(75);
		t.fit("drill_fortune");
		t.k.place("minecraft:stone", 3, 1, 2).place("minecraft:iron_ore", 3, 2, 2).idle(10).puff(ParticleTypes.CRIT, new Vec3(4, 2.5, 2.5), Vec3.ZERO, 4, 18).idle(20).broken(3, 2, 2, null);
		for (int i = 0; i < 4; i++)
			t.k.drop("minecraft:raw_iron", new Vec3(3.5, 2.4, 2.5), new Vec3((i - 1.5) * .05, .15, -.06), 90);
		t.k.say("Rock Softening Acid makes ores drop more");
		t.fit("drill_capacity");
		t.k.say("The Large Tank holds more fuel. It fits the Buzzsaw and the Chemical Thrower, too");
	}

	public static void revolver(SceneBuilder s, SceneBuildingUtil u) {
		UpgradeScenes t = new UpgradeScenes(s, u, "revolver_upgrades", "Upgrading the Revolver", Kit.stack("revolver"));
		t.fit("revolver_magazine");
		Actor[] foes = {t.foe(2), t.foe(3), t.foe(4)};
		t.k.talk("The Extended Magazine holds six more cartridges, fourteen in all").pointAt(t.tip());
		t.k.idle(20);
		for (int i = 0; i < 14; i++) {
			Actor foe = foes[Math.min(i / 5, 2)];
			DefenseScenes.shot(t.k, t::tip, foe);
			if (i == 4 || i == 9 || i == 13)
				foe.die();
			t.k.idle(6);
		}
		t.k.idle(30).key().focus(t.tip()).hand("speedloader", 4, 2, 2).say("These have to be loaded by hand. A Speedloader only refills the drum");
		t.fit("revolver_bayonet");
		Actor near = Actor.zombie(t.k, .5, 3, -90).go(3.9, 1, 3, .08);
		t.k.talk("The Bayonet turns the Revolver into a weapon for close combat").pointAt(t.tip());
		t.k.idle(45);
		t.actor.swing();
		near.hurt().knockback(t.actor).go(3.9, 1, 3, .1);
		t.k.idle(15);
		t.actor.swing();
		near.knockback(t.actor).die();
		t.k.idle(40);
		t.fit("revolver_electro");
		Actor shocked = t.foe(3);
		t.k.talk("Amplifier Electron Tubes add an electric shock, which stuns whoever is hit").pointAt(t.tip());
		t.k.idle(35);
		DefenseScenes.shot(t.k, t::tip, shocked);
		t.k.bolt(shocked::chest, () -> shocked.feet().add(.5, .2, .4)).bolt(shocked::chest, () -> shocked.feet().add(-.4, 1.8, 0)).idle(60);
		shocked.leave();
		t.fit("railgun_scope");
		t.k.say("The Precision Scope zooms in. It fits the Railgun as well");
	}

	public static void railgun(SceneBuilder s, SceneBuildingUtil u) {
		UpgradeScenes t = new UpgradeScenes(s, u, "railgun_upgrades", "Upgrading the Railgun", Kit.stack("railgun"));
		t.fit("railgun_capacitors");
		t.k.puff(ParticleTypes.ELECTRIC_SPARK, t.tip(), Vec3.ZERO, 2, 40).talk("Advanced Heatsinks let the Railgun charge much faster").pointAt(t.tip());
		Actor[] row = {t.foe(2.9), Actor.zombie(t.k, -.5, 2.9, -90)};
		t.k.idle(25);
		for (Actor foe : row) {
			ToolScenes.rail(t.k, t.tip(), new Vec3(-1, 2, 2.9));
			foe.die();
			t.k.idle(25);
		}
		t.k.idle(40);
		t.fit("railgun_scope");
		t.k.say("The Precision Scope zooms in on distant targets");
	}

	public static void chemthrower(SceneBuilder s, SceneBuildingUtil u) {
		UpgradeScenes t = new UpgradeScenes(s, u, "chemthrower_upgrades", "Upgrading the Chemical Thrower", Kit.stack("chemthrower"));
		t.fit("chemthrower_focus");
		t.k.talk("The Focused Nozzle narrows the jet and sends it further").pointAt(t.tip());
		DefenseScenes.spray(t.k, () -> new Vec3(4, 2, 2.9), () -> new Vec3(-.5, 1.7, 2.9), 0x3f76e4, false, 60);
		t.k.idle(30);
		t.fit("chemthrower_multitank");
		t.k.talk("The Multitank holds three different fluids to switch between").pointAt(t.tip());
		for (int color : new int[]{0x3f76e4, 0xc8a030, 0x6b4a2a})
			DefenseScenes.spray(t.k, () -> new Vec3(4, 2, 2.9), () -> new Vec3(1, 1.2, 2.9), color, false, 25);
		t.k.idle(30);
	}

	public static void buzzsaw(SceneBuilder s, SceneBuildingUtil u) {
		UpgradeScenes t = new UpgradeScenes(s, u, "buzzsaw_upgrades", "Upgrading the Buzzsaw", Kit.fitted("buzzsaw", "sawblade"));
		t.fit("buzzsaw_spareblades");
		t.k.say("The Blade Quiver holds two spare blades. Sneak and scroll to switch between them");
		String[] blades = {"rockcutter", "grindingdisk", "sawblade"};
		for (String blade : blades) {
			t.actor.hold(Kit.upgraded(Kit.fitted("buzzsaw", blade), "buzzsaw_spareblades"));
			t.k.idle(25);
		}
	}

	public static void skyhook(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "skyhook_upgrades", "Upgrading the Skyhook", 7, .8f);
		ItemStack hook = Kit.stack("skyhook");
		k.fill("minecraft:oak_fence", 0, 1, 3, 0, 2, 3).show(0, 1, 3, 0, 2, 3).place("connector_lv_relay[facing=down]", 0, 3, 3);
		k.fill("minecraft:oak_planks", 6, 1, 3, 6, 3, 3).show(6, 1, 3, 6, 3, 3).place("capacitor_lv", 6, 4, 3).place("connector_lv[facing=down]", 6, 5, 3);
		WireElement wire = k.wire(WireType.COPPER, new BlockPos(6, 5, 3), new BlockPos(0, 3, 3));
		k.live(wire, false);
		Actor actor = Actor.player(k, 1.6, 1, 3.3, -90).hold(hook);
		k.idle(20).key().focus(new Vec3(1.6, 2.2, 3)).hand("toolupgrade_skyhook_slope", 1, 2, 3).idle(20);
		actor.hold(Kit.upgraded(hook, "skyhook_slope")).arms(-175, 8, 0, -8).carried(true);
		k.talk("The High Torque Motor makes climbing Wires much faster").pointAt(new Vec3(3, 2.5, 3));
		k.idle(20);
		actor.go(4.6, 2.35, 3.3, .14);
		k.idle(75).key().focus(new Vec3(4.5, 3.5, 3)).hand("toolupgrade_skyhook_insulation", 4, 4, 3).idle(20);
		actor.hold(Kit.upgraded(hook, "skyhook_insulation"));
		k.live(wire, true);
		k.talk("The Insulated Grip protects from bare Wires with energy in them").pointAt(new Vec3(4.5, 3.5, 3));
		for (int i = 0; i < 4; i++)
			k.bolt(() -> new Vec3(4.9, 4.9, 3.5), () -> new Vec3(4.3, 4.2, 3.4)).idle(22);
		k.key().focus(new Vec3(4.5, 3.5, 3)).hand("toolupgrade_skyhook_mace", 4, 4, 3).idle(20);
		actor.hold(Kit.upgraded(hook, "skyhook_mace"));
		Actor foe = Actor.zombie(k, .5, 1.5, -90).go(3.5, 1, 1.9, .06);
		k.talk("With Heavy Impact Hooks, a strike from above hits far harder and breaks the fall").pointAt(new Vec3(3.5, 2, 2));
		k.idle(55);
		actor.carried(false).relax().go(3.9, 1.6, 2.6, .28).swing();
		k.idle(8);
		foe.knockback(actor).die();
		actor.swing();
		k.puff(ParticleTypes.CRIT, foe.chest(), Vec3.ZERO, 8, 4).puff(ParticleTypes.CLOUD, new Vec3(3.7, 1.2, 2.2), Vec3.ZERO, 4, 3);
		actor.go(3.9, 1, 2.6, .15);
		k.idle(70);
	}

	private static ItemStack pack(String... upgrades) {
		return Kit.upgraded(Kit.fitted("powerpack", "capacitor_lv"), upgrades);
	}

	public static void powerpack(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "powerpack_upgrades", "Upgrading the Accumulator Backpack", 7, .85f);
		Actor actor = Actor.player(k, 3.5, 1, 2.5, -45).wear(EquipmentSlot.CHEST, pack());
		Vec3 back = new Vec3(3.4, 2.2, 2.4);
		k.idle(15);
		EnergyScenes.bareLine(k);
		k.key().focus(back).hand("toolupgrade_powerpack_antenna", 3, 2, 2).idle(15);
		actor.wear(EquipmentSlot.CHEST, pack("powerpack_antenna"));
		actor.walk(3.5, 1, 3);
		for (int i = 0; i < 3; i++)
			k.bolt(() -> new Vec3(3.5, 3.1, 3.5), () -> actor.feet().add(0, 2, 0)).idle(4);
		k.say("The Charging Antenna draws energy from a bare Wire overhead");
		k.key().focus(back).hand("toolupgrade_powerpack_induction", 3, 2, 2).idle(15);
		actor.wear(EquipmentSlot.CHEST, pack("powerpack_induction"));
		k.say("The Induction Charger charges the whole inventory, though slowly");
		k.key().focus(back).hand("toolupgrade_powerpack_magnet", 3, 2, 2).idle(15);
		actor.wear(EquipmentSlot.CHEST, pack("powerpack_magnet"));
		for (int[] spot : new int[][]{{0, 0}, {1, 5}, {6, 1}})
			k.item("minecraft:iron_nugget", spot[0], 1, spot[1], 3, 1.6, 2.6);
		k.say("The Portable Electromagnet pulls in items nearby");
		k.key().focus(back).hand("toolupgrade_powerpack_tesla", 3, 2, 2).idle(15);
		actor.wear(EquipmentSlot.CHEST, pack("powerpack_tesla")).look(90);
		Actor foe = Actor.zombie(k, -.5, 3, -90).go(2.4, 1, 3, .08);
		k.talk("The Miniaturized Tesla Coil may strike back at attackers").pointAt(back);
		k.idle(50);
		actor.hurt();
		k.bolt(() -> actor.feet().add(0, 2.1, 0), foe::chest);
		foe.knockback(actor).die();
		k.idle(60);
	}

	public static void shield(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "shield", "Blocking with the Heavy Plated Shield", 7, .9f);
		ItemStack shield = Kit.stack("shield");
		Actor actor = Actor.player(k, 4.5, 1, 3, 90).offhand(shield);
		Vec3 front = new Vec3(4, 2, 3);
		k.idle(15).key().focus(front).talk("The Heavy Plated Shield is far more durable than an ordinary one");
		actor.use(InteractionHand.OFF_HAND, true);
		Actor foe = Actor.zombie(k, -.5, 3, -90).go(3.4, 1, 3, .07);
		k.idle(55);
		for (int i = 0; i < 2; i++) {
			foe.swing();
			k.puff(ParticleTypes.CRIT, front, Vec3.ZERO, 3, 3).idle(20);
		}
		k.key().focus(front).hand("toolupgrade_shield_flash", 4, 2, 3).idle(15);
		actor.offhand(Kit.upgraded(shield, "shield_flash"));
		k.talk("The Flashbulb blinds everyone in front of it when the shield is hit");
		k.idle(20);
		foe.swing();
		k.glow(14, (brush, time) -> {
			int alpha = (int) (230 * (1 - time / 14)) << 24;
			for (int i = 0; i < 12; i++) {
				Vec3 ray = new Vec3(-3.5, Math.sin(i * .52) * 1.6, Math.cos(i * .52) * 1.6);
				brush.line(front, front.add(ray.scale(Math.min(1, time / 4))), .09, alpha | 0xfff6c0);
			}
		});
		foe.look(160);
		k.idle(10);
		foe.go(2, 1, 1, .05);
		k.idle(60);
		k.key().focus(front).hand("toolupgrade_shield_shock", 4, 2, 3).idle(15);
		actor.offhand(Kit.upgraded(shield, "shield_shock"));
		foe.go(3.4, 1, 3, .07);
		k.talk("Shock Emitters give attackers a shock, and burn up arrows");
		k.idle(45);
		foe.swing();
		k.bolt(() -> front, foe::chest);
		foe.hurt().knockback(actor).go(3.4, 1, 3, .1);
		k.idle(20);
		foe.swing();
		k.bolt(() -> front, foe::chest);
		foe.knockback(actor).die();
		k.idle(45).key().focus(front).hand("toolupgrade_shield_magnet", 4, 2, 3).idle(10);
		actor.use(InteractionHand.OFF_HAND, false).offhand(ItemStack.EMPTY);
		k.item("shield", 5.4, 1, 1, 4, 2, 3).idle(38);
		actor.offhand(Kit.upgraded(shield, "shield_magnet"));
		k.say("The Magnetic Glove pulls the shield from the inventory into the hand with a double tap of a key");
	}

	public static void glider(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "glider", "Flying with the Collapsible Glider", 9, .55f);
		s.setSceneOffsetY(-1.5f);
		k.fill("treated_wood_horizontal", 7, 1, 3, 8, 6, 4).show(7, 1, 3, 8, 6, 4);
		Actor actor = Actor.player(k, 7.5, 7, 4, 90);
		k.idle(15).key().focus(new Vec3(7.4, 8.2, 4)).hand("glider", 7, 8, 3).idle(15);
		actor.wear(EquipmentSlot.CHEST, Kit.stack("glider"));
		k.say("The Collapsible Glider is worn on the back and works like an Elytra");
		actor.go(6.6, 7.3, 4, .12);
		k.idle(8);
		actor.glide(true).look(90, 15);
		actor.carried(true).go(2.4, 2.6, 4, .09);
		k.key().focus(new Vec3(4, 5.5, 4)).talk("Jump in mid-air to open it");
		k.idle(75);
		actor.go(1.5, 1, 4, .12);
		k.idle(24);
		actor.glide(false).carried(false).look(90);
		k.idle(20).key().focus(new Vec3(1.5, 2.4, 4)).say("It wears out quickly in fast dives, and can break altogether");
		k.key().focus(new Vec3(1.5, 2.4, 4)).hand("hemp_fabric", 1, 2, 4).say("Tough Fabric will repair it");
	}

	public static void jerrycan(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "jerrycan", "Carrying fluids in Jerrycans", 5, 1);
		k.place("metal_barrel", 3, 1, 3);
		Actor actor = Actor.player(k, 2.2, 1, 2.6, -60).hold(Kit.stack("jerrycan"));
		k.idle(15).key(3, 1, 3).hand("jerrycan", 3, 1, 3);
		actor.swing();
		k.say("Jerrycans hold up to 10 Buckets of fluid, filled from a Barrel or Tank");
		actor.look(150);
		k.idle(10).key(1, 1, 1);
		for (int[] wall : new int[][]{{0, 1}, {2, 1}, {1, 0}})
			k.place("minecraft:stone_brick_slab", wall[0], 1, wall[1]);
		actor.swing();
		k.place("minecraft:water[level=3]", 1, 1, 1).say("They can be poured out into the world or into machines");
		k.key(1, 2, 2).hand("drill", 1, 2, 2).say("Craft one together with a drill to refuel it");
	}

	public static void earmuffs(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "earmuffs", "Muffling noise with Ear Defenders", 5, 1.1f);
		Actor actor = Actor.player(k, 2.5, 1, 2.5, 135);
		Vec3 head = new Vec3(2.4, 2.7, 2.4);
		k.puff(ParticleTypes.NOTE, head.add(0, .5, 0), new Vec3(1, 0, 0), .4f, 30).idle(30);
		actor.wear(EquipmentSlot.HEAD, Kit.stack("earmuffs"));
		k.idle(5).key().focus(head).say("Ear Defenders make machines and the rest of the world much quieter");
		k.key().focus(head).hand("minecraft:iron_helmet", 2, 3, 2).say("Craft them together with a helmet to wear both");
		k.key().focus(head).hand("workbench", 2, 3, 2).say("The Engineer's Workbench sets which sounds they let through");
	}
}
