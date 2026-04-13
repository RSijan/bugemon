package ulb.controllers.skilltree;


import ulb.utils.Coordinates;

import java.util.Collection;

public final class SkillTreeCoordMapper {
    private final int minX;
    private final int minY;
    private final int width;
    private final int height;

    public SkillTreeCoordMapper(Collection<Coordinates> modelCoords) {
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int localMinX = Integer.MAX_VALUE;
        int localMinY = Integer.MAX_VALUE;

        for (Coordinates c : modelCoords) {
            localMinX = Math.min(localMinX, c.getX());
            localMinY = Math.min(localMinY, c.getY());
            maxX = Math.max(maxX, c.getX());
            maxY = Math.max(maxY, c.getY());
        }

        this.minX = localMinX;
        this.minY = localMinY;
        this.width = maxX - localMinX + 1;
        this.height = maxY - localMinY + 1;
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }

    // model -> view (always non-negative)
    public Coordinates toView(Coordinates model) {
        return new Coordinates(model.getX() - minX, model.getY() - minY);
    }

    // view -> model
    public Coordinates toModel(Coordinates view) {
        return new Coordinates(view.getX() + minX, view.getY() + minY);
    }
}

