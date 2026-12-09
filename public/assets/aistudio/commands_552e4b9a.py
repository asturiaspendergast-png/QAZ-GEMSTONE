"""The command layer: one registry, one place to add a command.

Every builtin is a :class:`Command` with its own name, aliases, group, usage and
summary. ``help``, ``apropos``, tab completion and the generated command
reference all read that registry.
"""
from __future__ import annotations

import hashlib
import json
import os
import platform
import re
import shlex
import shutil
import socket
import subprocess
import sys
import time
from dataclasses import dataclass
from pathlib import Path
from typing import Any, Callable, TYPE_CHECKING

from . import bootchain
from . import theme
from .vfs import SparseImageBackend, VfsError, mount_lines, probe_hybrid_storage
from .text import clip as clip_text
from .text import display_width, pad as pad_text

if TYPE_CHECKING:
    from .shell import Shell

VERSION = "0.5.0"
CODENAME = "StitchRIP"
OS_NAME = "StitchReaperOS"

GROUPS: tuple[tuple[str, str], ...] = (
    ("core", "shell and discovery"),
    ("session", "directories, environment, configuration"),
    ("system", "identity, capabilities, health"),
    ("bridge", "hybrid storage, alpine rootfs, host window IPC"),
    ("tools", "measurement and inspection"),
)


@dataclass(frozen=True)
class Command:
    name: str
    handler: Callable[["Shell", list[str], str | None], int]
    summary: str
    usage: str
    group: str
    aliases: tuple[str, ...] = ()
    detail: str = ""
    accepts_stdin: bool = False


COMMANDS: dict[str, Command] = {}
LOOKUP: dict[str, str] = {}


def command(
    name: str,
    *,
    summary: str,
    usage: str = "",
    group: str = "core",
    aliases: tuple[str, ...] = (),
    detail: str = "",
    accepts_stdin: bool = False,
):
    """Register a builtin. The summary is the documentation; write it once."""

    def decorate(handler):
        if name in COMMANDS:
            raise RuntimeError(f"duplicate command {name!r}")
        COMMANDS[name] = Command(
            name, handler, summary, usage or name, group,
            tuple(aliases), detail, accepts_stdin,
        )
        for alias in aliases:
            LOOKUP[alias] = name
        return handler

    return decorate


def canonical(name: str) -> str | None:
    if name in COMMANDS:
        return name
    return LOOKUP.get(name)


def in_group(group: str) -> list[Command]:
    return sorted((c for c in COMMANDS.values() if c.group == group), key=lambda c: c.name)


def edit_distance(left: str, right: str) -> int:
    if left == right:
        return 0
    if not left:
        return len(right)
    if not right:
        return len(left)
    previous = list(range(len(right) + 1))
    for row, left_char in enumerate(left, start=1):
        current = [row]
        for column, right_char in enumerate(right, start=1):
            current.append(min(
                current[column - 1] + 1,
                previous[column] + 1,
                previous[column - 1] + (left_char != right_char),
            ))
        previous = current
    return previous[-1]


def suggestions(word: str, limit: int = 3) -> list[str]:
    cutoff = 1 if len(word) <= 3 else max(2, len(word) // 3 + 1)
    candidates = set(COMMANDS) | set(LOOKUP)
    scored = [(edit_distance(word, name), name) for name in candidates if name != word]
    return [name for distance, name in sorted(scored) if distance <= cutoff][:limit]


def _fit(text: str, width: int) -> str:
    return pad_text(text, width)


def _clip(shell: "Shell", text: str, width: int) -> str:
    return clip_text(text, width, shell.glyphs.ellipsis)


def _table(shell: "Shell", rows: list[tuple[str, str]]) -> list[str]:
    label_width = max((display_width(label) for label, _ in rows), default=0)
    value_width = max((display_width(value) for _, value in rows), default=0)
    if label_width + 2 + value_width <= shell.cols:
        return [f"{_fit(label, label_width)}  {value}" for label, value in rows]
    return [f"{label}: {value}" for label, value in rows]


def _write_table(shell: "Shell", rows: list[tuple[str, str]]) -> None:
    for line in _table(shell, rows):
        shell.write(line)


def reference_data() -> dict[str, Any]:
    return {
        "os": OS_NAME,
        "codename": CODENAME,
        "version": VERSION,
        "groups": [
            {
                "name": g_name,
                "summary": g_sum,
                "commands": [
                    {
                        "name": c.name,
                        "aliases": list(c.aliases),
                        "usage": c.usage,
                        "summary": c.summary,
                        "detail": c.detail,
                    }
                    for c in in_group(g_name)
                ],
            }
            for g_name, g_sum in GROUPS
        ],
    }


def command_reference() -> str:
    lines: list[str] = [f"{OS_NAME} ({CODENAME} {VERSION}) Command Reference", ""]
    for g_name, g_sum in GROUPS:
        lines.append(f"== {g_name.upper()}: {g_sum} ==")
        for c in in_group(g_name):
            alias_str = f" (aliases: {', '.join(c.aliases)})" if c.aliases else ""
            lines.append(f"  {c.usage}{alias_str}")
            lines.append(f"    {c.summary}")
            if c.detail:
                lines.append(f"    {c.detail}")
        lines.append("")
    return "\n".join(lines)


# ------------------------------------------------------------------------ core
@command(
    "help",
    summary="list commands, or explain one",
    usage="help [command|group|--all|--json]",
    group="core",
    aliases=("?",),
    detail="Lists commands by group, explains a specific command, or dumps full JSON reference.",
)
def cmd_help(shell: "Shell", args: list[str], stdin: str | None) -> int:
    if args and args[0] == "--json":
        shell.write(json.dumps(reference_data(), indent=2))
        return 0
    if args and args[0] in ("--all", "-a"):
        shell.write(command_reference())
        return 0
    if args and args[0] in dict(GROUPS):
        label = dict(GROUPS)[args[0]]
        items = in_group(args[0])
        shell.write(shell.paint("accent", f"{args[0]} — {label}"))
        width = max((display_width(item.name) for item in items), default=8) + 2
        for item in items:
            shell.write(f"  {_fit(item.name, width)}{item.summary}")
        return 0
    if args:
        key = canonical(args[0])
        if key is None:
            shell.fail(f"help: no such command: {args[0]}")
            hints = suggestions(args[0])
            if hints:
                shell.write("did you mean: " + ", ".join(hints) + "?")
            return 1
        item = COMMANDS[key]
        shell.write(f"{item.name}  ({item.group})")
        shell.write(f"  usage:   {item.usage}")
        shell.write(f"  summary: {item.summary}")
        if item.aliases:
            shell.write(f"  aliases: {', '.join(item.aliases)}")
        if item.detail:
            shell.write(f"  detail:  {item.detail}")
        return 0

    for g_name, g_sum in GROUPS:
        items = in_group(g_name)
        if not items:
            continue
        shell.write(shell.paint("accent", f"[{g_name}] {g_sum}"))
        width = max(display_width(i.name) for i in items) + 2
        for item in items:
            shell.write(f"  {_fit(item.name, width)}{item.summary}")
    return 0


@command(
    "apropos",
    summary="search command names and descriptions by keyword",
    usage="apropos <keyword>",
    group="core",
)
def cmd_apropos(shell: "Shell", args: list[str], stdin: str | None) -> int:
    if not args:
        shell.fail("apropos: missing keyword")
        return 1
    needle = " ".join(args).lower()
    matches = [
        c for c in sorted(COMMANDS.values(), key=lambda x: x.name)
        if needle in c.name.lower() or needle in c.summary.lower() or needle in c.detail.lower()
    ]
    if not matches:
        shell.write(f"No commands matching {needle!r}")
        return 1
    for c in matches:
        shell.write(f"  {c.name:<14} {c.summary}")
    return 0


@command(
    "echo",
    summary="print arguments to terminal output",
    usage="echo [text...]",
    group="core",
)
def cmd_echo(shell: "Shell", args: list[str], stdin: str | None) -> int:
    shell.write(" ".join(args))
    return 0


@command(
    "clear",
    summary="clear the terminal viewport",
    usage="clear",
    group="core",
    aliases=("cls",),
)
def cmd_clear(shell: "Shell", args: list[str], stdin: str | None) -> int:
    shell.out.write("\x1b[2J\x1b[H")
    shell.out.flush()
    return 0


@command(
    "exit",
    summary="flush hybrid storage and exit the shell cleanly",
    usage="exit [code]",
    group="core",
    aliases=("quit",),
)
def cmd_exit(shell: "Shell", args: list[str], stdin: str | None) -> int:
    code = int(args[0]) if args and args[0].isdigit() else 0
    shell.vfs.shutdown_all()
    shell.exit_status = code
    shell.should_exit = True
    return code


# --------------------------------------------------------------------- session
@command(
    "pwd",
    summary="print current working directory",
    usage="pwd",
    group="session",
)
def cmd_pwd(shell: "Shell", args: list[str], stdin: str | None) -> int:
    shell.write(os.getcwd())
    return 0


@command(
    "cd",
    summary="change current working directory",
    usage="cd [dir]",
    group="session",
)
def cmd_cd(shell: "Shell", args: list[str], stdin: str | None) -> int:
    target = Path(args[0]).expanduser() if args else Path.home()
    try:
        os.chdir(target)
        return 0
    except OSError as exc:
        shell.fail(f"cd: {target}: {exc.strerror or exc}")
        return 1


@command(
    "ls",
    summary="list directory contents (host or VFS path)",
    usage="ls [--vfs] [path]",
    group="session",
)
def cmd_ls(shell: "Shell", args: list[str], stdin: str | None) -> int:
    use_vfs = "--vfs" in args
    paths = [a for a in args if a != "--vfs"]
    target = paths[0] if paths else ("/" if use_vfs else ".")
    try:
        if use_vfs:
            for name in shell.vfs.listdir(target):
                shell.write(name)
        else:
            for entry in sorted(Path(target).expanduser().iterdir(), key=lambda p: p.name.lower()):
                suffix = "/" if entry.is_dir() else ""
                shell.write(f"{entry.name}{suffix}")
        return 0
    except (OSError, VfsError) as exc:
        shell.fail(f"ls: {exc}")
        return 1


@command(
    "env",
    summary="display or set environment variables",
    usage="env [KEY=VALUE]",
    group="session",
)
def cmd_env(shell: "Shell", args: list[str], stdin: str | None) -> int:
    if not args:
        for k in sorted(os.environ):
            shell.write(f"{k}={os.environ[k]}")
        return 0
    for item in args:
        if "=" not in item:
            shell.write(f"{item}={os.environ.get(item, '')}")
        else:
            k, v = item.split("=", 1)
            os.environ[k] = v
    return 0


@command(
    "alias",
    summary="list or define command aliases",
    usage="alias [name='command']",
    group="session",
)
def cmd_alias(shell: "Shell", args: list[str], stdin: str | None) -> int:
    if not args:
        for k, v in sorted(shell.aliases.items()):
            shell.write(f"alias {k}={v!r}")
        return 0
    for item in args:
        if "=" in item:
            k, v = item.split("=", 1)
            shell.aliases[k.strip()] = v.strip().strip("'\"")
        elif item in shell.aliases:
            shell.write(f"alias {item}={shell.aliases[item]!r}")
        else:
            shell.fail(f"alias: {item}: not found")
            return 1
    return 0


# ---------------------------------------------------------------------- system
@command(
    "sysinfo",
    summary="show host OS, kernel bridge, and shell telemetry",
    usage="sysinfo",
    group="system",
    aliases=("uname", "doctor"),
)
def cmd_sysinfo(shell: "Shell", args: list[str], stdin: str | None) -> int:
    proot_bin = shutil.which("proot") or "not installed"
    sh_bin = shutil.which("sh") or "not installed"
    rows = [
        ("OS / Shell", f"{OS_NAME} · {CODENAME} {VERSION}"),
        ("Host Platform", f"{platform.system()} {platform.release()} ({platform.machine()})"),
        ("Python Runtime", platform.python_version()),
        ("Host Shell", sh_bin),
        ("PRoot Bridge", proot_bin),
        ("Terminal Caps", f"depth={shell.caps.depth}, unicode={shell.caps.unicode}"),
        ("Uptime", f"{time.time() - shell.started:.1f}s"),
    ]
    _write_table(shell, rows)
    return 0


@command(
    "boot",
    summary="inspect or execute the staged boot chain",
    usage="boot [--list|--run]",
    group="system",
)
def cmd_boot(shell: "Shell", args: list[str], stdin: str | None) -> int:
    if "--run" in args:
        run = bootchain.run_boot_chain(shell, shell.boot_dir)
        return run.status
    plan = bootchain.discover(shell.boot_dir)
    for line in bootchain.describe(plan):
        shell.write(line)
    return 0


@command(
    "mount",
    summary="show active hybrid VFS mounts (sparse + parallel host)",
    usage="mount [--host <vfs_path> <host_dir>]",
    group="system",
)
def cmd_mount(shell: "Shell", args: list[str], stdin: str | None) -> int:
    if len(args) >= 3 and args[0] == "--host":
        try:
            shell.vfs.mount_host(args[1], args[2], label="parallel-host")
            shell.write(f"mounted {args[2]} at {args[1]}")
            return 0
        except VfsError as exc:
            shell.fail(f"mount: {exc}")
            return 1
    lines = mount_lines(shell.vfs)
    if not lines:
        shell.write("No active VFS mounts.")
        return 0
    for line in lines:
        shell.write(line)
    return 0


# ---------------------------------------------------------------------- bridge
@command(
    "storage",
    summary="manage the 5GB hybrid sparse image & pre-boot space check",
    usage="storage [status|--boot-check|resize <GB>|flush|init <path> [GB]]",
    group="bridge",
    detail="Evaluates host free space against the sparse container ceiling, dynamically resizes "
           "without host drive repartitioning, and flushes/unmounts cleanly on exit.",
)
def cmd_storage(shell: "Shell", args: list[str], stdin: str | None) -> int:
    sub = args[0] if args else "status"
    img_default = shell.config_home / "stitch_alpine.img"

    if sub == "--boot-check":
        ceiling = float(args[1]) if len(args) > 1 else 5.0
        probe = probe_hybrid_storage(img_default, ceiling_gb=ceiling)
        shell.write(probe.message)
        if not probe.healthy:
            rec_gb = probe.recommended_ceiling_bytes / (1024 ** 3)
            shell.fail(
                f"Action required: run 'storage resize {rec_gb:.2f}' or free host disk space."
            )
            return 2
        if not any(m.point == "/" for m in shell.vfs.mounts()):
            shell.vfs.mount_sparse("/", probe.image_path, ceiling_gb=ceiling, label="alpine-sparse")
        return 0

    if sub == "init":
        path = Path(args[1]).expanduser() if len(args) > 1 else img_default
        gb = float(args[2]) if len(args) > 2 else 5.0
        probe = probe_hybrid_storage(path, ceiling_gb=gb)
        if not probe.healthy:
            shell.fail(probe.message)
            return 1
        shell.vfs.mount_sparse("/", path, ceiling_gb=gb, label="alpine-sparse")
        shell.write(f"Initialized hybrid sparse root at {path} (ceiling={gb:.2f} GB)")
        return 0

    sparse_mounts = [
        m for m in shell.vfs.mounts() if isinstance(m.backend, SparseImageBackend)
    ]
    if sub == "flush":
        for m in sparse_mounts:
            m.backend.flush()
        shell.write("Flushed all sparse container databases and WAL logs.")
        return 0

    if sub == "resize":
        if len(args) < 2:
            shell.fail("storage resize: specify new ceiling in GB (e.g., storage resize 5.0)")
            return 1
        new_gb = float(args[1])
        if not sparse_mounts:
            shell.fail("storage resize: no active sparse mount found")
            return 1
        try:
            sparse_mounts[0].backend.set_ceiling_gb(new_gb)
            shell.write(f"Adjusted sparse container ceiling to {new_gb:.2f} GB.")
            return 0
        except VfsError as exc:
            shell.fail(f"storage resize: {exc}")
            return 1

    # Default: status
    probe = probe_hybrid_storage(img_default, ceiling_gb=5.0)
    rows = [
        ("Container Path", str(probe.image_path)),
        ("On-Disk Footprint", f"{probe.used_bytes / (1024**2):.2f} MB"),
        ("Reserved Ceiling", f"{probe.ceiling_bytes / (1024**3):.2f} GB"),
        ("Host Free Space", f"{probe.host_free_bytes / (1024**3):.2f} GB"),
        ("Pre-Boot Health", "HEALTHY" if probe.healthy else "WARNING: LOW HOST SPACE"),
    ]
    for m in sparse_mounts:
        rows.append(("Logical Data Used", f"{m.backend.used_bytes() / (1024**2):.2f} MB"))
    _write_table(shell, rows)
    return 0


@command(
    "alpine",
    summary="execute a real command inside the Alpine Linux user-space bridge",
    usage="alpine <command...>",
    group="bridge",
    detail="Routes commands through the single-kernel user-space bridge (PRoot on Linux/Android "
           "or native POSIX/WSL bridge on Windows) without booting a second kernel.",
)
def cmd_alpine(shell: "Shell", args: list[str], stdin: str | None) -> int:
    if not args:
        shell.fail("alpine: specify a command to run inside the Alpine user-space")
        return 1

    rootfs = Path(os.environ.get("STITCHRIP_ALPINE_ROOT", shell.config_home / "alpine_rootfs"))
    cmd_str = " ".join(shlex.quote(a) for a in args)
    sys_name = platform.system().lower()

    if sys_name in ("linux", "android") or "TERMUX_VERSION" in os.environ:
        proot = shutil.which("proot")
        if proot and rootfs.is_dir():
            exec_cmd = [proot, "-0", "-r", str(rootfs), "-b", "/dev", "-b", "/proc", "/bin/sh", "-c", cmd_str]
        else:
            sh_bin = shutil.which("sh") or "/bin/sh"
            exec_cmd = [sh_bin, "-c", cmd_str]
    elif sys_name == "windows":
        wsl = shutil.which("wsl")
        busybox = shutil.which("busybox")
        if wsl:
            exec_cmd = [wsl, "-e", "sh", "-c", cmd_str]
        elif busybox:
            exec_cmd = [busybox, "sh", "-c", cmd_str]
        else:
            exec_cmd = ["cmd.exe", "/c", cmd_str]
    else:
        exec_cmd = [shutil.which("sh") or "/bin/sh", "-c", cmd_str]

    proc = subprocess.run(exec_cmd, input=stdin, text=True, capture_output=True)
    if proc.stdout:
        shell.write(proc.stdout.rstrip("\n"))
    if proc.stderr:
        shell.fail(proc.stderr.rstrip("\n"))
    return proc.returncode


@command(
    "host-open",
    summary="request RPG compositor permission to open a native host app in a freeform window",
    usage="host-open <app_or_target> [--mode freeform|overlay]",
    group="bridge",
    detail="Sends a JSON capability request over the RPG compositor IPC socket so the host OS "
           "prompts for external access and embeds the native surface inside the RPG desktop.",
)
def cmd_host_open(shell: "Shell", args: list[str], stdin: str | None) -> int:
    if not args:
        shell.fail("host-open: specify a native application or URI")
        return 1

    target = args[0]
    mode = "freeform"
    if "--mode" in args:
        idx = args.index("--mode")
        if idx + 1 < len(args):
            mode = args[idx + 1]

    payload = {
        "type": "REQUEST_EXTERNAL_WINDOW",
        "timestamp": time.time(),
        "platform": platform.system().lower(),
        "target": target,
        "display_mode": mode,
        "require_user_prompt": True,
    }

    ipc_port = int(os.environ.get("STITCHRIP_IPC_PORT", "47921"))
    try:
        with socket.create_connection(("127.0.0.1", ipc_port), timeout=0.5) as sock:
            sock.sendall((json.dumps(payload) + "\n").encode("utf-8"))
            reply = sock.recv(4096).decode("utf-8", errors="replace").strip()
            shell.write(f"[IPC -> RPG Compositor] {reply or 'Permission modal triggered.'}")
            return 0
    except OSError:
        shell.write(
            f"[IPC Queued] RPG Compositor offline on 127.0.0.1:{ipc_port}. "
            f"Payload ready: {json.dumps(payload)}"
        )
        return 0


# ----------------------------------------------------------------------- tools
@command(
    "hash",
    summary="compute SHA-256 checksum of a file or piped text",
    usage="hash [file]",
    group="tools",
    accepts_stdin=True,
)
def cmd_hash(shell: "Shell", args: list[str], stdin: str | None) -> int:
    if args:
        p = Path(args[0]).expanduser()
        if not p.is_file():
            shell.fail(f"hash: not a file: {p}")
            return 1
        digest = hashlib.sha256(p.read_bytes()).hexdigest()
        shell.write(f"{digest}  {p.name}")
        return 0
    if stdin is not None:
        digest = hashlib.sha256(stdin.encode("utf-8")).hexdigest()
        shell.write(f"{digest}  (stdin)")
        return 0
    shell.fail("hash: provide a file path or pipe stdin")
    return 1
