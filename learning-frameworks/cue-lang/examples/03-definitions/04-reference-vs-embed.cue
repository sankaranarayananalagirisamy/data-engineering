// REFERENCE: `x: #Def`             → x IS a #Def. Closed to #Def's fields only.
// EMBED:     `x: { #Def, more }`   → x INCLUDES #Def's fields AND explicitly-added ones.

#Meta: {
	name:      string
	namespace: *"default" | string
}

// ── REFERENCE ─────────────────────────────────────────────────────────
pod1: {
	metadata: #Meta & {
		name: "web"
		// owner: "team-a"   // _|_ ERROR: field not allowed (closed)
	}
}

// ── EMBED ────────────────────────────────────────────────────────────
pod2: {
	metadata: {
		#Meta                 // embedded — no field name
		name:  "web"
		owner: "team-a"       // ✓ allowed — explicitly written here
	}
}

// ── COMPOSING MULTIPLE DEFINITIONS ────────────────────────────────────
// GOTCHA: unifying multiple CLOSED definitions with `&` conjoins their
// close constraints. #A says "only my fields"; #B says "only my fields";
// their unification says "only fields in both" — which is empty for
// disjoint schemas. So `#A & #B` REJECTS everything below:
//
//   #A: {x: int}
//   #B: {y: int}
//   r: #A & #B & {x: 1, y: 2}      // _|_ field not allowed for x AND y
//
// The idiomatic way to compose multiple definitions is EMBEDDING.

#Timestamped: {createdAt: string, updatedAt: string}
#Named:       {name: string}

// Embed-style composition: fields written directly in the enclosing
// struct AND fields from each embedded definition are all allowed.
record: {
	#Timestamped
	#Named
	id:        1                // extra field, explicitly added here ✓
	name:      "alice"
	createdAt: "2025-01-01"
	updatedAt: "2025-01-02"
}

// If you need a NEW reusable schema that combines two others,
// promote it to its own definition and use embedding inside it:
#Record: {
	#Timestamped
	#Named
	id: int
}

byRecord: #Record & {
	id:        2
	name:      "bob"
	createdAt: "2025-01-03"
	updatedAt: "2025-01-04"
}

// Run:
//   cue eval   04-reference-vs-embed.cue
//   cue export 04-reference-vs-embed.cue --out yaml
