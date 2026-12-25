package io.github.powergridapi.api;

import java.util.HashMap;
import java.util.Map;

/** Stored in PlacedComponent.customData. */
final class InstanceData {
    final Map<String, Object> elements = new HashMap<>();
    final Map<Class<?>, Object> state = new HashMap<>();
    boolean built;
    boolean initialized;
}