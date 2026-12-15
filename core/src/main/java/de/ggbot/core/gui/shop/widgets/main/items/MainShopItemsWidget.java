package de.ggbot.core.gui.shop.widgets.main.items;

import de.ggbot.core.gui.shop.ShopInterfaceActivity;
import de.ggbot.core.gui.shop.utils.CustomSellItem;
import de.ggbot.core.gui.shop.utils.NBTParser.Enchantment;
import net.labymod.api.Laby;
import net.labymod.api.client.gui.lss.property.annotation.AutoWidget;
import net.labymod.api.client.gui.screen.Parent;
import net.labymod.api.client.gui.screen.activity.Link;
import net.labymod.api.client.gui.screen.widget.attributes.bounds.BoundsType;
import net.labymod.api.client.gui.screen.widget.size.SizeType;
import net.labymod.api.client.gui.screen.widget.size.WidgetSide;
import net.labymod.api.client.gui.screen.widget.size.WidgetSize;
import net.labymod.api.client.gui.screen.widget.widgets.input.TextFieldWidget;
import net.labymod.api.client.gui.screen.widget.widgets.layout.list.VerticalListWidget;
import net.labymod.api.util.I18n;
import java.util.ArrayList;
import java.util.List;

@AutoWidget
@Link("shopgui.lss")
public class MainShopItemsWidget extends VerticalListWidget<MainShopHorizontalGroupWidget> {
  private static final int MIN_COLUMNS = 3;
  private static final int MAX_COLUMNS = 5;
  private static final float MIN_CARD_WIDTH = 64F;
  private static final float CARD_GAP = 8F;
  private static final float CARD_PADDING = 4F;

  private final ShopInterfaceActivity activity;

  public MainShopItemsWidget(ShopInterfaceActivity activity) {
    super();
    this.activity = activity;
  }

  @Override
  public void initialize(Parent parent) {
    super.initialize(parent);
    this.addId("main-shop-items-widget");
    Laby.labyAPI().minecraft().executeNextTick(this::refreshItems);
  }

  public void refreshItems() {
    Laby.labyAPI().minecraft().executeOnRenderThread(() -> {
      for (MainShopHorizontalGroupWidget row : new ArrayList<>(this.getChildren())) {
        this.removeChild(row);
      }
      float width = this.bounds().getWidth(BoundsType.INNER);
      int columns = columnsFor(width);
      float cardWidth = (width - CARD_GAP * (columns - 1)) / columns;
      List<MainShopItemWidget> items = buildItems();
      for (int i = 0; i < items.size(); i += columns) {
        List<MainShopItemWidget> rowItems = items.subList(i, Math.min(i + columns, items.size()));
        float rowHeight = 0F;
        for (MainShopItemWidget item : rowItems) {
          rowHeight = Math.max(rowHeight, item.preferredHeight());
        }
        for (MainShopItemWidget item : rowItems) {
          item.setSize(SizeType.ACTUAL, WidgetSide.WIDTH, WidgetSize.fixed(cardWidth - CARD_PADDING * 2));
          item.setSize(SizeType.ACTUAL, WidgetSide.HEIGHT, WidgetSize.fixed(rowHeight - CARD_PADDING * 2));
        }
        this.addChildInitialized(
            new MainShopHorizontalGroupWidget(rowItems.toArray(new MainShopItemWidget[0])));
      }
    });
  }

  private static int columnsFor(float width) {
    int columns = (int) ((width + CARD_GAP) / (MIN_CARD_WIDTH + CARD_GAP));
    return Math.max(MIN_COLUMNS, Math.min(MAX_COLUMNS, columns));
  }

  private List<MainShopItemWidget> buildItems() {
    TextFieldWidget searchField = activity.shopWidget.mainShopWidget.navWidget.searchField;
    String searchTerm = searchField == null ? "" : searchField.getText().toLowerCase();
    List<MainShopItemWidget> items = new ArrayList<>();
    for (CustomSellItem item : activity.customSellItems) {
      if (!searchTerm.isEmpty()
          && !item.getName().toLowerCase().contains(searchTerm)
          && !item.getType().toLowerCase().contains(searchTerm)) {
        continue;
      }
      List<String> finalLore = new ArrayList<>(item.getLore());
      if (!item.getEnchantments().isEmpty())
        // @LabyMod: The Displayname, lore and so on contains legacy color codes anyway.
        // We are not able to change that to relyable modern color codes.
        // So we just use them here too. It would make no difference if we would not.
        // If it breaks the displayname colors break anyway.
        finalLore.add("§e");
      for (Enchantment enchantment : item.getEnchantments()) {
        finalLore.add("§7" + enchantment.getDisplayName() + " " + enchantment.getDisplayLevel());
      }
      MainShopItemWidget itemWidget = new MainShopItemWidget(
          item.getName(),
          item.getIcon(),
          finalLore.toArray(new String[0]),
          "§8" + I18n.translate("ggbot.gui.shop.item", item.getType()),
          item.getPrice(),
          item.getQuantity()
      );
      itemWidget.onClick(() -> activity.shopWidget.cartShopWidget.addCartItem(item));
      items.add(itemWidget);
    }
    return items;
  }
}
