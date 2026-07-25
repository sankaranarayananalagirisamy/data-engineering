// Disjunction (|) = "either A or B or ...". Powers enums and unions.

// Enum of allowed values (no default — must be specified)
protocol: "TCP" | "UDP" | "SCTP"
protocol: "TCP"

// Union of TYPES — the value may be either
idOrName: int | string
idOrName: 42
// idOrName: true   // _|_ bool is not in the union

// Compound: bounded number OR a specific string sentinel
retryPolicy: int & >=0 | "unlimited"
retryPolicy: "unlimited"

// Try setting these to invalid values:
//   protocol: "HTTP"      // not in the enum
//   idOrName: [1, 2, 3]   // list not in the union

// Run:
//   cue eval 04-disjunctions.cue
