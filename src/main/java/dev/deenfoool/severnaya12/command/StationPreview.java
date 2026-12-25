package dev.deenfoool.severnaya12.command;

import dev.deenfoool.severnaya12.bde.BdeReader;
import dev.deenfoool.severnaya12.bde.BdeScene;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/** Temporary entity preview, not a production renderer. Does not change terrain blocks. */
public final class StationPreview {
    private static final String TAG = "severnaya12_preview";
    private static final String LEVEL = "/assets/severnaya12/levels/station.bdengine";
    private static final BdeReader READER = new BdeReader();
    private StationPreview() { }

    public static int inspect(ServerCommandSource source) {
        try {
            BdeScene data = scene();
            source.sendFeedback(() -> Text.literal("Severnaya-12: " + data.blocks().size() + " block displays, "
                    + data.headCount() + " painted heads, " + data.markerCount() + " markers, "
                    + data.labelCount() + " labels, " + data.textureCount() + " textures."), false);
            source.sendFeedback(() -> Text.literal("Preview shows BLOCK displays ONLY. Textured heads and collisions are not yet imported."), false);
            return 1;
        } catch (IOException | RuntimeException e) {
            source.sendError(Text.literal("BDE read failed: " + e.getMessage()));
            return 0;
        }
    }

    public static int load(ServerCommandSource source) {
        try {
            ServerWorld world = source.getWorld();
            BdeScene data = scene();
            BlockPos origin = BlockPos.ofFloored(source.getPosition()).up();
            int removed = clearAround(world, origin);
            int spawned = 0, skipped = 0;
            for (BdeScene.BlockPart part : data.blocks()) {
                double[] matrix = part.transform();
                double dx = matrix[3], dy = matrix[7], dz = matrix[11];
                if (!Double.isFinite(dx) || !Double.isFinite(dy) || !Double.isFinite(dz)
                    || Math.abs(dx) > 128 || Math.abs(dy) > 128 || Math.abs(dz) > 128) {
                    skipped++;
                    continue;
                }
                DisplayEntity.BlockDisplayEntity entity = EntityType.BLOCK_DISPLAY.create(world);
                if (entity == null) { skipped++; continue; }
                NbtCompound nbt = new NbtCompound();
                NbtCompound blockState = new NbtCompound();
                String name = part.blockName();
                blockState.putString("Name", name.contains(":") ? name : "minecraft:" + name);
                nbt.put("block_state", blockState);
                nbt.put("transformation", localTransform(matrix));
                nbt.putFloat("width", 4.0f);
                nbt.putFloat("height", 4.0f);
                nbt.putFloat("view_range", 2.0f);
                entity.readNbt(nbt);
                entity.refreshPositionAndAngles(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz, 0, 0);
                entity.addCommandTag(TAG);
                if (world.spawnEntity(entity)) spawned++;
                else skipped++;
            }
            int added = spawned, rejected = skipped;
            source.sendFeedback(() -> Text.literal("Station preview: spawned " + added + " block displays at " + origin
                    + "; skipped " + rejected + "; cleared " + removed + " previous elements."), true);
            source.sendFeedback(() -> Text.literal(data.headCount()
                    + " painted head elements remain invisible until the client renderer is implemented."), false);
            return spawned;
        } catch (IOException | RuntimeException e) {
            source.sendError(Text.literal("BDE preview failed: " + e.getMessage()));
            return 0;
        }
    }

    public static int clear(ServerCommandSource source) {
        int removed = clearAround(source.getWorld(), BlockPos.ofFloored(source.getPosition()));
        source.sendFeedback(() -> Text.literal("Removed " + removed + " preview entities nearby."), true);
        return removed;
    }

    private static int clearAround(ServerWorld world, BlockPos center) {
        List<DisplayEntity.BlockDisplayEntity> entities = world.getEntitiesByClass(
                DisplayEntity.BlockDisplayEntity.class, new Box(center).expand(192),
                entity -> entity.getCommandTags().contains(TAG));
        for (DisplayEntity.BlockDisplayEntity entity : entities) entity.discard();
        return entities.size();
    }

    private static NbtList localTransform(double[] transform) {
        NbtList list = new NbtList();
        for (int i = 0; i < 16; i++) {
            float n = (float) transform[i];
            if (i == 3 || i == 7 || i == 11) n = 0f;
            list.add(NbtFloat.of(n));
        }
        return list;
    }

    private static BdeScene scene() throws IOException {
        try (InputStream input = StationPreview.class.getResourceAsStream(LEVEL)) {
            if (input == null) throw new IOException("Bundled station.bdengine missing");
            return READER.read(input);
        }
    }
}
