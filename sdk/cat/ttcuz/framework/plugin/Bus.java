package cat.ttcuz.framework.plugin;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Plugins talking to each other (API 5, permission "events"): named messages any plugin can post and listen to,
 * questions with an answer, and services one plugin provides for the others. Listeners run on the main thread and
 * go when their plugin stops.
 */
public final class Bus {
    /** Told about a message: its name and value. */
    public interface Listener { void on(String name, Object value); }
    /** Answers a question: the value asked with, the answer back. */
    public interface Responder { Object answer(Object value) throws Exception; }
    /** Gets the answer to request(): null when nobody answers. */
    public interface Answer { void answer(Object value); }

    private static final Map<String, List<Object[]>> listeners = new ConcurrentHashMap<>();
    private static final Map<String, Object[]> responders = new ConcurrentHashMap<>();
    private static final Map<String, Object[]> services = new ConcurrentHashMap<>();

    private final PluginContext owner;

    Bus(PluginContext owner) { this.owner = owner; }

    public void on(String name, Listener listener) {
        listeners.computeIfAbsent(name, k -> new CopyOnWriteArrayList<>()).add(new Object[]{owner.id, listener});
    }

    /** Stops listening to a name (every listener of this plugin on it). */
    public void off(String name) {
        List<Object[]> list = listeners.get(name);
        if (list != null) for (Object[] one : list) if (owner.id.equals(one[0])) list.remove(one);
    }

    /** Hands a message to every plugin listening to its name (this one too). */
    public void post(final String name, final Object value) {
        List<Object[]> list = listeners.get(name);
        if (list == null) return;
        for (final Object[] one : list) owner.ui(() -> {
            try { ((Listener) one[1]).on(name, value); } catch (Throwable error) { owner.log("bus " + name + ": " + error); }
        });
    }

    /** Answers questions asked under this name; one plugin answers a name. */
    public void answer(String name, Responder responder) { responders.put(name, new Object[]{owner.id, responder}); }

    /** Asks whoever answers this name; the answer comes on the main thread, null when nobody does. */
    public void request(final String name, final Object value, final Answer answer) {
        final Object[] who = responders.get(name);
        owner.away(() -> {
            Object result = null;
            if (who != null) try { result = ((Responder) who[1]).answer(value); } catch (Throwable error) { owner.log("bus request " + name + ": " + error); }
            final Object got = result;
            owner.ui(() -> answer.answer(got));
        });
    }

    /** A service for the other plugins under a name ("com.me.player"). */
    public void provide(String name, Object service) { services.put(name, new Object[]{owner.id, service}); }

    /** Another plugin's service, if it is running and of this type; else null. */
    public <T> T use(String name, Class<T> type) {
        Object[] one = services.get(name);
        return one != null && type.isInstance(one[1]) ? type.cast(one[1]) : null;
    }

    /** Everything a stopped plugin left here goes. */
    static void forget(String plugin) {
        for (List<Object[]> list : listeners.values()) for (Object[] one : list) if (plugin.equals(one[0])) list.remove(one);
        responders.values().removeIf(one -> plugin.equals(one[0]));
        services.values().removeIf(one -> plugin.equals(one[0]));
    }
}
