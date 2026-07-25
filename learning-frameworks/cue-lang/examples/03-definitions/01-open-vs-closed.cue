// Plain struct = OPEN → extra fields silently allowed.
// Definition (#Foo) = CLOSED → extra fields rejected. This catches typos.
// This is the #1 gotcha in CUE.

// ── OPEN (plain struct) ───────────────────────────────────────────────
Container: {
	name:  string
	image: string
}

// Extra field `typo` slips through — DANGEROUS.
webOpen: Container & {
	name:  "web"
	image: "nginx:1.25"
	typo:  true
}

// ── CLOSED (definition) ──────────────────────────────────────────────
#Container: {
	name:  string
	image: string
}

// Uncomment to see the typo caught:
//
// webClosed: #Container & {
// 	name:  "web"
// 	image: "nginx:1.25"
// 	typo:  true          // _|_ ERROR: field not allowed
// }

// ── EXPLICIT ESCAPE HATCH ────────────────────────────────────────────
// Use `...` to open a definition on purpose.
#OpenContainer: {
	name:  string
	image: string
	...
}
webExplicitOpen: #OpenContainer & {
	name:   "web"
	image:  "nginx:1.25"
	labels: {app: "web"} // allowed because of ...
}

// Run:
//   cue eval 01-open-vs-closed.cue
