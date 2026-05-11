package ulb.network;

import com.google.gson.Gson;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import ulb.exceptions.MoveSetFullException;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;
import ulb.models.team.Team;
import ulb.network.exceptions.MalformedMessageException;
import ulb.network.exceptions.UnknownMessageTypeException;
import ulb.network.messages.MessageParser;
import ulb.network.messages.challenges.SendCustomsBugemonsMessage;
import ulb.network.messages.combat.CombatActionMessage;
import ulb.network.messages.dto.BugemonDTO;
import ulb.network.messages.dto.CombatActionDTO;
import ulb.repositories.AttackRepository;
import ulb.services.network.TeamMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests the full serialization pipeline:
 * Domain Object -> DTO -> JSON -> Parse JSON -> DTO -> Domain Object
 */
public class NetworkSerializationTest {

    private Gson gson;
    private MessageParser parser;
    private MockAttackRepository attackRepo;
    private Attack fireAttack;
    private Attack normalAttack;

    @Before
    public void setUp() {
        gson = new Gson();
        parser = new MessageParser();
        attackRepo = new MockAttackRepository();

        // Setup mock attacks that represent the local database
        fireAttack = new Attack("atk_1", "Flammèche", Type.PYRO, 40, null, "Brûle");
        normalAttack = new Attack("atk_2", "Charge", Type.LITHO, 30, null, "Attaque basique");

        attackRepo.add(fireAttack);
        attackRepo.add(normalAttack);
    }

    private Bugemon createTestBugemon() throws MoveSetFullException {
        BugemonData data = new BugemonData("bug_1", "Dracotest", 100, 50, 40, 60, Type.PYRO, "sprite.png");
        Bugemon bugemon = new Bugemon(data);
        bugemon.learnAttack(fireAttack);
        bugemon.learnAttack(normalAttack);
        return bugemon;
    }

    @Test
    public void testBugemonSerializationPipeline() throws MoveSetFullException, MalformedMessageException, UnknownMessageTypeException {
        // Deconstruction in DTO
        Bugemon originalBugemon = createTestBugemon();
        List<String> attackIds = new ArrayList<>();
        for (Attack atk : originalBugemon.getMoveSet()) {
            attackIds.add(atk.getId());
        }
        BugemonDTO dto = new BugemonDTO(originalBugemon.getBaseData(), attackIds, originalBugemon.getLevel(),
                originalBugemon.getCurrentHP());

        SendCustomsBugemonsMessage originalMessage = new SendCustomsBugemonsMessage(List.of(dto), "opponent_1");

        // Serialization from DTO to JSON
        String json = gson.toJson(originalMessage);

        Assert.assertTrue(json.contains("Dracotest"));
        Assert.assertTrue(json.contains("atk_1"));
        Assert.assertTrue(json.contains("SEND_CUSTOMS_BUGEMONS"));

        // Deserialization from JSON to DTO
        SendCustomsBugemonsMessage receivedMessage = (SendCustomsBugemonsMessage) parser.parse(json);

        Assert.assertNotNull(receivedMessage);
        Assert.assertEquals(1, receivedMessage.getCustomsBugemonsDTOs().size());

        BugemonDTO receivedDto = receivedMessage.getCustomsBugemonsDTOs().getFirst();

        // Retrieving real object from DTO
        Bugemon reconstructedBugemon = TeamMapper.toBugemon(receivedDto, attackRepo);

        Assert.assertEquals(originalBugemon.getName(), reconstructedBugemon.getName());
        Assert.assertEquals(originalBugemon.getMaxHP(), reconstructedBugemon.getMaxHP());
        Assert.assertEquals(originalBugemon.getType(), reconstructedBugemon.getType());

        Assert.assertEquals(2, reconstructedBugemon.getMoveSet().size());
        Assert.assertEquals("Flammèche", reconstructedBugemon.getMoveSet().get(0).getName());
        Assert.assertEquals(Type.LITHO, reconstructedBugemon.getMoveSet().get(1).getType());
    }

    @Test
    public void testTeamSerializationPipeline() throws MoveSetFullException, MalformedMessageException, UnknownMessageTypeException {
        // Deconstruction in DTO
        Bugemon b1 = createTestBugemon();

        BugemonData data2 = new BugemonData("bug_2", "Plantest", 120, 30, 60, 40, Type.FLORA, "sprite.png");
        Bugemon b2 = new Bugemon(data2);
        b2.learnAttack(normalAttack);

        List<BugemonDTO> teamDtos = new ArrayList<>();

        // Manual mapping for test
        List<String> b1Attacks = List.of(fireAttack.getId(), normalAttack.getId());
        teamDtos.add(new BugemonDTO(b1.getBaseData(), b1Attacks, b1.getLevel(), b1.getCurrentHP()));

        List<String> b2Attacks = List.of(normalAttack.getId());
        teamDtos.add(new BugemonDTO(b2.getBaseData(), b2Attacks, b1.getLevel(), b1.getCurrentHP()));

        // Using message transporting team as DTOs
        SendCustomsBugemonsMessage teamMessage = new SendCustomsBugemonsMessage(teamDtos, "test");

        // Serialization
        String json = gson.toJson(teamMessage);

        // Deserialization
        SendCustomsBugemonsMessage receivedMessage = (SendCustomsBugemonsMessage) parser.parse(json);

        // Reconstruction with the mapper
        Team reconstructedTeam = TeamMapper.toTeam(
                "Team Rocket",
                receivedMessage.getCustomsBugemonsDTOs(),
                attackRepo
        );

        // Verification
        Assert.assertEquals("Team Rocket", reconstructedTeam.getName());
        Assert.assertEquals(2, reconstructedTeam.getCurrentSize());

        Assert.assertEquals("Dracotest", reconstructedTeam.getMembers().get(0).getName());
        Assert.assertEquals("Plantest", reconstructedTeam.getMembers().get(1).getName());

        Assert.assertEquals(1, reconstructedTeam.getMembers().get(1).getMoveSet().size());
        Assert.assertEquals("Charge", reconstructedTeam.getMembers().get(1).getMoveSet().getFirst().getName());
    }

    @Test
    public void testCombatActionSerializationPipeline() throws MalformedMessageException, UnknownMessageTypeException {
        CombatActionDTO dto = new CombatActionDTO(CombatActionDTO.ActionType.ATTACK, "bug_1", "bug_2", "atk_1", "opponent_1");
        CombatActionMessage originalMessage = new CombatActionMessage(dto);

        String json = gson.toJson(originalMessage);

        Assert.assertTrue(json.contains("COMBAT_ACTION"));
        Assert.assertTrue(json.contains("ATTACK"));
        Assert.assertTrue(json.contains("bug_1"));
        Assert.assertTrue(json.contains("atk_1"));

        CombatActionMessage receivedMessage = (CombatActionMessage) parser.parse(json);

        Assert.assertNotNull(receivedMessage);
        Assert.assertNotNull(receivedMessage.getCombatAction());

        CombatActionDTO receivedDto = receivedMessage.getCombatAction();

        Assert.assertEquals(CombatActionDTO.ActionType.ATTACK, receivedDto.getActionType());
        Assert.assertEquals("bug_1", receivedDto.getSourceId());
        Assert.assertEquals("bug_2", receivedDto.getTargetId());
        Assert.assertEquals("atk_1", receivedDto.getSpecificActionId());
    }


    /**
     * Inner class to mock the AttackRepository dependency for testing purposes.
     */
    private static class MockAttackRepository extends AttackRepository {
        private final List<Attack> mockDb = new ArrayList<>();

        public void add(Attack attack) {
            mockDb.add(attack);
        }

        @Override
        public Attack findById(String id) {
            for (Attack a : mockDb) {
                if (a.getId().equals(id)) {
                    return a;
                }
            }
            return null;
        }

        @Override
        public List<Attack> findAll(java.net.URL filePath) {
            return mockDb;
        }
    }
}