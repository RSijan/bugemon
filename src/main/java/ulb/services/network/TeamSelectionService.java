package ulb.services.network;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.exceptions.MoveSetFullException;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;
import ulb.models.team.Team;
import ulb.network.messages.dto.BugemonDTO;
import ulb.repositories.AttackRepository;
import ulb.utils.Log;

import java.util.ArrayList;
import java.util.List;

@Singleton
public class TeamSelectionService {
    private static final Log LOG = new Log(TeamSelectionService.class);
    private final AttackRepository attackRepository;

    @Inject
    public TeamSelectionService(AttackRepository attackRepository) {
        this.attackRepository = attackRepository;
    }

    public List<BugemonDTO> convertTeamToDTOs(Team team) {
        if (team == null) {
            throw new IllegalArgumentException("Team cannot be null");
        }
        
        List<BugemonDTO> dtos = new ArrayList<>();
        for (Bugemon bugemon : team.getMembers()) {
            BugemonDTO dto = convertBugemonToDTO(bugemon);
            dtos.add(dto);
        }
        
        if (dtos.isEmpty()) {
            throw new IllegalArgumentException("Team must contain at least 1 Bugemon");
        }
        
        if (dtos.size() > 6) {
            throw new IllegalArgumentException("Team cannot contain more than 6 Bugemons");
        }
        
        LOG.log("Converted team to " + dtos.size() + " BugemonDTOs");
        return dtos;
    }

    public BugemonDTO convertBugemonToDTO(Bugemon bugemon) {
        if (bugemon == null) {
            throw new IllegalArgumentException("Bugemon cannot be null");
        }
        
        List<String> attackIds = new ArrayList<>();
        bugemon.getMoveSet().forEach(attack -> attackIds.add(attack.getId()));
        
        return new BugemonDTO(
                bugemon.getBaseData(),
                attackIds,
                bugemon.getCurrentHP(),
                bugemon.getLevel()
        );
    }

    public Team reconstructTeamFromDTOs(List<BugemonDTO> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            throw new IllegalArgumentException("DTO list cannot be null or empty");
        }
        
        if (dtos.size() > 6) {
            throw new IllegalArgumentException("Team cannot contain more than 6 Bugemons");
        }
        
        Team team = new Team("RemoteTeam");
        
        for (BugemonDTO dto : dtos) {
            try {
                Bugemon bugemon = reconstructBugemonFromDTO(dto);
                team.addBugemon(bugemon);
            } catch (Exception e) {
                LOG.warn("Failed to reconstruct bugemon from DTO: " + e.getMessage());
            }
        }
        
        LOG.log("Reconstructed team from DTOs with " + team.getCurrentSize() + " members");
        return team;
    }

    public Bugemon reconstructBugemonFromDTO(BugemonDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("DTO cannot be null");
        }
        
        BugemonData data = dto.getBaseData();
        Bugemon bugemon = new Bugemon(data);
        bugemon.takeDamage(Math.max(0, bugemon.getMaxHP() - dto.getCurrentHP()));
        
        for (String attackId : dto.getAttackIds()) {
            var attack = attackRepository.findById(attackId);
            if (attack != null) {
                try {
                    bugemon.learnAttack(attack);
                } catch (MoveSetFullException e) {
                    LOG.warn("Bugemon move set is full, skipping attack: " + attackId);
                }
            }
        }
        
        return bugemon;
    }

    public boolean isValidTeam(Team team) {
        if (team == null) {
            return false;
        }
        
        int size = team.getCurrentSize();
        return size > 0 && size <= 6;
    }

    public boolean isValidDTOList(List<BugemonDTO> dtos) {
        if (dtos == null) {
            return false;
        }
        
        return !dtos.isEmpty() && dtos.size() <= 6;
    }
}



