package de.ggbot.core.gui.shop.widgets.cart.item;

import net.labymod.api.client.gui.lss.property.annotation.AutoWidget;
import net.labymod.api.client.gui.screen.Parent;
import net.labymod.api.client.gui.screen.activity.Link;
import net.labymod.api.client.gui.screen.widget.widgets.layout.list.VerticalListWidget;
import java.util.List;
import java.util.function.Supplier;

@AutoWidget
@Link("shopgui.lss")
public class CartItemListWidget extends VerticalListWidget<CartItemWidget> {

  private final Supplier<List<CartItemWidget>> entries;

  public CartItemListWidget(Supplier<List<CartItemWidget>> entries) {
    this.entries = entries;
  }

  @Override
  public void initialize(Parent parent) {
    super.initialize(parent);
    for (CartItemWidget entry : entries.get()) {
      this.addChild(entry);
    }
  }
}
