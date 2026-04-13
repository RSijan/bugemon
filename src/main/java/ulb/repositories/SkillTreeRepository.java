package ulb.repositories;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Singleton;
import ulb.config.Config;
import ulb.models.skilltree.Node;
import ulb.models.skilltree.NodeType;
import ulb.models.skills.Skill;
import ulb.utils.Coordinates;
import ulb.utils.Log;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository class responsible for loading and parsing skill tree nodes data from external resources.
 */
@Singleton
public class SkillTreeRepository {
    private static final Log LOG = new Log(SkillTreeRepository.class);
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Reads all skill tree nodes from the default JSON resource configured in Config.
     *
     * @return all parsed nodes, or an empty list if parsing fails
     */
    public List<Node> findAll() {
        URL defaultPath = getClass().getResource(Config.SKILL_TREE_JSON_PATH);
        return parseFromFile(defaultPath);
    }

    /**
     * Reads all skill tree nodes from the provided JSON resource.
     *
     * @param filePath URL pointing to the skill tree JSON file
     * @return all parsed nodes, or an empty list if parsing fails
     */
    List<Node> parseFromFile(final URL filePath) {
        final List<Node> nodes = new ArrayList<>();

        if (filePath == null) {
            LOG.error("File path is null", new IllegalArgumentException("Cannot parse from a null URL"));
            return nodes;
        }

        try {
            final JsonNode root = mapper.readTree(filePath.openStream());
            final JsonNode nodesNode = root.get("skill_tree").get("nodes");

            if (nodesNode != null && nodesNode.isArray()) {
                for (final JsonNode node : nodesNode) {
                    nodes.add(parseNode(node));
                }
            }

        } catch (IOException | NullPointerException e) {
            LOG.error("Error while reading skill tree nodes from " + filePath, e);
        }

        return nodes;
    }

    /**
     * Parses a single JSON node into an {@link Node} object.
     *
     * @param nodeJson the JSON node containing node data
     * @return a new {@code Node} instance
     */
    private Node parseNode(final JsonNode nodeJson) {
        final String id = nodeJson.has("id") ? nodeJson.get("id").asText() : "";
        final String name = nodeJson.has("nom") ? nodeJson.get("nom").asText() : "";
        final String description = nodeJson.has("description") ? nodeJson.get("description").asText() : "";
        final int cost = nodeJson.has("cout") ? nodeJson.get("cout").asInt() : 0;
        final int maxLevel = nodeJson.has("max_niveau") ? nodeJson.get("max_niveau").asInt() : 1;
        
        Coordinates coordinates = new Coordinates(0, 0);
        if (nodeJson.has("position")) {
            final JsonNode position = nodeJson.get("position");
            coordinates = new Coordinates(
                position.has("x") ? position.get("x").asInt() : 0,
                position.has("y") ? position.get("y").asInt() : 0
            );
        }

        boolean isUnlocked = false;
        if (nodeJson.has("deverrouille")) {
            isUnlocked = nodeJson.get("deverrouille").asBoolean();
        }

        NodeType state = isUnlocked ? NodeType.ACCESSIBLE : NodeType.INACTIVE;

        Skill effect = parseSkill(nodeJson.get("effet"));

        List<String> prerequisiteIds = new ArrayList<>();
        if (nodeJson.has("prerequis") && nodeJson.get("prerequis").isArray()) {
            for (JsonNode prereqNode : nodeJson.get("prerequis")) {
                prerequisiteIds.add(prereqNode.asText());
            }
        }

        Node parsedNode = new Node(state, id, name, description, cost, maxLevel, coordinates, effect, prerequisiteIds);
        if (isUnlocked) {
            parsedNode.unlockNode();
        }

        return parsedNode;
    }

    private Skill parseSkill(final JsonNode effectNode) {
        if (effectNode == null || effectNode.isNull()) {
            return null;
        }

        try {
            return mapper.treeToValue(effectNode, Skill.class);
        } catch (Exception e) {
            LOG.error("Failed to parse skill from node: " + effectNode, e);
            return null;
        }
    }
}