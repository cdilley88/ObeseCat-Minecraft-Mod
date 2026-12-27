# ObeseCat Minecraft Mod

Minecraft 1.21.1, NeoForge 21.1.228, Java 21.

- Keep small changes direct. Skip separate plans and review cycles for routine edits. Treat docs/superpowers as historical context.
- Preserve registry IDs, save compatibility, gameplay and source artwork unless the requested change requires otherwise.
- Check links for docs and validate changed resources and references. For Java, use compileJava or a relevant focused test. Avoid repeating checks covered by a larger task.
- Prefer behavior tests or parsed data assertions. Use runGameTestServer for relevant gameplay risks or on request. Save full builds for milestones and releases.
- For playtest JARs use build-jar.cmd -SkipTests. Distinguish automated results from in-game verification.
