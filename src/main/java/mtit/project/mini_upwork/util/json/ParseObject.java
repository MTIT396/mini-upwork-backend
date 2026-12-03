package mtit.project.mini_upwork.util.json;

public class ParseObject {
    public static <T> T parse(Object object, Class<T> clazz) {
        return clazz.cast(object);
    }
}
