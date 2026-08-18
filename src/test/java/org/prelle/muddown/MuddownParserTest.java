package org.prelle.muddown;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Tests for MuddownParser across all MUDdown message and container types.
 */
public class MuddownParserTest {

    @Test
    void testParseRoomBlock() {
        String markdown = ":::room{id=\"iron-gate\" region=\"northkeep\" lighting=\"dim\" visited=true terrain=\"stone\" tags=\"dungeon,gate\"}\n" +
                "# The Iron Gate\n\n" +
                "A massive portcullis of blackened iron bars the passage north.\n" +
                "The mechanism is **rusted**, but [fresh oil glistens on the gears](cmd:examine gears).\n\n" +
                "## Exits\n" +
                "- [North](go:north) *(blocked)*\n" +
                "- [South](go:south) — Courtyard\n" +
                "- [Up](go:up) — Guard tower\n\n" +
                "## Present\n" +
                "- [@Tharion](player:tharion) is here, studying the mechanism.\n" +
                "- A [sleeping guard](npc:guard-7) slumps against the wall.\n\n" +
                "## Items\n" +
                "- A [rusty key](item:rusty-key) lies in the dust.\n" +
                ":::";

        MuddownMessage msg = MuddownParser.parse(markdown);
        assertNotNull(msg);
        assertInstanceOf(RoomMessage.class, msg);

        RoomMessage room = (RoomMessage) msg;
        assertEquals("iron-gate", room.getId());
        assertEquals("northkeep", room.getRegion());
        assertEquals("dim", room.getLighting());
        assertTrue(room.getVisited());
        assertEquals("stone", room.getTerrain());
        assertEquals(List.of("dungeon", "gate"), room.getTags());

        String payload = room.getPayload().trim();
        assertTrue(payload.startsWith("# The Iron Gate"));
        assertTrue(payload.contains("## Exits"));
        assertTrue(payload.contains("## Present"));
        assertTrue(payload.contains("## Items"));
        assertFalse(payload.contains(":::"));
    }

    @Test
    void testParseNpcBlock() {
        String markdown = ":::npc{id=\"guard-7\" name=\"Town Guard\" disposition=\"neutral\" hp=30 max-hp=30}\n" +
                "A stocky dwarf in dented chainmail. He appears to be sleeping off last night's ale.\n\n" +
                "## Dialogue\n" +
                "- [Ask about the gate](cmd:ask guard about gate)\n" +
                "- [Wake him up](cmd:wake guard)\n\n" +
                "## Inventory\n" +
                "- Iron shortsword\n" +
                "- 3 copper coins\n" +
                ":::";

        NpcMessage npc = MuddownParser.parseNpc(markdown);
        assertNotNull(npc);
        assertEquals("guard-7", npc.getId());
        assertEquals("Town Guard", npc.getName());
        assertEquals("neutral", npc.getDisposition());
        assertEquals(30, npc.getHp());
        assertEquals(30, npc.getMaxHp());

        String payload = npc.getPayload().trim();
        assertTrue(payload.startsWith("A stocky dwarf"));
        assertTrue(payload.contains("## Dialogue"));
        assertTrue(payload.contains("## Inventory"));
    }

    @Test
    void testParseItemBlock() {
        String markdown = ":::item{id=\"rusty-key\" name=\"Rusty Key\" weight=0.1 rarity=\"common\"}\n" +
                "A small iron key, orange with rust. It might still turn a lock.\n\n" +
                "## Properties\n" +
                "- **Type**: Key\n" +
                "- **Condition**: Poor\n" +
                "- **Fits**: [Iron Gate lock](item:iron-gate-lock)\n" +
                ":::";

        ItemMessage item = MuddownParser.parseItem(markdown);
        assertNotNull(item);
        assertEquals("rusty-key", item.getId());
        assertEquals("Rusty Key", item.getName());
        assertEquals(0.1, item.getWeight(), 0.0001);
        assertEquals("common", item.getRarity());

        String payload = item.getPayload().trim();
        assertTrue(payload.startsWith("A small iron key"));
        assertTrue(payload.contains("## Properties"));
    }

    @Test
    void testParseCombatBlock() {
        String markdown = ":::combat{round=3 initiative=\"player:tharion,npc:guard-7\"}\n" +
                "## Round 3\n\n" +
                "**@Tharion** swings a longsword at the **Town Guard**...\n" +
                "*Roll: 14 + 3 = 17 vs AC 15* — **Hit!**\n" +
                "Damage: 8 slashing → Guard HP: 22/30\n\n" +
                "The **Town Guard** retaliates with an iron shortsword...\n" +
                "*Roll: 7 + 2 = 9 vs AC 16* — **Miss!**\n" +
                ":::";

        CombatMessage combat = MuddownParser.parseCombat(markdown);
        assertNotNull(combat);
        assertEquals(3, combat.getRound());
        assertEquals("player:tharion,npc:guard-7", combat.getInitiative());
        assertEquals(List.of("player:tharion", "npc:guard-7"), combat.getInitiativeList());

        String payload = combat.getPayload().trim();
        assertTrue(payload.startsWith("## Round 3"));
        assertTrue(payload.contains("Damage: 8 slashing"));
    }

    @Test
    void testParseDialogueBlock() {
        String markdown = ":::dialogue{npc=\"guard-7\" mood=\"groggy\"}\n" +
                "> \"Wha—? Who goes there?\"\n\n" +
                "The guard blinks and reaches for his sword.\n\n" +
                "## Responses\n" +
                "- [\"I'm a friend.\"](cmd:say I'm a friend) — *Persuasion DC 12*\n" +
                "- [\"None of your business.\"](cmd:say None of your business) — *Intimidation DC 15*\n" +
                "- [Attack](cmd:attack guard)\n" +
                ":::";

        DialogueMessage dialogue = MuddownParser.parseDialogue(markdown);
        assertNotNull(dialogue);
        assertEquals("guard-7", dialogue.getNpc());
        assertEquals("groggy", dialogue.getMood());

        String payload = dialogue.getPayload().trim();
        assertTrue(payload.startsWith("> \"Wha—? Who goes there?\""));
        assertTrue(payload.contains("## Responses"));
    }

    @Test
    void testParseSystemBlock() {
        String markdown = ":::system{type=\"welcome\"}\n" +
                "**Welcome to Northkeep**, Adventurer-9737!\n\n" +
                "Type commands or click links to explore. Try: `look`, `go north`, `help`\n" +
                ":::";

        SystemMessage system = MuddownParser.parseSystem(markdown);
        assertNotNull(system);
        assertEquals("welcome", system.getType());
        assertEquals("player", system.getScope(), "Default scope should be player");

        String payload = system.getPayload().trim();
        assertEquals(
                "**Welcome to Northkeep**, Adventurer-9737!\n\nType commands or click links to explore. Try: `look`, `go north`, `help`",
                payload
        );
    }

    @Test
    void testParseSystemBlockWithWorldScope() {
        String markdown = ":::system{type=\"notification\" scope=\"world\"}\n" +
                "**Server**: rebooting in 5 minutes.\n" +
                ":::";

        SystemMessage system = MuddownParser.parseSystem(markdown);
        assertNotNull(system);
        assertEquals("notification", system.getType());
        assertEquals("world", system.getScope());
        assertEquals("**Server**: rebooting in 5 minutes.", system.getPayload().trim());
    }

    @Test
    void testParseMapBlock() {
        String markdown = ":::map{region=\"northkeep\" format=\"ascii\"}\n" +
                "```\n" +
                "     [Guard Tower]\n" +
                "          |\n" +
                "    [Courtyard] -- [Stables]\n" +
                "          |\n" +
                "   >[Iron Gate]<\n" +
                "          |\n" +
                "     [North Road]\n" +
                "```\n" +
                ":::";

        MapMessage map = MuddownParser.parseMap(markdown);
        assertNotNull(map);
        assertEquals("northkeep", map.getRegion());
        assertEquals("ascii", map.getFormat());
        assertTrue(map.getPayload().contains("[Guard Tower]"));
    }

    @Test
    void testParsePlayerBlock() {
        String markdown = ":::player{id=\"tharion\" hp=45 max-hp=50 class=\"fighter\" level=5}\n" +
                "## Inventory\n" +
                "- Longsword (equipped)\n" +
                "- 12 gold coins\n" +
                "- Rusty Key\n\n" +
                "## Active Effects\n" +
                "- **Torch light** (3 hours remaining)\n" +
                ":::";

        PlayerMessage player = MuddownParser.parsePlayer(markdown);
        assertNotNull(player);
        assertEquals("tharion", player.getId());
        assertEquals(45, player.getHp());
        assertEquals(50, player.getMaxHp());
        assertEquals("fighter", player.getPlayerClass());
        assertEquals(5, player.getLevel());
        assertTrue(player.getPayload().contains("## Inventory"));
    }

    @Test
    void testParseNarrativePlainMarkdown() {
        String narrativeText = "The shadows lengthen across the cobblestones as night falls over the city.";
        MuddownMessage msg = MuddownParser.parse(narrativeText);
        assertInstanceOf(NarrativeMessage.class, msg);
        assertEquals(narrativeText, msg.getPayload());
    }

    @Test
    void testParseGenericCustomBlock() {
        String markdown = ":::x-crafting{station=\"forge\" skill=\"blacksmithing\"}\n" +
                "The forge burns with a white-hot flame.\n" +
                ":::";

        MuddownMessage msg = MuddownParser.parse(markdown);
        assertInstanceOf(GenericMuddownMessage.class, msg);
        assertEquals("x-crafting", msg.getBlockType());
        assertEquals("forge", msg.getStringAttribute("station"));
        assertEquals("blacksmithing", msg.getStringAttribute("skill"));
        assertEquals("The forge burns with a white-hot flame.", msg.getPayload().trim());
    }

    @Test
    void testParseFromMessageEnvelope() {
        MessageEnvelope envelope = new MessageEnvelope();
        envelope.setType(MessageType.SYSTEM);
        envelope.setMuddown(":::system{type=\"welcome\"}\n**Welcome to Northkeep**, Adventurer-9737!\n:::");

        MuddownMessage msg = MuddownParser.parse(envelope);
        assertInstanceOf(SystemMessage.class, msg);
        SystemMessage sys = (SystemMessage) msg;
        assertEquals("welcome", sys.getType());
        assertEquals("**Welcome to Northkeep**, Adventurer-9737!", sys.getPayload().trim());
    }

    @Test
    void testFrontmatterSupport() {
        String markdown = "---\n" +
                "muddown: 0.1.0\n" +
                "server: Northkeep\n" +
                "---\n" +
                ":::room{id=\"dungeon-1\"}\n" +
                "# Dark Cellar\n" +
                ":::";

        RoomMessage room = MuddownParser.parseRoom(markdown);
        assertNotNull(room);
        assertEquals("dungeon-1", room.getId());
        assertEquals("# Dark Cellar", room.getPayload().trim());
    }
}
