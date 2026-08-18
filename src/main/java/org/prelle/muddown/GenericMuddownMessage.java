package org.prelle.muddown;

import java.util.Map;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Represents generic / custom container blocks (e.g. :::x-crafting{...}) according to MUDdown specification §9.
 */
@Data
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class GenericMuddownMessage extends MuddownMessage {

    public GenericMuddownMessage(String blockType, Map<String, Object> attributes, String payload) {
        super(blockType);
        setAttributes(attributes);
        setPayload(payload);
    }
}
