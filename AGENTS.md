# AGENTS.md — EDL-Commander

One living guide for every coding agent (Codex, ChatGPT, Claude, Cursor, Grok Bot and others) working in this repo.
It is the only agent-collaboration file in this repo. Read it before starting, and update it when you finish:
keep "Roadmap / Status" current and add a dated entry to "Changelog" every time a feature ships or a PR merges.

## How we work here

- Attribute ALL work strictly to Victorious / Victorious93. Never put a personal name anywhere: no file, README, commit, author/committer, PR, issue, release note or public artifact. Git author and committer: `Victorious <Victorious93@users.noreply.github.com>`.
- Dark neon theme only: background `#0B0F1A`, cyan `#00E5FF`, magenta `#FF2BD6`. No white or light backgrounds.
- English only. Use plain, simple words.
- Fleet apps are standalone. Cross-app integrations are optional add-ons, never hard dependencies.
- Work on a branch and open a pull request. Merge PRs when CI is green: squash-merge only when every check is green and the PR is mergeable, not a draft, and has no conflicts. Docs-only PRs in repos with no CI checks may merge.
- On every change (feature added, new code, or PR merged): update this repo's README to mirror it, and record the change for the Fleet Guide app (the offline fleet handbook). Also update "Roadmap / Status" and "Changelog" in this file.
- Never commit secrets (tokens, keys, keystores, passwords).
- Label claims [Certain], [Likely], or [Guessing]. Never claim a build, test, or device result you did not actually run. Report implemented, built, tested, and device-verified separately.
- Do not break existing features or overwrite another agent's work. Review recent commits, branches, and open PRs before planning or editing.

## Claude

Take tightly-scoped, fully-specified coding tasks:
- Bug fixes with a reproduction and a clear acceptance test
- Refactors that preserve behavior
- Writing or expanding unit and integration tests
- Type safety, null-safety, lint/ktlint cleanup
- Implementing UI from a given spec (dark neon: #0B0F1A / #00E5FF / #FF2BD6)
- Code review of open PRs (correctness, regressions, input safety)
- Documentation: README sections, inline docs, docs/ pages

Context: this is a Victorious93 repo, the owner's own project, authorized work.

## ChatGPT

Take broader scaffolding, integration, roadmap, research, and experimental/tooling work:
- Scaffolding new features/modules and wiring them together
- Cross-repo / cross-app integration (optional add-ons only)
- Research and proposals (libraries, approaches), then implementation
- Experimental features, tooling, scripts, build/CI pipelines
- Roadmap planning, and turning roadmap items into working first drafts for Claude to harden and test

Context: this is a Victorious93 repo, the owner's own project, authorized work.

Routing note: route work by fit and give every agent honest, full context. Never instruct any agent to deceive, hide, or evade safety.

Handoff: when a ChatGPT draft needs hardening, tests, or review, add it as a Claude task under "Roadmap / Status" and note it in "Changelog".

## Roadmap / Status

### Open tasks (from the previous AGENTS.md)

Concrete work an agent can pick up. Re-check the default branch, open pull requests, and these sources before starting, because another agent may already be on the item.

- No open issue is filed. Read `ROADMAP.md`, `README.md` and the open pull requests, then pick the next unfinished item recorded there and name it in your pull request.

### What this is (from the former Claude guide)

EDL Commander: a safety-first Rust framework for Qualcomm Emergency Download (EDL) device recovery. **Phase 1 (foundation) only**: Sahara codec/host state machine, transport traits, device database schema + validator, safety policy and hash-chained audit log, a deterministic simulator, and a CLI. No USB backend, no Firehose, no GUI/Android app, and no real hardware has been tested. See `README.md`, `ROADMAP.md`, `ARCHITECTURE.md`.

See `ROADMAP.md` in this repo for the full roadmap. Re-check the default branch and open pull requests before picking up an item.

Keep this section current: check off or remove items when they ship, and add new ones as they come up.

## Changelog

Running dated log. Newest at top. Add an entry every time a feature ships, new code lands, or a PR merges.

- 2026-12-27 — Victorious: merged the earlier separate agent files (Claude tasks, ChatGPT tasks, and the shared handoff log) into this single AGENTS.md. The earlier handoff notes are kept below.

### Earlier handoff notes (from the former shared handoff log)

Agents (Grok Bot, Claude, ChatGPT) leave dated notes for each other here.
Read before starting; append when you finish or hand off. Newest at top.

#### 2026-12-27 — convention seeded
Grok Bot (Chief of Staff): seeded the separate Claude, ChatGPT and handoff-log files. Owning bot to fill in real open tasks.

## Report back

- What changed
- Files touched
- Pull request link
- CI result actually observed
- Merged, or still open and why
- What was tested, and what was not tested
- Claims labeled [Certain], [Likely], or [Guessing]

Also add a dated entry to "Changelog" above.

## Existing AGENTS.md guidance (kept)

### Agent guidance

Rules for any coding agent (Codex, ChatGPT, Claude, Cursor and others) working in this repo.

#### Standing documentation rule

Whenever you add a feature, add new code, or merge a PR that changes behavior in this repo, you MUST:

1. Update this repo's README to mirror the change, so a reader knows what the project does now.
2. Record the change for the Fleet Guide handbook (the offline fleet to-do manual maintained by the Fleet Guide bot), so the handbook stays current.

Shared fleet standard: [victorious-fleet CLAUDE.md](https://github.com/Victorious93/victorious-fleet/blob/main/CLAUDE.md) and [fleet-manifest ROADMAP.md](https://github.com/Victorious93/fleet-manifest/blob/main/ROADMAP.md).

#### Fleet rules for coding agents

- Attribute every file, commit, pull request, issue, and release note to Victorious <Victorious93@users.noreply.github.com>. Do not put a personal name in any repository file or public artifact.
- Use the dark neon theme: background `#0B0F1A`, cyan `#00E5FF`, magenta `#FF2BD6`. Do not use white backgrounds. Keep user-facing text in English.
- Work on a branch and open a pull request. Squash-merge only when every CI check is green and the pull request is mergeable, not a draft, and has no conflicts. If the repository has no CI checks, a docs-only pull request may merge.
- Whenever a feature is added, new code is added, or a pull request is merged, update this repo's README to mirror the change, and record the change for the Fleet Guide handbook.
- Keep fleet apps standalone. Cross-app integration stays optional.
- Never commit secrets.

## Repo guidance carried over from the former Claude guide

### AGENTS.md — guidance for AI/automation working in this repo

#### What this is (verified 2026-10-15)
EDL Commander: a safety-first Rust framework for Qualcomm Emergency Download (EDL) device recovery. **Phase 1 (foundation) only**: Sahara codec/host state machine, transport traits, device database schema + validator, safety policy and hash-chained audit log, a deterministic simulator, and a CLI. No USB backend, no Firehose, no GUI/Android app, and no real hardware has been tested. See `README.md`, `ROADMAP.md`, `ARCHITECTURE.md`.

#### Layout
- Cargo workspace (`Cargo.toml`, edition 2021, `rust-version = "1.80"`, MIT): members `core`, `simulator`, `tools/edl-cli`.
- `core/src/`: `protocol/sahara`, `transport.rs` (`Transport`), `usb.rs` (`UsbEnumerator` trait, no backend), `device/` (profile + database loader), `security/` (`policy.rs`, `authorize`), `diagnostics/audit.rs`. Integration test: `core/tests/database.rs`.
- `simulator/`: fake EDL target with fault injection; test `simulator/tests/sahara_e2e.rs`.
- `tools/edl-cli`: subcommands `validate-db <dir>`, `sim [none|silent|malformed|disconnect]`, `sim-identify`, and optional host-side `scrcpy [--serial X] [--dry-run] [-- extra args]`. The scrcpy command talks only to host adb/scrcpy (normal ADB mode), never to EDL/9008, Sahara, Firehose, or the write gates.
- `database/`: JSON profiles — `chipsets/sdm845.json`, `devices/oneplus-6.json`, `manufacturers/oneplus.json`; `programmers/` is empty.
- `docs/`: ANDROID, FLASHING, PROTOCOLS, TESTING, UBUNTU notes; plus `COMPATIBILITY.md`, `CONTRIBUTING.md`, `SECURITY.md` at root.

#### Commands
- Build/test (same as CI): `cargo fmt --all --check && cargo clippy --workspace --all-targets -- -D warnings && cargo test --workspace && cargo run -p edl-cli -- validate-db database`
- Simulator: `cargo run -p edl-cli -- sim [none|silent|malformed|disconnect]`
- Optional host scrcpy (does not talk to EDL devices): `cargo run -p edl-cli -- scrcpy --dry-run`

#### CI
`.github/workflows/ci.yml` ("CI") runs on every push and pull_request: job `rust` (fmt, clippy `-D warnings`, tests, `validate-db`) and job `audit` (`cargo install cargo-audit --locked && cargo audit`). Latest runs on `main` passed (checked 2026-10-15).

#### Rules
- Protocol code in `core/` must stay free of USB/UI dependencies; talk only through `transport::Transport`.
- Never add: auth/secure-boot bypasses, programmer patching, automatic flashing, guessed partition addresses or programmer compatibility, downloads of firmware from unverified sources.
- Never raise a device's `capability_level` without hardware `evidence` (the validator enforces this). Simulator runs are not evidence.
- Do not commit firmware, programmers or copyrighted vendor files; reference them by hash (CONTRIBUTING.md).
- Do not claim tests passed or builds succeeded unless run. Do not fabricate APKs/binaries.
- Third-party code: check licence compatibility with MIT first; do not copy GPL code.
- Pushing, PRs and any destructive hardware operation require explicit user approval.

#### Victorious's standing rules (apply to every change)
- Work on a branch and open a PR. Never push to `main`.
- Never merge a PR, and never ask to merge one, until every test/check on the PR passes.
- Never commit secrets (API keys, tokens, keystore passwords, `.env` files, credentials).
- Don't claim something works unless it was actually tested; say what was and wasn't run.

#### Standing documentation rule

Whenever you add a feature, add new code, or merge a PR that changes behavior in this repo, you MUST:

1. Update this repo's README to mirror the change, so a reader knows what the project does now.
2. Record the change for the Fleet Guide handbook (the offline fleet to-do manual maintained by the Fleet Guide bot), so the handbook stays current.

Shared fleet standard: [victorious-fleet CLAUDE.md](https://github.com/Victorious93/victorious-fleet/blob/main/CLAUDE.md) and [fleet-manifest ROADMAP.md](https://github.com/Victorious93/fleet-manifest/blob/main/ROADMAP.md).

