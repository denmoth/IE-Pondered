package com.denmoth.iepondered.scenes;

import blusunrize.immersiveengineering.api.IEProperties.VisibilityList;
import blusunrize.immersiveengineering.client.models.obj.callback.DynamicSubmodelCallbacks;
import blusunrize.immersiveengineering.client.render.tile.WatermillRenderer;
import blusunrize.immersiveengineering.client.render.tile.WindmillRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.AnimatedSceneElementBase;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** A wheel spinning around the z axis. IE's own renderers draw these into the world only, never into a GUI. */
class RotorElement extends AnimatedSceneElementBase {
	private final BlockPos pos;
	float speed;
	private final Supplier<List<BakedQuad>> model;
	private List<BakedQuad> quads;
	private float angle;

	private RotorElement(BlockPos pos, float speed, Supplier<List<BakedQuad>> model) {
		this.pos = pos;
		this.speed = speed;
		this.model = model;
	}

	static RotorElement windmill(BlockPos pos, int sails) {
		List<String> parts = new ArrayList<>(List.of("base"));
		for (int i = 1; i <= sails; i++)
			parts.add("sail_" + i);
		return new RotorElement(pos, sails > 0 ? 3 : 1.5f, () -> WindmillRenderer.MODEL.get().getQuads(null, null,
				RandomSource.create(), ModelData.builder().with(DynamicSubmodelCallbacks.getProperty(),
						VisibilityList.show(parts)).build(), RenderType.cutout()));
	}

	static RotorElement waterWheel(BlockPos pos) {
		return new RotorElement(pos, 2, () -> WatermillRenderer.MODEL.getNullQuads());
	}

	/** Takes over from where another one is. */
	void follow(RotorElement other) {
		angle = other.angle;
	}

	@Override
	public void tick(PonderScene scene) {
		super.tick(scene);
		angle += speed;
	}

	@Override
	protected void renderFirst(PonderLevel world, MultiBufferSource buffer, GuiGraphics graphics, float fade, float pt) {
		if (quads == null)
			quads = model.get();
		PoseStack pose = graphics.pose();
		pose.pushPose();
		pose.translate(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5);
		pose.mulPose(Axis.ZP.rotationDegrees(angle + pt * speed));
		pose.mulPose(Axis.YP.rotationDegrees(180));
		pose.translate(-.5, -.5, -.5);
		VertexConsumer out = buffer.getBuffer(Sheets.cutoutBlockSheet());
		for (BakedQuad quad : quads)
			out.putBulkData(pose.last(), quad, 1, 1, 1, 1, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
		pose.popPose();
	}
}
