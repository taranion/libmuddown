package org.prelle.muddown;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Represents a Combat container block (:::combat{...}) according to MUDdown specification §3.4.
 */
@Data
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class CombatMessage extends MuddownMessage {

    public static final String BLOCK_TYPE = "combat";

    private Integer round;
    private String initiative;
    private List<String> initiativeList = new ArrayList<>();

    public CombatMessage(Map<String, Object> attributes, String payload) {
        super(BLOCK_TYPE);
        setAttributes(attributes);
        setPayload(payload);
        if (attributes != null) {
            this.round = getIntegerAttribute("round");
            this.initiative = getStringAttribute("initiative");
            if (this.initiative != null && !this.initiative.isBlank()) {
                String[] parts = this.initiative.split(",");
                for (String part : parts) {
                    this.initiativeList.add(part.trim());
                }
            }
        }
    }
}
