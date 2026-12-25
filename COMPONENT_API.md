# PowerGridAPI 0.6.0: Advanced Component API

## Define and register
`ComponentDefinition.builder()` takes `footprint(...)`, then `circuit(...)`, `behavior(...)`
or both (circuit is built first). `property(...)` adds a Power Grid component property.
Register with `PGComponents.register(name, definition)`.

Footprint pads define pins. `circuit.pin(i)` is pad `i`, `circuit.node()` is an internal node.
Connect them with `resistor`, `capacitor`, `inductor`, `diode`, `voltageSource`,
`currentSource`, `switchWire` and `transformer`.

To place a part in game, add a `component_items` data entry that maps it to an item.

## Lifecycle (`ComponentBehavior`)
| Hook | When |
|---|---|
| `build` | Every circuit build and rebuild. No level access yet. |
| `initialize` | Before the first tick after a build. Can run again after a rebuild. |
| `tick` | Each board tick, client and server. |
| `stateChanged` | When Power Grid reports changed state on a built component. |

Power Grid does not tell a component whether a build is the first one or a rebuild, and
has no removal callback. Electrical wires and nodes are cleared by Power Grid. For your own
external resources, poll `isInstalled()` as `examples/ComponentExample.java` does. It is
also false while the chunk is unloaded, and `initialize` runs again after a reload.

## `ComponentInstance`
- `get`, `set`: saved properties. `set` applies the range and syncs clients. Change state
  on the server.
- `state(type, factory)`: unsaved per-component data.
- `element(name, type)`: anything named with `circuit.label(name, element)`.
- `current(name)`, `voltageAcross(name)`, `power(name)`: labeled wires.
- `voltage(name)`: labeled node. Readings are empty when not simulated. Read on the server.
- `id`, `pos`, `level`, `isDestroyed`, `isInstalled`, `placed`.

## Changing parameters
Change a labeled upstream element in `stateChanged` (for example `setResistance`).
Changing which elements are connected needs a rebuild, which this API cannot trigger.
Also read properties in `build`, so saved values apply after a reload.

## Compatibility
Existing `ComponentDefinition`, `ModuleComponent` and `PGComponents` calls still work.
A definition without a behavior does not tick.