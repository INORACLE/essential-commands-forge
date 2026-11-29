package com.fibermc.essentialcommands.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

/** Listener list standing in for the loader event API. */
public final class Event<T> {
    private final List<T> listeners = new CopyOnWriteArrayList<>();
    private final Class<?> listenerType;
    private Function<T[], T> invokerFactory;

    private Event(Class<?> listenerType) {
        this.listenerType = listenerType;
    }

    public static <T> Event<T> create() {
        return new Event<>(Object.class);
    }

    public static <T> Event<T> createArrayBacked(Class<?> listenerType, Function<T[], T> invokerFactory) {
        Event<T> event = new Event<>(listenerType);
        event.invokerFactory = invokerFactory;
        return event;
    }

    public void register(T listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    @SuppressWarnings("unchecked")
    public T invoker() {
        if (invokerFactory == null) {
            throw new IllegalStateException("Event created without an invoker factory");
        }
        Object array = java.lang.reflect.Array.newInstance(listenerType, listeners.size());
        return invokerFactory.apply((T[]) listeners.toArray((T[]) array));
    }
}
