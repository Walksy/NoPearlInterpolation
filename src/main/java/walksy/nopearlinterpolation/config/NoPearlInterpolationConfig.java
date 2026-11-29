package walksy.nopearlinterpolation.config;

import main.walksy.lib.api.WalksyLibApi;
import main.walksy.lib.api.config.Config;
import main.walksy.lib.api.config.PathUtils;
import main.walksy.lib.api.config.option.AvailabilityMode;
import main.walksy.lib.api.config.option.Category;
import main.walksy.lib.api.config.option.OptionGroup;
import main.walksy.lib.api.config.option.Options;

public final class NoPearlInterpolationConfig implements WalksyLibApi {
    public static boolean modEnabled = true;
    public static boolean interpolateNameTag = false;
    public static boolean interpolateHitbox = true;
    public static boolean ghostEnabled = false;
    public static int ghostOpacity = 50;

    @Override
    public Config define() {
        return Config.builder()
            .path(PathUtils.ofConfigDir("nopearlinterpolation"))
            .category(Category.builder("General")
                .group(OptionGroup.builder("General")
                    .option(Options.ofBoolean("Mod Enabled", () -> modEnabled, true, value -> modEnabled = value)
                        .description("Draws players where their ender pearl landed instead of sliding there")
                        .build())
                    .option(Options.ofBoolean("Interpolate Name Tag", () -> interpolateNameTag, false, value -> interpolateNameTag = value)
                        .description("Lets the name tag slide like vanilla instead of staying above where the player really is")
                        .build())
                    .option(Options.ofBoolean("Interpolate Hitbox", () -> interpolateHitbox, true, value -> interpolateHitbox = value)
                        .description("Lets the drawn hitbox (F3 + B or a hitbox mod) slide behind like vanilla. Turning this off draws it where the player really is instead. This only changes what you see, not where the player can be hit")
                        .build())
                    .build())
                .group(OptionGroup.builder("Ghost")
                    .option(Options.ofBoolean("Ghost", () -> ghostEnabled, false, value -> ghostEnabled = value)
                        .description("Keeps the vanilla slide for the player's model, and shows a see through copy of them where they really are until they catch up")
                        .build())
                    .option(Options.ofNumber("Ghost Opacity", () -> ghostOpacity, 50, value -> ghostOpacity = value)
                        .range(0, 100, 1)
                        .description("Opacity of the ghost in percent")
                        .availability(() -> ghostEnabled, AvailabilityMode.HIDE)
                        .build())
                    .build())
                .build())
            .build();
    }
}
