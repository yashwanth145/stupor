package utilities;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

public final class Evidence {
    private static final Logger LOG = LogManager.getLogger(Evidence.class);
    private static final ThreadLocal<Note> NOTE = ThreadLocal.withInitial(Note::new);

    private Evidence() {
    }

    public static final class Note {
        public String id = "";
        public String module = "";
        public String expected = "";
        public String actual = "";
        public final List<String> steps = new ArrayList<>();
    }

    public static Note get() {
        return NOTE.get();
    }

    public static void reset() {
        NOTE.set(new Note());
    }

    public static void id(String id) {
        get().id = id == null ? "" : id;
    }

    public static void module(String module) {
        get().module = module == null ? "" : module;
    }

    public static void expected(String expected) {
        get().expected = expected == null ? "" : expected;
    }

    public static void actual(String actual) {
        get().actual = actual == null ? "" : actual;
        LOG.info("ACTUAL {}", Strings.clip(actual, 500));
    }

    public static void step(String step) {
        get().steps.add(step);
        LOG.info(step);
    }
}
