package ulb.controllers.skilltree;

import ulb.services.skilltree.SkillTreeFacade;
import ulb.utils.Coordinates;

/**
 * Utility class responsible for translating coordinates between the model space
 * and the view grid space.
 * The model space can include negative coordinates or offsets, whereas the view
 * typically represents a standard 0-indexed 2D grid.
 */
public class CoordinateMapper {

    private final SkillTreeFacade skillTreeFacade;

    public CoordinateMapper(SkillTreeFacade skillTreeFacade) {
        this.skillTreeFacade = skillTreeFacade;
    }

    /**
     * Converts model coordinates (which can include negative values) to view coordinates.
     *
     * @param model coordinates in model space
     * @return translated coordinates in view grid space
     */
    public Coordinates toView(Coordinates model) {
        return new Coordinates(model.getX() - skillTreeFacade.getMinX(), model.getY() - skillTreeFacade.getMinY());
    }

    /**
     * Converts view coordinates back to model coordinates.
     *
     * @param view coordinates in view grid space
     * @return translated coordinates in model space
     */
    public Coordinates toModel(Coordinates view) {
        return new Coordinates(view.getX() + skillTreeFacade.getMinX(), view.getY() + skillTreeFacade.getMinY());
    }
}