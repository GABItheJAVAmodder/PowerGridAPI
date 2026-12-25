package io.github.powergridapi.api;

/** Describes what is inside a module. Called each time the board's circuit is built. */
@FunctionalInterface
public interface Circuit {
    void build(CircuitContext circuit);
}
