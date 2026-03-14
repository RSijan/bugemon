package ulb.models.floorgenerator;

import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;


public class FloorGridTest {

    public final static int HEIGHT = 5;
    public final static int WIDTH = 5;


    private int getSize(ArrayList grid) {
        return grid.size();
    }

    @Test
    public void testConstructor() {
        FloorGrid grid = new FloorGrid();
        int height = getSize(grid.getInternalGrid());
        int width = getSize(grid.getInternalGrid().get(0));

        assertEquals("The height of grid must be 5", HEIGHT, height);
        assertEquals("The width of grid must be 5", WIDTH, width);
    }

}
