package com.denmoth.iepondered;

import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = IEPondered.ID, dist = Dist.CLIENT)
public class IEPondered {
	public static final String ID = "ie_pondered";

	public IEPondered() {
		PonderIndex.addPlugin(new IEPonderPlugin());
	}
}
