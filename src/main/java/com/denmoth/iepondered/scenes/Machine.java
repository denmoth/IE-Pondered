package com.denmoth.iepondered.scenes;

import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.IEProperties;
import blusunrize.immersiveengineering.api.multiblocks.MultiblockHandler;
import blusunrize.immersiveengineering.api.multiblocks.TemplateMultiblock;
import blusunrize.immersiveengineering.api.multiblocks.blocks.logic.IMultiblockBE;
import blusunrize.immersiveengineering.api.multiblocks.blocks.logic.IMultiblockState;
import blusunrize.immersiveengineering.api.multiblocks.blocks.registry.MultiblockBlockEntityDummy;
import com.denmoth.ponderedlib.Actor;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.PonderElementBase;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * A multiblock in a scene. All coordinates are the structure's own, the ones IE's source uses for ports: x grows to the
 * right of the screen and z towards the viewer. They may point outside the structure, for things placed next to it.
 */
final class Machine {
	interface Motion<S extends IMultiblockState> {
		void tick(S state, int age, PonderLevel level);
	}

	final Kit k;
	private final TemplateMultiblock multiblock;
	private final BlockPos origin;
	private final Vec3i size;
	private final boolean turned;

	/** turned: the machine's front is at its high z end, so it has to be turned around to face the camera. */
	Machine(Kit k, String structure, int x, int z, boolean turned) {
		this.k = k;
		this.turned = turned;
		multiblock = (TemplateMultiblock) MultiblockHandler.getByUniqueName(IEApi.ieLoc("multiblocks/" + structure));
		origin = new BlockPos(x, 1, z);
		Minecraft mc = Minecraft.getInstance();
		size = mc.level == null ? Vec3i.ZERO : multiblock.getSize(mc.level);
		// IE's own structure, so it always matches what the game accepts. IE syncs it on joining a world
		blocks().forEach(b -> k.set(turn(b.state()), at(b.pos())));
	}

	/** Builds it up layer by layer and forms it. */
	Machine build() {
		k.key().focus(vec((size.getX() - 1) / 2d, 0, size.getZ() - 1)).talkShared("pattern");
		for (int y = 0; y < size.getY(); y++) {
			show(0, y, 0, size.getX() - 1, y, size.getZ() - 1);
			k.idle(Math.min(15, 90 / size.getY()));
		}
		BlockPos hit = at(multiblock.getTriggerOffset());
		boolean player = Actor.everywhere();
		double z = origin.getZ() - .5, x = hit.getX() - .3;
		Actor engineer = player ? Actor.player(k, -1, 1, z, -90).hold(Kit.stack("hammer")) : null;
		int pause = Math.max(20, 85 - 15 * size.getY());
		// comes over while the pattern is still being looked at
		if (player)
			engineer.go(x, 1, z, Actor.WALK);
		k.idle(pause);
		k.key().outline(PonderPalette.GREEN, hit.getX(), hit.getY(), hit.getZ(), 60);
		k.s.overlay().showControls(hit.getCenter().add(0, .5, 0), Pointing.DOWN, 50).rightClick().withItem(Kit.stack("hammer"));
		k.focus(hit.getCenter()).talkShared("form");
		if (player) {
			k.idle(Math.max(10, (int) ((x + 1) / Actor.WALK) + 12 - pause));
			engineer.look(-45);
			k.idle(10);
			engineer.swing();
			k.idle(4);
		} else
			k.idle(20);
		k.s.addInstruction(this::form);
		k.s.effects().indicateSuccess(hit);
		// the text has to be read either way
		k.idle(player ? 30 : 55);
		if (player)
			engineer.leave(-1, 1, z);
		return this;
	}

	/** Shows it finished from the start. */
	Machine ready() {
		k.s.addInstruction(this::form);
		show(0, 0, 0, size.getX() - 1, size.getY() - 1, size.getZ() - 1);
		return idle(20);
	}

	private void form(PonderScene scene) {
		PonderLevel level = scene.getWorld();
		BlockPos master = multiblock.getMasterFromOriginOffset();
		for (StructureBlockInfo info : blocks()) {
			BlockState state = multiblock.getBlock().defaultBlockState()
					.setValue(IEProperties.MULTIBLOCKSLAVE, !info.pos().equals(master))
					.setValue(IEProperties.FACING_HORIZONTAL, turned ? Direction.SOUTH : Direction.NORTH);
			// both are true by default
			if (state.hasProperty(IEProperties.MIRRORED))
				state = state.setValue(IEProperties.MIRRORED, false);
			if (state.hasProperty(IEProperties.ACTIVE))
				state = state.setValue(IEProperties.ACTIVE, false);
			level.setBlockAndUpdate(at(info.pos()), state);
			if (level.getBlockEntity(at(info.pos())) instanceof MultiblockBlockEntityDummy<?> part)
				part.getHelper().setPositionInMB(info.pos());
		}
		scene.forEach(WorldSectionElement.class, WorldSectionElement::queueRedraw);
	}

	private List<StructureBlockInfo> blocks() {
		Minecraft mc = Minecraft.getInstance();
		// no level when only the texts are collected
		return mc.level == null ? List.of() : multiblock.getStructure(mc.level);
	}

	private BlockState turn(BlockState state) {
		return turned ? state.rotate(Rotation.CLOCKWISE_180) : state;
	}

	BlockPos at(Vec3i pos) {
		return at(pos.getX(), pos.getY(), pos.getZ());
	}

	BlockPos at(int x, int y, int z) {
		return turned ? origin.offset(size.getX() - 1 - x, y, size.getZ() - 1 - z) : origin.offset(x, y, z);
	}

	private Vec3 vec(double x, double y, double z) {
		Vec3 corner = Vec3.atLowerCornerOf(origin);
		return (turned ? corner.add(size.getX() - 1 - x, y, size.getZ() - 1 - z) : corner.add(x, y, z)).add(.5, .5, .5);
	}

	Machine idle(int ticks) {
		k.idle(ticks);
		return this;
	}

	Machine set(String state, int x, int y, int z) {
		k.set(turn(Kit.state(state)), at(x, y, z));
		return this;
	}

	Machine show(int x1, int y1, int z1, int x2, int y2, int z2) {
		k.show(at(x1, y1, z1), at(x2, y2, z2));
		return this;
	}

	Machine place(String state, int x, int y, int z) {
		set(state, x, y, z).show(x, y, z, x, y, z);
		return idle(4);
	}

	Machine pipe(int x, int y, int z, Direction... connections) {
		for (int i = 0; turned && i < connections.length; i++)
			if (connections[i].getAxis().isHorizontal())
				connections[i] = connections[i].getOpposite();
		k.pipe(at(x, y, z), connections);
		return show(x, y, z, x, y, z).idle(4);
	}

	Machine hand(String item, int x, int y, int z) {
		BlockPos p = at(x, y, z);
		k.hand(item, p.getX(), p.getY(), p.getZ());
		return idle(5);
	}

	Machine item(String id, double... path) {
		for (int i = 0; i < path.length; i += 3) {
			Vec3 v = vec(path[i], path[i + 1], path[i + 2]).subtract(.5, .5, .5);
			path[i] = v.x;
			path[i + 1] = v.y;
			path[i + 2] = v.z;
		}
		k.item(id, path);
		return this;
	}

	/** Fluid running along the path. */
	Machine flow(int rgb, double... path) {
		for (int i = 0; i < path.length; i += 3) {
			Vec3 v = vec(path[i], path[i + 1], path[i + 2]).subtract(.5, .5, .5);
			path[i] = v.x;
			path[i + 1] = v.y;
			path[i + 2] = v.z;
		}
		k.flow(rgb, path);
		return this;
	}

	/** Starts a new step at this block; the text points at it. */
	Machine key(double x, double y, double z) {
		k.key();
		return focus(x, y, z);
	}

	Machine focus(double x, double y, double z) {
		k.focus(vec(x, y, z));
		return this;
	}

	Machine say(String text) {
		k.say(text);
		return this;
	}

	Machine talk(String text) {
		k.talk(text);
		return this;
	}

	/** A connector on top of the port at x, y, z, wired to an accumulator on the ground at fromX, fromZ. */
	Machine power(String tier, int x, int y, int z, int fromX, int fromZ) {
		String connector = "connector_" + tier + "[facing=down]";
		key(x, y + .5, z);
		place(connector, x, y + 1, z).place("capacitor_" + tier, fromX, 0, fromZ).place(connector, fromX, 1, fromZ);
		k.wire(Kit.wireFor(tier), at(fromX, 1, fromZ), at(x, y + 1, z));
		k.sayShared("power");
		return this;
	}

	/** Stops the machine with a lever on its redstone panel at x, y, z, then starts it again. */
	Machine redstone(int x, int y, int z, MotionElement... motions) {
		place("minecraft:lever[face=wall,facing=south]", x, y, z + 1);
		key(x, y, z + .5);
		k.toggle(at(x, y, z + 1));
		for (MotionElement motion : motions)
			run(motion, false);
		k.sayShared("redstone");
		k.toggle(at(x, y, z + 1));
		for (MotionElement motion : motions)
			run(motion, true);
		return idle(20);
	}

	/** Lights or puts out a furnace. */
	Machine lit(boolean lit) {
		k.s.addInstruction(scene -> {
			for (StructureBlockInfo info : blocks()) {
				BlockState state = scene.getWorld().getBlockState(at(info.pos()));
				if (state.hasProperty(IEProperties.ACTIVE))
					scene.getWorld().setBlockAndUpdate(at(info.pos()), state.setValue(IEProperties.ACTIVE, lit));
			}
			scene.forEach(WorldSectionElement.class, WorldSectionElement::queueRedraw);
		});
		return this;
	}

	/** Runs every tick from here on. Machines do not run by themselves in a scene: their logic is on the server. */
	<S extends IMultiblockState> MotionElement run(Motion<S> motion) {
		MotionElement element = new MotionElement(at(multiblock.getMasterFromOriginOffset()), motion);
		k.s.addInstruction(scene -> {
			element.age = 0;
			element.running = true;
			scene.addElement(element);
		});
		return element;
	}

	Machine run(MotionElement motion, boolean running) {
		k.s.addInstruction(scene -> motion.running = running);
		return this;
	}

	static final class MotionElement extends PonderElementBase {
		private final BlockPos master;
		private final Motion<?> motion;
		private boolean running;
		private int age;

		/** For use while the scene plays. */
		void restart() {
			age = 0;
		}

		private MotionElement(BlockPos master, Motion<?> motion) {
			this.master = master;
			this.motion = motion;
		}

		@Override
		@SuppressWarnings("unchecked")
		public void tick(PonderScene scene) {
			if (running && scene.getWorld().getBlockEntity(master) instanceof IMultiblockBE<?> be)
				((Motion<IMultiblockState>) motion).tick(be.getHelper().getState(), age++, scene.getWorld());
		}
	}
}
