// A definition is a struct-shaped value whose name starts with #.
//   - Closed by default → typos are errors.
//   - Hidden from output → not emitted by cue export.
//   - Reusable — use its name wherever you'd write that shape.

#Container: {
	name:  string & =~"^[a-z0-9-]{1,63}$"
	image: string
	port:  int & >=1 & <=65535 | *80  // required in shape, defaulted to 80
}

// Two uses of the same definition
frontend: #Container & {
	name:  "web"
	image: "nginx:1.25"
}

backend: #Container & {
	name:  "api"
	image: "myorg/api:1.0"
	port:  8080
}

// Run:
//   cue eval   02-definition-basics.cue     # #Container itself is hidden
//   cue export 02-definition-basics.cue --out yaml
//
// Expect: frontend.port = 80 (default), backend.port = 8080 (override).
