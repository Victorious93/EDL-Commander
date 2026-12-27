# Contributing

1. Run the checks listed in README before opening a PR.
2. Device profiles: add JSON under `database/`; include evidence (hardware logs, programmer SHA-256) for any level above `unknown`. `edl-cli validate-db` must pass.
3. Do not submit firmware, programmers or copyrighted vendor files; reference them by hash.
4. Do not copy GPL-licensed code into this MIT project.
5. No bypass/circumvention features will be accepted.

## Standing documentation rule

Whenever you add a feature, add new code, or merge a PR that changes behavior in this repo, you MUST:

1. Update this repo's README to mirror the change, so a reader knows what the project does now.
2. Record the change for the Fleet Guide handbook (the offline fleet to-do manual maintained by the Fleet Guide bot), so the handbook stays current.

Shared fleet standard: [victorious-fleet CLAUDE.md](https://github.com/Victorious93/victorious-fleet/blob/main/CLAUDE.md) and [fleet-manifest ROADMAP.md](https://github.com/Victorious93/fleet-manifest/blob/main/ROADMAP.md).
