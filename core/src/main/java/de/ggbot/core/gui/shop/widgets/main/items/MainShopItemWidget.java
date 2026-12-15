package de.ggbot.core.gui.shop.widgets.main.items;

import de.ggbot.core.gui.botmenu.ItemIcon;
import de.ggbot.core.gui.botmenu.ItemIconWidget;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.gui.lss.property.annotation.AutoWidget;
import net.labymod.api.client.gui.screen.Parent;
import net.labymod.api.client.gui.screen.activity.Link;
import net.labymod.api.client.gui.screen.widget.SimpleWidget;
import net.labymod.api.client.gui.screen.widget.widgets.ComponentWidget;
import net.labymod.api.client.gui.screen.widget.widgets.layout.list.VerticalListWidget;
import java.util.ArrayList;
import java.util.List;

@AutoWidget
@Link("shopgui.lss")
public class MainShopItemWidget extends SimpleWidget {
  private static final int MAX_LORE_LINES = 8;
  private static final float BASE_HEIGHT = 80F;
  private static final float LORE_LINE_HEIGHT = 7F;

  private final List<Runnable> clickListeners = new ArrayList<>();
  private final String itemName;
  private final ItemIcon itemIcon;
  private final String[] itemLore;
  private final String itemType;
  private final float itemPrice;
  private final long itemCount;

  public MainShopItemWidget(String itemName, ItemIcon itemIcon, String[] itemLore, String itemType,
      float itemPrice, long itemCount) {
    this.itemName = itemName;
    this.itemIcon = itemIcon;
    this.itemLore = itemLore;
    this.itemType = itemType;
    this.itemPrice = itemPrice;
    this.itemCount = itemCount;
  }

  @Override
  public void initialize(Parent parent) {
    super.initialize(parent);
    this.addId("main-shop-item-widget");

    this.addChild(new ItemIconWidget(itemIcon).addId("main-shop-item-icon"));
    this.addChild(ComponentWidget.text(itemName).addId("main-shop-item-title"));
    VerticalListWidget<ComponentWidget> listWidget = new VerticalListWidget<>();
    listWidget.addId("main-shop-item-lore-container");
    this.addChild(listWidget);
    boolean truncated = itemLore.length > MAX_LORE_LINES;
    int shownLines = truncated ? MAX_LORE_LINES - 1 : itemLore.length;
    for (int i = 0; i < shownLines; i++) {
      listWidget.addChild(ComponentWidget.text(itemLore[i]).addId("main-shop-item-lore-line"));
    }
    if (truncated) {
      listWidget.addChild(ComponentWidget.text("…", NamedTextColor.GRAY)
          .addId("main-shop-item-lore-line"));
      this.setHoverComponent(fullDescription());
    }
    listWidget.addChild(ComponentWidget.text(itemType).addId("main-shop-item-type"));
    this.addChild(new MainShopItemPriceContainerWidget(itemPrice, itemCount)).addId("main-shop-item-price-container");

    this.setPressable(() -> {
      for (Runnable listener : clickListeners)
        listener.run();
    });
  }

  public void onClick(Runnable listener) {
    clickListeners.add(listener);
  }

  public float preferredHeight() {
    return BASE_HEIGHT + LORE_LINE_HEIGHT * Math.min(itemLore.length, MAX_LORE_LINES);
  }

  private Component fullDescription() {
    Component description = Component.text(itemName);
    for (String loreLine : itemLore) {
      description = description.append(Component.newline()).append(Component.text(loreLine));
    }
    return description.append(Component.newline()).append(Component.text(itemType));
  }
}
