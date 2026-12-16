# StitchReaperOS / StitchRIP — Hybrid RPG-OS Upgrade Manifest

## What Was Upgraded
1. **`vfs.py` (Hybrid Parallel Storage Engine):**
   - Added `probe_hybrid_storage()` to verify host free space against your 5.0 GB sparse ceiling before boot.
   - Added `SparseImageBackend` (single-file dynamic container with WAL checkpointing, zero host drive repartitioning, and clean shutdown release).
   - Added `Vfs.shutdown_all()` so closing the RPG flushes all databases and cleanly unmounts the container.
2. **`commands.py` (Full Command Registry + `bridge` Group):**
   - Expanded the full `@command` registry (`core`, `session`, `system`, `bridge`, `tools`).
   - Added `storage` (`--boot-check`, `status`, `resize`, `flush`, `init`).
   - Added `alpine` (routes real commands to your Alpine Linux user-space via PRoot/WSL/BusyBox without booting a second kernel).
   - Added `host-open` (sends a JSON capability prompt over local IPC to your C++/Kotlin RPG compositor to embed native windows in freeform mode).
3. **`boot_stages/` (`01-firmware.stitch` through `05-shell.stitch`):**
   - Real executable boot scripts for `bootchain.py` that perform live pre-boot storage checks and bridge verification.
