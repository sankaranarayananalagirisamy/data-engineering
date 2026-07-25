// String constraints via regex.
//   =~ "regex"   → must match
//   !~ "regex"   → must NOT match

// DNS-1123 label — Kubernetes name style
name: string & =~"^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?$"

// Shell environment variable name
envVar: string & =~"^[A-Z_][A-Z0-9_]*$"

// Not a reserved username
notReserved: string & !~"^(admin|root)$"

// Concrete values that satisfy all three
name:        "web-1"
envVar:      "DATABASE_URL"
notReserved: "alice"

// Try changing values to see rejections:
//   name: "Web"        // capital → fails DNS-1123 regex
//   envVar: "foo"      // lowercase → fails
//   notReserved: "root" // matches reserved list

// Run:
//   cue eval 03-regex.cue
