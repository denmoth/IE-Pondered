package com.denmoth.iepondered.scenes;

import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.WireType;
import com.denmoth.ponderedlib.Brush;
import com.denmoth.ponderedlib.PonderedLib;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.AnimatedSceneElementBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;

/** Draws a wire with IE's own sag, color and attachment points. Grows from a to b while fading in. */
class WireElement extends AnimatedSceneElementBase {
	private static final int SEGMENTS = Connection.RENDER_POINTS_PER_WIRE;

	private final WireType type;
	private final ConnectionPoint a, b;
	/** Carries energy or a signal, shown as sparks running from a to b. */
	boolean live;
	private int age;

	WireElement(WireType type, BlockPos a, int indexA, BlockPos b, int indexB) {
		this.type = type;
		this.a = new ConnectionPoint(a, indexA);
		this.b = new ConnectionPoint(b, indexB);
	}

	@Override
	protected void renderLayer(PonderLevel world, MultiBufferSource buffer, RenderType layer, GuiGraphics graphics,
							   float fade, float pt) {
		if (layer != RenderType.solid())
			return;
		Vec3 start = attachment(world, a, b), end = attachment(world, b, a);
		if (start == null || end == null)
			return;
		Connection.CatenaryData curve = Connection.makeCatenaryData(start, end, type.getSlack());
		double radius = type.getRenderDiameter() * .7;
		Vec3 side = new Vec3(start.z - end.z, 0, end.x - start.x).normalize().scale(radius);
		Vec3 up = new Vec3(0, radius, 0);
		VertexConsumer out = buffer.getBuffer(layer);
		for (int i = 0; i < Math.round(SEGMENTS * fade); i++) {
			Vec3 from = curve.getRenderPoint(i), to = curve.getRenderPoint(i + 1);
			quad(out, graphics.pose().last(), from, to, side);
			quad(out, graphics.pose().last(), from, to, up);
		}
	}

	@Override
	public void tick(PonderScene scene) {
		super.tick(scene);
		age++;
	}

	@Override
	protected void renderLast(PonderLevel world, MultiBufferSource buffer, GuiGraphics graphics, float fade, float pt) {
		Vec3 start = attachment(world, a, b), end = attachment(world, b, a);
		if (!live || !PonderedLib.EFFECTS.get() || fade < 1 || start == null || end == null)
			return;
		Connection.CatenaryData curve = Connection.makeCatenaryData(start, end, type.getSlack());
		boolean redstone = WireType.REDSTONE_CATEGORY.equals(type.getCategory());
		double length = start.distanceTo(end);
		Brush brush = Brush.of(buffer, graphics);
		for (double at = (age + pt) * .07 % 1.2; at < length; at += 1.2) {
			Vec3 spark = curve.getPoint(at / length);
			brush.box(spark, .05, .05, .05, redstone ? 0xffff3030 : 0xfffff3a0);
			brush.box(spark, .09, .09, .09, redstone ? 0x90c00000 : 0x90ffb000);
		}
	}

	private Vec3 attachment(PonderLevel world, ConnectionPoint here, ConnectionPoint other) {
		return world.getBlockEntity(here.position()) instanceof IImmersiveConnectable connector
				? Vec3.atLowerCornerOf(here.position()).add(connector.getConnectionOffset(here, other, type))
				: null;
	}

	private void quad(VertexConsumer out, PoseStack.Pose pose, Vec3 from, Vec3 to, Vec3 radius) {
		Vec3[] corners = {from.add(radius), to.add(radius), to.subtract(radius), from.subtract(radius)};
		for (int i = 0; i < 4; i++)
			vertex(out, pose, corners[i], i);
		for (int i = 3; i >= 0; i--)
			vertex(out, pose, corners[i], i);
	}

	/** Insulated wires are nearly white, like the plate below them. */
	private int color() {
		int color = type.getColour(null);
		if (type == WireType.COPPER_INSULATED || type == WireType.ELECTRUM_INSULATED)
			color = (color & 0xfefefe) >> 1;
		return 0xff000000 | color;
	}

	private void vertex(VertexConsumer out, PoseStack.Pose pose, Vec3 at, int corner) {
		TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
				.apply(IEApi.ieLoc("block/wire"));
		out.addVertex(pose, (float) at.x, (float) at.y, (float) at.z)
				.setColor(color())
				.setUv(corner == 1 || corner == 2 ? sprite.getU1() : sprite.getU0(),
						corner > 1 ? sprite.getV1() : sprite.getV0())
				.setLight(LightTexture.FULL_BRIGHT)
				.setNormal(pose, 0, 1, 0);
	}
}
