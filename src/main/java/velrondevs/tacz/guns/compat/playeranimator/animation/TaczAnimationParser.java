package velrondevs.tacz.guns.compat.playeranimator.animation;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.zigythebird.playeranimcore.easing.EasingType;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Reads gunpack {@code *.player_animation.json} files (Bedrock animation or Emotecraft layout)
 * exactly the way playerAnimator did, so third party gunpacks keep their poses.
 */
final class TaczAnimationParser {
    private static final String[] EMOTE_KEYS = {"x", "y", "z", "pitch", "yaw", "roll", "scaleX", "scaleY", "scaleZ"};

    private TaczAnimationParser() {
    }

    static List<TaczAnimation> parse(InputStream stream) throws IOException {
        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            if (root.has("animations")) {
                List<TaczAnimation> output = new ArrayList<>();
                for (var entry : root.getAsJsonObject("animations").entrySet()) {
                    output.add(readBedrock(entry.getKey(), entry.getValue().getAsJsonObject()));
                }
                return output;
            }
            if (root.has("emote")) {
                return List.of(readEmote(root));
            }
            throw new JsonParseException("Unknown player animation format");
        } catch (IllegalStateException | NumberFormatException | UnsupportedOperationException |
                 IndexOutOfBoundsException | NullPointerException | ClassCastException e) {
            throw new JsonParseException(e);
        }
    }

    private static TaczAnimation readBedrock(String name, JsonObject node) {
        int endTick;
        int stopTick = 0;
        int returnTick = 0;
        boolean looped = false;
        if (node.has("animation_length")) {
            endTick = (int) Math.ceil(node.get("animation_length").getAsFloat() * 20);
            if (node.has("loop")) {
                var loop = node.get("loop").getAsJsonPrimitive();
                looped = loop.isBoolean() && loop.getAsBoolean();
                if (!looped && loop.isString() && loop.getAsString().equals("hold_on_last_frame")) {
                    looped = true;
                    returnTick = endTick;
                } else {
                    endTick -= 1;
                }
            }
        } else if (node.has("loop") && node.get("loop").getAsBoolean()) {
            endTick = 1;
            stopTick = 1;
            looped = true;
        } else {
            throw new JsonParseException("Animation without length must loop: " + name);
        }

        Map<String, List<TaczAnimation.Key>[]> parts = new HashMap<>();
        for (var bone : node.getAsJsonObject("bones").entrySet()) {
            // Bend channels need bendy-lib, which the player animation library does not render
            if (bone.getKey().endsWith("_bend")) {
                continue;
            }
            String part = toCamelCase(bone.getKey());
            JsonObject channels = bone.getValue().getAsJsonObject();
            readChannel(parts, part, channels.get("rotation"), TaczAnimation.PITCH);
            readChannel(parts, part, channels.get("position"), TaczAnimation.X);
            readChannel(parts, part, channels.get("scale"), TaczAnimation.SCALE_X);
        }
        return new TaczAnimation(name.toLowerCase(Locale.ENGLISH), 0, endTick, stopTick, looped, returnTick, false, parts);
    }

    private static void readChannel(Map<String, List<TaczAnimation.Key>[]> parts, String part,
                                    JsonElement channel, int first) {
        if (channel == null) {
            return;
        }
        if (channel.isJsonArray()) {
            addVector(parts, part, first, 0, channel.getAsJsonArray(), EasingType.LINEAR, null);
            return;
        }
        for (var entry : channel.getAsJsonObject().entrySet()) {
            if (entry.getKey().equals("vector")) {
                addVector(parts, part, first, 0, entry.getValue().getAsJsonArray(), EasingType.LINEAR, null);
                continue;
            }
            if (entry.getKey().equals("easing")) {
                continue;
            }
            int tick = (int) (Float.parseFloat(entry.getKey()) * 20);
            JsonElement value = entry.getValue();
            if (value.isJsonArray()) {
                EasingType easing = first == TaczAnimation.PITCH ? EasingType.CONSTANT : EasingType.LINEAR;
                addVector(parts, part, first, tick, value.getAsJsonArray(), easing, null);
                continue;
            }
            JsonObject frame = value.getAsJsonObject();
            EasingType easing = EasingType.LINEAR;
            if (frame.has("lerp_mode")) {
                easing = easing(frame.get("lerp_mode").getAsString());
            }
            if (frame.has("easing")) {
                easing = easing(frame.get("easing").getAsString());
            }
            Float arg = frame.has("easingArgs") ? frame.getAsJsonArray("easingArgs").get(0).getAsFloat() : null;
            if (frame.has("pre")) {
                addVector(parts, part, first, tick, vector(frame.get("pre")), easing, arg);
            }
            if (frame.has("vector")) {
                addVector(parts, part, first, tick, frame.getAsJsonArray("vector"), easing, arg);
            }
            if (frame.has("post")) {
                addVector(parts, part, first, tick, vector(frame.get("post")), easing, arg);
            }
        }
    }

    private static JsonArray vector(JsonElement element) {
        return element.isJsonArray() ? element.getAsJsonArray() : element.getAsJsonObject().getAsJsonArray("vector");
    }

    private static void addVector(Map<String, List<TaczAnimation.Key>[]> parts, String part, int first, int tick,
                                  JsonArray vector, EasingType easing, Float arg) {
        boolean body = part.equals("body");
        for (int i = 0; i < 3; i++) {
            float value = vector.get(i).getAsFloat();
            int channel = first + i;
            if (first == TaczAnimation.X) {
                if (body) {
                    value /= 16f;
                    if (i == 0) value = -value;
                } else if (i == 1) {
                    value = -value;
                }
                value += defaultValue(part, channel);
            } else if (first == TaczAnimation.PITCH) {
                if (body && i != 2) value = -value;
                value *= (float) (Math.PI / 180);
            }
            addKey(parts, part, channel, new TaczAnimation.Key(tick, value, easing, arg));
        }
    }

    private static TaczAnimation readEmote(JsonObject root) {
        int version = root.has("version") ? root.get("version").getAsInt() : 1;
        JsonObject emote = root.getAsJsonObject("emote");
        int beginTick = emote.has("beginTick") ? emote.get("beginTick").getAsInt() : 0;
        int endTick = emote.get("endTick").getAsInt();
        if (endTick <= 0) {
            throw new JsonParseException("endTick must be bigger than 0");
        }
        int stopTick = emote.has("stopTick") ? emote.get("stopTick").getAsInt() : 0;
        boolean looped = emote.has("isLoop") && emote.has("returnTick") && emote.get("isLoop").getAsBoolean();
        int returnTick = looped ? emote.get("returnTick").getAsInt() : 0;
        boolean degrees = !emote.has("degrees") || emote.get("degrees").getAsBoolean();
        boolean easingBefore = emote.has("easeBeforeKeyframe") && emote.get("easeBeforeKeyframe").getAsBoolean();

        Map<String, List<TaczAnimation.Key>[]> parts = new HashMap<>();
        for (JsonElement element : emote.getAsJsonArray("moves")) {
            JsonObject move = element.getAsJsonObject();
            int tick = move.get("tick").getAsInt();
            EasingType easing = easing(move.has("easing") ? move.get("easing").getAsString() : "linear");
            int turn = move.has("turn") ? move.get("turn").getAsInt() : 0;
            for (var entry : move.entrySet()) {
                if (!entry.getValue().isJsonObject()) {
                    continue;
                }
                String part = version < 3 && entry.getKey().equals("torso") ? "body" : entry.getKey();
                JsonObject values = entry.getValue().getAsJsonObject();
                for (int channel = 0; channel < TaczAnimation.CHANNELS; channel++) {
                    if (!values.has(EMOTE_KEYS[channel])) {
                        continue;
                    }
                    float value = values.get(EMOTE_KEYS[channel]).getAsFloat();
                    boolean angle = channel >= TaczAnimation.PITCH && channel <= TaczAnimation.ROLL;
                    if (angle && degrees) {
                        value *= (float) (Math.PI / 180);
                    }
                    addKey(parts, part, channel, new TaczAnimation.Key(tick, value, easing, null));
                    if (angle && turn != 0) {
                        addKey(parts, part, channel, new TaczAnimation.Key(tick, (float) (value + Math.PI * 2 * turn), easing, null));
                    }
                }
            }
        }

        JsonElement nameElement = root.get("name");
        if (nameElement.isJsonObject()) {
            JsonObject text = nameElement.getAsJsonObject();
            nameElement = text.has("text") ? text.get("text") : text.get("fallback");
        }
        String name = nameElement.getAsString().toLowerCase(Locale.ENGLISH);
        return new TaczAnimation(name, beginTick, endTick, stopTick, looped, returnTick, easingBefore, parts);
    }

    @SuppressWarnings("unchecked")
    private static void addKey(Map<String, List<TaczAnimation.Key>[]> parts, String part, int channel, TaczAnimation.Key key) {
        if (!Float.isFinite(key.value())) {
            throw new JsonParseException("Invalid keyframe value in " + part);
        }
        List<TaczAnimation.Key>[] channels = parts.computeIfAbsent(part, k -> new List[TaczAnimation.CHANNELS]);
        if (channels[channel] == null) {
            channels[channel] = new ArrayList<>();
        }
        List<TaczAnimation.Key> keys = channels[channel];
        int index = keys.size();
        while (index > 0 && keys.get(index - 1).tick() > key.tick()) {
            index--;
        }
        keys.add(index, key);
    }

    static float defaultValue(String part, int channel) {
        if (channel >= TaczAnimation.SCALE_X) {
            return 1;
        }
        if (channel > TaczAnimation.Z) {
            return 0;
        }
        return switch (part) {
            case "rightArm" -> channel == TaczAnimation.X ? -5 : channel == TaczAnimation.Y ? 2 : 0;
            case "leftArm" -> channel == TaczAnimation.X ? 5 : channel == TaczAnimation.Y ? 2 : 0;
            case "rightLeg" -> channel == TaczAnimation.X ? -1.9f : channel == TaczAnimation.Y ? 12 : 0.1f;
            case "leftLeg" -> channel == TaczAnimation.X ? 1.9f : channel == TaczAnimation.Y ? 12 : 0.1f;
            default -> 0;
        };
    }

    private static EasingType easing(String name) {
        String key = name.toLowerCase(Locale.ROOT);
        if (key.startsWith("ease")) {
            key = key.substring(4);
        }
        return switch (key) {
            case "linear" -> EasingType.LINEAR;
            case "constant" -> EasingType.CONSTANT;
            // playerAnimator played TaCZ's Bedrock catmullrom as an in-out sine
            case "catmullrom" -> EasingType.EASE_IN_OUT_SINE;
            default -> EasingType.fromString("ease" + key);
        };
    }

    private static String toCamelCase(String name) {
        StringBuilder result = new StringBuilder();
        boolean upper = false;
        for (char c : name.toCharArray()) {
            if (c == '_') {
                upper = true;
            } else {
                result.append(upper ? Character.toUpperCase(c) : c);
                upper = false;
            }
        }
        return result.toString();
    }
}
