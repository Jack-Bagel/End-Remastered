package com.teamremastered.endrem.config;

import com.nerjal.jsonlight.mapper.annotations.JsonDocumentation;
import com.nerjal.jsonlight.mapper.annotations.JsonRequired;
import com.teamremastered.endrem.Constants;
import com.teamremastered.endrem.config.ConfigUtil.AcceptCapitalizedName;
import com.teamremastered.endrem.config.ConfigUtil.NoFailLog;

@JsonDocumentation(Constants.MOD_NAME+ " configuration file")
public class EndRemConfig {
    @JsonDocumentation(value = {
            "Allows using the vanilla Eyes of Ender in the end portal frames.",
            "Default: false"
    }, format = JsonDocumentation.Format.BLOCK)
    @JsonRequired
    @AcceptCapitalizedName
    @NoFailLog
    public boolean use_eye_of_ender;

    @JsonDocumentation(value = {
            "Allows throwing the vanilla Eyes of Ender in order to locate the Stronghold.",
            "Default: false"
    }, format = JsonDocumentation.Format.BLOCK)
    @JsonRequired
    @AcceptCapitalizedName
    @NoFailLog
    public boolean throw_eye_of_ender;

    @JsonDocumentation(value = {
            "Whether end portal frames should have the chance to generate with an Eye of Ender.",
            "Caution, this may not function with some stronghold overhaul mods or modpacks.",
            "Default: false"
    }, format = JsonDocumentation.Format.BLOCK)
    @JsonRequired
    @AcceptCapitalizedName
    @NoFailLog
    public boolean frame_has_random_eye;

    @JsonDocumentation(value = {
            "Whether to hide the modded eyes' descriptions.",
            "Default: false"
    }, format = JsonDocumentation.Format.BLOCK)
    @JsonRequired
    @AcceptCapitalizedName
    @NoFailLog
    public boolean hide_description;

    @JsonDocumentation(value = {
            "The chance for both modded eyes and vanilla Eyes of Ender to break when thrown, out of 100.",
            "Any value beyond 0-100 will be clamped back to the aforementioned range.",
            "Default: 10"
    }, format = JsonDocumentation.Format.BLOCK)
    @JsonRequired
    @ConfigUtil.IntRange(min = 0, max = 100, defaultValue = 10)
    @AcceptCapitalizedName
    @NoFailLog
    public int eye_break_probability = 10;
}
