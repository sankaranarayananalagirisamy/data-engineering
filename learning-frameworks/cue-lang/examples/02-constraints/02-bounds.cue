// Numeric bounds are just values — combine with & anywhere you'd write a value.

port:        int & >=1 & <=65535
percentage:  number & >=0 & <=100
positive:    int & >0
nonNegFloat: float & >=0.0

// Concrete values must satisfy every constraint
port:        8080
percentage:  95
positive:    1
nonNegFloat: 0.0

// Try changing a value to see validation fail:
//   port: 70000     // out of range
//   port: -1        // out of range
//   percentage: 101 // out of range

// Run:
//   cue eval 02-bounds.cue
