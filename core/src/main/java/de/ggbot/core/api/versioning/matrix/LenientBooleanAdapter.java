package de.ggbot.core.api.versioning.matrix;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;

final class LenientBooleanAdapter extends TypeAdapter<Boolean> {

  @Override
  public void write(JsonWriter out, Boolean value) throws IOException {
    out.value(value);
  }

  @Override
  public Boolean read(JsonReader in) throws IOException {
    if (in.peek() == JsonToken.NUMBER) {
      return in.nextDouble() != 0D;
    }
    return in.nextBoolean();
  }
}
