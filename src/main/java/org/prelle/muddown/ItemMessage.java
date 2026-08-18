package org.prelle.muddown;

import java.util.Map;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Represents an Item container block (:::item{...}) according to MUDdown specification §3.3.
 */
@Data
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class ItemMessage extends MuddownMessage {

    public static final String BLOCK_TYPE = "item";

    private String id;
    private String name;
    private Double weight;
    private String rarity;

    public ItemMessage(Map<String, Object> attributes, String payload) {
        super(BLOCK_TYPE);
        setAttributes(attributes);
        setPayload(payload);
        if (attributes != null) {
            this.id = getStringAttribute("id");
            this.name = getStringAttribute("name");
            this.weight = getDoubleAttribute("weight");
            this.rarity = getStringAttribute("rarity");
        }
    }
}
