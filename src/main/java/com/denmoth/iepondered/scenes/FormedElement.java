package com.denmoth.iepondered.scenes;

import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.multiblocks.ClientMultiblocks;
import blusunrize.immersiveengineering.api.multiblocks.MultiblockHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.AnimatedSceneElementBase;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.core.BlockPos;

/** The Excavator and its wheel, drawn with the models of IE's manual: the wheel's own renderer cannot draw into a GUI. */
class FormedElement extends AnimatedSceneElementBase {
	private final BlockPos engine;
	private boolean wheelOnly;
	boolean digging;
	private int angle;

	FormedElement(BlockPos engine) {
		this.engine = engine;
	}

	/** A wheel by itself, facing north; its center goes to the given block. */
	static FormedElement wheel(BlockPos center) {
		FormedElement wheel = new FormedElement(center);
		wheel.wheelOnly = true;
		return wheel;
	}

	@Override
	public void tick(PonderScene scene) {
		super.tick(scene);
		if (digging)
			angle += 2;
	}

	@Override
	protected void renderFirst(PonderLevel world, MultiBufferSource buffer, GuiGraphics graphics, float fade, float pt) {
		// IE asks for its unshaded manual layer; a shaded one matches the blocks around it
		MultiBufferSource shaded = layer -> buffer.getBuffer(Sheets.cutoutBlockSheet());
		PoseStack pose = graphics.pose();
		pose.pushPose();
		pose.translate(engine.getX(), engine.getY(), engine.getZ());
		if (wheelOnly) {
			pose.translate(.5, .5, .5);
			pose.mulPose(Axis.ZP.rotationDegrees(angle + (digging ? 2 * pt : 0)));
			pose.translate(-3.5, -3.5, -.5);
			draw("bucket_wheel", pose, shaded);
			pose.popPose();
			return;
		}
		draw("excavator", pose, shaded);
		// center of the wheel, as seen from the engine's corner
		pose.translate(1.5, 1.5, 1.5);
		pose.mulPose(Axis.XP.rotationDegrees(angle + (digging ? 2 * pt : 0)));
		pose.mulPose(Axis.YP.rotationDegrees(90));
		pose.translate(-3.5, -3.5, -.5);
		draw("bucket_wheel", pose, shaded);
		pose.popPose();
	}

	private static void draw(String name, PoseStack pose, MultiBufferSource buffer) {
		ClientMultiblocks.get(MultiblockHandler.getByUniqueName(IEApi.ieLoc("multiblocks/" + name)))
				.renderFormedStructure(pose, buffer);
	}
}
