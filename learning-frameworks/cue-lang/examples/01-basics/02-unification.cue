// Types are values. `&` unifies two values → a value satisfying BOTH.
// Unification moves DOWN the lattice: from _ (top) toward concrete values.

a: int & 5             // int intersected with the value 5           → 5
b: >=0 & <=10 & 7      // bounded range intersected with 7            → 7
c: string & "hello"    // string intersected with "hello"             → "hello"
d: number & 3.14       // any number intersected with 3.14            → 3.14

// You can layer a constraint on top of a concrete value:
port: int & >=1 & <=65535
port: 8080             // final value: 8080

// Try uncommenting each of these one at a time to see contradictions (_|_):
//
// bad1: int & "hello"    // conflicting types: int vs string
// bad2: >=10 & <=5       // empty range
// bad3: int & 3.0        // int and float are DISJOINT (3.0 is float)

// Run:
//   cue eval 02-unification.cue
