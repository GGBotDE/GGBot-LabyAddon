package de.ggbot.core.gui.shop.widgets.cart.item;

import net.labymod.api.client.gui.lss.property.annotation.AutoWidget;
import net.labymod.api.client.gui.screen.Parent;
import net.labymod.api.client.gui.screen.key.InputType;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.gui.screen.widget.SimpleWidget;
import net.labymod.api.client.gui.screen.widget.widgets.ComponentWidget;
import java.util.ArrayList;
import java.util.List;

@AutoWidget
public class CartCountInputWidget extends SimpleWidget {
  private static final int MAX_DIGITS = 5;

  private final List<Runnable> changeListeners = new ArrayList<>();
  private ComponentWidget textWidget;
  private String text = "1";

  @Override
  public void initialize(Parent parent) {
    super.initialize(parent);
    this.textWidget = ComponentWidget.text(text).addId("cart-count-input-text");
    this.addChild(textWidget);
  }

  public String getText() {
    return text;
  }

  public void setText(String text) {
    this.text = text;
    if (textWidget != null) {
      textWidget.setText(text);
    }
  }

  public void onChanged(Runnable listener) {
    changeListeners.add(listener);
  }

  @Override
  protected boolean shouldFocusOnClick() {
    return true;
  }

  @Override
  public boolean charTyped(Key key, char character) {
    if (!isFocused() || !Character.isDigit(character)) {
      return super.charTyped(key, character);
    }
    if (text.length() < MAX_DIGITS) {
      update(text + character);
    }
    return true;
  }

  @Override
  public boolean keyPressed(Key key, InputType type) {
    if (isFocused() && key == Key.BACK) {
      if (!text.isEmpty()) {
        update(text.substring(0, text.length() - 1));
      }
      return true;
    }
    return super.keyPressed(key, type);
  }

  private void update(String newText) {
    setText(newText);
    for (Runnable listener : changeListeners) {
      listener.run();
    }
  }
}
