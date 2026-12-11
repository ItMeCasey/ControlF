# FAQ

**Q: Does Control+F work on vanilla servers?**  
Yes! When the server doesn't have Control+F installed, the **Client Session Cache** automatically records containers you open during your session and searches them when you press `Ctrl+F`.

**Q: Can I disable the ding sound or change its volume?**  
Yes — set `playDingSound = false` or adjust `dingVolume` under `[sound]` in `config/controlf.toml`.

**Q: How do I trigger a release to CurseForge & GitHub?**  
Update `mod_version` in `gradle.properties` (and `CHANGELOG.md`), then push a matching CalVer tag (e.g. `2026.12.1`). Ensure the `CURSEFORGE_PROJECT` repository variable and `CURSEFORGE_TOKEN` secret are set in GitHub Actions.
