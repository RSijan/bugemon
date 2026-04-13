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
    private static final String PREREQUIS_KEY = "prerequis";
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
        final String id = getStringField(nodeJson, "id");
        final String name = getStringField(nodeJson, "nom");
        final String description = getStringField(nodeJson, "description");
        final int cost = getIntField(nodeJson, "cout", 0);
        final int maxLevel = getIntField(nodeJson, "max_niveau", 1);
        
        final Coordinates coordinates = parseCoordinates(nodeJson.get("position"));
        final boolean isUnlocked = nodeJson.has("deverrouille") && nodeJson.get("deverrouille").asBoolean();
        final NodeType state = isUnlocked ? NodeType.ACCESSIBLE : NodeType.INACTIVE;
        final Skill effect = parseSkill(nodeJson.get("effet"));
        final List<String> prerequisiteIds = parsePrerequisites(nodeJson);
        
        Node parsedNode = new Node.Builder(id, name)
            .state(state)
            .description(description)
            .cost(cost)
            .maxLevel(maxLevel)
            .coordinates(coordinates)
            .effect(effect)
            .prerequisiteIds(prerequisiteIds)
            .build();
        if (isUnlocked) {
            parsedNode.unlockNode();
        }
        return parsedNode;
    }

    private String getStringField(final JsonNode node, final String fieldName) {
        return node.has(fieldName) ? node.get(fieldName).asText() : "";
    }

    private int getIntField(final JsonNode node, final String fieldName, final int defaultValue) {
        return node.has(fieldName) ? node.get(fieldName).asInt() : defaultValue;
    }

    private Coordinates parseCoordinates(final JsonNode positionNode) {
        if (positionNode == null || positionNode.isNull()) {
            return new Coordinates(0, 0);
        }
        final int x = getIntField(positionNode, "x", 0);
        final int y = getIntField(positionNode, "y", 0);
        return new Coordinates(x, y);
    }

    private List<String> parsePrerequisites(final JsonNode nodeJson) {
        List<String> prerequisiteIds = new ArrayList<>();
        if (nodeJson.has(PREREQUIS_KEY) && nodeJson.get(PREREQUIS_KEY).isArray()) {
            for (JsonNode prereqNode : nodeJson.get(PREREQUIS_KEY)) {
                prerequisiteIds.add(prereqNode.asText());
            }
        }
        return prerequisiteIds;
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