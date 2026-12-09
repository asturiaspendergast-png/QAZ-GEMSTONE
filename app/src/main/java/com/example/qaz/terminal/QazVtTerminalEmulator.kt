package com.example.qaz.terminal

import kotlin.math.max
import kotlin.math.min

/**
 * Full-featured VT/ANSI screen buffer emulator supporting primary & alternate screen buffers
 * (`CSI ?1049h/l`, `CSI ?47h/l`), cursor positioning (`H/f/A/B/C/D/E/F/G`), cursor visibility
 * (`?25h/l`), scrolling regions (`CSI top;bot r`), erase-line (`K`) / erase-screen (`J`),
 * configurable scrollback cap, resize clamping, and wide Unicode / combining mark cell widths
 * (Roadmap 306-310).
 */
class QazVtTerminalEmulator(
    columns: Int = 80,
    rows: Int = 24,
    maxScrollbackLines: Int = 2_000,
) {
    var columns: Int = columns.coerceIn(20, 240)
        private set
    var rows: Int = rows.coerceIn(6, 120)
        private set
    var maxScrollbackLines: Int = maxScrollbackLines.coerceIn(100, 20_000)
        private set

    var cursorRow: Int = 0
        private set
    var cursorCol: Int = 0
        private set
    var cursorVisible: Boolean = true
        private set
    var isAlternateScreen: Boolean = false
        private set

    private var scrollTop: Int = 0
    private var scrollBottom: Int = this.rows - 1
    private var savedCursorPrimary: Pair<Int, Int> = 0 to 0
    private var savedCursorEsc: Pair<Int, Int> = 0 to 0

    private var primaryGrid: MutableList<StringBuilder> = MutableList(this.rows) { StringBuilder() }
    private var alternateGrid: MutableList<StringBuilder> = MutableList(this.rows) { StringBuilder() }
    private val primaryScrollback: ArrayDeque<String> = ArrayDeque()

    private val csiBuffer = StringBuilder()
    private var parseState = ParseState.TEXT

    private enum class ParseState { TEXT, ESC, CSI, OSC, OSC_ESC }

    fun configureScrollbackCap(lines: Int) {
        maxScrollbackLines = lines.coerceIn(100, 20_000)
        while (primaryScrollback.size > maxScrollbackLines) {
            primaryScrollback.removeFirst()
        }
    }

    fun resize(newColumns: Int, newRows: Int) {
        val nextCols = newColumns.coerceIn(20, 240)
        val nextRows = newRows.coerceIn(6, 120)
        resizeGrid(primaryGrid, nextRows)
        resizeGrid(alternateGrid, nextRows)
        columns = nextCols
        rows = nextRows
        scrollTop = 0
        scrollBottom = rows - 1
        cursorRow = cursorRow.coerceIn(0, rows - 1)
        cursorCol = cursorCol.coerceIn(0, columns - 1)
    }

    private fun resizeGrid(grid: MutableList<StringBuilder>, targetRows: Int) {
        while (grid.size < targetRows) grid.add(StringBuilder())
        while (grid.size > targetRows) {
            if (grid === primaryGrid && grid.isNotEmpty()) {
                pushScrollback(grid.removeAt(0).toString())
            } else {
                grid.removeAt(grid.lastIndex)
            }
        }
    }

    private fun activeGrid(): MutableList<StringBuilder> =
        if (isAlternateScreen) alternateGrid else primaryGrid

    private fun pushScrollback(line: String) {
        if (isAlternateScreen) return
        primaryScrollback.addLast(line)
        while (primaryScrollback.size > maxScrollbackLines) {
            primaryScrollback.removeFirst()
        }
    }

    fun feed(text: String) {
        for (ch in text) {
            when (parseState) {
                ParseState.TEXT -> handleTextChar(ch)
                ParseState.ESC -> when (ch) {
                    '[' -> {
                        csiBuffer.clear()
                        parseState = ParseState.CSI
                    }
                    ']' -> parseState = ParseState.OSC
                    '7' -> {
                        savedCursorEsc = cursorRow to cursorCol
                        parseState = ParseState.TEXT
                    }
                    '8' -> {
                        cursorRow = savedCursorEsc.first.coerceIn(0, rows - 1)
                        cursorCol = savedCursorEsc.second.coerceIn(0, columns - 1)
                        parseState = ParseState.TEXT
                    }
                    else -> parseState = ParseState.TEXT
                }
                ParseState.CSI -> {
                    if (ch.code in 0x40..0x7E) {
                        executeCsi(csiBuffer.toString(), ch)
                        csiBuffer.clear()
                        parseState = ParseState.TEXT
                    } else if (csiBuffer.length < 48) {
                        csiBuffer.append(ch)
                    }
                }
                ParseState.OSC -> {
                    if (ch == '\u0007') parseState = ParseState.TEXT
                    else if (ch == '\u001B') parseState = ParseState.OSC_ESC
                }
                ParseState.OSC_ESC -> parseState = if (ch == '\\') ParseState.TEXT else ParseState.OSC
            }
        }
    }

    private fun handleTextChar(ch: Char) {
        when (ch) {
            '\u001B' -> parseState = ParseState.ESC
            '\r' -> cursorCol = 0
            '\n' -> lineFeed()
            '\b' -> cursorCol = (cursorCol - 1).coerceAtLeast(0)
            '\t' -> {
                val nextStop = ((cursorCol / 8) + 1) * 8
                cursorCol = nextStop.coerceAtMost(columns - 1)
            }
            else -> if (ch.code >= 0x20 && ch != '\u007F') {
                writePrintableChar(ch)
            }
        }
    }

    private fun stringIndexForColumn(rowBuf: StringBuilder, targetCol: Int): Pair<Int, Int> {
        var col = 0
        var idx = 0
        while (idx < rowBuf.length && col < targetCol) {
            val w = charDisplayWidth(rowBuf[idx])
            col += w
            idx++
        }
        return idx to col
    }

    private fun writePrintableChar(ch: Char) {
        val width = charDisplayWidth(ch)
        if (width > 0 && cursorCol + width > columns) {
            cursorCol = 0
            lineFeed()
        }
        val rowBuf = activeGrid()[cursorRow]
        if (width == 0) {
            val (idx, colReached) = stringIndexForColumn(rowBuf, cursorCol)
            while (rowBuf.length < idx) rowBuf.append(' ')
            if (colReached >= cursorCol && idx <= rowBuf.length) {
                rowBuf.insert(idx, ch)
            }
            return
        }

        val (idx, colReached) = stringIndexForColumn(rowBuf, cursorCol)
        if (colReached < cursorCol) {
            repeat(cursorCol - colReached) { rowBuf.append(' ') }
            rowBuf.append(ch)
        } else {
            // Skip any combining marks attached at current index? Base char is at idx.
            if (idx < rowBuf.length) {
                val existingWidth = charDisplayWidth(rowBuf[idx]).coerceAtLeast(1)
                rowBuf.setCharAt(idx, ch)
                if (width > existingWidth && idx + 1 < rowBuf.length && charDisplayWidth(rowBuf[idx + 1]) == 1) {
                    rowBuf.deleteCharAt(idx + 1)
                } else if (existingWidth > width) {
                    rowBuf.insert(idx + 1, ' ')
                }
            } else {
                rowBuf.append(ch)
            }
        }
        cursorCol = (cursorCol + width).coerceAtMost(columns)
    }

    private fun lineFeed() {
        if (cursorRow == scrollBottom) {
            scrollUpRegion(1)
        } else if (cursorRow < rows - 1) {
            cursorRow++
        }
    }

    private fun scrollUpRegion(count: Int) {
        val grid = activeGrid()
        val top = scrollTop.coerceIn(0, rows - 1)
        val bottom = scrollBottom.coerceIn(top, rows - 1)
        repeat(count.coerceAtLeast(1)) {
            val evicted = grid.removeAt(top).toString()
            if (top == 0 && !isAlternateScreen) pushScrollback(evicted)
            grid.add(bottom, StringBuilder())
        }
    }

    private fun executeCsi(rawParams: String, finalCh: Char) {
        val isPrivate = rawParams.startsWith("?")
        val clean = if (isPrivate) rawParams.drop(1) else rawParams
        val params = if (clean.isEmpty()) emptyList() else clean.split(';').map { it.toIntOrNull() ?: 0 }

        if (isPrivate) {
            val code = params.firstOrNull() ?: 0
            when (code) {
                1049, 47 -> when (finalCh) {
                    'h' -> if (!isAlternateScreen) {
                        savedCursorPrimary = cursorRow to cursorCol
                        isAlternateScreen = true
                        alternateGrid = MutableList(rows) { StringBuilder() }
                        cursorRow = 0
                        cursorCol = 0
                        scrollTop = 0
                        scrollBottom = rows - 1
                    }
                    'l' -> if (isAlternateScreen) {
                        isAlternateScreen = false
                        cursorRow = savedCursorPrimary.first.coerceIn(0, rows - 1)
                        cursorCol = savedCursorPrimary.second.coerceIn(0, columns - 1)
                        scrollTop = 0
                        scrollBottom = rows - 1
                    }
                }
                25 -> when (finalCh) {
                    'h' -> cursorVisible = true
                    'l' -> cursorVisible = false
                }
            }
            return
        }

        val p1 = params.getOrElse(0) { 0 }
        val p2 = params.getOrElse(1) { 0 }
        when (finalCh) {
            'A' -> cursorRow = (cursorRow - max(1, p1)).coerceAtLeast(scrollTop)
            'B' -> cursorRow = (cursorRow + max(1, p1)).coerceAtMost(scrollBottom)
            'C' -> cursorCol = (cursorCol + max(1, p1)).coerceAtMost(columns - 1)
            'D' -> cursorCol = (cursorCol - max(1, p1)).coerceAtLeast(0)
            'E' -> {
                cursorRow = (cursorRow + max(1, p1)).coerceAtMost(scrollBottom)
                cursorCol = 0
            }
            'F' -> {
                cursorRow = (cursorRow - max(1, p1)).coerceAtLeast(scrollTop)
                cursorCol = 0
            }
            'G' -> cursorCol = (max(1, p1) - 1).coerceIn(0, columns - 1)
            'H', 'f' -> {
                val targetRow = (max(1, p1) - 1).coerceIn(0, rows - 1)
                val targetCol = (max(1, p2) - 1).coerceIn(0, columns - 1)
                cursorRow = targetRow
                cursorCol = targetCol
            }
            'r' -> {
                val top = (if (p1 <= 0) 1 else p1) - 1
                val bottom = (if (p2 <= 0) rows else p2) - 1
                if (top < bottom && top in 0 until rows && bottom in 0 until rows) {
                    scrollTop = top
                    scrollBottom = bottom
                    cursorRow = scrollTop
                    cursorCol = 0
                } else {
                    scrollTop = 0
                    scrollBottom = rows - 1
                }
            }
            'K' -> eraseInLine(p1)
            'J' -> eraseInDisplay(p1)
            's' -> savedCursorEsc = cursorRow to cursorCol
            'u' -> {
                cursorRow = savedCursorEsc.first.coerceIn(0, rows - 1)
                cursorCol = savedCursorEsc.second.coerceIn(0, columns - 1)
            }
            '@' -> {
                val count = max(1, p1).coerceAtMost(columns - cursorCol)
                val rowBuf = activeGrid()[cursorRow]
                val (idx, colReached) = stringIndexForColumn(rowBuf, cursorCol)
                if (colReached >= cursorCol && count > 0) {
                    rowBuf.insert(idx, " ".repeat(count))
                    while (displayWidth(rowBuf.toString()) > columns && rowBuf.isNotEmpty()) {
                        rowBuf.deleteCharAt(rowBuf.lastIndex)
                    }
                }
            }
            'P' -> {
                val count = max(1, p1)
                val rowBuf = activeGrid()[cursorRow]
                val (idx, _) = stringIndexForColumn(rowBuf, cursorCol)
                var removedCols = 0
                while (idx < rowBuf.length && removedCols < count) {
                    removedCols += charDisplayWidth(rowBuf[idx]).coerceAtLeast(1)
                    rowBuf.deleteCharAt(idx)
                }
            }
        }
    }

    private fun eraseInLine(mode: Int) {
        val rowBuf = activeGrid()[cursorRow]
        when (mode) {
            0 -> {
                val (idx, _) = stringIndexForColumn(rowBuf, cursorCol)
                if (idx < rowBuf.length) rowBuf.setLength(idx)
            }
            1 -> {
                val (endIdx, _) = stringIndexForColumn(rowBuf, cursorCol + 1)
                val end = min(endIdx, rowBuf.length)
                for (i in 0 until end) rowBuf.setCharAt(i, ' ')
            }
            2 -> rowBuf.clear()
        }
    }

    private fun eraseInDisplay(mode: Int) {
        val grid = activeGrid()
        when (mode) {
            0 -> {
                eraseInLine(0)
                for (r in (cursorRow + 1) until rows) grid[r].clear()
            }
            1 -> {
                eraseInLine(1)
                for (r in 0 until cursorRow) grid[r].clear()
            }
            2, 3 -> {
                for (r in 0 until rows) grid[r].clear()
                if (mode == 3 && !isAlternateScreen) primaryScrollback.clear()
            }
        }
    }

    fun viewportLines(): List<String> = activeGrid().map { it.toString() }

    fun scrollbackSize(): Int = primaryScrollback.size

    fun scrollRegion(): IntRange = scrollTop..scrollBottom

    fun snapshotText(): String = activeGrid()
        .dropLastWhile { it.isEmpty() }
        .joinToString("\n") { it.toString() }

    companion object {
        fun charDisplayWidth(ch: Char): Int {
            val code = ch.code
            val type = Character.getType(ch)
            if (type == Character.NON_SPACING_MARK.toInt() ||
                type == Character.ENCLOSING_MARK.toInt() ||
                type == Character.COMBINING_SPACING_MARK.toInt() ||
                code == 0x200D || // ZWJ
                code in 0xFE00..0xFE0F // variation selectors
            ) {
                return 0
            }
            if (code in 0x1100..0x115F ||
                code in 0x2E80..0x9FFF ||
                code in 0xAC00..0xD7AF ||
                code in 0xF900..0xFAFF ||
                code in 0xFE10..0xFE6F ||
                code in 0xFF00..0xFF60 ||
                code in 0xFFE0..0xFFE6
            ) {
                return 2
            }
            return 1
        }

        fun displayWidth(text: String): Int {
            var total = 0
            var i = 0
            while (i < text.length) {
                val cp = text.codePointAt(i)
                val charCount = Character.charCount(cp)
                if (charCount == 2) {
                    // Supplemental emoji / wide plane outside BMP (skip modifier/ZWJ zero-width)
                    total += if (cp in 0x1F3FB..0x1F3FF) 0 else 2
                } else {
                    total += charDisplayWidth(text[i])
                }
                i += charCount
            }
            return total
        }
    }
}

data class RedactedExportPreview(
    val redactedText: String,
    val redactionCount: Int,
    val categoriesMatched: List<String>,
)

/**
 * Redacts credentials, tokens, private PEM keys, and host package filesystem prefixes
 * before exporting terminal transcripts (Roadmap 312).
 */
object TerminalSecretsRedactor {

    private data class Rule(val label: String, val regex: Regex, val replacement: String)

    private val RULES = listOf(
        Rule("Bearer Token", Regex("""(?i)Bearer\s+[A-Za-z0-9\-._~+/]+=*"""), "Bearer [REDACTED_TOKEN]"),
        Rule("API Key", Regex("""\b(?:sk-[A-Za-z0-9_-]{12,}|AIza[0-9A-Za-z\-_]{20,}|ghp_[A-Za-z0-9]{20,})\b"""), "[REDACTED_API_KEY]"),
        Rule("Private Key Block", Regex("""-----BEGIN [A-Z ]*PRIVATE KEY-----[\s\S]*?-----END [A-Z ]*PRIVATE KEY-----"""), "[REDACTED_PRIVATE_KEY_BLOCK]"),
        Rule("Secret Assignment", Regex("""(?i)\b(password|passwd|secret|api_key|apikey|token|auth_token)\s*[:=]\s*([^\s'"]+|'[^']*'|"[^"]*")"""), "$1=[REDACTED]"),
        Rule("Private App Path", Regex("""/data/(?:user/\d+|data)/[a-zA-Z0-9._-]+"""), "/data/[REDACTED_APP_SANDBOX]"),
    )

    fun redact(raw: String): RedactedExportPreview {
        var text = raw
        var count = 0
        val matched = linkedSetOf<String>()
        for (rule in RULES) {
            val matches = rule.regex.findAll(text).count()
            if (matches > 0) {
                count += matches
                matched += rule.label
                text = rule.regex.replace(text, rule.replacement)
            }
        }
        return RedactedExportPreview(
            redactedText = text,
            redactionCount = count,
            categoriesMatched = matched.toList(),
        )
    }
}

data class CommandSafetyAssessment(
    val requiresConfirmation: Boolean,
    val reason: String,
    val riskBadge: String,
    val targetPreview: String,
)

/**
 * Detects destructive shell/builtin invocations and multi-line clipboard pastes so users get
 * an explicit confirmation preview before execution (Roadmap 318-319).
 */
object TerminalSafetyInspector {

    fun isMultilinePaste(text: String): Boolean {
        val normalized = text.replace("\r\n", "\n").trimEnd('\n')
        return normalized.contains('\n')
    }

    fun inspectCommand(rawCommand: String): CommandSafetyAssessment {
        val trimmed = rawCommand.trim()
        val lower = trimmed.lowercase()
        return when {
            lower == "qaz-rescue --reset" || lower.contains("qaz-rescue --reset") -> CommandSafetyAssessment(
                requiresConfirmation = true,
                reason = "Resets workspace tier caches and rebuilds environment directories.",
                riskBadge = "RESET WORKSPACE",
                targetPreview = trimmed,
            )
            Regex("""\brm\s+.*(?:-rf|-fr|-r|\s+/)""").containsMatchIn(lower) || lower.startsWith("rm ") -> CommandSafetyAssessment(
                requiresConfirmation = true,
                reason = "Deletes files or directories inside the active isolation tier.",
                riskBadge = "DELETE TARGET",
                targetPreview = trimmed,
            )
            lower.startsWith("pkg-remove ") -> CommandSafetyAssessment(
                requiresConfirmation = true,
                reason = "Uninstalls a desktop package record from your workspace.",
                riskBadge = "UNINSTALL PKG",
                targetPreview = trimmed.removePrefix("pkg-remove ").trim(),
            )
            Regex("""(?:^|\s)dd\s+.*of=""").containsMatchIn(lower) -> CommandSafetyAssessment(
                requiresConfirmation = true,
                reason = "Raw block/file write via dd can overwrite existing files.",
                riskBadge = "RAW WRITE",
                targetPreview = trimmed,
            )
            Regex("""\bchmod\s+777\b""").containsMatchIn(lower) -> CommandSafetyAssessment(
                requiresConfirmation = true,
                reason = "World-writable permissions (777) weaken sandbox file boundaries.",
                riskBadge = "PERMISSIONS",
                targetPreview = trimmed,
            )
            else -> CommandSafetyAssessment(
                requiresConfirmation = false,
                reason = "",
                riskBadge = "",
                targetPreview = trimmed,
            )
        }
    }
}
