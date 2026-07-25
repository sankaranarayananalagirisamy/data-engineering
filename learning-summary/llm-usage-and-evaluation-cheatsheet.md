# Using & Evaluating LLMs — Interview Cheat Sheet

Quick-reference for LLM / applied-AI interviews (engineer → staff level). Scan top-to-bottom; each section is a decision aid. Anchored to a data-engineering lens (treat the LLM as an unreliable, pay-per-call subsystem you wrap in deterministic guardrails).

---

## 1. What an LLM Actually Is

- **Core:** a **next-token predictor**. Given text, it predicts the most plausible next chunk, appends it, repeats (**autoregressive**). Everything else is emergent.
- **Token** = the unit read/written. Sub-word, **not** a word. English ≈ **4 chars ≈ 0.75 words** per token. Text is tokenized to integer IDs; the model never sees raw characters.
- **Context window** = max tokens visible at once = the model's **working memory / RAM**. Filled by **input** (system + full history + pasted docs) **+ output** (generated tokens); they share one budget.
- **Parameters (weights)** = billions of learned numbers, **frozen at inference**. The model does **not** learn between calls.
- **Training vs inference**: training = one-time, expensive weight-fitting (you rarely do it). Inference = running the frozen model per request (what an API call is).
- **Stateless**: each call re-reads the *entire* conversation from scratch. "Memory" = the app resending history (and/or injecting stored facts). Not the model remembering.
- **Probabilistic, not deterministic**: same prompt can give different answers. `f(x) ≠ f(x)` unlike normal code.

**Why behaviors happen (map symptom → cause)**

| Symptom | Root cause |
| --- | --- |
| Confident wrong answers (**hallucination**) | Optimizes for *plausible next token*, not *true* |
| "Forgets" earlier chat | Statelessness + history truncation when window fills |
| Same prompt → different output | Sampling randomness |
| Can't count letters / do exact math | Sees **tokens** not chars; **predicts** digits, doesn't **compute** |
| Doesn't know recent events | **Knowledge cutoff** (training data ends at a date) |

---

## 2. Capabilities & Limits

**Strong at (reliability high → the answer is *in the input*)**

- **Transformation** of supplied text: summarize, translate, reformat, rewrite, extract-to-schema. *Most reliable.*
- **Generation** within common patterns: boilerplate, emails, tests, sample data.
- **Classification / routing**: sentiment, intent, categorization.
- **Language reasoning**: following multi-step instructions.

**Weak / unreliable at (reliability low → must *recall* from weights)**

- Specific facts (exact numbers, dates, citations, API signatures).
- Precise arithmetic / counting.
- Fresh knowledge (past cutoff).
- Deep symbolic/logical chains (drifts over long reasoning).

**THE core heuristic (say this in an interview)**

> **Reliability is highest when the answer is present in the input, lowest when the model must recall it from its weights.** → Good LLM design *shifts work from recall to transformation* (bring the data to the model — the data-engineer instinct).

```
❌ "What was ACME's Q3 revenue?"           → recall  → likely hallucinated
✅ "Here is ACME's Q3 report [text]. Extract → transform → reliable
    revenue as JSON."
```

**Three limits that cause ~80% of failures + their fixes**

| Limit | Fix |
| --- | --- |
| Hallucination | Supply source text (RAG), require citations, allow "I don't know" |
| Knowledge cutoff | Inject current data / give web/tool access |
| Non-determinism & prompt sensitivity | This is *why* you must **evaluate** (§6), not eyeball |

---

## 3. Prompting & Control

**Message roles**

- **`system`** — standing instructions / persona / rules / output contract (whole-conversation behavior).
- **`user`** — the request/input.
- **`assistant`** — prior model replies (how history is represented).

**Prompting techniques (simple → powerful)**

| Technique | What | Use when |
| --- | --- | --- |
| **Zero-shot** | Just ask | Simple, well-known tasks |
| **Few-shot** | Include 2–5 input→output examples | Need consistent format/behavior (best reliability lever) |
| **Role + explicit constraints** | "You are X. Do Y. Never Z. Output: ..." | Almost always |
| **Chain-of-thought** | "think step by step" | Multi-step reasoning (reasoning models do this internally) |
| **Delimiters** (``` ``` ```, XML tags) | Separate instructions from data | Always — clarity **+** prompt-injection defense |

**Structured output** (turn the LLM into a pipeline component)

- Best: provider **structured-output / JSON mode / `response_format`** → *guarantees* valid JSON.
- Weaker fallback: *ask* for JSON in the prompt (models may wrap in prose / ```` ```json ```` fences → breaks parsers).
- Always **validate at the boundary** (parse + schema-check), then retry/fallback.

**Common traps**

- High temperature for extraction/classification → flaky output. Low temp for brainstorming → boring output.
- Relying on `max_tokens` for *conciseness* — it's a hard cutoff (can chop mid-sentence), not a style control. Instruct length **and** cap tokens.

---

## 4. LLM Parameters (know these cold)

| Parameter | What it does | Practical guidance |
| --- | --- | --- |
| **`temperature`** (~0–2) | Randomness of sampling. 0 = focused/near-deterministic; high = creative/varied | **0** for extraction, classification, code, SQL. **0.7–1.0** for brainstorming/writing. The knob you tune most. |
| **`top_p`** (0–1, nucleus) | Sample only from the smallest set of tokens whose probs sum to `p` | Alternative to temperature. Tune **one, not both**; leave at 1.0 by default. |
| **`top_k`** | Sample only from the `k` highest-prob tokens | Less common in modern APIs; another diversity limiter. |
| **`max_tokens` / `max_output_tokens`** | Hard cap on **output** length | Cost/runaway safety. Doesn't shape style — can truncate mid-sentence. |
| **`stop` / stop sequences** | Strings that force generation to halt | Delimit structured output; end at a marker. |
| **`frequency_penalty`** (~ -2..2) | Penalize tokens by how often they've appeared | Raise to reduce verbatim repetition. |
| **`presence_penalty`** (~ -2..2) | Penalize tokens that appeared at all | Raise to push toward new topics/vocabulary. |
| **`seed`** | Pin the RNG for reproducibility | Set for evals/debugging (still not 100% deterministic — FP/hardware). |
| **`n`** | Number of completions per request | Sampling several candidates (e.g., best-of-N). |
| **`response_format` / structured output** | Constrain output to JSON / a schema | Prefer over prompt-only JSON requests. |
| **`logit_bias`** | Nudge specific tokens up/down | Force/forbid certain tokens (e.g., constrain a label set). |
| **`logprobs`** | Return token probabilities | Confidence signals, routing/escalation, analysis. |
| **`reasoning_effort` / thinking budget** | (Reasoning models) how many internal thinking tokens | Higher = better on hard tasks, slower + pricier. |
| **`tools` / `tool_choice`** | Declare callable functions; force/auto/none | Function calling (§5). |
| **`stream`** | Stream tokens as generated | Better UX/perceived latency for user-facing text. |

- **Determinism recipe:** `temperature=0` (+ `seed` if supported). Near-, not fully, deterministic.
- **Pricing is per *token*, input usually cheaper than output** — parameters like `max_tokens` and model tier drive cost directly.

---

## 5. Model Selection

- **There is no "best LLM"** — only "best for *this* task under *these* constraints." Reframe the question exactly like choosing a database: *what workload?*
- **Three axes always traded off:** **quality ↔ cost ↔ latency**.

**Capability tiers (durable concept; SKUs change monthly)**

| Tier | Good for | Cost/latency |
| --- | --- | --- |
| **Frontier / large** (Opus, GPT "big", Gemini Pro/Ultra) | Hard reasoning, complex code, accuracy-critical | Highest / slowest |
| **Mid / balanced** (Sonnet, Flash, "capable-mini") | Production workhorse, most tasks | Sweet spot |
| **Small / fast** (Haiku, nano/mini) | High-volume simple tasks (classify, extract, route) | Cheapest / fastest |

**Other dimensions**

- **Standard vs reasoning models** — reasoning models spend internal "thinking" tokens → better math/logic/complex code, but slower + pricier. Overkill for extraction/chat.
- **Modality** — text-only vs multimodal (image/audio/video).
- **Context window** — bigger fits whole docs, but cost scales with tokens and quality can drop mid-context (**"lost in the middle"**).
- **Open-weight vs proprietary** — open (Llama/Mistral/Qwen) = self-host → privacy, control, no per-token fee, but you run infra & quality may trail; proprietary API = best quality, easiest, data leaves infra + ongoing cost.

**Selection framework (ask in order)**

1. **Task hardness?** simple → small; complex reasoning → frontier/reasoning.
2. **Volume & budget?** millions/day → cheapest that passes.
3. **Latency?** real-time/user-facing → fast model, avoid reasoning; batch/offline → optimize cost/quality.
4. **Modality & context?** images / long docs filter options.
5. **Privacy/compliance?** sensitive & can't leave infra → open-weight self-host.
6. **Then: start cheap, measure (§6), escalate.** Never default to the biggest model.

- **Push down tiers:** high volume + low latency. **Push up tiers:** hardness + accuracy-criticality.
- **#1 cost mistake:** frontier model for a task a small model handles (10–30× price gap between tiers).
- **You rarely *know* the cheapest sufficient model — you *test* it.** Selection and evaluation are joined at the hip.

---

## 6. Advanced Usage Patterns

Give the "brain in a jar" eyes, hands, and reference books.

| Pattern | What | Use for |
| --- | --- | --- |
| **RAG** | Retrieve relevant docs → inject into prompt → answer grounded in them | Facts, fresh/private knowledge; #1 hallucination + cutoff fix |
| **Tool / function calling** | Model *proposes* a call (`get_x(args)`); **your code executes** & returns result | Live data fetch **or** actions with side effects |
| **Agent** | Tool calling in a **loop with autonomy** (plan → act → observe → repeat) | Open-ended multi-step goals (Cursor is one) |
| **Fine-tuning** | Further-train on your examples → new model | Consistent style/format prompting can't hit; distill big→small |

**RAG mechanics**

- **Embedding** = vector representation of *meaning*; similar meaning → nearby vectors → enables **semantic nearest-neighbor search**.
- Flow: embed & store docs once (vector DB) → at query time embed question → retrieve top-k chunks → inject → generate.
- **RAG vs long context:** retrieve 3 relevant chunks instead of pasting 500 pages → cheaper **and** often more accurate (avoids "lost in the middle").

**Tool calling / agents**

- LLM only **proposes**; **your code executes** → your code is the control & security boundary.
- Distinctions: **RAG** = system-driven, read-only text retrieval. **Tool calling** = model-driven, can read **or act** (more powerful, riskier).
- **Autonomy is a dial, not a default** — more autonomy = more capability but more cost, latency, risk. Use the least that works.

**Fine-tune decision rule**

- **Prompt / few-shot / RAG first** (cheaper, faster to iterate, solve most cases).
- **Fine-tune only for behavior/style/format** or to make a small model mimic a big one on a narrow task.
- **Fine-tuning does NOT reliably add knowledge** → for facts use **RAG**. (Classic interview trap.)

- Real systems **compose** these: an *agent* using *tools* + *RAG*, all *prompted* with a clear system role.

---

## 7. Testing & Evaluating LLMs

- **Not** like unit tests. Non-deterministic + open-ended output breaks `assertEquals(expected, actual)`.
- Shift: from *"is this exactly right?"* → *"is it good **enough**, **often enough**, across a **representative sample**?"* = statistical quality measurement.

**Building blocks**

1. **Eval dataset** (foundation) — fixed, version-controlled cases; each = **input** + **reference** (expected output *or* a rubric). Cover typical + edge + past-failure cases.
2. **Scorer / grader** — how you decide "good."
3. **Metrics** — aggregate across the set.

**Scorers — match to task type (the crux; a common mistake)**

| Scorer | Cost | Use for |
| --- | --- | --- |
| **Exact match / assertion** | Cheap, deterministic | Classification, extraction, structured output (definite answer) |
| **Programmatic / rule-based** | Cheap | "valid JSON?", "no PII?", "under N words?", "cites a source?" |
| **Reference similarity** (embedding, BLEU/ROUGE) | Medium | Fuzzy text comparison — use with care |
| **LLM-as-judge** | Medium, noisy | Open-ended text (summaries, resolutions) — grade vs rubric |
| **Human eval** | Slow, gold standard | Calibrate the automated scorers on a sample |

> **Rule:** structured/definite output → exact-match/rule-based. Open-ended free text → LLM-as-judge (validated against humans) + rule-based checks. **Never exact-match open-ended output** (fails correct-but-differently-worded answers).

**Metrics:** accuracy / **pass rate**, avg judge score, **cost per call**, **latency (p95)**.

**Workflow**

```
build dataset → pick scorers → run candidate (model+prompt) over set
→ aggregate metrics → compare candidates / detect regressions → iterate
```

- **Handle non-determinism:** run each case **N times** (and/or temp 0), average.
- **Regression guard:** re-run the **whole** set after any prompt/model change (fixing case A can break B–Z).
- **Evals are living assets:** every production bug becomes a new eval case → regression *guarantee*, not hope.
- **LLM-as-judge biases:** favors longer answers, its own style, first option shown → validate against human labels before trusting.
- This is literally how you answer *"is the model good enough?"* from §5.

**Minimal eval harness shape**

```python
# dataset → loop(call + score) → aggregate
dataset = [{"input": "...", "expected": "billing"}, ...]     # versioned
results = []
for c in dataset:
    t0 = time.time()
    pred = classify(c["input"])                # the LLM call
    results.append({"passed": pred == c["expected"],         # exact-match scorer
                    "latency": time.time() - t0})
pass_rate  = sum(r["passed"] for r in results) / len(results)
p95_latency = percentile([r["latency"] for r in results], 95)
```

---

## 8. Shipping to Production

Treat the LLM as an **unreliable third-party network service** that lies occasionally, has long-tail latency, and charges per call. Wrap it in deterministic guardrails.

**Reliability at the boundary**

- **Validate every output** (parse JSON, check schema) → on failure **retry** (feed the error back) or **fallback**.
- **Retries + backoff** for transient API errors; **timeouts** (long latency tail).
- **Fallbacks:** cheaper model, cached answer, or graceful "can't help" — never crash.

**Safety / guardrails**

- **Input:** defend against **prompt injection** (treat retrieved/user content as *data, not instructions*; use delimiters); don't feed secrets.
- **Output:** filter PII/toxicity; for any **action**, require **authorization + human-in-the-loop confirmation**.
- **Least privilege:** narrowly scoped tools (a `rerun_job` tool can't drop tables).
- **Rule:** *reads can be relatively free; actions need confirmation + authz + scoping.*

**Cost control**

- Right-size the model (§5); cap `max_tokens`.
- **Cache** repeated/similar requests (+ provider prompt caching).
- **Route/escalate:** cheap model first, escalate on low confidence / complexity.
- **Budgets & rate limits** so a bug/abuse can't run an unbounded bill.

**Observability**

- **Log** input, output, tokens, cost, latency, model version, errors (mind privacy).
- **Monitor** cost/latency/error dashboards + alerts.
- **Track quality in prod:** sample real traffic through your eval, collect thumbs up/down, watch for **drift** when providers silently update models.

**Deployment loop**

- **Version prompts like code.** Roll out gradually (canary / A-B), **gated by the eval suite**. Every incident → new eval case. (Closes the loop with §7.)
- Defensive stack for structured output: **prevent** (JSON mode) → **validate** → **retry** → **fallback**.

---

## Capstone Design Checklist

Run this for any "add an LLM feature to X" prompt:

1. **Clarify** the request types, volume, latency needs, accuracy bar, privacy constraints, whether it takes **actions**.
2. **Model selection** — usually **several**: small/fast for high-volume real-time; frontier/reasoning for hard/accuracy-critical; a **separate embedding model** for RAG. Escalate only the hard path.
3. **Map patterns to needs:** fresh/frequently-changing facts → **tool calling** (read-only); static reference docs → **RAG**; actions → **agent + scoped tools**; debugging/RCA → **agent + tools (logs) + RAG (known failures)**.
4. **Facts come from authoritative sources; the LLM interprets intent + transforms + formats** (it is *not* the source of truth).
5. **Safety** — human approval + authz + scoped tools + input validation for any action (e.g., backfill).
6. **Cost** — ≥2 tactics: RAG (avoid dumping all context), `max_tokens` cap, caching, cheap-first routing.
7. **Eval & monitoring** — golden dataset; **scorer per request kind** (exact/rule-based for facts, LLM-as-judge for open-ended); handle non-determinism (N runs); auto-run on every change; production dashboards + drift watch.

---

### One-liners to never get wrong

- LLM = **next-token predictor**; it's **stateless** — "memory" is resent history.
- Reliability = **answer in input (transform)** ≫ **recall from weights**.
- Hallucination is **expected** (plausible ≠ true), not a rare glitch.
- Fine-tuning changes **behavior/style**, **not** knowledge → facts go in **RAG**.
- **Tool calling:** the model **proposes**, **your code executes** (control + security boundary).
- **Match the scorer to the task:** exact-match for structured, **LLM-as-judge** for open-ended — never exact-match free text.
- Choosing a model = **quality ↔ cost ↔ latency**; **start cheap, measure, escalate**.
- **`temperature=0`** for extraction/classification/code; high for creative.
- `max_tokens` is a **hard cutoff**, not a conciseness control.
- **Actions** need **confirmation + authorization + scoping**; reads can be freer.
- Every production bug → a **new eval case** (regression guarantee).
- Re-run the **whole** eval set after any prompt/model change; providers **drift** silently.
