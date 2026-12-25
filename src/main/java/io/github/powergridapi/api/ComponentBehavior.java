package io.github.powergridapi.api;

/**
 * Lifecycle hooks of a custom component. One behavior object is shared by every placed
 * component of a type, so keep per-component data in properties or in
 * {@link ComponentInstance#state}.
 */
public interface ComponentBehavior {

    /**
     * Called on every circuit build and rebuild, on client and server. The component is not
     * attached to a level yet: read properties here, but do not use the level or set values.
     */
    default void build(ComponentInstance component, CircuitContext circuit) {}

    /** Called before the first {@link #tick} that follows a build. */
    default void initialize(ComponentInstance component) {}

    /** Called each board tick, on client and server. */
    default void tick(ComponentInstance component) {}

    /** Called when Power Grid reports a state change of a built component. */
    default void stateChanged(ComponentInstance component) {}
}