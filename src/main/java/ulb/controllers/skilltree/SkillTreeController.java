package ulb.controllers.skilltree;

import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.models.floorgenerator.Coordinates;
import ulb.views.skilltree.SkillTreeView;

import java.util.stream.Stream;

public class SkillTreeController extends Controller<SkillTreeView> implements SkillTreeView.Listener {
    /**
     * Constructs a base controller with the meta controller and associated view.
     *
     * @param metaController the meta controller for managing scene transitions and game flow
     * @param view           the view associated with this controller
     */
    public SkillTreeController(IMetaController metaController, SkillTreeView view) {
        super(metaController, view);
    }

    @Override
    public String getName(Coordinates coordinates) {
        return "";
    }

    @Override
    public String getDescription(Coordinates coordinates) {
        return "";
    }

    @Override
    public Boolean isActive(Coordinates coordinates) {
        return null;
    }

    @Override
    public Boolean isAvailable(Coordinates coordinates) {
        return null;
    }

    @Override
    public Boolean isBlocked(Coordinates coordinates) {
        return null;
    }

    @Override
    public Boolean exists(Coordinates coordinates) {
        return null;
    }

    @Override
    public void addPoint(Coordinates coordinates) {

    }

    @Override
    public void removePoint(Coordinates coordinates) {

    }

    @Override
    public int getAvailablePoints() {
        return 0;
    }

    @Override
    public int getTotalPoints() {
        return 0;
    }

    @Override
    public int getCurrentLevel(Coordinates coordinates) {
        return 0;
    }

    @Override
    public int getMaxLevel(Coordinates coordinates) {
        return 0;
    }

    @Override
    public int getCost(Coordinates coordinates) {
        return 0;
    }

    @Override
    public Stream<Coordinates> getParents(Coordinates coordinates) {
        return Stream.empty();
    }
}
