package com.denmoth.iepondered;

import blusunrize.immersiveengineering.api.IEApi;
import com.denmoth.iepondered.scenes.*;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.createmod.ponder.api.registration.SharedTextRegistrationHelper;
import net.createmod.ponder.api.scene.PonderStoryBoard;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.util.*;

public class IEPonderPlugin implements PonderPlugin {
	private static final ResourceLocation
			MULTIBLOCKS = tag("multiblocks"), ENERGY = tag("energy"), LOGISTICS = tag("logistics"),
			MACHINES = tag("machines"), DEFENSE = tag("defense"),
			TOOLS = tag("tools"), BUILDING = tag("building"), CREATIVE = tag("creative");

	private final Map<ResourceLocation, Set<ResourceLocation>> tagged = new HashMap<>();
	private PonderSceneRegistrationHelper<ResourceLocation> scenes;

	private static ResourceLocation tag(String path) {
		return ResourceLocation.fromNamespaceAndPath(IEPondered.ID, path);
	}

	@Override
	public String getModId() {
		return IEPondered.ID;
	}

	/** The scene shows up on every item listed, and the items join the tag. */
	private void add(ResourceLocation tag, String schematic, PonderStoryBoard board, String items) {
		List<ResourceLocation> ids = Arrays.stream(items.split(" ")).map(IEApi::ieLoc).toList();
		// upgrades would bury the tools themselves
		tagged.computeIfAbsent(tag, t -> new LinkedHashSet<>()).addAll(ids.stream().filter(id -> !id.getPath().startsWith("toolupgrade_")).toList());
		scenes.forComponents(ids).addStoryBoard(schematic, board, tag);
	}

	@Override
	public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
		scenes = helper;
		tagged.clear();

		// a multiblock is pondered about on its own item; the hammer leads to all of them through the tag
		add(MULTIBLOCKS, "plate7", MachineScenes::hammerUses, "hammer");
		add(MULTIBLOCKS, "plate7", MultiblockScenes::cokeOven, "coke_oven cokebrick");
		add(MULTIBLOCKS, "plate5", MultiblockScenes::blastFurnace, "blast_furnace blastbrick");
		add(MULTIBLOCKS, "plate7", MultiblockScenes::improvedBlastFurnace, "advanced_blast_furnace blastbrick_reinforced");
		add(MULTIBLOCKS, "plate5", MultiblockScenes::alloySmelter, "alloy_smelter alloybrick");
		add(MULTIBLOCKS, "plate7", MultiblockScenes::crusher, "crusher");
		add(MULTIBLOCKS, "plate7", MultiblockScenes::metalPress, "metal_press");
		add(MULTIBLOCKS, "plate7", MultiblockScenes::squeezer, "squeezer");
		add(MULTIBLOCKS, "plate7", MultiblockScenes::fermenter, "fermenter");
		add(MULTIBLOCKS, "plate7", MultiblockScenes::mixer, "mixer");
		add(MULTIBLOCKS, "plate7", MultiblockScenes::sawmill, "sawmill");
		add(MULTIBLOCKS, "plate7", MultiblockScenes::assembler, "assembler");
		add(MULTIBLOCKS, "plate7", MultiblockScenes::autoWorkbench, "auto_workbench");
		add(MULTIBLOCKS, "plate7", MultiblockScenes::bottlingMachine, "bottling_machine");
		add(MULTIBLOCKS, "plate9", MultiblockScenes::refinery, "refinery");
		add(MULTIBLOCKS, "plate7", MultiblockScenes::dieselGenerator, "diesel_generator");
		add(MULTIBLOCKS, "plate9", MultiblockScenes::arcFurnace, "arc_furnace");
		add(MULTIBLOCKS, "plate7", MultiblockScenes::lightningRod, "lightning_rod");
		add(MULTIBLOCKS, "plate7", MultiblockScenes::tank, "tank");
		add(MULTIBLOCKS, "plate7", MultiblockScenes::silo, "silo");
		add(MULTIBLOCKS, "plate9", MultiblockScenes::excavator, "excavator bucket_wheel");
		add(MULTIBLOCKS, "plate9", MultiblockScenes::bucketWheel, "bucket_wheel");
		add(MULTIBLOCKS, "plate7", WorkshopScenes::shelf, "shelf");
		add(MULTIBLOCKS, "plate9", WorkshopScenes::radioTower, "radio_tower");
		add(MULTIBLOCKS, "plate7", WorkshopScenes::observer, "chunk_loader resonanz_engineering");
		add(MULTIBLOCKS, "plate9", WorkshopScenes::components, "rs_engineering light_engineering heavy_engineering generator radiator coil_lv coil_mv coil_hv");

		add(ENERGY, "plate7", EnergyScenes::wiring, "connector_lv connector_mv connector_hv wirecoil_copper wirecoil_electrum wirecoil_steel");
		add(ENERGY, "plate9", EnergyScenes::voltage, "connector_lv connector_mv connector_hv wirecoil_copper wirecoil_electrum wirecoil_steel");
		add(ENERGY, "plate7", EnergyScenes::insulatedWires, "wirecoil_copper_ins wirecoil_electrum_ins wirecoil_copper wirecoil_electrum wirecoil_steel");
		add(ENERGY, "plate9", EnergyScenes::relays, "connector_lv_relay connector_mv_relay connector_hv_relay");
		add(ENERGY, "plate7", EnergyScenes::transformerMv, "transformer");
		add(ENERGY, "plate7", EnergyScenes::transformerHv, "transformer_hv");
		add(ENERGY, "plate5", EnergyScenes::currentTransformer, "current_transformer");
		add(ENERGY, "plate7", EnergyScenes::capacitors, "capacitor_lv capacitor_mv capacitor_hv");
		add(ENERGY, "plate7", EnergyScenes::breakers, "breaker_switch redstone_breaker");
		add(ENERGY, "plate9", EnergyScenes::windmill, "dynamo windmill windmill_sail");
		add(ENERGY, "plate9", EnergyScenes::waterWheel, "dynamo watermill");
		add(ENERGY, "plate7", EnergyScenes::redstoneWiring, "connector_redstone wirecoil_redstone connector_bundled");
		add(ENERGY, "plate7", EnergyScenes::redstoneDevices, "connector_probe siren redstone_timer redstone_state_cell");
		add(CREATIVE, "plate7", EnergyScenes::creativeCapacitor, "capacitor_creative");
		add(ENERGY, "plate7", EnergyScenes::thermoelectric, "thermoelectric_generator");
		add(ENERGY, "plate7", WorkshopScenes::circuits, "logic_unit circuit_table logic_circuit connector_bundled");
		add(ENERGY, "plate7", WorkshopScenes::machineInterface, "machine_interface connector_bundled");
		add(ENERGY, "plate7", WorkshopScenes::switchboard, "redstone_switchboard");
		add(ENERGY, "plate7", WorkshopScenes::feedthrough, "feedthrough connector_lv connector_mv connector_hv");

		add(LOGISTICS, "plate5", LogisticsScenes::conveyorBasic, "conveyor_basic conveyor_covered");
		add(LOGISTICS, "plate5", LogisticsScenes::conveyorExtractDrop, "conveyor_extract conveyor_dropper conveyor_extractcovered conveyor_droppercovered");
		add(LOGISTICS, "plate5", LogisticsScenes::conveyorVertical, "conveyor_vertical conveyor_verticalcovered");
		add(LOGISTICS, "plate5", LogisticsScenes::conveyorSplitter, "conveyor_splitter conveyor_splittercovered");
		add(LOGISTICS, "plate5", LogisticsScenes::conveyorRedstone, "conveyor_redstone");
		add(LOGISTICS, "plate5", LogisticsScenes::itemRouter, "sorter");
		add(LOGISTICS, "plate5", LogisticsScenes::fluidRouter, "fluid_sorter");
		add(LOGISTICS, "plate5", LogisticsScenes::itemBatcher, "item_batcher");
		add(LOGISTICS, "plate5", LogisticsScenes::crates, "crate reinforced_crate");
		add(LOGISTICS, "plate5", LogisticsScenes::fluidPipes, "fluid_pipe pipe_valve fluid_placer");
		add(LOGISTICS, "plate5", LogisticsScenes::fluidPump, "fluid_pump");
		add(LOGISTICS, "plate5", LogisticsScenes::barrels, "wooden_barrel metal_barrel");

		add(LOGISTICS, "plate5", WorkshopScenes::chutes, "chute_iron chute_steel chute_aluminum chute_copper");
		add(LOGISTICS, "plate5", WorkshopScenes::hatch, "hatch");
		add(LOGISTICS, "plate5", WorkshopScenes::stripCurtain, "strip_curtain");
		add(LOGISTICS, "plate7", WorkshopScenes::electromagnet, "electromagnet");

		add(BUILDING, "plate9", WorkshopScenes::posts, "treated_post steel_post alu_post transformer electric_lantern");
		add(BUILDING, "plate5", WorkshopScenes::wallmounts, "treated_wallmount steel_wallmount alu_wallmount");
		add(BUILDING, "plate5", WorkshopScenes::lamps, "lantern cagelamp");
		add(BUILDING, "plate7", WorkshopScenes::structural, "connector_structural wirecoil_structure_rope wirecoil_structure_steel balloon");
		add(BUILDING, "plate5", WorkshopScenes::cushion, "cushion");
		add(MACHINES, "plate5", WorkshopScenes::turntable, "turntable");
		add(MACHINES, "plate5", WorkshopScenes::craftingTable, "craftingtable");
		add(MACHINES, "plate5", WorkshopScenes::basicEngineering, "basic_engineering");
		add(MACHINES, "plate7", WorkshopScenes::gunpowderBarrel, "gunpowder_barrel");
		add(TOOLS, "plate5", MachineScenes::screwdriverUses, "screwdriver");
		add(MACHINES, "plate5", MachineScenes::externalHeater, "furnace_heater");
		add(MACHINES, "plate7", MultiblockScenes::preheater, "blastfurnace_preheater");
		add(MACHINES, "plate9", MachineScenes::lantern, "electric_lantern");
		add(MACHINES, "plate9", MachineScenes::floodlight, "floodlight");
		add(MACHINES, "plate5", MachineScenes::survey, "survey_tools");
		add(MACHINES, "plate5", MachineScenes::sampleDrill, "sample_drill coresample");
		add(MACHINES, "plate5", MachineScenes::chargingStation, "charging_station");
		add(MACHINES, "plate5", MachineScenes::cloche, "cloche");
		add(DEFENSE, "plate9", DefenseScenes::teslaCoil, "tesla_coil fluorescent_tube");
		add(DEFENSE, "plate7", DefenseScenes::turretGun, "turret_gun");
		add(DEFENSE, "plate7", DefenseScenes::turretChem, "turret_chem");
		add(DEFENSE, "plate7", DefenseScenes::razorWire, "razor_wire");
		add(DEFENSE, "plate7", ToolScenes::faraday, "armor_faraday_helmet armor_faraday_chestplate armor_faraday_leggings armor_faraday_boots");

		add(TOOLS, "plate5", ToolScenes::workbench, "workbench blueprint maintenance_kit");
		add(TOOLS, "plate5", ToolScenes::toolbox, "toolbox");
		add(TOOLS, "plate7", ToolScenes::wirecutter, "wirecutter");
		add(TOOLS, "plate7", ToolScenes::voltmeter, "voltmeter");
		add(TOOLS, "plate7", ToolScenes::drill, "drill drillhead_steel drillhead_iron");
		add(TOOLS, "plate7", ToolScenes::buzzsaw, "buzzsaw sawblade rockcutter grindingdisk");
		add(TOOLS, "plate7", ToolScenes::blades, "buzzsaw sawblade rockcutter grindingdisk");
		add(TOOLS, "plate7", ToolScenes::revolver, "revolver speedloader");
		add(TOOLS, "plate7", ToolScenes::speedloader, "speedloader revolver");
		add(TOOLS, "plate7", ToolScenes::railgun, "railgun");
		add(TOOLS, "plate7", ToolScenes::chemthrower, "chemthrower");
		add(TOOLS, "plate9", ToolScenes::skyhook, "skyhook");
		add(TOOLS, "plate7", ToolScenes::powerpack, "powerpack");
		add(TOOLS, "plate7", UpgradeScenes::shield, "shield toolupgrade_shield_flash toolupgrade_shield_shock toolupgrade_shield_magnet");
		add(TOOLS, "plate9", UpgradeScenes::glider, "glider");
		add(TOOLS, "plate5", UpgradeScenes::jerrycan, "jerrycan");
		add(TOOLS, "plate5", UpgradeScenes::earmuffs, "earmuffs");
		add(TOOLS, "plate7", UpgradeScenes::drill, "drill toolupgrade_drill_waterproof toolupgrade_drill_lube toolupgrade_drill_damage toolupgrade_drill_fortune toolupgrade_drill_capacity");
		add(TOOLS, "plate7", UpgradeScenes::revolver, "revolver toolupgrade_revolver_magazine toolupgrade_revolver_bayonet toolupgrade_revolver_electro toolupgrade_railgun_scope");
		add(TOOLS, "plate7", UpgradeScenes::railgun, "railgun toolupgrade_railgun_capacitors toolupgrade_railgun_scope");
		add(TOOLS, "plate7", UpgradeScenes::chemthrower, "chemthrower toolupgrade_chemthrower_focus toolupgrade_chemthrower_multitank toolupgrade_drill_capacity");
		add(TOOLS, "plate7", UpgradeScenes::skyhook, "skyhook toolupgrade_skyhook_slope toolupgrade_skyhook_insulation toolupgrade_skyhook_mace");
		add(TOOLS, "plate7", UpgradeScenes::powerpack, "powerpack toolupgrade_powerpack_antenna toolupgrade_powerpack_induction toolupgrade_powerpack_tesla toolupgrade_powerpack_magnet");
		add(TOOLS, "plate7", UpgradeScenes::buzzsaw, "buzzsaw toolupgrade_buzzsaw_spareblades");
		add(TOOLS, "plate5", ToolScenes::shaders, "shader_bag_common shader_bag_uncommon shader_bag_rare shader_bag_epic shader_bag_ie_masterwork");
		// there are dozens of these, too many for the list of tools
		scenes.forComponents(BuiltInRegistries.ITEM.keySet().stream().filter(id -> id.getNamespace().equals("immersiveengineering"))
				.filter(id -> id.getPath().startsWith("shader_") && !id.getPath().startsWith("shader_ba")).toList()).addStoryBoard("plate5", ToolScenes::shaders);
	}

	@Override
	public void registerSharedText(SharedTextRegistrationHelper helper) {
		helper.registerSharedText("pattern", "Arrange the blocks in this pattern");
		helper.registerSharedText("form", "Right-click this block with an Engineer's Hammer to form the machine");
		helper.registerSharedText("power", "Energy is supplied through a Connector");
		helper.registerSharedText("redstone", "When powered by Redstone, the machine will stop");
	}

	@Override
	public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
		registerTag(helper, MULTIBLOCKS, "hammer", "Multiblocks",
				"Large machines formed using the Engineer's Hammer");
		registerTag(helper, ENERGY, "connector_lv", "Energy",
				"Components which generate, store and transfer energy");
		registerTag(helper, LOGISTICS, "conveyor_basic", "Conveyors and Fluids",
				"Components which help moving items and fluids around");
		registerTag(helper, MACHINES, "furnace_heater", "Devices",
				"Tools and smaller machines");
		registerTag(helper, DEFENSE, "turret_gun", "Defense",
				"Components which keep unwanted visitors away");
		registerTag(helper, TOOLS, "toolbox", "Tools and Weapons",
				"Everything an engineer carries around");
		registerTag(helper, BUILDING, "treated_post", "Building Parts",
				"Posts, lamps and everything that holds a workshop together");
		registerTag(helper, CREATIVE, "capacitor_creative", "Creative Mode",
				"Components not usually available for Survival Mode");
	}

	private void registerTag(PonderTagRegistrationHelper<ResourceLocation> helper, ResourceLocation tag, String icon,
							 String title, String description) {
		helper.registerTag(tag).addToIndex()
				.item(BuiltInRegistries.ITEM.get(IEApi.ieLoc(icon)), true, false)
				.title(title).description(description).register();
		tagged.getOrDefault(tag, Set.of()).forEach(helper.addToTag(tag)::add);
	}
}
