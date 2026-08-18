package org.prelle.muddown;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parser for MUDdown container blocks and messages according to https://muddown.com/spec/
 */
public class MuddownParser {

    private static final Pattern OPENING_FENCE_PATTERN = Pattern.compile(
            "^:::([a-zA-Z0-9_\\-]+)(?:\\{([^}]*)\\})?[ \\t]*(?:\\r?\\n|$)"
    );

    private static final Pattern FRONTMATTER_PATTERN = Pattern.compile(
            "^---[\\r?\\n]+([\\s\\S]*?)[\\r?\\n]+---[\\r?\\n]+"
    );

    private static final Pattern CLOSING_FENCE_PATTERN = Pattern.compile(
            "(?:\\r?\\n|^):::[ \\t]*$"
    );

    //-------------------------------------------------------------------
    /**
     * Parses a MUDdown string into a corresponding MuddownMessage instance.
     *
     * @param muddownText raw MUDdown text
     * @return a subclass of MuddownMessage (e.g. RoomMessage, SystemMessage, etc.) or null if input is null
     */
    public static MuddownMessage parse(String muddownText) {
        if (muddownText == null) {
            return null;
        }

        String content = muddownText;

        // Strip optional YAML frontmatter if present
        Matcher frontmatterMatcher = FRONTMATTER_PATTERN.matcher(content);
        if (frontmatterMatcher.find()) {
            content = content.substring(frontmatterMatcher.end());
        }

        String trimmedContent = content.stripLeading();

        if (!trimmedContent.startsWith(":::")) {
            // Freeform / narrative text without container block
            return new NarrativeMessage(muddownText);
        }

        Matcher fenceMatcher = OPENING_FENCE_PATTERN.matcher(trimmedContent);
        if (!fenceMatcher.find()) {
            return new NarrativeMessage(muddownText);
        }

        String blockType = fenceMatcher.group(1);
        String rawAttributes = fenceMatcher.group(2);
        Map<String, Object> attributes = parseAttributes(rawAttributes);

        // Extract the payload after the opening fence line
        String rest = trimmedContent.substring(fenceMatcher.end());

        // Strip trailing closing fence :::
        Matcher closingMatcher = CLOSING_FENCE_PATTERN.matcher(rest);
        String payload;
        if (closingMatcher.find()) {
            payload = rest.substring(0, closingMatcher.start());
        } else {
            payload = rest;
        }

        return createMessage(blockType, attributes, payload);
    }

    //-------------------------------------------------------------------
    /**
     * Parses the muddown text inside a MessageEnvelope.
     */
    public static MuddownMessage parse(MessageEnvelope envelope) {
        if (envelope == null || envelope.getMuddown() == null) {
            return null;
        }
        return parse(envelope.getMuddown());
    }

    //-------------------------------------------------------------------
    /**
     * Parses a MUDdown string and casts the result to the expected class.
     */
    @SuppressWarnings("unchecked")
    public static <T extends MuddownMessage> T parse(String muddownText, Class<T> clazz) {
        MuddownMessage msg = parse(muddownText);
        if (msg == null) {
            return null;
        }
        if (clazz.isInstance(msg)) {
            return (T) msg;
        }
        throw new ClassCastException("Parsed message of type " + msg.getClass().getSimpleName() + " cannot be cast to " + clazz.getSimpleName());
    }

    //-------------------------------------------------------------------
    public static RoomMessage parseRoom(String text) {
        return parse(text, RoomMessage.class);
    }

    public static NpcMessage parseNpc(String text) {
        return parse(text, NpcMessage.class);
    }

    public static ItemMessage parseItem(String text) {
        return parse(text, ItemMessage.class);
    }

    public static CombatMessage parseCombat(String text) {
        return parse(text, CombatMessage.class);
    }

    public static DialogueMessage parseDialogue(String text) {
        return parse(text, DialogueMessage.class);
    }

    public static SystemMessage parseSystem(String text) {
        return parse(text, SystemMessage.class);
    }

    public static MapMessage parseMap(String text) {
        return parse(text, MapMessage.class);
    }

    public static PlayerMessage parsePlayer(String text) {
        return parse(text, PlayerMessage.class);
    }

    public static NarrativeMessage parseNarrative(String text) {
        return parse(text, NarrativeMessage.class);
    }

    //-------------------------------------------------------------------
    /**
     * Parses an attribute string inside container brackets, e.g.
     * id="iron-gate" region="northkeep" lighting="dim" visited=true hp=30 max-hp=30
     */
    public static Map<String, Object> parseAttributes(String attrStr) {
        Map<String, Object> attributes = new LinkedHashMap<>();
        if (attrStr == null || attrStr.isBlank()) {
            return attributes;
        }

        int len = attrStr.length();
        int i = 0;
        while (i < len) {
            // Skip whitespace and commas
            while (i < len && (Character.isWhitespace(attrStr.charAt(i)) || attrStr.charAt(i) == ',')) {
                i++;
            }
            if (i >= len) break;

            // Read attribute key
            int keyStart = i;
            while (i < len && attrStr.charAt(i) != '=' && !Character.isWhitespace(attrStr.charAt(i)) && attrStr.charAt(i) != ',') {
                i++;
            }
            String key = attrStr.substring(keyStart, i).trim();
            if (key.isEmpty()) {
                i++;
                continue;
            }

            // Skip whitespace before '='
            while (i < len && Character.isWhitespace(attrStr.charAt(i))) {
                i++;
            }

            if (i < len && attrStr.charAt(i) == '=') {
                i++; // skip '='
                // Skip whitespace after '='
                while (i < len && Character.isWhitespace(attrStr.charAt(i))) {
                    i++;
                }
                if (i >= len) {
                    attributes.put(key, "");
                    break;
                }

                char firstChar = attrStr.charAt(i);
                if (firstChar == '"' || firstChar == '\'') {
                    // Quoted string
                    char quote = firstChar;
                    i++; // skip opening quote
                    StringBuilder valBuilder = new StringBuilder();
                    boolean escaped = false;
                    while (i < len) {
                        char c = attrStr.charAt(i);
                        if (escaped) {
                            valBuilder.append(c);
                            escaped = false;
                        } else if (c == '\\') {
                            escaped = true;
                        } else if (c == quote) {
                            i++; // skip closing quote
                            break;
                        } else {
                            valBuilder.append(c);
                        }
                        i++;
                    }
                    attributes.put(key, valBuilder.toString());
                } else {
                    // Unquoted value
                    int valStart = i;
                    while (i < len && !Character.isWhitespace(attrStr.charAt(i)) && attrStr.charAt(i) != ',') {
                        i++;
                    }
                    String rawVal = attrStr.substring(valStart, i).trim();
                    attributes.put(key, parsePrimitive(rawVal));
                }
            } else {
                // Flag attribute without value: e.g. "visited"
                attributes.put(key, Boolean.TRUE);
            }
        }
        return attributes;
    }

    //-------------------------------------------------------------------
    private static Object parsePrimitive(String s) {
        if ("true".equalsIgnoreCase(s)) return Boolean.TRUE;
        if ("false".equalsIgnoreCase(s)) return Boolean.FALSE;
        try {
            if (s.contains(".")) {
                return Double.parseDouble(s);
            }
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return s;
        }
    }

    //-------------------------------------------------------------------
    private static MuddownMessage createMessage(String blockType, Map<String, Object> attributes, String payload) {
        if (blockType == null) {
            return new GenericMuddownMessage("unknown", attributes, payload);
        }

        switch (blockType.toLowerCase()) {
            case RoomMessage.BLOCK_TYPE:
                return new RoomMessage(attributes, payload);
            case NpcMessage.BLOCK_TYPE:
                return new NpcMessage(attributes, payload);
            case ItemMessage.BLOCK_TYPE:
                return new ItemMessage(attributes, payload);
            case CombatMessage.BLOCK_TYPE:
                return new CombatMessage(attributes, payload);
            case DialogueMessage.BLOCK_TYPE:
                return new DialogueMessage(attributes, payload);
            case SystemMessage.BLOCK_TYPE:
                return new SystemMessage(attributes, payload);
            case MapMessage.BLOCK_TYPE:
                return new MapMessage(attributes, payload);
            case PlayerMessage.BLOCK_TYPE:
                return new PlayerMessage(attributes, payload);
            case NarrativeMessage.BLOCK_TYPE:
                return new NarrativeMessage(attributes, payload);
            default:
                return new GenericMuddownMessage(blockType, attributes, payload);
        }
    }
}
