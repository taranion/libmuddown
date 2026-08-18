package org.prelle.muddown;

import java.util.Map;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Represents a Narrative / Freeform story message according to MUDdown specification §6.2.
 */
@Data
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class NarrativeMessage extends MuddownMessage {

    public static final String BLOCK_TYPE = "narrative";

    public NarrativeMessage(String payload) {
        super(BLOCK_TYPE);
        setPayload(payload);
    }

    public NarrativeMessage(Map<String, Object> attributes, String payload) {
        super(BLOCK_TYPE);
        setAttributes(attributes);
        setPayload(payload);
    }
}
