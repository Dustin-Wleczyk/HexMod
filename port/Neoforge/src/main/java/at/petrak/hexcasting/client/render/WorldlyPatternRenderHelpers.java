package at.petrak.hexcasting.client.render;

/** Original shared pattern settings; world entity/block adapters are restored with their owners. */
public final class WorldlyPatternRenderHelpers {
    public static final PatternSettings SCROLL_SETTINGS = new PatternSettings("scroll",
            PatternSettings.PositionSettings.paddedSquare(2.0/16),
            PatternSettings.StrokeSettings.fromStroke(0.8/16),
            PatternSettings.ZappySettings.STATIC
    );

    public static final PatternSettings READABLE_SCROLL_SETTINGS = new PatternSettings("scroll_readable",
            PatternSettings.PositionSettings.paddedSquare(2.0/16),
            PatternSettings.StrokeSettings.fromStroke(0.8/16),
            PatternSettings.ZappySettings.READABLE
    );

    public static final PatternSettings WORLDLY_SETTINGS = new PatternSettings("worldly",
            PatternSettings.PositionSettings.paddedSquare(2.0/16),
            PatternSettings.StrokeSettings.fromStroke(0.8/16),
            PatternSettings.ZappySettings.STATIC
    );

    public static final PatternSettings WORLDLY_SETTINGS_WOBBLY = new PatternSettings("wobbly_world",
            PatternSettings.PositionSettings.paddedSquare(2.0/16),
            PatternSettings.StrokeSettings.fromStroke(0.8/16),
            PatternSettings.ZappySettings.WOBBLY
    );

}
