"""Virtual filesystem mounts and Hybrid Parallel Storage Engine.

Combines two storage paradigms in parallel:
1. SparseImageBackend: A dynamically sized sparse disk image container (default 5GB
   ceiling) that consumes only actual written bytes on the host, checks host disk
   health on boot, and flushes/unmounts cleanly on shutdown without repartitioning.
2. HostBackend / MemoryBackend: Direct zero-copy passthrough mounts and in-memory
   trees operating in parallel alongside the sparse container.
"""
from __future__ import annotations

import json
import os
import posixpath
import shutil
import sqlite3
import time
from dataclasses import dataclass, field
from pathlib import Path
from typing import Protocol


class VfsError(ValueError):
    """A path, mount operation or backend operation was refused."""


def normalize(path: str | Path, cwd: str = "/") -> str:
    """Return an absolute, collapsed virtual path with no trailing slash."""
    raw = str(path)
    if "\x00" in raw:
        raise VfsError("path contains a NUL byte")
    if not raw.startswith("/"):
        base = cwd if str(cwd).startswith("/") else "/" + str(cwd)
        raw = posixpath.join(base, raw)
    parts: list[str] = []
    for part in raw.split("/"):
        if not part or part == ".":
            continue
        if part == "..":
            if parts:
                parts.pop()
            continue
        parts.append(part)
    return "/" + "/".join(parts)


def _relative(path: str) -> str:
    return path.lstrip("/")


class Backend(Protocol):
    """The operations the mount table needs from a storage provider."""

    kind: str

    def source(self) -> str: ...
    def exists(self, relative: str) -> bool: ...
    def is_dir(self, relative: str) -> bool: ...
    def is_file(self, relative: str) -> bool: ...
    def listdir(self, relative: str) -> list[str]: ...
    def read_bytes(self, relative: str) -> bytes: ...
    def write_bytes(self, relative: str, data: bytes) -> None: ...
    def mkdir(self, relative: str) -> None: ...
    def remove(self, relative: str) -> None: ...
    def rmdir(self, relative: str) -> None: ...
    def flush(self) -> None: ...
    def close(self) -> None: ...


@dataclass
class StorageProbe:
    """Pre-boot host disk and sparse ceiling evaluation."""
    image_path: Path
    ceiling_bytes: int
    used_bytes: int
    host_free_bytes: int
    host_total_bytes: int
    healthy: bool
    recommended_ceiling_bytes: int
    message: str


def probe_hybrid_storage(
    image_path: Path | str,
    ceiling_gb: float = 5.0,
    safety_margin_gb: float = 1.0,
) -> StorageProbe:
    """Evaluate host disk capacity vs. the sparse storage ceiling before boot."""
    target = Path(image_path).expanduser().resolve()
    target.parent.mkdir(parents=True, exist_ok=True)
    ceiling_bytes = int(ceiling_gb * (1024 ** 3))
    safety_bytes = int(safety_margin_gb * (1024 ** 3))
    used_bytes = target.stat().st_size if target.exists() else 0

    usage = shutil.disk_usage(target.parent)
    available_for_growth = max(0, usage.free - safety_bytes)
    max_safe_ceiling = used_bytes + available_for_growth

    if max_safe_ceiling >= ceiling_bytes:
        return StorageProbe(
            image_path=target,
            ceiling_bytes=ceiling_bytes,
            used_bytes=used_bytes,
            host_free_bytes=usage.free,
            host_total_bytes=usage.total,
            healthy=True,
            recommended_ceiling_bytes=ceiling_bytes,
            message=f"OK: {ceiling_gb:.2f} GB ceiling verified ({usage.free / (1024**3):.2f} GB host free).",
        )

    rec_gb = max(used_bytes / (1024 ** 3), max_safe_ceiling / (1024 ** 3))
    return StorageProbe(
        image_path=target,
        ceiling_bytes=ceiling_bytes,
        used_bytes=used_bytes,
        host_free_bytes=usage.free,
        host_total_bytes=usage.total,
        healthy=False,
        recommended_ceiling_bytes=int(rec_gb * (1024 ** 3)),
        message=(
            f"LOW HOST SPACE: Requested {ceiling_gb:.2f} GB ceiling, but only "
            f"{usage.free / (1024**3):.2f} GB free on host. Recommend adjusting ceiling to {rec_gb:.2f} GB."
        ),
    )


class SparseImageBackend:
    """Cross-platform single-file sparse container with ACID flush & dynamic ceiling.

    Stores files and directories inside a single portable container file without
    repartitioning the host drive. Only actual written bytes consume host storage,
    and clean shutdown commits WAL/databases so host space stays reclaimable.
    """

    kind = "sparse-img"

    def __init__(self, image_path: Path | str, ceiling_gb: float = 5.0) -> None:
        self.image_path = Path(image_path).expanduser().resolve()
        self.image_path.parent.mkdir(parents=True, exist_ok=True)
        self.ceiling_bytes = int(ceiling_gb * (1024 ** 3))
        self._conn = sqlite3.connect(str(self.image_path))
        self._conn.execute("PRAGMA journal_mode=WAL;")
        self._conn.execute("PRAGMA synchronous=NORMAL;")
        self._init_schema()

    def _init_schema(self) -> None:
        with self._conn:
            self._conn.execute(
                """
                CREATE TABLE IF NOT EXISTS nodes (
                    path TEXT PRIMARY KEY,
                    is_dir INTEGER NOT NULL,
                    data BLOB,
                    mtime REAL NOT NULL
                )
                """
            )
            self._conn.execute(
                """
                CREATE TABLE IF NOT EXISTS meta (
                    key TEXT PRIMARY KEY,
                    value TEXT NOT NULL
                )
                """
            )
            self._conn.execute(
                "INSERT OR IGNORE INTO nodes(path, is_dir, data, mtime) VALUES ('', 1, NULL, ?)",
                (time.time(),),
            )
            self._conn.execute(
                "INSERT OR REPLACE INTO meta(key, value) VALUES ('ceiling_bytes', ?)",
                (str(self.ceiling_bytes),),
            )

    def source(self) -> str:
        return f"{self.image_path} (cap={self.ceiling_bytes / (1024**3):.2f}GB)"

    def used_bytes(self) -> int:
        row = self._conn.execute("SELECT COALESCE(SUM(LENGTH(data)), 0) FROM nodes").fetchone()
        return int(row[0]) if row else 0

    def set_ceiling_gb(self, new_gb: float) -> None:
        new_bytes = int(new_gb * (1024 ** 3))
        if new_bytes < self.used_bytes():
            raise VfsError(
                f"Cannot shrink ceiling to {new_gb:.2f} GB; container currently holds "
                f"{self.used_bytes() / (1024**3):.2f} GB."
            )
        self.ceiling_bytes = new_bytes
        with self._conn:
            self._conn.execute(
                "INSERT OR REPLACE INTO meta(key, value) VALUES ('ceiling_bytes', ?)",
                (str(self.ceiling_bytes),),
            )

    def exists(self, relative: str) -> bool:
        rel = relative.strip("/")
        row = self._conn.execute("SELECT 1 FROM nodes WHERE path = ?", (rel,)).fetchone()
        return row is not None

    def is_dir(self, relative: str) -> bool:
        rel = relative.strip("/")
        row = self._conn.execute("SELECT is_dir FROM nodes WHERE path = ?", (rel,)).fetchone()
        return bool(row and row[0] == 1)

    def is_file(self, relative: str) -> bool:
        rel = relative.strip("/")
        row = self._conn.execute("SELECT is_dir FROM nodes WHERE path = ?", (rel,)).fetchone()
        return bool(row and row[0] == 0)

    def listdir(self, relative: str) -> list[str]:
        rel = relative.strip("/")
        if not self.is_dir(rel):
            raise VfsError(f"not a directory: /{rel}")
        prefix = f"{rel}/" if rel else ""
        rows = self._conn.execute(
            "SELECT path FROM nodes WHERE path LIKE ? AND path != ?",
            (f"{prefix}%", rel),
        ).fetchall()
        children: set[str] = set()
        for (full_path,) in rows:
            remainder = full_path[len(prefix):]
            if "/" not in remainder and remainder:
                children.add(remainder)
        return sorted(children)

    def read_bytes(self, relative: str) -> bytes:
        rel = relative.strip("/")
        row = self._conn.execute(
            "SELECT is_dir, data FROM nodes WHERE path = ?", (rel,)
        ).fetchone()
        if row is None:
            raise VfsError(f"no such file: /{rel}")
        if row[0] == 1:
            raise VfsError(f"is a directory: /{rel}")
        return bytes(row[1] or b"")

    def write_bytes(self, relative: str, data: bytes) -> None:
        rel = relative.strip("/")
        if not rel:
            raise VfsError("cannot write bytes to root directory")
        projected = self.used_bytes() + len(data)
        if projected > self.ceiling_bytes:
            raise VfsError(
                f"sparse ceiling exceeded ({projected / (1024**3):.2f} GB > "
                f"{self.ceiling_bytes / (1024**3):.2f} GB)"
            )
        parent = posixpath.dirname(rel)
        if parent and not self.is_dir(parent):
            self.mkdir(parent)
        with self._conn:
            self._conn.execute(
                "INSERT OR REPLACE INTO nodes(path, is_dir, data, mtime) VALUES (?, 0, ?, ?)",
                (rel, data, time.time()),
            )

    def mkdir(self, relative: str) -> None:
        rel = relative.strip("/")
        if not rel:
            return
        parts = rel.split("/")
        current = ""
        with self._conn:
            for part in parts:
                current = f"{current}/{part}" if current else part
                row = self._conn.execute(
                    "SELECT is_dir FROM nodes WHERE path = ?", (current,)
                ).fetchone()
                if row is not None:
                    if row[0] == 0:
                        raise VfsError(f"file exists at /{current}")
                    continue
                self._conn.execute(
                    "INSERT INTO nodes(path, is_dir, data, mtime) VALUES (?, 1, NULL, ?)",
                    (current, time.time()),
                )

    def remove(self, relative: str) -> None:
        rel = relative.strip("/")
        if not self.is_file(rel):
            raise VfsError(f"not a file: /{rel}")
        with self._conn:
            self._conn.execute("DELETE FROM nodes WHERE path = ?", (rel,))

    def rmdir(self, relative: str) -> None:
        rel = relative.strip("/")
        if not rel or not self.is_dir(rel):
            raise VfsError(f"cannot remove directory: /{rel}")
        if self.listdir(rel):
            raise VfsError(f"directory not empty: /{rel}")
        with self._conn:
            self._conn.execute("DELETE FROM nodes WHERE path = ?", (rel,))

    def flush(self) -> None:
        self._conn.commit()
        self._conn.execute("PRAGMA wal_checkpoint(TRUNCATE);")

    def close(self) -> None:
        self.flush()
        self._conn.close()


class HostBackend:
    """A real directory on the host OS mounted in parallel."""

    kind = "host"

    def __init__(self, root: Path | str) -> None:
        self.root = Path(root).expanduser().resolve()
        if not self.root.is_dir():
            raise VfsError(f"host mount root does not exist: {self.root}")

    def source(self) -> str:
        return str(self.root)

    def _resolve(self, relative: str) -> Path:
        rel = relative.strip("/")
        target = (self.root / rel).resolve() if rel else self.root
        if target != self.root and self.root not in target.parents:
            raise VfsError(f"path escapes host mount root: {relative}")
        return target

    def exists(self, relative: str) -> bool:
        return self._resolve(relative).exists()

    def is_dir(self, relative: str) -> bool:
        return self._resolve(relative).is_dir()

    def is_file(self, relative: str) -> bool:
        return self._resolve(relative).is_file()

    def listdir(self, relative: str) -> list[str]:
        target = self._resolve(relative)
        if not target.is_dir():
            raise VfsError(f"not a directory: /{relative}")
        return sorted(entry.name for entry in target.iterdir())

    def read_bytes(self, relative: str) -> bytes:
        target = self._resolve(relative)
        if not target.is_file():
            raise VfsError(f"not a file: /{relative}")
        return target.read_bytes()

    def write_bytes(self, relative: str, data: bytes) -> None:
        target = self._resolve(relative)
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(data)

    def mkdir(self, relative: str) -> None:
        self._resolve(relative).mkdir(parents=True, exist_ok=True)

    def remove(self, relative: str) -> None:
        target = self._resolve(relative)
        if not target.is_file():
            raise VfsError(f"not a file: /{relative}")
        target.unlink()

    def rmdir(self, relative: str) -> None:
        target = self._resolve(relative)
        if not target.is_dir():
            raise VfsError(f"not a directory: /{relative}")
        target.rmdir()

    def flush(self) -> None:
        pass

    def close(self) -> None:
        pass


@dataclass
class Mount:
    point: str
    backend: Backend
    label: str = ""
    readonly: bool = False


class Vfs:
    """Unified namespace routing across SparseImageBackend and HostBackend."""

    def __init__(self) -> None:
        self._mounts: dict[str, Mount] = {}

    def mount_sparse(
        self,
        point: str,
        image_path: Path | str,
        *,
        ceiling_gb: float = 5.0,
        label: str = "sparse-root",
        readonly: bool = False,
    ) -> SparseImageBackend:
        norm = normalize(point)
        backend = SparseImageBackend(image_path, ceiling_gb=ceiling_gb)
        self._mounts[norm] = Mount(norm, backend, label=label, readonly=readonly)
        return backend

    def mount_host(
        self,
        point: str,
        host_dir: Path | str,
        *,
        label: str = "host-parallel",
        readonly: bool = False,
    ) -> HostBackend:
        norm = normalize(point)
        backend = HostBackend(host_dir)
        self._mounts[norm] = Mount(norm, backend, label=label, readonly=readonly)
        return backend

    def unmount(self, point: str) -> None:
        norm = normalize(point)
        mount = self._mounts.pop(norm, None)
        if mount is not None:
            mount.backend.close()

    def shutdown_all(self) -> None:
        """Flush and unmount all backends cleanly before RPG exit."""
        for point in list(self._mounts.keys()):
            self.unmount(point)

    def mounts(self) -> list[Mount]:
        return [self._mounts[k] for k in sorted(self._mounts.keys())]

    def resolve(self, path: str, cwd: str = "/") -> tuple[Mount, str]:
        norm = normalize(path, cwd)
        candidates = [
            m for m in self._mounts.values()
            if norm == m.point or m.point == "/" or norm.startswith(m.point + "/")
        ]
        if not candidates:
            raise VfsError(f"no filesystem mounted for {norm}")
        best = max(candidates, key=lambda m: len(m.point))
        if best.point == "/":
            rel = _relative(norm)
        else:
            rel = norm[len(best.point):].lstrip("/")
        return best, rel

    def exists(self, path: str, cwd: str = "/") -> bool:
        try:
            mount, rel = self.resolve(path, cwd)
            return mount.backend.exists(rel)
        except VfsError:
            return False

    def is_dir(self, path: str, cwd: str = "/") -> bool:
        try:
            mount, rel = self.resolve(path, cwd)
            return mount.backend.is_dir(rel)
        except VfsError:
            return False

    def listdir(self, path: str = "/", cwd: str = "/") -> list[str]:
        mount, rel = self.resolve(path, cwd)
        entries = set(mount.backend.listdir(rel))
        norm = normalize(path, cwd)
        prefix = "/" if norm == "/" else norm + "/"
        for m_point in self._mounts:
            if m_point != norm and m_point.startswith(prefix):
                child = m_point[len(prefix):].split("/", 1)[0]
                if child:
                    entries.add(child)
        return sorted(entries)

    def read_text(self, path: str, cwd: str = "/", encoding: str = "utf-8") -> str:
        mount, rel = self.resolve(path, cwd)
        return mount.backend.read_bytes(rel).decode(encoding, errors="replace")

    def write_text(self, path: str, text: str, cwd: str = "/", encoding: str = "utf-8") -> None:
        mount, rel = self.resolve(path, cwd)
        if mount.readonly:
            raise VfsError(f"read-only mount: {mount.point}")
        mount.backend.write_bytes(rel, text.encode(encoding))

    def mkdir(self, path: str, cwd: str = "/") -> None:
        mount, rel = self.resolve(path, cwd)
        if mount.readonly:
            raise VfsError(f"read-only mount: {mount.point}")
        mount.backend.mkdir(rel)

    def remove(self, path: str, cwd: str = "/") -> None:
        mount, rel = self.resolve(path, cwd)
        if mount.readonly:
            raise VfsError(f"read-only mount: {mount.point}")
        mount.backend.remove(rel)


def mount_lines(vfs: Vfs) -> list[str]:
    rows: list[str] = []
    for m in vfs.mounts():
        mode = "ro" if m.readonly else "rw"
        label = f" [{m.label}]" if m.label else ""
        rows.append(f"{m.point:<16} {m.backend.kind:<10} ({mode}) -> {m.backend.source()}{label}")
    return rows
