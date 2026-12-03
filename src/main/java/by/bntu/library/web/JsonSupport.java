package by.bntu.library.web;

import by.bntu.library.exception.ValidationException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonSyntaxException;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Единственная точка использования Gson: преобразование DTO <-> JSON. */
public final class JsonSupport {

    /** Адаптер для java.time.LocalDate (ISO-8601). */
    private static final class LocalDateAdapter
            implements JsonSerializer<LocalDate>, JsonDeserializer<LocalDate> {

        @Override
        public JsonElement serialize(LocalDate src, Type type, JsonSerializationContext context) {
            return new JsonPrimitive(src.toString());
        }

        @Override
        public LocalDate deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
            return LocalDate.parse(json.getAsString());
        }
    }

    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .create();

    public String toJson(Object value) {
        return gson.toJson(value);
    }

    public <T> T fromJson(String body, Class<T> type) {
        try {
            T value = gson.fromJson(body, type);
            if (value == null) {
                throw new ValidationException("Тело запроса пустое");
            }
            return value;
        } catch (JsonSyntaxException | DateTimeParseException | NumberFormatException e) {
            throw new ValidationException("Некорректный формат данных запроса");
        }
    }
}
