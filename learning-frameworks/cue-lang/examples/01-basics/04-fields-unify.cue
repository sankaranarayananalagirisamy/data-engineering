// Same-name fields UNIFY, they do not overwrite.
// This is how schema + data compose: constraints and data live side by side.

// Pretend these three lines came from three different sources
// (schema.cue, defaults.cue, data.yaml). They all unify:
replicas: int
replicas: >=1 & <=10
replicas: 3          // → 3 (satisfies int, >=1, <=10)

// Order does not matter — abstract can come after concrete
timeout: 30
timeout: int
timeout: >=0

// Two CONCRETE conflicting values → _|_
// Uncomment to see the error:
//
// port: 8080
// port: 9090

// Run:
//   cue eval 04-fields-unify.cue
