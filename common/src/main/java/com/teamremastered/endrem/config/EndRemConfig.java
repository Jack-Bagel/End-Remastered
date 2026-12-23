package com.teamremastered.endrem.config;

import com.nerjal.jsonlight.mapper.annotations.JsonDocumentation;
import com.nerjal.jsonlight.mapper.annotations.JsonNode;
import com.teamremastered.endrem.Constants;

@JsonDocumentation(Constants.MOD_NAME+ " configuration file")
public class EndRemConfig {
    @JsonDocumentation(value = {
            "Allows using the vanilla Eyes of Ender in the end portal frames.",
            "Default: false"
    }, format = JsonDocumentation.Format.BLOCK)
    @JsonNode("use_eye_of_ender")
    @ConfigUtil.AcceptCapitalizedName
    public boolean useVanillaEye;

    @JsonDocumentation(value = {
            "Allows throwing the vanilla Eyes of Ender in order to locate the Stronghold.",
            "Default: false"
    }, format = JsonDocumentation.Format.BLOCK)
    @JsonNode("throw_eye_of_ender")
    @ConfigUtil.AcceptCapitalizedName
    public boolean throwVanillaEye;

    @JsonDocumentation(value = {
            "Whether end portal frames should have the chance to generate with an Eye of Ender.",
            "Caution, this may not function with some stronghold overhaul mods or modpacks.",
            "Default: false"
    }, format = JsonDocumentation.Format.BLOCK)
    @JsonNode("frame_has_random_eye")
    @ConfigUtil.AcceptCapitalizedName
    public boolean frameGenerateEye;

    @JsonDocumentation(value = {
            "Whether to hide the modded eyes' descriptions.",
            "Default: false"
    }, format = JsonDocumentation.Format.BLOCK)
    @JsonNode("hide_description")
    @ConfigUtil.AcceptCapitalizedName
    public boolean hideDescription;

    @JsonDocumentation(value = {
            "The chance for both modded eyes and vanilla Eyes of Ender to break when thrown, out of 100.",
            "Any value beyond 0-100 will be clamped back to the aforementioned range.",
            "Default: 10"
    }, format = JsonDocumentation.Format.BLOCK)
    @JsonNode("eye_break_probability")
    @ConfigUtil.IntRange(min = 0, max = 100, defaultValue = 10)
    @ConfigUtil.AcceptCapitalizedName
    public int eyeBreakChance = 10;
}
