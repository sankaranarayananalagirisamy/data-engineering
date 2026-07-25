// Incomplete ≠ invalid.
//   cue eval  → happy with abstract values (int, >=1, etc.)
//   cue export → demands FULLY CONCRETE values (no `int` placeholders left)

name:  "web"
image: "nginx:1.25"

// `replicas` is CONSTRAINED but not concrete.
replicas: int & >=1 & <=10

// Run these back-to-back and note the difference:
//   cue eval   05-incomplete-vs-invalid.cue    # OK — shows replicas: >=1 & <=10 & int
//   cue export 05-incomplete-vs-invalid.cue    # ERROR: replicas is incomplete
//
// Then add this line and re-run cue export — it will succeed:
//   replicas: 3
