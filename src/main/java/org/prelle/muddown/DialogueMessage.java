package org.prelle.muddown;

import java.util.Map;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Represents a Dialogue container block (:::dialogue{...}) according to MUDdown specification §3.5.
 */
@Data
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class DialogueMessage extends MuddownMessage {

    public static final String BLOCK_TYPE = "dialogue";

    private String npc;
    private String mood;

    public DialogueMessage(Map<String, Object> attributes, String payload) {
        super(BLOCK_TYPE);
        setAttributes(attributes);
        setPayload(payload);
        if (attributes != null) {
            this.npc = getStringAttribute("npc");
            this.mood = getStringAttribute("mood");
        }
    }
}
