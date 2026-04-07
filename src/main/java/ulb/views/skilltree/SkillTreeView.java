package ulb.views.skilltree;

import javafx.fxml.Initializable;
import ulb.models.floorgenerator.Coordinates;
import ulb.views.View;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.stream.Stream;

public class SkillTreeView extends View  implements Initializable {



    public SkillTreeView(String fxmlPath) throws IOException {
        super(fxmlPath);
    }

    @Override
    protected String getTitle() {
        return "Skill Tree";
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }

    public interface Listener {
        String getName(Coordinates coordinates);
        String getDescription(Coordinates coordinates);
        Boolean isActive(Coordinates coordinates);
        Boolean isAvailable(Coordinates coordinates);
        Boolean isBlocked(Coordinates coordinates);
        Boolean exists(Coordinates coordinates);
        void addPoint(Coordinates coordinates);
        void removePoint(Coordinates coordinates);
        int getAvailablePoints();
        int getTotalPoints();
        int getCurrentLevel(Coordinates coordinates);
        int getMaxLevel(Coordinates coordinates);
        int getCost(Coordinates coordinates);
        Stream<Coordinates> getParents(Coordinates coordinates);

    }
}
