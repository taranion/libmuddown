package org.prelle.muddown;

import java.util.Map;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Represents a Map container block (:::map{...}) according to MUDdown specification §3.7.
 */
@Data
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class MapMessage extends MuddownMessage {

    public static final String BLOCK_TYPE = "map";

    private String region;
    private String format;

    public MapMessage(Map<String, Object> attributes, String payload) {
        super(BLOCK_TYPE);
        setAttributes(attributes);
        setPayload(payload);
        if (attributes != null) {
            this.region = getStringAttribute("region");
            this.format = getStringAttribute("format");
        }
    }
}
