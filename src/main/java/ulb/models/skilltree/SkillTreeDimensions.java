package ulb.models.skilltree;

import ulb.utils.Coordinates;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Encapsulates the layout dimensions and bounding box of the skill tree.
 */
public class SkillTreeDimensions {
    private final int minX;
    private final int minY;
    private final int width;
    private final int height;

    public SkillTreeDimensions(Collection<Node> nodes) {
        List<Coordinates> allCoords = nodes.stream()
                .map(Node::getCoordinates)
                .filter(Objects::nonNull)
                .toList();

        if (allCoords.isEmpty()) {
            this.minX = 0;
            this.minY = 0;
            this.width = 0;
            this.height = 0;
        } else {
            int currentMinX = allCoords.stream().mapToInt(Coordinates::getX).min().orElse(0);
            int currentMaxX = allCoords.stream().mapToInt(Coordinates::getX).max().orElse(0);
            int currentMinY = allCoords.stream().mapToInt(Coordinates::getY).min().orElse(0);
            int currentMaxY = allCoords.stream().mapToInt(Coordinates::getY).max().orElse(0);

            this.minX = currentMinX;
            this.minY = currentMinY;
            this.width = currentMaxX - currentMinX + 1;
            this.height = currentMaxY - currentMinY + 1;
        }
    }

    public int getMinX() { return minX; }
    public int getMinY() { return minY; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}