package org.prelle.muddown;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Represents a Room container block (:::room{...}) according to MUDdown specification §3.1.
 */
@Data
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class RoomMessage extends MuddownMessage {

    public static final String BLOCK_TYPE = "room";

    /** Room unique identifier (Required attribute) */
    private String id;

    /** Region identifier (Optional) */
    private String region;

    /** Lighting condition (Optional, e.g. "dim", "dark", "bright") */
    private String lighting;

    /** Visited status (Optional boolean) */
    private Boolean visited;

    /** Terrain type (Optional, e.g. "forest", "dungeon") */
    private String terrain;

    /** Categorization tags (Optional) */
    private List<String> tags = new ArrayList<>();

    public RoomMessage(Map<String, Object> attributes, String payload) {
        super(BLOCK_TYPE);
        setAttributes(attributes);
        setPayload(payload);
        if (attributes != null) {
            this.id = getStringAttribute("id");
            this.region = getStringAttribute("region");
            this.lighting = getStringAttribute("lighting");
            this.visited = getBooleanAttribute("visited");
            this.terrain = getStringAttribute("terrain");
            Object tagsObj = attributes.get("tags");
            if (tagsObj instanceof List) {
                for (Object item : (List<?>) tagsObj) {
                    if (item != null) this.tags.add(item.toString());
                }
            } else if (tagsObj instanceof String) {
                String str = (String) tagsObj;
                if (!str.isBlank()) {
                    String[] split = str.split("[,\\s]+");
                    this.tags.addAll(Arrays.asList(split));
                }
            }
        }
    }
}
