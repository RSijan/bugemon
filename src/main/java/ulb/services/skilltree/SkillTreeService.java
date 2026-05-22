package ulb.services.skilltree;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.models.skilltree.SkillTree;
import ulb.models.skilltree.SkillTreeBuilder;
import ulb.repositories.SkillTreeRepository;

/**
 * Service providing high-level access and management for the skill tree.
 */
@Singleton
public class SkillTreeService {

    private final SkillTreeRepository skillTreeRepository;
    private final SkillTreeBuilder skillTreeBuilder;

    @Inject
    public SkillTreeService(SkillTreeRepository skillTreeRepository, SkillTreeBuilder skillTreeBuilder) {
        this.skillTreeRepository = skillTreeRepository;
        this.skillTreeBuilder = skillTreeBuilder;
    }

    /**
     * Retrieves all raw nodes and builds a fully initialized SkillTree using the builder instance.
     *
     * @return a completely built and connected SkillTree instance
     */
    public SkillTree buildInitialSkillTree() {
        return skillTreeBuilder.build(skillTreeRepository.findAll());
    }
}