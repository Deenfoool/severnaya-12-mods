package dev.deenfoool.severnaya12.bde;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.GZIPInputStream;

/** BDEngine PRJ2 + gzip decoder. No Minecraft renderer or server dependencies. */
public final class BdeReader {
    private static final int MAX_BYTES = 32 * 1024 * 1024;
    private static final int MAX_NODES = 100_000;
    private static final double[] IDENTITY = {1,0,0,0, 0,1,0,0, 0,0,1,0, 0,0,0,1};

    public BdeScene read(InputStream source) throws IOException {
        byte[] compressed = source.readNBytes(MAX_BYTES + 1);
        if (compressed.length > MAX_BYTES) throw new IOException("Compressed scene too large");
        byte[] data;
        if (compressed.length >= 2 && (compressed[0] & 255) == 31 && (compressed[1] & 255) == 139) {
            try (GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(compressed))) {
                data = gzip.readNBytes(MAX_BYTES + 1);
            }
        } else data = compressed;
        if (data.length > MAX_BYTES) throw new IOException("Decompressed scene too large");
        final int offset, length;
        if (data.length >= 4 && data[0] == 'P' && data[1] == 'R' && data[2] == 'J' && data[3] == '2') {
            if (data.length < 25) throw new IOException("Truncated PRJ2 header");
            int count = ByteBuffer.wrap(data, 21, 4).order(ByteOrder.LITTLE_ENDIAN).getInt();
            if (count < 1 || count > data.length - 25) throw new IOException("Invalid PRJ2 scene length");
            offset = 25;
            length = count;
        } else {
            offset = 0;
            length = data.length;
        }
        JsonElement parsed;
        try {
            parsed = JsonParser.parseString(new String(data, offset, length, StandardCharsets.UTF_8));
        } catch (RuntimeException ex) {
            throw new IOException("Invalid BDE JSON", ex);
        }
        if (parsed.isJsonArray()) {
            JsonArray roots = parsed.getAsJsonArray();
            if (roots.size() == 0) throw new IOException("Empty BDE root list");
            parsed = roots.get(0);
        }
        if (!parsed.isJsonObject()) throw new IOException("BDE root is not an object");
        JsonObject root = parsed.getAsJsonObject();
        State result = new State();
        walk(root, IDENTITY, "", result, 0);
        return new BdeScene(string(root, "name", "BDEngine level"), List.copyOf(result.parts),
                result.heads, result.markers, result.labels, array(obj(root,"refs"), "paintTextures").size());
    }

    private static void walk(JsonObject node, double[] parent, String layer, State result, int depth)
            throws IOException {
        if (depth > 256 || ++result.visited > MAX_NODES) throw new IOException("Scene hierarchy limit exceeded");
        double[] world = multiply(parent, readMatrix(node));
        if (flag(node, "isCollection")) {
            String nextLayer = depth == 1 ? string(node, "name", layer) : layer;
            for (JsonElement element : array(node, "children"))
                if (element.isJsonObject()) walk(element.getAsJsonObject(), world, nextLayer, result, depth + 1);
        } else if (flag(node, "isBlockDisplay")) {
            String block = string(obj(node, "defaultBlockState"), "name", "minecraft:stone");
            result.parts.add(new BdeScene.BlockPart(string(node, "uuid", "block-" + result.parts.size()),
                    block, layer, world));
        } else if (flag(node, "isItemDisplay")) result.heads++;
        else if (flag(node, "isMarker")) result.markers++;
        else if (flag(node, "isTextDisplay")) result.labels++;
    }

    private static double[] readMatrix(JsonObject node) throws IOException {
        JsonArray values = array(node, "transforms");
        if (values.size() != 16) values = array(node, "defaultTransform");
        if (values.size() != 16) return IDENTITY;
        double[] matrix = new double[16];
        try {
            for (int i = 0; i < 16; i++) {
                matrix[i] = values.get(i).getAsDouble();
                if (!Double.isFinite(matrix[i])) throw new IOException("Nonfinite transform");
            }
        } catch (RuntimeException e) { throw new IOException("Malformed transform", e); }
        return matrix;
    }

    private static double[] multiply(double[] a, double[] b) {
        double[] out = new double[16];
        for (int row = 0; row < 4; row++)
            for (int col = 0; col < 4; col++)
                for (int k = 0; k < 4; k++)
                    out[row * 4 + col] += a[row * 4 + k] * b[k * 4 + col];
        return out;
    }

    private static JsonObject obj(JsonObject parent, String key) {
        JsonElement v = parent == null ? null : parent.get(key);
        return v != null && v.isJsonObject() ? v.getAsJsonObject() : new JsonObject();
    }
    private static JsonArray array(JsonObject parent, String key) {
        JsonElement v = parent == null ? null : parent.get(key);
        return v != null && v.isJsonArray() ? v.getAsJsonArray() : new JsonArray();
    }
    private static boolean flag(JsonObject node, String key) {
        JsonElement v = node.get(key);
        return v != null && v.isJsonPrimitive() && v.getAsBoolean();
    }
    private static String string(JsonObject node, String key, String fallback) {
        JsonElement v = node.get(key);
        return v != null && v.isJsonPrimitive() ? v.getAsString() : fallback;
    }
    private static final class State {
        int visited, heads, markers, labels;
        final List<BdeScene.BlockPart> parts = new ArrayList<>();
    }
}
