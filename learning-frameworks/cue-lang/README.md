# CUE Learning Examples

Runnable [CUE](https://cuelang.org/) examples that mirror the four-module tutorial
we walked through:

1. **Basics** — the mental model, syntax, unification, references.
2. **Constraints** — the vocabulary of types, bounds, regex, disjunctions, defaults.
3. **Definitions** — reusable, closed schemas + pattern constraints + composition.
4. **Validation** — validating real YAML with `cue vet`.
5. **Generation** *(bonus)* — using the same schema to emit configs.

Each `.cue` file is standalone: read the comments, run the command at the bottom,
edit values to break things on purpose, and see what CUE says.

Companion cheat sheet: [`learning-summary/cue-lang-schemas-cheatsheet.md`](../../learning-summary/cue-lang-schemas-cheatsheet.md).

---

## Prerequisites

Install the `cue` CLI: <https://cuelang.org/docs/install/>.

Verify:

```powershell
cue version
```

Should print something like `cue version v0.10.x`.

---

## Layout

```
cue-lang/
├── README.md                 ← you are here
├── examples/
│   ├── 01-basics/            ← Module 1
│   ├── 02-constraints/       ← Module 2
│   ├── 03-definitions/       ← Module 3
│   ├── 04-validation/        ← Module 4 (schema.cue + *.yaml)
│   └── 05-generation/        ← Module 5 (bonus)
│
├── pod.cue                   ← your existing scratchpad (untouched)
├── constraints.cue           ← your existing scratchpad (untouched)
└── manifest/                 ← your existing scratchpad (untouched)
```

Change into a module folder before running the commands; CUE resolves paths
relative to the current directory.

---

## The five commands you'll use

| Command | Purpose |
| --- | --- |
| `cue fmt FILE.cue` | Canonical formatting (run before commit) |
| `cue eval FILE.cue` | Evaluate + unify + show the value (abstract values OK) |
| `cue export FILE.cue --out yaml` | Emit as YAML (requires fully concrete values) |
| `cue export -e NAME FILE.cue --out yaml` | Export just one top-level value |
| `cue vet -d '#Def' DATA.yaml SCHEMA.cue` | Validate a YAML/JSON file against `#Def` |

Every example file has a `// Run:` block at the bottom with the exact
command(s) that apply to it.

---

## Module 1 — Basics (`examples/01-basics/`)

Change into the folder first:

```powershell
cd examples/01-basics
```

| File | Concept | Command |
| --- | --- | --- |
| `01-hello.cue` | JSON is CUE; top-level struct, comments | `cue eval 01-hello.cue` <br> `cue export 01-hello.cue --out yaml` |
| `02-unification.cue` | `&` unifies values, moves down the lattice | `cue eval 02-unification.cue` |
| `03-references.cue` | Lexical scope, order-independent, shadowing | `cue eval 03-references.cue` |
| `04-fields-unify.cue` | Same-name fields **unify**, not overwrite | `cue eval 04-fields-unify.cue` |
| `05-incomplete-vs-invalid.cue` | `cue eval` OK on abstract; `cue export` needs concrete | `cue eval 05-incomplete-vs-invalid.cue` <br> `cue export 05-incomplete-vs-invalid.cue` |

Try uncommenting the `_|_` examples in each file — the error messages are the
fastest teacher CUE has.

---

## Module 2 — Constraints (`examples/02-constraints/`)

```powershell
cd examples/02-constraints
```

| File | Concept | Command |
| --- | --- | --- |
| `01-primitives.cue` | `bool`, `int`, `float`, `number`, `string`, `bytes`, `null`, `_` | `cue eval 01-primitives.cue` |
| `02-bounds.cue` | Numeric bounds (`>=`, `<=`, `>`, `<`) | `cue eval 02-bounds.cue` |
| `03-regex.cue` | `=~` and `!~` on strings | `cue eval 03-regex.cue` |
| `04-disjunctions.cue` | `A \| B` for enums and unions | `cue eval 04-disjunctions.cue` |
| `05-defaults.cue` | `*` marks the default branch | `cue eval 05-defaults.cue` <br> `cue export 05-defaults.cue --out yaml` |
| `06-optional-required.cue` | Field modifiers `?:`, `!:`, `T \| *D` | `cue eval 06-optional-required.cue` |

---

## Module 3 — Definitions, patterns, composition (`examples/03-definitions/`)

```powershell
cd examples/03-definitions
```

| File | Concept | Command |
| --- | --- | --- |
| `01-open-vs-closed.cue` | Plain struct = open (silent typos), `#Foo` = closed | `cue eval 01-open-vs-closed.cue` |
| `02-definition-basics.cue` | Reusing `#Container` across services | `cue eval 02-definition-basics.cue` <br> `cue export 02-definition-basics.cue --out yaml` |
| `03-pattern-constraints.cue` | `[string]: T` and constrained key patterns | `cue eval 03-pattern-constraints.cue` |
| `04-reference-vs-embed.cue` | `x: #Def` vs `x: { #Def, more }` | `cue eval 04-reference-vs-embed.cue` |
| `05-list-constraints.cue` | `[...T]`, `[T, ...T]`, fixed tuples | `cue eval 05-list-constraints.cue` |
| `06-composition.cue` | Full mini Pod schema, all Module 3 ideas combined | `cue eval 06-composition.cue` <br> `cue export -e myPod 06-composition.cue --out yaml` |

The typo-catching demo in `01-open-vs-closed.cue` is the single most important
thing in this module — run it, then uncomment the "closed" block and re-run.

---

## Module 4 — Validate real YAML (`examples/04-validation/`)

```powershell
cd examples/04-validation
```

| File | Role |
| --- | --- |
| `schema.cue` | The `#Pod` definition used for validation |
| `valid-pod.yaml` | Passes validation |
| `invalid-pod.yaml` | Deliberately breaks several rules |

Commands:

```powershell
# Valid manifest — expect: no output, exit code 0
cue vet -d '#Pod' valid-pod.yaml schema.cue

# Invalid manifest — expect: several errors, non-zero exit
cue vet -d '#Pod' invalid-pod.yaml schema.cue
```

Example error output you should see for `invalid-pod.yaml`:

```
metadata.name: invalid value "Web-Server" (does not match =~"^[a-z0-9]…$")
metadata.labels.replicas: conflicting values 3 and string (mismatched types int and string)
spec.containers[0].ports[0].containerPort: invalid value 70000 (out of bound <=65535)
spec.containers[0].ports[0].protocol: 4 errors in empty disjunction
spec.containers[1].name: invalid value "BadName" (does not match =~"^[a-z0-9]…$")
```

Read the error paths (`spec.containers[0].ports[0].containerPort`) backwards
to find the offending line in the YAML.

To validate a whole folder in CI:

```powershell
cue vet -d '#Pod' *.yaml schema.cue
```

---

## Module 5 — Generate configs from CUE (`examples/05-generation/`)

```powershell
cd examples/05-generation
```

| File | What it shows | Command |
| --- | --- | --- |
| `services.cue` | Three services from one `#Service` shape; defaults auto-applied | `cue export -e web services.cue --out yaml` <br> `cue export -e api services.cue --out yaml` <br> `cue export -e worker services.cue --out yaml` |
| `deployment.cue` | K8s Deployment where labels/selector/container-name all flow from one source of truth | `cue export -e web deployment.cue --out yaml` |

`worker` in `services.cue` is worth staring at — it only specifies `name` and
`image`; every other field appears in the YAML output because the schema fills
in defaults automatically.

---

## Fast experimentation loop

While working through an example, this loop is your best friend:

```powershell
# 1. Look at the current value
cue eval FILE.cue

# 2. Try to produce concrete output (catches "incomplete" issues)
cue export FILE.cue --out yaml

# 3. Format on save
cue fmt FILE.cue
```

For validation examples, swap step 2 for:

```powershell
cue vet -d '#Def' DATA.yaml SCHEMA.cue
```

---

## Suggested learning order

1. Work through `01-basics/` in file order — internalize unification.
2. Do `02-constraints/` — this is where you start writing "schema-shaped" CUE.
3. `03-definitions/` — the payoff; `01-open-vs-closed` and `04-reference-vs-embed`
   are the ones people trip on most.
4. `04-validation/` — hook the schema to real YAML; break the invalid file in
   new ways and watch what CUE reports.
5. `05-generation/` — same schema, opposite direction: emit configs.

Once all five feel comfortable, the natural next step is `cue cmd` and tool
files (`*_tool.cue`) for writing multiple output files per run — that's the
piece that replaces Helm/Kustomize for real Kubernetes workflows.

---

## Related files in this repo

- Cheat sheet: [`learning-summary/cue-lang-schemas-cheatsheet.md`](../../learning-summary/cue-lang-schemas-cheatsheet.md)
- Your scratchpad: `pod.cue`, `constraints.cue`, `manifest/pod.cue`, `manifest/valid.yaml`
