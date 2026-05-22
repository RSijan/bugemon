package ulb.views.combat.components;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import ulb.models.gameobject.GameObject;

import java.util.Map;

/**
 * Component managing the inventory display and item selection within the combat screen.
 */
public class InventoryMenu {
    private static final String ROW_DEFAULT_STYLE = "-fx-border-color:#ccc;-fx-border-width:0 0 1 0;-fx-padding:5;-fx-cursor:hand;-fx-background-color:transparent;";
    private static final String ROW_SELECTED_STYLE = "-fx-border-color:#4a86b8;-fx-border-width:2;-fx-padding:4;-fx-cursor:hand;-fx-background-color:#e6f2ff;";

    private final VBox menuPane;
    private final VBox itemContainer;
    private final Button useItemButton;

    private GameObject selectedItem;
    private HBox selectedRow;

    /**
     * Initializes the inventory menu manager.
     */
    public InventoryMenu(VBox menuPane, VBox itemContainer, Button useItemButton) {
        this.menuPane = menuPane;
        this.itemContainer = itemContainer;
        this.useItemButton = useItemButton;
    }

    /**
     * Populates the list and shows the inventory menu.
     */
    public void show(Map<GameObject, Integer> items) {
        initItemMenu();
        populateInventory(items);
        menuPane.setVisible(true);
    }

    /**
     * Hides the inventory menu.
     */
    public void hide() {
        menuPane.setVisible(false);
    }

    /**
     * Retrieves the currently selected item.
     */
    public GameObject getSelectedItem() {
        return selectedItem;
    }

    /**
     * Clears selection state before showing inventory items.
     */
    private void initItemMenu() {
        itemContainer.getChildren().clear();
        useItemButton.setVisible(false);
        selectedItem = null;
        selectedRow = null;
    }

    /**
     * Populates the item list from the inventory map.
     */
    private void populateInventory(Map<GameObject, Integer> items) {
        if (items == null || items.isEmpty()) {
            itemContainer.getChildren().add(new Label("Votre inventaire est vide"));
            return;
        }
        items.forEach((item, qty) -> itemContainer.getChildren().add(buildInventoryRow(item, qty)));
    }

    /**
     * Builds a selectable row for one inventory slot.
     */
    private HBox buildInventoryRow(GameObject item, int quantity) {
        HBox row = new HBox(15);
        row.setStyle(ROW_DEFAULT_STYLE);
        row.setAlignment(Pos.CENTER_LEFT);
        ImageView icon = new ImageView(new Image(item.getSpritePath()));
        icon.setFitWidth(40);
        icon.setFitHeight(40);
        Label nameLabel = new Label(item.getName() + " (x" + quantity + ")");
        nameLabel.setStyle("-fx-font-size:14px;");
        row.getChildren().addAll(icon, nameLabel);
        row.setOnMouseClicked(e -> selectItem(row, item));

        Tooltip itemTooltip = new Tooltip(buildItemTooltipText(item));
        itemTooltip.setStyle("-fx-font-size: 13px; -fx-background-color: rgba(20, 20, 20, 0.95); -fx-text-fill: white; -fx-padding: 10px;");
        itemTooltip.setShowDelay(Duration.millis(150));
        itemTooltip.setWrapText(true);
        itemTooltip.setMaxWidth(250);
        Tooltip.install(row, itemTooltip);

        return row;
    }

    /**
     * Marks an inventory row as selected and enables item usage.
     */
    private void selectItem(HBox row, GameObject item) {
        if (selectedRow != null) {
            selectedRow.setStyle(ROW_DEFAULT_STYLE);
        }
        selectedRow = row;
        selectedRow.setStyle(ROW_SELECTED_STYLE);
        selectedItem = item;
        useItemButton.setVisible(true);
        useItemButton.setText("Utiliser " + item.getName());
    }

    /**
     * Builds the description tooltip for an object.
     */
    private String buildItemTooltipText(GameObject item) {
        return item.getName() + " (Catégorie : " + item.getCategory() + ")\n" +
                "--------------------------\n" +
                item.getDescription();
    }
}