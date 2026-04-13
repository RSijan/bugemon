package ulb.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.models.skilltree.Node;
import ulb.repositories.SkillTreeRepository;

import java.util.List;

/**
 * Service class that provides a high-level interface for accessing and managing the skill tree.
 */
@Singleton
public class SkillTreeService {

    private final SkillTreeRepository skillTreeRepository;

    @Inject
    public SkillTreeService(final SkillTreeRepository skillTreeRepository) {
        this.skillTreeRepository = skillTreeRepository;
    }

    /**
     * Returns all skill tree nodes available.
     *
     * @return list of parsed nodes
     */
    public List<Node> getAllNodes() {
        return skillTreeRepository.findAll();
    }
}