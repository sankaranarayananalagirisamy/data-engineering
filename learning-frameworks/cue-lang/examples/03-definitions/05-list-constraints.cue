// List element constraints.

// Zero or more strings
tags: [...string]
tags: ["backend", "web", "prod"]

// At least one struct (min length 1)
#Container: {name: string, image: string}
containers: [#Container, ...#Container]
containers: [
	{name: "nginx", image: "nginx:1.25"},
]

// Exactly two strings
pair: [string, string]
pair: ["a", "b"]

// Fixed-length heterogeneous tuple
tuple: [string, int, bool]
tuple: ["hello", 42, true]

// Zero-length list is legal for [...T]:
empty: [...string]
empty: []

// Try these to see failures:
//   pair: ["a"]                       // wrong length
//   tuple: [42, "hello", true]        // wrong per-element type
//   containers: []                    // too short (min 1)

// Run:
//   cue eval 05-list-constraints.cue
