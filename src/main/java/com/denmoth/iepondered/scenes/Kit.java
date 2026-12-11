package com.denmoth.iepondered.scenes;

import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.IEProperties;
import blusunrize.immersiveengineering.api.tool.upgrade.UpgradeData;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.common.items.upgrades.ToolUpgradeItem;
import blusunrize.immersiveengineering.common.register.IEDataComponents;
import com.denmoth.ponderedlib.Glow;
import com.denmoth.ponderedlib.SceneKit;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

import java.util.List;
import java.util.function.Supplier;

/** What scenes about Immersive Engineering repeat on top of the common moves. */
final class Kit extends SceneKit<Kit> {
	Kit(SceneBuilder s, SceneBuildingUtil u, String id, String title, int plate, float scale) {
		super("immersiveengineering", s, u, id, title, plate, scale);
	}

	static WireType wireFor(String tier) {
		return tier.equals("hv") ? WireType.STEEL : tier.equals("mv") ? WireType.ELECTRUM : WireType.COPPER;
	}

	static ItemStack stack(String id) {
		return new ItemStack(BuiltInRegistries.ITEM.get(id.contains(":") ? ResourceLocation.parse(id) : IEApi.ieLoc(id)));
	}

	static BlockState state(String state) {
		try {
			return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(),
					state.contains(":") ? state : "immersiveengineering:" + state, false).blockState();
		} catch (CommandSyntaxException e) {
			throw new IllegalArgumentException(state, e);
		}
	}

	/** Pipes work out their connections on a server, so a scene has to spell them out. */
	Kit pipe(BlockPos pos, Direction... connections) {
		int mask = 0;
		for (Direction d : connections)
			mask |= 1 << d.get3DDataValue();
		byte bits = (byte) mask;
		set(state("fluid_pipe"), pos);
		return nbt(pos, tag -> tag.putByte("connections", bits));
	}

	Kit pipe(int x, int y, int z) {
		return pipe(new BlockPos(x, y, z), Direction.EAST, Direction.WEST);
	}

	/** A device several blocks tall. */
	Kit tall(String state, int x, int y, int z, int height) {
		for (int i = 0; i < height; i++) {
			int part = i;
			set(state(state).setValue(IEProperties.MULTIBLOCKSLAVE, i > 0), new BlockPos(x, y + i, z));
			s.world().modifyBlockEntityNBT(u.select().position(x, y + i, z), BlockEntity.class, tag -> tag.putInt("dummy", part));
		}
		return this;
	}

	Kit hammer(int x, int y, int z) {
		return hand("hammer", x, y, z);
	}

	/** A real IE wire between two connectors; the index picks a connection point on blocks that have several. */
	WireElement wire(WireType type, BlockPos a, int indexA, BlockPos b, int indexB) {
		WireElement wire = new WireElement(type, a, indexA, b, indexB);
		live(wire, true);
		return fadeIn(20, wire);
	}

	/** Whether the wire shows sparks, running from its first end to its second. */
	Kit live(WireElement wire, boolean live) {
		s.addInstruction(scene -> wire.live = live);
		return this;
	}

	WireElement wire(WireType type, BlockPos a, BlockPos b) {
		return wire(type, a, 0, b, 0);
	}

	/** One of IE's four blocks tall posts, with arms at its top. */
	Kit post(String material, int x, int z, Direction... arms) {
		for (int y = 0; y < 4; y++)
			set(material + "_post[post_slave=" + y + "]", x, 1 + y, z);
		show(x, 1, z, x, 4, z).idle(6);
		for (Direction arm : arms)
			arm(material, new BlockPos(x, 4, z), arm);
		return idle(6);
	}

	/** Attaches an arm to the top of a post. */
	Kit arm(String material, BlockPos top, Direction arm) {
		BlockPos at = top.relative(arm);
		return set(state(material + "_post[post_slave=3,horizontal_offset=" + arm.getSerializedName() + "]"), at).show(at, at);
	}

	/** A lamp hanging off a post; returns where the lamp is. */
	BlockPos lampPost(int x, int z, Direction arm) {
		post("treated", x, z, arm);
		BlockPos lamp = new BlockPos(x, 3, z).relative(arm);
		set(state("electric_lantern[facing=up,active=false]"), lamp).show(lamp, lamp).idle(5);
		return lamp;
	}

	Kit lit(BlockPos lamp, boolean lit) {
		s.world().modifyBlock(lamp, state -> state.setValue(IEProperties.ACTIVE, lit), false);
		return this;
	}

	/** A tool with a part inside, such as a drill with its head, and fuel to run on. */
	static ItemStack fitted(String id, String inner) {
		ItemStack stack = stack(id);
		stack.set(IEDataComponents.GENERIC_ITEMS, ItemContainerContents.fromItems(List.of(stack(inner))));
		stack.set(IEDataComponents.GENERIC_FLUID, SimpleFluidContent.copyOf(new FluidStack(BuiltInRegistries.FLUID.get(IEApi.ieLoc("biodiesel")), 1000)));
		return stack;
	}

	/** A tool with upgrades, named without their "toolupgrade_". */
	static ItemStack upgraded(ItemStack tool, String... upgrades) {
		ItemStack stack = tool.copy();
		UpgradeData data = UpgradeData.EMPTY;
		for (String upgrade : upgrades) {
			ItemStack item = stack("toolupgrade_" + upgrade);
			data = ((ToolUpgradeItem) item.getItem()).applyUpgrades(data, item);
		}
		stack.set(IEDataComponents.UPGRADE_DATA, data);
		return stack;
	}

	/** An electric arc. */
	Kit bolt(Supplier<Vec3> from, Supplier<Vec3> to) {
		glow(9, (brush, time) -> {
			RandomSource random = RandomSource.create((long) (time / 2) * 341873128712L);
			Vec3 a = from.get(), b = to.get(), last = a;
			double spread = a.distanceTo(b) * .18;
			for (int i = 1; i <= 8; i++) {
				Vec3 next = a.lerp(b, i / 8d);
				if (i < 8)
					next = next.add((random.nextDouble() - .5) * spread, (random.nextDouble() - .5) * spread, (random.nextDouble() - .5) * spread);
				brush.line(last, next, .025, 0xffd8f0ff);
				brush.line(last, next, .065, 0xb04058e0);
				last = next;
			}
		});
		return this;
	}

	/** Fluid running through pipes along the given block columns (x, y, z triples). */
	Glow flow(int rgb, double... path) {
		return pulse(rgb, .29, path);
	}
}
