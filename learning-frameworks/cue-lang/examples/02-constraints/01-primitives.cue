// The built-in primitive types.

flagBool: bool
whole:    int
frac:     float
either:   number   // int | float
text:     string
bin:      bytes
opt:      null
anything: _        // top: any value at all

// Concrete assignments (unify with the type constraints above)
flagBool: true
whole:    42
frac:     3.14
either:   7                    // int fits in `number`
text:     "hello"
bin:      'byte-string'        // SINGLE quotes = bytes literal
opt:      null
anything: {any: "shape"}       // top accepts absolutely anything

// Uncomment to see the disjoint-numerics trap:
//   intFloat: int & 3.0        // _|_ (3.0 is float, not int)

// Run:
//   cue eval   01-primitives.cue
//   cue export 01-primitives.cue --out yaml
