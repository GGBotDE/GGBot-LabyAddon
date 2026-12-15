package de.ggbot.core.gui.shop.widgets.cart.item;

import net.labymod.api.client.gui.lss.property.annotation.AutoWidget;
import net.labymod.api.client.gui.screen.Parent;
import net.labymod.api.client.gui.screen.widget.AbstractWidget;
import net.labymod.api.client.gui.screen.widget.Widget;
import java.util.ArrayList;
import java.util.List;

/**
 * A numeric count field with up/down arrows for choosing an item quantity.
 */
@AutoWidget
public class CartCountSelectionWidget extends AbstractWidget<Widget> {
  private final List<Runnable> changeListeners = new ArrayList<>();

  public CartCountInputWidget countField;

  @Override
  public void initialize(Parent parent) {
    super.initialize(parent);
    this.addId("cart-count-selection-widget");

    String previousCount = countField == null ? "1" : countField.getText();
    countField = new CartCountInputWidget();
    countField.addId("cart-count-selection-textfield");
    countField.setText(previousCount);
    countField.onChanged(this::fireChangeListeners);
    this.addChild(countField);

    CartCountSelectionArrowsWidget arrowsWidget = new CartCountSelectionArrowsWidget();
    this.addChild(arrowsWidget);

    arrowsWidget.upArrow.setPressable(() -> {
      int count = currentCount();
      count++;
      countField.setText(String.valueOf(count));
      fireChangeListeners();
    });
    arrowsWidget.downArrow.setPressable(() -> {
      int count = currentCount();
      if (count > 1) {
        count--;
        countField.setText(String.valueOf(count));
        fireChangeListeners();
      }
    });
  }

  private int currentCount() {
    String text = countField.getText();
    if (text == null || text.isEmpty()) {
      return 1;
    }
    try {
      return Integer.parseInt(text);
    } catch (NumberFormatException e) {
      return 1;
    }
  }

  private void fireChangeListeners() {
    for (Runnable listener : changeListeners) {
      listener.run();
    }
  }

  public void onChanged(Runnable listener) {
    changeListeners.add(listener);
  }
}
