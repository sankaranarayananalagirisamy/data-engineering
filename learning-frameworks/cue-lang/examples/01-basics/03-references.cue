// References are LEXICALLY scoped and field order does not matter.
// CUE is not top-down like Bash — you can reference a field before it appears.

pod: {
	image:   "nginx:" + version // uses sibling `version` (defined below)
	version: "1.25"
	name:    "web"
}

// References can reach OUTWARD through enclosing scopes.
env: "prod"
service: {
	// `name` binds to the sibling below; `env` reaches out to the top level.
	fullName: name + "-" + env
	name:     "api"
}

// A field with the same name in a NESTED struct shadows the outer one:
outer: {
	value: "outer-value"
	inner: {
		value:      "inner-value"
		echoInner:  value       // → "inner-value" (closest binding wins)
	}
}

// Run:
//   cue eval 03-references.cue
