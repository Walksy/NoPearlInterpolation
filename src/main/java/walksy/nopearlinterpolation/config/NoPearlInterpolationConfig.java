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
    public static boolean interpolateHitbox = false;
    public static boolean ghostEnabled = false;
    public static int ghostOpacity = 50;

    @Override
    public Config define() {
        return Config.builder()
            .path(PathUtils.ofConfigDir("nopearlinterpolation"))
            .category(Category.builder("General")
                .group(OptionGroup.builder("General")
                    .option(Options.ofBoolean("Mod Enabled", () -> modEnabled, true, value -> modEnabled = value)
                        .build())
                    .option(Options.ofBoolean("Interpolate Name Tag", () -> interpolateNameTag, false, value -> interpolateNameTag = value)
                        .build())
                    .option(Options.ofBoolean("Interpolate Hitbox", () -> interpolateHitbox, false, value -> interpolateHitbox = value)
                        .build())
                    .build())
                .group(OptionGroup.builder("Ghost")
                    .option(Options.ofBoolean("Ghost", () -> ghostEnabled, false, value -> ghostEnabled = value)
                        .description("Keeps the vanilla slide for the player's model, and shows a see through copy of them where they really are until they catch up")
                        .build())
                    .option(Options.ofNumber("Ghost Opacity", () -> ghostOpacity, 50, value -> ghostOpacity = value)
                        .range(0, 100, 1)
                        .availability(() -> ghostEnabled, AvailabilityMode.HIDE)
                        .build())
                    .build())
                .build())
            .build();
    }
}
