package ulb.services.network;

import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.combat.CombatLogger;
import ulb.models.combat.EffectProcessor;
import ulb.models.combat.actions.*;
import ulb.models.gameobject.GameObject;
import ulb.models.gameobject.Inventory;
import ulb.models.team.Team;
import ulb.network.messages.dto.CombatActionDTO;
import ulb.network.messages.combat.CombatActionMessage;
import ulb.repositories.AttackRepository;
import ulb.repositories.GameObjectRepository;
import ulb.services.skilltree.PassiveSkillService;

/**
 * Service responsible for converting network messages into executable combat actions.
 */
public class CombatActionRetriever {

    private final CombatLogger logger;
    private final EffectProcessor effectProcessor;
    private final PassiveSkillService passiveSkillService;
    private final AttackRepository attackRepo;
    private final GameObjectRepository itemRepo;

    /**
     * Constructs a CombatActionRetriever with the necessary dependencies.
     *
     * @param logger              the combat logger
     * @param effectProcessor     the processor handling combat effects
     * @param passiveSkillService the service providing passive skills
     * @param attackRepo          the repository to fetch attack data
     * @param itemRepo            the repository to fetch item data
     */
    public CombatActionRetriever(CombatLogger logger, EffectProcessor effectProcessor, PassiveSkillService passiveSkillService,
                                 AttackRepository attackRepo, GameObjectRepository itemRepo) {
        this.logger = logger;
        this.effectProcessor = effectProcessor;
        this.passiveSkillService = passiveSkillService;
        this.attackRepo = attackRepo;
        this.itemRepo = itemRepo;
    }

    /**
     * Converts a {@link CombatActionMessage} received from the network into a ready-to-execute
     * {@link CombatAction}, resolving all IDs against the local model state.
     *
     * @param msg                    the network message containing the combat action DTO
     * @param myTeam                 the local player's team
     * @param opponentTeam           the opponent's team
     * @param isLocalPlayerAttacking true if the local player is the one attacking, false otherwise
     * @return the instantiated {@link CombatAction} ready to be processed
     * @throws IllegalArgumentException if the action type is unknown or an entity cannot be found
     */
    public CombatAction retrieveCombatActionFromMessage(CombatActionMessage msg, Team myTeam, Team opponentTeam,
                                                        boolean isLocalPlayerAttacking) {

        CombatActionDTO dto = msg.getCombatAction();

        Team actorTeam = isLocalPlayerAttacking ? myTeam : opponentTeam;
        Team targetTeam = isLocalPlayerAttacking ? opponentTeam : myTeam;

        switch (dto.getActionType()) {

            case ATTACK: {
                Bugemon attacker = requireBugemonInTeam(dto.getSourceId(), actorTeam);
                Bugemon target   = requireBugemonInTeam(dto.getTargetId(), targetTeam);
                Attack attack    = attackRepo.findById(dto.getSpecificActionId());
                CombatContext combatContext = new CombatContext(passiveSkillService, logger, effectProcessor);
                return new AttackAction(attacker, target, attack, isLocalPlayerAttacking, combatContext,
                         actorTeam);
            }

            case SWITCH: {
                Bugemon incomingBugemon = requireBugemonInTeam(dto.getSourceId(), actorTeam);
                return new SwitchAction(actorTeam, incomingBugemon, logger);
            }

            case USE_ITEM: {
                Bugemon attacker = requireBugemonInTeam(dto.getSourceId(), actorTeam);
                Bugemon target   = requireBugemonInTeam(dto.getTargetId(), targetTeam);
                GameObject item  = itemRepo.findById(dto.getSpecificActionId());
                Inventory inventory = new Inventory();
                inventory.addGameObject(item, 1);

                return new UseItemAction(inventory, item, attacker, target, logger);
            }

            default:
                throw new IllegalArgumentException("Type d'action inconnu : " + dto.getActionType());
        }
    }

    private Bugemon requireBugemonInTeam(String bugemonId, Team team) {
        for (Bugemon b : team.getMembers()) {
            if (b.getId().equals(bugemonId)) return b;
        }
        throw new IllegalArgumentException("Bugemon introuvable pour l'ID : " + bugemonId);
    }
}