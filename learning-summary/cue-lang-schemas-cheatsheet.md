# CUE (Configure · Unify · Execute) — Interview Cheat Sheet

Quick-reference for config/schema interviews. Scan top-to-bottom; each section is a decision aid.

---

## 1. Fundamentals

- **CUE is** a superset of JSON where **types are values** and combining values is called **unification (**`&`**)**. One language for data, schemas, defaults, and validation.
- **When to use**: replacing hand-rolled YAML + JSON Schema, Helm/Kustomize/Jsonnet, or ad-hoc `if/else` config generation. Any place where "many configs share a shape."
- **When NOT to use**: pure runtime logic (it's not a general-purpose PL), or when your team can't invest in learning a new mental model.

**The one big idea — the lattice**

```
top (_)          "anything at all"
 └─ int          "any integer"
     └─ >=0      "any non-negative integer"
         └─ 5    "exactly 5" (concrete)
             └─ _|_   bottom = contradiction (impossible value)
```

- Unification `&` moves values **down** the lattice (narrower / more specific, never wider).
- A **schema is just a less-specific value** that data will be unified against. No separate schema language.
- Validation = "does `data & schema` produce `_|_`?"

**Order of specificity**

```
_   >   int   >   >=0   >   5   >   _|_
(most permissive)                (impossible)
```

**Eval vs export vs vet (know cold)**


| Command                        | What it does                 | Requires concrete?               |
| ------------------------------ | ---------------------------- | -------------------------------- |
| `cue fmt`                      | Canonical formatting         | No                               |
| `cue eval`                     | Evaluate + unify + check     | **No** — abstract values allowed |
| `cue export`                   | Emit as JSON/YAML            | **Yes** — fully concrete         |
| `cue vet data.yaml schema.cue` | Validate data against schema | Yes                              |
| `cue import data.yaml`         | YAML/JSON → CUE              | —                                |
| `cue def --out openapi`        | CUE → OpenAPI/JSON Schema    | —                                |


**Trap**: `cue eval` succeeds where `cue export` fails. If a field is still `int` (not `5`), that's **incomplete, not invalid**. Different fix.

---



## 2. Basic Syntax

**Every JSON file is a valid CUE file.**

```cue
apiVersion: "v1"
kind:       "Pod"
metadata: name: "web"        // shorthand for nested single field
spec: {
    replicas: int & >=1 & <=10   // constraint; not yet concrete
    image:    "nginx:" + version // references sibling
    version:  "1.25"             // order-independent
}
```

- No `{}` at top level; braces optional around single-field paths.
- Field-name quotes optional for identifiers.
- **No mutation.** `x: 5` then `x: 6` → `_|_`. Same-name fields are **unified**, not overwritten. `x: int` + `x: 5` → `x: 5` ✓.
- References are **lexically scoped** (sibling first, then outward).
- `//` line comments; `_foo` = hidden field (not emitted).

**Package files** — many `.cue` files with the same `package foo` header act as **one big value** at eval time. That's how real projects organize schemas.

---



## 3. Constraint Vocabulary (the language of schemas)

**Primitive types**: `bool`, `int`, `float`, `number` (int|float), `string`, `bytes`, `null`, `_` (top), `_|_` (bottom).

- `int` and `float` are **disjoint**: `int & 3.0` → `_|_`.
- `null` (present, null) ≠ missing (`?:`).

**Bounds & regex** (constraints are values → write them anywhere)

```cue
port:        int & >=1 & <=65535
percentage:  number & >=0 & <=100
name:        string & =~"^[a-z][a-z0-9-]{0,62}$"     // regex match
notReserved: string & !~"^(admin|root)$"             // regex no-match
```

**Disjunctions — enums, either/or, defaults**

```cue
protocol: "tcp" | "udp" | "sctp"          // enum (required to specify)
protocol: *"tcp" | "udp" | "sctp"         // enum with default (marked with *)
replicas: int & >=1 & <=10 | *3           // range OR fallback 3
```

- `*` marks the **default branch**; used when nothing else pins the field down.
- No `*` → an unspecified enum field is *incomplete*; `cue export` fails.

**Field-name modifiers (presence)**


| Syntax         | Meaning                                            |
| -------------- | -------------------------------------------------- |
| `name: T`      | Required, must satisfy `T`                         |
| `name?: T`     | Optional; if present must satisfy `T`              |
| `name!: T`     | Explicitly required (louder docs)                  |
| `name: T | *D` | Required in shape, defaulted to `D` if unspecified |


**Rule of thumb**

- `?:` when the field should be **absent** when unset (e.g. `nodeSelector`).
- `... | *D` when the field is conceptually always present with a fallback (e.g. `replicas: int | *1`).
- `!:` in shared schemas so consumers get a clear "must fill in" error.

---



## 4. Definitions, Pattern Constraints & Composition



### Definitions — `#Foo`

```cue
#Container: {
    name:  string & =~"^[a-z0-9-]{1,63}$"
    image: string
    ports?: [...{ containerPort: int & >=1 & <=65535, protocol: *"TCP" | "UDP" | "SCTP" }]
}
```

- **Closed by default** — unknown fields → `_|_`. This is what catches typos.
- **Hidden from output** — `cue export` never emits `#Foo` itself.
- **Reusable as a value** — `web: #Container & { name: "web", image: "nginx" }`.



### Open vs closed — the #1 gotcha


| Form                             | Extra field allowed?               |
| -------------------------------- | ---------------------------------- |
| `Foo: { a: int }` (plain struct) | ✓ **allowed silently** — dangerous |
| `#Foo: { a: int }` (definition)  | ✗ error — typo caught              |
| `#Foo: { a: int, ... }`          | ✓ allowed (explicit escape hatch)  |
| `close({ a: int })`              | ✗ closed on demand                 |


**Rule**: for anything meant to validate → **always definitions**. Plain structs silently accept typos.

### Pattern constraints — unknown field names

```cue
labels?: [string]: string                             // any keys, string vals
labels?: [=~"^[a-z0-9]([-.]?[a-z0-9]){0,61}$"]: string  // constrain keys too
```

Named fields "win" for their key; the pattern applies to the rest. Pattern alone does **not** make the field required — use `?:` explicitly.

### Reference vs embed


| Form                                    | Meaning                                                      | Extra fields at use site?               |
| --------------------------------------- | ------------------------------------------------------------ | --------------------------------------- |
| `metadata: #Meta` (reference)           | `metadata` **is** a `#Meta`                                  | ✗ closed to `#Meta`'s fields only       |
| `metadata: { #Meta, extra: T }` (embed) | Struct **includes** `#Meta`'s fields + explicitly added ones | ✓ new fields you write here are allowed |


**Embed = inline "extends"**. Compose multiple: `record: { #Timestamped, #Named, id: int }`.

### List constraints

```cue
containers: [...#Container]              // 0 or more
containers: [#Container, ...#Container]  // at least 1
pair:       [string, string]             // exactly 2
tuple:      [string, int, bool]          // fixed heterogeneous
```

---



## 5. Applying Schemas — `cue vet`, `import`, `export`

**Two-file workflow**

```
mydir/
├── schema.cue    # #Pod, #Container, ...
└── pod.yaml      # actual data
```

```bash
cue vet -d '#Pod' pod.yaml schema.cue     # validate data against a specific def
cue vet -d '#Pod' manifests/*.yaml schema.cue   # whole folder; non-zero exit on failure
```

- `-d '#Pod'` **is almost always what you want** — treats the entire data file as a `#Pod`. Without it, unification is at the file-top level only.
- Error paths (`spec.containers[0].ports[0].containerPort`) point to the exact field — read them backwards to locate the offending line.

**Example — schema catches real mistakes**

```yaml
metadata:
  name: Web        # capital → fails =~"^[a-z0-9-]+$"
  labels:
    replicas: 3    # int → conflicts with `[string]: string`
```

```
metadata.name: invalid value "Web" (does not match =~"^[a-z0-9]…$")
metadata.labels.replicas: conflicting values 3 and string (mismatched types int and string)
```

**Bootstrap from existing configs**

```bash
cue import pod.yaml         # writes pod.cue in CUE syntax
# then progressively add #Pod, #Container, constraints on top
```

**Generate configs FROM CUE** (schemas double as templating engine)

```cue
myPod: #Pod & {
    metadata: name: "web"
    spec: containers: [{ name: "nginx", image: "nginx:1.25", ports: [{ containerPort: 80 }] }]
}
```

```bash
cue export -e myPod --out yaml
# → emits full YAML, defaults (protocol: TCP, replicas, etc.) filled in automatically
```

**Multiple output files / codegen trees** → CUE **tool files** (`*_tool.cue`) invoked via `cue cmd`. That's the layer that replaces Helm.

---

## 6. Common Pitfalls & Defenses


| Pitfall                                                | Symptom                                          | Defense                                                                                     |
| ------------------------------------------------------ | ------------------------------------------------ | ------------------------------------------------------------------------------------------- |
| **Open struct** where you meant validation             | Typos silently accepted                          | Use `#Foo` definitions; audit every schema for stray `{ ... }`                              |
| `int` **vs** `float` **mix-up**                        | `int & 3.0` → `_                                 | _`                                                                                          |
| `?:` **vs** `null`                                     | Optional field appears as `null` in emitted YAML | Use `?:` for "may be absent"; `null                                                         |
| **Enum without default, then** `cue export`            | "field is incomplete"                            | Add `*` on one branch or supply a value                                                     |
| **Same-name fields treated as re-assignment**          | `_                                               | _ conflicting values`                                                                       |
| `cue vet` **without** `-d`                             | Nothing gets validated, exits 0                  | Always pass `-d '#TopLevelDef'` for whole-file validation                                   |
| **Pattern constraint expected to make field required** | Missing field passes vet                         | Add `?:`/`:` on the field name itself                                                       |
| **Cross-field constraints exported to JSON Schema**    | Lost at export boundary                          | Keep those validations in CUE (build-time); don't rely on the exported schema catching them |


---

## 7. Design / Refactor Checklist

Given "adopt CUE for X" or "clean up our config sprawl":

1. **Inventory** what shapes actually exist (K8s manifests, app config, CI config, etc.).
2. `cue import` representative samples of each to bootstrap CUE files.
3. **Promote each top-level struct to a** `#Definition` — add the `#`, watch what breaks; every break is a real inconsistency.
4. **Extract reusable shapes** (`#Name`, `#Container`, `#Port`) and reference/embed them.
5. **Add constraints layer by layer**: types → bounds → regex → enums with defaults → optional vs required.
6. **Wire** `cue vet` **into CI** on every commit; make it blocking.
7. **Emit configs from CUE** where possible (`cue export --out yaml`) so defaults flow from one source of truth.
8. **For multi-file codegen** (K8s manifests per service): graduate to `cue cmd` + tool files.
9. **Document your** `#` **conventions** (naming, closed-vs-open policy) so the team catches typos in reviews, not in prod.

---

### One-liners to never get wrong

- **Types are values.** `int` and `5` live on the same lattice.
- **Unification (**`&`**) narrows.** It never overwrites. Same name, different concrete values → `_|_`.
- **Definitions (**`#Foo`**) are closed by default** — that's how typos get caught. Plain structs are open.
- **Incomplete ≠ invalid.** `cue eval` tolerates abstract; `cue export` demands concrete.
- `*` **marks a default branch** in a disjunction; without it, an unset enum is incomplete.
- `?:` **on the field name = optional presence.** Type-level `null | T` = explicitly nullable but still present.
- **Reference (**`x: #Def`**)** closes to `#Def`'s fields. **Embed (**`{ #Def, more }`**)** allows explicit additions.
- **Pattern constraints (**`[string]: T`**)** constrain fields you didn't name; they don't make the field required.
- `cue vet -d '#Pod'` — always pass `-d`, otherwise nothing meaningful is being checked.
- **From Java**: build-time `cue vet` first, JSON Schema export second, subprocess last. No official Java SDK.
- **One source of truth**: the same CUE schema **validates** input, **defaults** unset fields, and **generates** output YAML.

