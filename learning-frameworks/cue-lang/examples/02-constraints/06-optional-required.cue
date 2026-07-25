// Field-name modifiers control PRESENCE:
//   name:  T   → required
//   name?: T   → optional (may be absent; if present must satisfy T)
//   name!: T   → explicitly required (same effect as :, louder in docs)

server: {
	host:     string  // required
	port?:    int     // optional
	timeout!: string  // required, loudly
}

server: host:    "localhost"
server: timeout: "30s"
// server: port left unset — will simply not appear in output

// A required field with a DEFAULT: use `T | *D` at the value side.
// The field is still required in shape, but if unspecified, D is used.
cache: {
	backend:    "redis" | "memcached" | *"redis"
	maxEntries: int | *1000
}
// no explicit overrides → backend: "redis", maxEntries: 1000

// Run:
//   cue eval   06-optional-required.cue
//   cue export 06-optional-required.cue --out yaml
//
// Comment out `server: host: "localhost"` to see:
//   server.host: incomplete value string
