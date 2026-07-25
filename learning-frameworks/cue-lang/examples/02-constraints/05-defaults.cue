// Mark a default branch with *. If the field is otherwise unspecified,
// the * branch is picked automatically.

// Enum with default
loglevel: *"info" | "debug" | "warn" | "error"

// Number with fallback (bounded 1..10, defaults to 3)
replicas: int & >=1 & <=10 | *3

// String with default
namespace: *"default" | string

// Boolean with default
enabled: *true | false

// Nothing else pinned these fields → defaults apply.
// Run:
//   cue eval   05-defaults.cue    # shows the defaults
//   cue export 05-defaults.cue --out yaml
//
// Now add a specific value and the default is dropped:
//
//   loglevel: "debug"     // → "debug", not "info"
//   replicas: 5           // → 5,       not 3
