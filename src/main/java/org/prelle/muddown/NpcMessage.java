package org.prelle.muddown;

import java.util.Map;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Represents an NPC container block (:::npc{...}) according to MUDdown specification §3.2.
 */
@Data
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class NpcMessage extends MuddownMessage {

    public static final String BLOCK_TYPE = "npc";

    private String id;
    private String name;
    private String disposition;
    private Integer hp;
    private Integer maxHp;

    public NpcMessage(Map<String, Object> attributes, String payload) {
        super(BLOCK_TYPE);
        setAttributes(attributes);
        setPayload(payload);
        if (attributes != null) {
            this.id = getStringAttribute("id");
            this.name = getStringAttribute("name");
            this.disposition = getStringAttribute("disposition");
            this.hp = getIntegerAttribute("hp");
            this.maxHp = attributes.containsKey("max-hp") ? getIntegerAttribute("max-hp") : getIntegerAttribute("maxHp");
        }
    }
}
