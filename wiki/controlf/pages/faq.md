# FAQ

**Q: Does Control+F work on vanilla servers?**  
Yes! When the server doesn't have Control+F installed, the **Client Session Cache** automatically records containers you open during your session and searches them when you press `Ctrl+F`.

**Q: Which block is highlighted for AE2, Barely Storage, or Refined Storage?**  
By default (`massStorageMode = "CLOSEST_TERMINAL"`), Control+F highlights only the **closest connected terminal** on the network holding the item (falling back to the storage block if no terminal is present).

**Q: Can I disable the ding sound or change its volume?**  
Yes — set `playDingSound = false` or adjust `dingVolume` under `[sound]` in `config/controlf.toml`.
