package ulb.models.skilltree;

import java.util.ArrayList;
import java.util.List;

public class SkillTree {
    private final Node root;
    private final List<Node> children;

    SkillTree(Node rootNode) {
        this.root = rootNode;
        this.children = new ArrayList<>();
    }

    //TODO Iterator to loop over the tree nodes

    public Node searchID(String id) {
        return null; //TODO
    }

    public void updateTree(){
        //TODO
        //Pour update les states
    }

    public void resolvePrerequisites(){
        //TODO
        // Pour connecter les nodes découverts après pendant le parsing
    }


    public int getTreeHeight() {
        return 0; //TODO
    }


    public int getTreeWidth() {
        return 0; //TODO
    }


}
