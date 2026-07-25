// Pattern constraints [<name-pattern>]: <value-constraint>
// constrain fields whose NAMES you don't know ahead of time.

// Any string key → string value (ConfigMap-like)
#ConfigData: [string]: string

// Constrain the KEYS too — env vars must look like SHELL_STYLE
#EnvVars: [=~"^[A-Z_][A-Z0-9_]*$"]: string

// Combine named fields with a pattern constraint
#Metadata: {
	name:      string                // required, NAMED
	namespace: *"default" | string   // named with default
	labels?:   [string]: string      // pattern — any label keys allowed
	// NOTE: `labels?:` on the FIELD NAME makes it optional;
	//       the pattern alone does NOT make it required.
}

// Samples
config: #ConfigData & {
	"app.name":  "web"
	"log.level": "info"
}

env: #EnvVars & {
	DATABASE_URL: "postgres://..."
	API_KEY:      "secret"
	// "bad-name": "x"     // _|_ does not match ^[A-Z_][A-Z0-9_]*$
}

meta: #Metadata & {
	name: "web"
	labels: {app: "web", tier: "frontend"}
}

// Run:
//   cue eval   03-pattern-constraints.cue
//   cue export 03-pattern-constraints.cue --out yaml
