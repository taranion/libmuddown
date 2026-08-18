package org.prelle.muddown;

import java.util.Map;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Represents a Player container block (:::player{...}) according to MUDdown specification §7.3.
 */
@Data
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class PlayerMessage extends MuddownMessage {

    public static final String BLOCK_TYPE = "player";

    private String id;
    private Integer hp;
    private Integer maxHp;
    private String playerClass;
    private Integer level;

    public PlayerMessage(Map<String, Object> attributes, String payload) {
        super(BLOCK_TYPE);
        setAttributes(attributes);
        setPayload(payload);
        if (attributes != null) {
            this.id = getStringAttribute("id");
            this.hp = getIntegerAttribute("hp");
            this.maxHp = attributes.containsKey("max-hp") ? getIntegerAttribute("max-hp") : getIntegerAttribute("maxHp");
            this.playerClass = attributes.containsKey("class") ? getStringAttribute("class") : getStringAttribute("playerClass");
            this.level = getIntegerAttribute("level");
        }
    }
}
