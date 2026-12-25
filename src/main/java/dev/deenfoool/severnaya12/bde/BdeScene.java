package dev.deenfoool.severnaya12.bde;

import java.util.List;

/** Parsed scene data, independent of Minecraft rendering. */
public record BdeScene(String name, List<BlockPart> blocks, int headCount, int markerCount,
                       int labelCount, int textureCount) {
    public record BlockPart(String id, String blockName, String layer, double[] transform) { }
}
