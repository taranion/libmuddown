package org.prelle.muddown;

import java.util.LinkedHashMap;
import java.util.Map;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Base class for all MUDdown messages / container blocks.
 */
@Data
@NoArgsConstructor
public abstract class MuddownMessage {

    /** The container block type identifier (e.g. "room", "npc", "system", "combat", etc.) */
    private String blockType;

    /** Raw parsed attributes from the container block header */
    private Map<String, Object> attributes = new LinkedHashMap<>();

    /** The inner Markdown payload (plain text) */
    private String payload = "";

    //-------------------------------------------------------------------
    public MuddownMessage(String blockType) {
        this.blockType = blockType;
    }

    //-------------------------------------------------------------------
    public Object getAttribute(String key) {
        return attributes != null ? attributes.get(key) : null;
    }

    //-------------------------------------------------------------------
    public String getStringAttribute(String key) {
        Object val = getAttribute(key);
        return val != null ? String.valueOf(val) : null;
    }

    //-------------------------------------------------------------------
    public Integer getIntegerAttribute(String key) {
        Object val = getAttribute(key);
        if (val instanceof Number) {
            return ((Number) val).intValue();
        } else if (val instanceof String) {
            try {
                return Integer.parseInt((String) val);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    //-------------------------------------------------------------------
    public Double getDoubleAttribute(String key) {
        Object val = getAttribute(key);
        if (val instanceof Number) {
            return ((Number) val).doubleValue();
        } else if (val instanceof String) {
            try {
                return Double.parseDouble((String) val);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    //-------------------------------------------------------------------
    public Boolean getBooleanAttribute(String key) {
        Object val = getAttribute(key);
        if (val instanceof Boolean) {
            return (Boolean) val;
        } else if (val instanceof String) {
            return Boolean.parseBoolean((String) val);
        }
        return null;
    }
}
