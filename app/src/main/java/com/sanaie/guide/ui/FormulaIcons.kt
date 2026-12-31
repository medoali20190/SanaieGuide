package com.sanaie.guide.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cable
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Carpenter
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.ElectricMeter
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Fence
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material.icons.rounded.Foundation
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Hardware
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LinearScale
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Plumbing
import androidx.compose.material.icons.rounded.Power
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Roofing
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SettingsInputComponent
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SquareFoot
import androidx.compose.material.icons.rounded.Stairs
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Texture
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material.icons.rounded.WaterDamage
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material.icons.rounded.Window
import androidx.compose.material.icons.rounded.Workspaces
import androidx.compose.ui.graphics.vector.ImageVector
import com.sanaie.guide.data.FormulaDefinition
import com.sanaie.guide.data.TradeCategory

/**
 * Provides a descriptive, lightweight vector icon for every single formula so each card
 * visually represents its exact calculation (zero bitmap bloat, instant rendering).
 */
object FormulaIcons {

    private val byFormulaId: Map<String, ImageVector> = mapOf(
        // Electrical (8)
        "elec_ohm_law" to Icons.Rounded.ElectricBolt,
        "elec_power_amp" to Icons.Rounded.Power,
        "elec_wire_vdrop" to Icons.Rounded.Cable,
        "elec_breaker_size" to Icons.Rounded.ToggleOn,
        "elec_consumption_cost" to Icons.Rounded.ElectricMeter,
        "elec_lighting_lumens" to Icons.Rounded.Lightbulb,
        "elec_ac_wiring" to Icons.Rounded.ElectricalServices,
        "elec_resistors" to Icons.Rounded.SettingsInputComponent,

        // Plumbing (6)
        "plumb_pipe_slope" to Icons.Rounded.TrendingDown,
        "plumb_tank_volume" to Icons.Rounded.Water,
        "plumb_water_pressure" to Icons.Rounded.Speed,
        "plumb_pipe_quantity" to Icons.Rounded.Plumbing,
        "plumb_flow_rate" to Icons.Rounded.Waves,
        "plumb_heater_time" to Icons.Rounded.DeviceThermostat,

        // Carpentry (6)
        "carp_wood_volume" to Icons.Rounded.Inventory2,
        "carp_stairs" to Icons.Rounded.Stairs,
        "carp_sheets_count" to Icons.Rounded.Dashboard,
        "carp_trim_perimeter" to Icons.Rounded.CropFree,
        "carp_square_diagonal" to Icons.Rounded.SquareFoot,
        "carp_miter_angle" to Icons.Rounded.ContentCut,

        // Painting (6)
        "paint_room_area" to Icons.Rounded.CropSquare,
        "paint_quantity" to Icons.Rounded.FormatColorFill,
        "paint_putty_sealer" to Icons.Rounded.Brush,
        "paint_wallpaper" to Icons.Rounded.Wallpaper,
        "paint_dilution" to Icons.Rounded.Opacity,
        "paint_total_cost" to Icons.Rounded.AttachMoney,

        // Plastering (5)
        "plast_area" to Icons.Rounded.SquareFoot,
        "plast_mortar_materials" to Icons.Rounded.Layers,
        "plast_spatter_dash" to Icons.Rounded.Texture,
        "plast_waste_bags" to Icons.Rounded.Inventory2,
        "plast_total_cost" to Icons.Rounded.ReceiptLong,

        // Tiling (5)
        "tile_count_boxes" to Icons.Rounded.GridView,
        "tile_adhesive" to Icons.Rounded.FormatColorFill,
        "tile_grout" to Icons.Rounded.GridOn,
        "tile_skirting" to Icons.Rounded.Straighten,
        "tile_hdf_parquet" to Icons.Rounded.ViewQuilt,

        // Masonry & Concrete (6)
        "mason_bricks" to Icons.Rounded.ViewModule,
        "mason_concrete_mix" to Icons.Rounded.Layers,
        "mason_rebar_weight" to Icons.Rounded.Scale,
        "mason_element_volume" to Icons.Rounded.ViewColumn,
        "mason_slab_concrete" to Icons.Rounded.Roofing,
        "mason_wire_mesh" to Icons.Rounded.GridOn,

        // Metalwork & Welding (5)
        "metal_sheet_weight" to Icons.Rounded.CropSquare,
        "metal_tube_weight" to Icons.Rounded.Workspaces,
        "metal_flat_bar" to Icons.Rounded.HorizontalRule,
        "metal_arc_length" to Icons.Rounded.RoundedCorner,
        "metal_welding_rod" to Icons.Rounded.Bolt,

        // Gypsum Board (5)
        "gyp_boards_count" to Icons.Rounded.Dashboard,
        "gyp_framing_profiles" to Icons.Rounded.LinearScale,
        "gyp_screws_anchors" to Icons.Rounded.Hardware,
        "gyp_joint_tape" to Icons.Rounded.Build,
        "gyp_tiles_60x60" to Icons.Rounded.GridView,

        // HVAC (5)
        "hvac_ac_sizing" to Icons.Rounded.AcUnit,
        "hvac_unit_convert" to Icons.Rounded.SwapHoriz,
        "hvac_cfm" to Icons.Rounded.Air,
        "hvac_duct_size" to Icons.Rounded.Tune,
        "hvac_copper_extra_gas" to Icons.Rounded.Science,

        // Aluminum & Glass (5)
        "alum_glass_weight" to Icons.Rounded.Scale,
        "alum_sliding_cut" to Icons.Rounded.Window,
        "alum_gasket_length" to Icons.Rounded.CropFree,
        "alum_cost" to Icons.Rounded.AttachMoney,
        "alum_silicone" to Icons.Rounded.Colorize,

        // Insulation & General (6)
        "gen_membrane_rolls" to Icons.Rounded.WaterDamage,
        "gen_cement_insulation" to Icons.Rounded.Shield,
        "gen_shapes_area" to Icons.Rounded.Architecture,
        "gen_volumes" to Icons.Rounded.Inventory2,
        "gen_percentage" to Icons.Rounded.Percent,
        "gen_unit_converter" to Icons.Rounded.SwapHoriz,

        // Surveying & Earthworks (6)
        "surv_cut_fill_swell" to Icons.Rounded.Terrain,
        "surv_truck_trips" to Icons.Rounded.LocalShipping,
        "surv_cut_fill_level" to Icons.Rounded.Height,
        "surv_slope_grade" to Icons.Rounded.TrendingDown,
        "surv_slope_correction" to Icons.Rounded.Straighten,
        "surv_irregular_quad" to Icons.Rounded.Landscape,

        // Foundations & Geotech (8 including pile concrete & cylindrical meter!)
        "fnd_isolated_area" to Icons.Rounded.Foundation,
        "fnd_soil_stress" to Icons.Rounded.Compress,
        "fnd_pile_count" to Icons.Rounded.ViewColumn,
        "fnd_pc_projection" to Icons.Rounded.Layers,
        "fnd_earth_pressure" to Icons.Rounded.Fence,
        "fnd_elastic_settlement" to Icons.Rounded.TrendingDown,
        "fnd_pile_concrete_volume" to Icons.Rounded.PrecisionManufacturing,
        "fnd_cyl_meter_convert" to Icons.Rounded.SwapHoriz,

        // Structural Analysis (7)
        "str_simple_udl" to Icons.Rounded.ShowChart,
        "str_simple_point" to Icons.Rounded.AccountTree,
        "str_cantilever" to Icons.Rounded.Architecture,
        "str_ultimate_load" to Icons.Rounded.Engineering,
        "str_section_properties" to Icons.Rounded.CropSquare,
        "str_min_depth" to Icons.Rounded.Height,
        "str_short_column" to Icons.Rounded.ViewColumn,

        // Rebar Design & BBS (6)
        "reb_beam_as" to Icons.Rounded.Engineering,
        "reb_lap_length" to Icons.Rounded.Link,
        "reb_stirrups_bbs" to Icons.Rounded.CropFree,
        "reb_steel_ratio" to Icons.Rounded.Percent,
        "reb_bar_swap" to Icons.Rounded.SwapHoriz,
        "reb_spacing" to Icons.Rounded.LinearScale,

        // Engineering Management & QC (7)
        "mgmt_cube_strength" to Icons.Rounded.CheckBox,
        "mgmt_wc_ratio" to Icons.Rounded.WaterDrop,
        "mgmt_formwork_area" to Icons.Rounded.Carpenter,
        "mgmt_activity_duration" to Icons.Rounded.Schedule,
        "mgmt_cpm_float" to Icons.Rounded.Timeline,
        "mgmt_evm" to Icons.Rounded.Assessment,
        "mgmt_ipc_billing" to Icons.Rounded.ReceiptLong,

        // Remote bonus formulas
        "remote_brick_sand_quick" to Icons.Rounded.Layers,
        "remote_steel_cost" to Icons.Rounded.AttachMoney
    )

    fun iconFor(formula: FormulaDefinition, trade: TradeCategory?): ImageVector {
        return byFormulaId[formula.id] ?: fallbackByTitle(formula.title) ?: trade?.icon ?: Icons.Rounded.Calculate
    }

    private fun fallbackByTitle(title: String): ImageVector? = when {
        title.contains("تكلفة") || title.contains("سعر") || title.contains("مستخلص") -> Icons.Rounded.AttachMoney
        title.contains("تحويل") || title.contains("استبدال") -> Icons.Rounded.SwapHoriz
        title.contains("وزن") -> Icons.Rounded.Scale
        title.contains("نسبة") -> Icons.Rounded.Percent
        title.contains("مساحة") -> Icons.Rounded.SquareFoot
        title.contains("خزان") || title.contains("ماء") || title.contains("مياه") -> Icons.Rounded.WaterDrop
        title.contains("خازوق") || title.contains("خوازيق") -> Icons.Rounded.Foundation
        else -> null
    }
}
