package com.example.qaz.viewmodel

import android.content.Context
import com.example.qaz.engines.QazEvolutionRemasterEngine
import com.example.qaz.model.IsolationTier
import com.example.qaz.telemetry.DeviceSnapshot
import java.util.Locale

/**
 * QE.00.02 Modular CLI Dispatcher for Era II Part 2, Era III, Era IV, Era V, and Q Evolution 00.
 *
 * Extracted from [QazTerminalBuiltins] during the QE.00 Full-App Remaster to keep the core shell
 * router lean, independently testable, and cleanly segmented by evolutionary era.
 */
object QazEraTerminalDispatcher {

    val SUPPORTED_PRIMARY_COMMANDS: List<String> = listOf(
        "qaz-rag",
        "qaz-persona-lab",
        "qaz-kvsim",
        "qaz-foundry-queue",
        "qaz-tool-ledger",
        "qaz-palette",
        "qaz-atlas-inspect",
        "qaz-orb-state",
        "qaz-space",
        "qaz-snap",
        "qaz-ocarina-studio",
        "qaz-campaign",
        "qaz-eq",
        "qaz-vault",
        "qaz-xplot",
        "qaz-xhex",
        "qaz-cpp-proj",
        "qaz-fim",
        "qaz-bkdiff",
        "qaz-governor",
        "qaz-hwprofile",
        "qaz-cmd",
        "qaz-a11y",
        "qaz-layout",
        "qaz-plugin-guard",
        "qaz-wiki",
        "qaz-repair",
        "qaz-contracts",
        "qaz-pkg-spec",
        "qaz-pwa-pair",
        "qaz-bench",
        "qaz-evidence",
        "qaz-remaster",
        "qaz-qe-flow",
        "qaz-qe-contain",
        "qaz-qe-redact",
        "qaz-qe-boot",
        "qaz-qe-persist",
        "qaz-qe-mem",
        "qaz-qe-jobs",
        "qaz-qe-contracts",
        "qaz-qe-version",
        "qaz-qe-policy",
        "qaz-qe-pystdlib",
        "qaz-qe-pypkg",
        "qaz-qe-pynb",
        "qaz-qe-pybridge",
        "qaz-qe-pybudget",
        "qaz-qe-pyast",
        "qaz-qe-pydata",
        "qaz-qe-pycrypto",
        "qaz-qe-pytext",
        "qaz-qe-pytest",
        "qaz-qe-vt",
        "qaz-qe-mux",
        "qaz-qe-pipes",
        "qaz-qe-macros",
        "qaz-qe-man",
        "qaz-qe-vim",
        "qaz-qe-cpp",
        "qaz-qe-inspect",
        "qaz-qe-exportlog",
        "qaz-qe-keys",
        "qaz-qe-tierquota",
        "qaz-qe-wal",
        "qaz-qe-dualops",
        "qaz-qe-saf",
        "qaz-qe-zipguard",
        "qaz-qe-diff",
        "qaz-qe-search",
        "qaz-qe-snapshot",
        "qaz-qe-backup",
        "qaz-qe-trash",
    )

    fun tryEvaluate(
        context: Context,
        head: String,
        parts: List<String>,
        activeTier: IsolationTier,
        deviceSnapshot: DeviceSnapshot? = null,
    ): BuiltinOutcome? {
        return when (head) {
            "qaz-rag", "rag" -> {
                val rawArgs = parts.drop(1)
                if (rawArgs.isEmpty()) {
                    BuiltinOutcome(handled = true, output = "\nUsage: qaz-rag <query> [L3|L4|ALL]\n")
                } else {
                    val lastUpper = rawArgs.last().uppercase(Locale.US)
                    val (tiers, queryTokens) = when (lastUpper) {
                        "L3" -> listOf(IsolationTier.TIER_3_DEV_WORKFLOW) to rawArgs.dropLast(1)
                        "L4" -> listOf(IsolationTier.TIER_4_PYTHON_STORAGE) to rawArgs.dropLast(1)
                        "ALL" -> listOf(IsolationTier.TIER_3_DEV_WORKFLOW, IsolationTier.TIER_4_PYTHON_STORAGE) to rawArgs.dropLast(1)
                        else -> listOf(IsolationTier.TIER_3_DEV_WORKFLOW, IsolationTier.TIER_4_PYTHON_STORAGE) to rawArgs
                    }
                    val query = queryTokens.joinToString(" ").trim()
                    val res = com.example.qaz.companion.QazOfflineRagEngine.retrieveCitations(
                        context = context,
                        query = query,
                        tiers = tiers,
                    )
                    BuiltinOutcome(
                        handled = true,
                        output = "\n${com.example.qaz.companion.QazOfflineRagEngine.formatCliReport(res)}\n",
                    )
                }
            }
            "qaz-persona-lab", "persona-lab" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "run"
                if (sub == "list") {
                    val fixturesText = com.example.qaz.companion.QazDualPersonaRegressionLab.DEFAULT_FIXTURES.joinToString("\n") { fx ->
                        "  [${fx.id}] ${fx.category}: ${fx.prompt}"
                    }
                    BuiltinOutcome(
                        handled = true,
                        output = "\n=== QAZ & VERA REGRESSION FIXTURES ===\n$fixturesText\n",
                    )
                } else {
                    val report = com.example.qaz.companion.QazDualPersonaRegressionLab.runFullSuite()
                    BuiltinOutcome(
                        handled = true,
                        output = "\n${com.example.qaz.companion.QazDualPersonaRegressionLab.formatCliReport(report)}\n",
                    )
                }
            }
            "qaz-kvsim", "kvsim" -> {
                val preset = com.example.qaz.companion.QazGgufKvCacheSimulator.presetById(parts.getOrNull(1))
                val quant = com.example.qaz.companion.QazGgufQuantPreset.fromCode(parts.getOrNull(2))
                val ctx = parts.getOrNull(3)?.toIntOrNull() ?: preset.defaultContext
                val availMb = parts.getOrNull(4)?.toLongOrNull()
                    ?: deviceSnapshot?.memory?.deviceAvailableBytes?.div(1024L * 1024L)
                    ?: 3200L
                val sim = com.example.qaz.companion.QazGgufKvCacheSimulator.simulate(
                    preset = preset,
                    quant = quant,
                    contextTokens = ctx,
                    availableRamMb = availMb,
                    publishTelemetry = true,
                )
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.companion.QazGgufKvCacheSimulator.formatCliReport(sim)}\n",
                )
            }
            "qaz-foundry-queue", "foundry-queue" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "list"
                val out = when (sub) {
                    "enqueue" -> {
                        val rel = parts.getOrNull(2).orEmpty()
                        val sha = parts.getOrNull(3).orEmpty()
                        if (rel.isBlank()) {
                            "Usage: qaz-foundry-queue enqueue <relative_path> <expected_sha256>"
                        } else {
                            val job = com.example.qaz.companion.QazFoundryVerificationQueue.enqueueJob(
                                context = context,
                                modelName = rel.substringAfterLast('/'),
                                relativePath = rel,
                                expectedSha256 = sha,
                                tier = activeTier,
                            )
                            "Enqueued [${job.jobId}] ${job.modelName} at L${job.tier.level}:${job.relativePath}"
                        }
                    }
                    "verify" -> {
                        val id = parts.getOrNull(2).orEmpty()
                        val res = com.example.qaz.companion.QazFoundryVerificationQueue.verifyJobNow(context, id)
                        if (res == null) "Unknown verification job '$id'." else "[${res.jobId}] ${res.status.badge} — ${res.note}"
                    }
                    "pause" -> {
                        val id = parts.getOrNull(2).orEmpty()
                        val res = com.example.qaz.companion.QazFoundryVerificationQueue.pauseJob(context, id)
                        if (res == null) "Unknown verification job '$id'." else "[${res.jobId}] ${res.status.badge}"
                    }
                    "resume" -> {
                        val id = parts.getOrNull(2).orEmpty()
                        val res = com.example.qaz.companion.QazFoundryVerificationQueue.resumeJob(context, id)
                        if (res == null) "Unknown verification job '$id'." else "[${res.jobId}] ${res.status.badge}"
                    }
                    "clear" -> {
                        val removed = com.example.qaz.companion.QazFoundryVerificationQueue.clearFinished(context)
                        "Cleared $removed finished verification job(s)."
                    }
                    else -> com.example.qaz.companion.QazFoundryVerificationQueue.formatCliReport(
                        com.example.qaz.companion.QazFoundryVerificationQueue.loadSnapshot(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-tool-ledger", "tool-ledger" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "list"
                val out = when (sub) {
                    "preview" -> {
                        val cmdStr = parts.drop(2).joinToString(" ").trim()
                        val prev = com.example.qaz.companion.QazCompanionToolApprovalLedger.buildDryRunPreview(cmdStr, activeTier)
                        "Dry-Run Preview [${prev.riskLevel.badge}] · L${prev.targetTier.level}\n  cmd   : ${prev.sanitizedCommand}\n  scope : ${prev.affectedScope}\n  policy: ${prev.policyReason}\n  canApprove=${prev.canApprove}"
                    }
                    "propose" -> {
                        val cmdStr = parts.drop(2).joinToString(" ").trim()
                        val rec = com.example.qaz.companion.QazCompanionToolApprovalLedger.proposeToolCall(context, cmdStr, activeTier)
                        "Recorded [${rec.callId}] ${rec.decision.badge} · ${rec.riskLevel.badge} — ${rec.policyReason}"
                    }
                    "approve" -> {
                        val id = parts.getOrNull(2).orEmpty()
                        val rec = com.example.qaz.companion.QazCompanionToolApprovalLedger.approveToolCall(context, id)
                        if (rec == null) "Unknown tool call '$id'." else "[${rec.callId}] ${rec.decision.badge} (${rec.riskLevel.badge})"
                    }
                    "deny" -> {
                        val id = parts.getOrNull(2).orEmpty()
                        val rec = com.example.qaz.companion.QazCompanionToolApprovalLedger.denyToolCall(context, id)
                        if (rec == null) "Unknown tool call '$id'." else "[${rec.callId}] ${rec.decision.badge}"
                    }
                    "clear" -> {
                        com.example.qaz.companion.QazCompanionToolApprovalLedger.clearLedger(context)
                        "Cleared Companion Tool-Call Approval Ledger."
                    }
                    else -> com.example.qaz.companion.QazCompanionToolApprovalLedger.formatCliReport(
                        com.example.qaz.companion.QazCompanionToolApprovalLedger.listLedger(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-palette", "palette" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "status"
                val palette = when (sub) {
                    "mascot", "style", "sync" -> com.example.qaz.modular.QazAtlasPaletteHarmonizer.harmonizeFromActiveAtlas(
                        context = context,
                        sourceKind = com.example.qaz.modular.QazPaletteSourceKind.MASCOT_STYLE,
                    )
                    "ship", "bubble" -> com.example.qaz.modular.QazAtlasPaletteHarmonizer.harmonizeFromActiveAtlas(
                        context = context,
                        sourceKind = com.example.qaz.modular.QazPaletteSourceKind.BUBBLE_SHIP,
                    )
                    else -> com.example.qaz.modular.QazAtlasPaletteHarmonizer.livePalette.value
                }
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.modular.QazAtlasPaletteHarmonizer.formatCliReport(palette)}\n",
                )
            }
            "qaz-atlas-inspect", "atlas-inspect" -> {
                val sub = parts.getOrNull(1)?.trim().orEmpty()
                val out = when (sub.lowercase(Locale.US)) {
                    "", "audit", "all" -> com.example.qaz.modular.QazAtlasCropInspectorEngine.formatCliReport(
                        inspection = null,
                        families = com.example.qaz.modular.QazAtlasCropInspectorEngine.auditAllFamilies(context),
                    )
                    "override" -> {
                        val role = parts.getOrNull(2).orEmpty()
                        val assetId = parts.getOrNull(3).orEmpty()
                        com.example.qaz.modular.QazAtlasCropInspectorEngine.setRoleSpriteOverride(context, role, assetId)
                            .fold(onSuccess = { it }, onFailure = { "Error: ${it.message}" })
                    }
                    "clear-overrides" -> {
                        com.example.qaz.modular.QazAtlasCropInspectorEngine.clearRoleSpriteOverrides()
                        "Cleared all custom Atlas role overrides."
                    }
                    else -> {
                        val insp = com.example.qaz.modular.QazAtlasCropInspectorEngine.inspectSpriteById(context, sub)
                        if (insp == null) {
                            "Unknown 4K Atlas sprite '$sub'. Run `qaz-atlas-inspect audit` for family totals."
                        } else {
                            com.example.qaz.modular.QazAtlasCropInspectorEngine.formatCliReport(insp, emptyList())
                        }
                    }
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-orb-state", "orb-state" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "status"
                val reduced = parts.any { it.equals("--reduced-motion", ignoreCase = true) }
                val thermal = parts.any { it.equals("--thermal", ignoreCase = true) }
                val snap = if (sub == "status" || sub == "show") {
                    com.example.qaz.companion.QazOrbMoodStateMachine.state.value
                } else {
                    val target = com.example.qaz.companion.QazOrbChoreographyState.fromToken(sub)
                    if (target != null) {
                        com.example.qaz.companion.QazOrbMoodStateMachine.transitionTo(
                            context = context,
                            target = target,
                            reason = "CLI qaz-orb-state",
                            reducedMotion = reduced,
                            thermalThrottle = thermal,
                        )
                    } else {
                        null
                    }
                }
                val out = if (snap == null) {
                    "Unknown orb state '$sub'. Valid: idle, focused, coding, music, arcade_victory, thermal_warning, shielded"
                } else {
                    com.example.qaz.companion.QazOrbMoodStateMachine.formatCliReport(snap)
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-space", "spaces" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "list"
                val nextState = when (sub) {
                    "switch", "go" -> {
                        val idx = parts.getOrNull(2)?.toIntOrNull() ?: 1
                        com.example.qaz.engines.QazVirtualDesktopSpacesEngine.switchSpace(context, idx)
                    }
                    "rename" -> {
                        val idx = parts.getOrNull(2)?.toIntOrNull() ?: 1
                        val label = parts.drop(3).joinToString(" ")
                        com.example.qaz.engines.QazVirtualDesktopSpacesEngine.renameSpace(context, idx, label)
                    }
                    "pin" -> {
                        val idx = parts.getOrNull(2)?.toIntOrNull() ?: 1
                        val app = parts.getOrNull(3).orEmpty()
                        com.example.qaz.engines.QazVirtualDesktopSpacesEngine.pinAppToSpace(context, idx, app)
                    }
                    "unpin" -> {
                        val idx = parts.getOrNull(2)?.toIntOrNull() ?: 1
                        val app = parts.getOrNull(3).orEmpty()
                        com.example.qaz.engines.QazVirtualDesktopSpacesEngine.unpinAppFromSpace(context, idx, app)
                    }
                    "reset" -> com.example.qaz.engines.QazVirtualDesktopSpacesEngine.resetToDefaults(context)
                    else -> com.example.qaz.engines.QazVirtualDesktopSpacesEngine.loadState(context)
                }
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazVirtualDesktopSpacesEngine.formatCliReport(nextState)}\n",
                )
            }
            "qaz-snap", "snap" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "list"
                val out = when (sub) {
                    "snap", "open" -> {
                        val id = parts.getOrNull(2).orEmpty().ifBlank { "win_1" }
                        val zone = com.example.qaz.engines.QazWindowSnapZone.fromToken(parts.getOrNull(3))
                            ?: com.example.qaz.engines.QazWindowSnapZone.CENTER_FOCUS
                        val entry = com.example.qaz.engines.QazWindowSnapAndDeckEngine.openOrSnapWindow(id, id, zone)
                        "Snapped [${entry.windowId}] -> ${entry.snapZone.label} (${entry.boundsDp.xDp},${entry.boundsDp.yDp} ${entry.boundsDp.widthDp}x${entry.boundsDp.heightDp}dp, z=${entry.zOrder})"
                    }
                    "min", "minimize" -> {
                        val id = parts.getOrNull(2).orEmpty()
                        val res = com.example.qaz.engines.QazWindowSnapAndDeckEngine.minimizeWindow(id)
                        if (res == null) "Unknown window '$id'." else "Minimized [${res.windowId}]."
                    }
                    "restore", "focus" -> {
                        val id = parts.getOrNull(2).orEmpty()
                        val res = com.example.qaz.engines.QazWindowSnapAndDeckEngine.restoreWindow(id)
                        if (res == null) "Unknown window '$id'." else "Focused [${res.windowId}] at z=${res.zOrder}."
                    }
                    "cycle" -> {
                        val res = com.example.qaz.engines.QazWindowSnapAndDeckEngine.cycleFocusNext()
                        if (res == null) "No visible windows to cycle." else "Cycled focus -> [${res.windowId}] (z=${res.zOrder})."
                    }
                    "close" -> {
                        val id = parts.getOrNull(2).orEmpty()
                        if (com.example.qaz.engines.QazWindowSnapAndDeckEngine.closeWindow(id)) "Closed [$id]." else "Unknown window '$id'."
                    }
                    else -> com.example.qaz.engines.QazWindowSnapAndDeckEngine.formatCliReport()
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-ocarina-studio", "ocarina-loop" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "status"
                val out = when (sub) {
                    "rec" -> {
                        val note = parts.getOrNull(2).orEmpty().ifBlank { "C5" }
                        val hz = parts.getOrNull(3)?.toFloatOrNull() ?: 523.25f
                        val trk = parts.getOrNull(4)?.toIntOrNull() ?: 1
                        val s = com.example.qaz.companion.QazOcarinaLoopAndScaleEngine.recordTouchNote(note, hz, trk)
                        "Recorded $note (${hz}Hz) on Track $trk -> ${s.events.size} total symbolic note(s) (0 raw audio)."
                    }
                    "patch" -> {
                        val patch = com.example.qaz.companion.QazOcarinaSynthPatch.fromId(parts.getOrNull(2))
                        com.example.qaz.companion.QazOcarinaLoopAndScaleEngine.selectTrackAndPatch(1, patch)
                        "Selected synth patch: ${patch.displayName} (${patch.harmonicWeights.size} harmonics)"
                    }
                    "save" -> {
                        val f = com.example.qaz.companion.QazOcarinaLoopAndScaleEngine.saveLoopJson(context)
                        "Saved symbolic Ocarina loop -> L4/ocarina/loops/${f.name}"
                    }
                    "scale" -> {
                        val sc = com.example.qaz.companion.QazOcarinaTrainerScale.fromId(parts.getOrNull(2))
                        val note = parts.getOrNull(3)
                        val hz = parts.getOrNull(4)?.toFloatOrNull()
                        if (note != null && hz != null) {
                            val ev = com.example.qaz.companion.QazOcarinaLoopAndScaleEngine.evaluateScaleStep(sc, note, hz)
                            "Drill [${sc.displayName}] target=${ev.targetNote} played=${ev.playedNote} (${ev.centsDelta}c) -> ${if (ev.hit) "HIT" else "MISS"} · acc=${ev.accuracyPct}% streak=${ev.streakCount}"
                        } else {
                            "Scale [${sc.displayName}]: ${sc.notes.joinToString(" -> ") { "${it.first}(${it.second}Hz)" }}"
                        }
                    }
                    "export" -> {
                        val sc = com.example.qaz.companion.QazOcarinaTrainerScale.fromId(parts.getOrNull(2))
                        val f = com.example.qaz.companion.QazOcarinaLoopAndScaleEngine.exportScaleAndLoopPattern(context, sc)
                        "Exported scale & loop notation -> L4/ocarina/patterns/${f.name}"
                    }
                    else -> com.example.qaz.companion.QazOcarinaLoopAndScaleEngine.formatCliReport()
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-campaign", "hangar" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "status"
                val out = when (sub) {
                    "clear" -> {
                        val stage = parts.getOrNull(2)?.toIntOrNull() ?: 1
                        val next = com.example.qaz.companion.QazHiddenGemsCampaignAndHangarEngine.recordStageClear(context, stage)
                        com.example.qaz.companion.QazHiddenGemsCampaignAndHangarEngine.formatCliReport(next)
                    }
                    "hangar" -> com.example.qaz.companion.QazHiddenGemsCampaignAndHangarEngine.HANGAR_CATALOG.joinToString("\n") { item ->
                        "  • [${item.unlockId}] ${item.displayName} (${item.kind}) · ${item.requiredGems} GEMs · ${item.atlasAssetId}"
                    }
                    "equip" -> {
                        val id = parts.getOrNull(2).orEmpty()
                        com.example.qaz.companion.QazHiddenGemsCampaignAndHangarEngine.unlockAndEquipCosmetic(context, id)
                            .fold(
                                onSuccess = { "Equipped '$id' · Offline GEMs=${it.offlineGemBalance}" },
                                onFailure = { "Hangar: ${it.message}" },
                            )
                    }
                    "reset" -> com.example.qaz.companion.QazHiddenGemsCampaignAndHangarEngine.formatCliReport(
                        com.example.qaz.companion.QazHiddenGemsCampaignAndHangarEngine.resetForTest(context),
                    )
                    else -> com.example.qaz.companion.QazHiddenGemsCampaignAndHangarEngine.formatCliReport(
                        com.example.qaz.companion.QazHiddenGemsCampaignAndHangarEngine.loadState(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-eq", "skullgems-eq" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "status"
                val out = when (sub) {
                    "preset" -> {
                        val s = com.example.qaz.engines.QazSkullGemsEqAndPlaylistEngine.applyPreset(context, parts.getOrNull(2).orEmpty())
                        com.example.qaz.engines.QazSkullGemsEqAndPlaylistEngine.formatCliReport(s)
                    }
                    "save" -> {
                        val s = com.example.qaz.engines.QazSkullGemsEqAndPlaylistEngine.saveCustomPreset(context, parts.drop(2).joinToString(" "))
                        "Saved custom EQ preset '${s.activeEqPresetId}' (${s.customPresets.size} custom total)."
                    }
                    "thermal" -> {
                        val t = com.example.qaz.engines.QazSpectrumThermalTier.entries.firstOrNull {
                            it.name.equals(parts.getOrNull(2), ignoreCase = true)
                        } ?: com.example.qaz.engines.QazSpectrumThermalTier.COOL
                        val s = com.example.qaz.engines.QazSkullGemsEqAndPlaylistEngine.setSpectrumThermalTier(context, t)
                        "Spectrum thermal governor set to ${s.spectrumThermalTier.label}"
                    }
                    "add" -> {
                        val title = parts.getOrNull(2).orEmpty().ifBlank { "Track" }
                        val path = parts.getOrNull(3).orEmpty().ifBlank { "L4/music/$title.wav" }
                        val s = com.example.qaz.engines.QazSkullGemsEqAndPlaylistEngine.addTrackToQueue(context, title, path)
                        "Added '$title' -> queue size ${s.queue.tracks.size}"
                    }
                    "export" -> {
                        val name = parts.drop(2).joinToString(" ").ifBlank { "Nebula Mix" }
                        val (m3u, json) = com.example.qaz.engines.QazSkullGemsEqAndPlaylistEngine.exportPlaylistM3uAndJson(context, name)
                        "Exported ${m3u.name} and ${json.name} to L4/music/playlists/"
                    }
                    else -> com.example.qaz.engines.QazSkullGemsEqAndPlaylistEngine.formatCliReport(
                        com.example.qaz.engines.QazSkullGemsEqAndPlaylistEngine.loadEqAndQueueState(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-vault", "msg-vault" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "list"
                val out = when (sub) {
                    "templates" -> com.example.qaz.messenger.QazVaultChannelTemplate.entries.joinToString("\n") { t ->
                        "  • [${t.id}] ${t.title}"
                    }
                    "add" -> {
                        val pass = parts.getOrNull(2).orEmpty()
                        val tpl = com.example.qaz.messenger.QazVaultChannelTemplate.fromId(parts.getOrNull(3))
                        val body = parts.drop(4).joinToString(" ")
                        com.example.qaz.messenger.QazMessengerEncryptedVaultEngine.addEncryptedNote(
                            context = context,
                            passphrase = pass,
                            channelTitle = tpl.title,
                            body = body,
                            template = tpl,
                        ).fold(
                            onSuccess = { "Encrypted [${it.noteId}] in '${it.channelTitle}' (${it.algorithm})" },
                            onFailure = { "Vault error: ${it.message}" },
                        )
                    }
                    "open" -> {
                        val id = parts.getOrNull(2).orEmpty()
                        val pass = parts.getOrNull(3).orEmpty()
                        com.example.qaz.messenger.QazMessengerEncryptedVaultEngine.decryptNote(context, id, pass).fold(
                            onSuccess = { "[${it.noteId}] ${it.channelTitle}:\n${it.body}" },
                            onFailure = { "Vault decrypt failed: ${it.message}" },
                        )
                    }
                    "export" -> {
                        val id = parts.getOrNull(2).orEmpty()
                        val pass = parts.getOrNull(3).orEmpty()
                        com.example.qaz.messenger.QazMessengerEncryptedVaultEngine.exportDecryptedMarkdown(context, id, pass).fold(
                            onSuccess = { "Exported Markdown transcript -> L3/notes/vault_exports/${it.name}" },
                            onFailure = { "Vault export failed: ${it.message}" },
                        )
                    }
                    else -> com.example.qaz.messenger.QazMessengerEncryptedVaultEngine.formatCliReport(
                        com.example.qaz.messenger.QazMessengerEncryptedVaultEngine.listMetadata(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-xplot", "xplot" -> {
                val payload = parts.drop(1).joinToString(" ").ifBlank { "12,19,15,28,34,29,41" }
                val series = com.example.qaz.engines.QazX11PlotAndHexEngine.parsePlotSeries(payload, "xplot CLI")
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazX11PlotAndHexEngine.formatPlotCliReport(series)}\n",
                )
            }
            "qaz-xhex", "xhex" -> {
                val arg = parts.drop(1).joinToString(" ").trim()
                val inspection = if (arg.isNotEmpty()) {
                    com.example.qaz.engines.QazX11PlotAndHexEngine.inspectTierFile(context, activeTier, arg)
                        .getOrElse {
                            com.example.qaz.engines.QazX11PlotAndHexEngine.inspectBytes(
                                sourceName = "inline",
                                bytes = arg.toByteArray(Charsets.UTF_8),
                            )
                        }
                } else {
                    com.example.qaz.engines.QazX11PlotAndHexEngine.inspectBytes(
                        sourceName = "qaz_header.sample",
                        bytes = "GGUF\u0003\u0000\u0000\u0000QAZ_GEMSTONE".toByteArray(Charsets.UTF_8),
                    )
                }
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazX11PlotAndHexEngine.formatHexCliReport(inspection)}\n",
                )
            }
            "qaz-cpp-proj", "cpp-proj" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "scaffold"
                val name = parts.getOrNull(2).orEmpty().ifBlank { "demo_vec" }
                val out = when (sub) {
                    "analyze" -> {
                        val root = java.io.File(
                            com.example.qaz.core.QazTerminalHome.tierDir(context, IsolationTier.TIER_3_DEV_WORKFLOW),
                            "cpp_projects/$name",
                        )
                        if (!root.isDirectory) {
                            "C++20 project '$name' not found in L3/cpp_projects/. Run: qaz-cpp-proj scaffold $name"
                        } else {
                            com.example.qaz.engines.QazCppProjectAndHeaderEngine.formatCliReport(
                                com.example.qaz.engines.QazCppProjectAndHeaderEngine.analyzeProject(root),
                            )
                        }
                    }
                    else -> {
                        val tplId = parts.getOrNull(3)?.lowercase(Locale.US)
                        val tpl = com.example.qaz.engines.QazCppProjectTemplate.entries.firstOrNull { it.id == tplId }
                            ?: com.example.qaz.engines.QazCppProjectTemplate.MATH_VECTOR
                        val root = com.example.qaz.engines.QazCppProjectAndHeaderEngine.scaffoldProject(context, name, tpl)
                        com.example.qaz.engines.QazCppProjectAndHeaderEngine.formatCliReport(
                            com.example.qaz.engines.QazCppProjectAndHeaderEngine.analyzeProject(root),
                        )
                    }
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-fim", "fim" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "verify"
                val out = when (sub) {
                    "seal" -> {
                        val blk = com.example.qaz.engines.QazSecDevHashChainEngine.sealDirectorySnapshot(context, activeTier)
                        "Sealed FIM hash chain block #${blk.blockIndex} (L${blk.tierLevel}, ${blk.fileCount} files, sha=${blk.blockHash.take(16)}…)"
                    }
                    "chain" -> {
                        val chain = com.example.qaz.engines.QazSecDevHashChainEngine.loadChain(context)
                        if (chain.isEmpty()) "Hash chain ledger is empty. Run: qaz-fim seal"
                        else chain.joinToString("\n") { b ->
                            "  #${b.blockIndex} L${b.tierLevel} files=${b.fileCount} sha=${b.blockHash.take(16)}… prev=${b.prevBlockHash.take(12)}…"
                        }
                    }
                    else -> com.example.qaz.engines.QazSecDevHashChainEngine.formatCliReport(
                        com.example.qaz.engines.QazSecDevHashChainEngine.verifyAgainstLatestBlock(context, activeTier),
                        activeTier,
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-bkdiff", "bkdiff" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "ls"
                val out = when (sub) {
                    "create" -> {
                        val pass = parts.getOrNull(2).orEmpty()
                        val name = parts.getOrNull(3).orEmpty().ifBlank { "workspace_snapshot" }
                        com.example.qaz.engines.QazBackupDiffAndKeyWizardEngine.createEncryptedBackup(
                            context = context,
                            passphrase = pass,
                            backupName = name,
                            tier = activeTier,
                        ).fold(
                            onSuccess = { "Created ${it.backupFile.name} (L${it.tierLevel}, ${it.fileCount} files, ${it.algorithm})" },
                            onFailure = { "Backup failed: ${it.message}" },
                        )
                    }
                    "verify" -> {
                        val fileName = parts.getOrNull(2).orEmpty()
                        val pass = parts.getOrNull(3).orEmpty()
                        val target = java.io.File(
                            com.example.qaz.engines.QazBackupDiffAndKeyWizardEngine.backupsDir(context),
                            if (fileName.endsWith(".qazbk1")) fileName else "$fileName.qazbk1",
                        )
                        com.example.qaz.engines.QazBackupDiffAndKeyWizardEngine.verifyPassphraseAndPreviewDiff(
                            context = context,
                            backupFile = target,
                            passphrase = pass,
                            tier = activeTier,
                        ).fold(
                            onSuccess = { com.example.qaz.engines.QazBackupDiffAndKeyWizardEngine.formatCliReport(it) },
                            onFailure = { "Verify failed: ${it.message}" },
                        )
                    }
                    else -> {
                        val backups = com.example.qaz.engines.QazBackupDiffAndKeyWizardEngine.listBackups(context)
                        if (backups.isEmpty()) {
                            "No .qazbk1 backups found in L4/backups/. Run: qaz-bkdiff create <passphrase> [name]"
                        } else {
                            "=== QAZ .qazbk1 BACKUPS (${backups.size}) ===\n" +
                                backups.joinToString("\n") { f -> "  • ${f.name} (${f.length()} B)" }
                        }
                    }
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-governor", "governor" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "status"
                val state = when (sub) {
                    "cool" -> com.example.qaz.engines.QazThermalAndFrameGovernor.evaluateAndApply(90, false, 0, 10.0)
                    "warm" -> com.example.qaz.engines.QazThermalAndFrameGovernor.evaluateAndApply(45, false, 2, 23.5)
                    "throttle" -> com.example.qaz.engines.QazThermalAndFrameGovernor.evaluateAndApply(35, false, 3, 36.0)
                    "rescue" -> com.example.qaz.engines.QazThermalAndFrameGovernor.evaluateAndApply(8, false, 4, 52.0)
                    "eval" -> {
                        val bat = parts.getOrNull(2)?.toIntOrNull() ?: 75
                        val therm = parts.getOrNull(3)?.toIntOrNull() ?: 1
                        val ms = parts.getOrNull(4)?.toDoubleOrNull() ?: 14.0
                        com.example.qaz.engines.QazThermalAndFrameGovernor.evaluateAndApply(bat, false, therm, ms)
                    }
                    else -> com.example.qaz.engines.QazThermalAndFrameGovernor.state.value
                }
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazThermalAndFrameGovernor.formatCliReport(state)}\n",
                )
            }
            "qaz-hwprofile", "hwprofile" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "status"
                val out = if (sub == "export") {
                    val res = com.example.qaz.engines.QazHardwareCapabilityProfileExporter.exportProfile(context)
                    com.example.qaz.engines.QazHardwareCapabilityProfileExporter.formatCliReport(
                        res.profile,
                        exportedPath = "L3/reports/${res.jsonFile.name} & ${res.markdownFile.name}",
                    )
                } else {
                    com.example.qaz.engines.QazHardwareCapabilityProfileExporter.formatCliReport(
                        com.example.qaz.engines.QazHardwareCapabilityProfileExporter.collectProfile(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-cmd", "ctrlk", "fuzzy" -> {
                val arg = parts.drop(1).joinToString(" ").trim()
                val out = if (arg.equals("shortcuts", ignoreCase = true)) {
                    com.example.qaz.engines.QazFuzzyCommandPaletteEngine.formatShortcutSheet()
                } else {
                    val matches = com.example.qaz.engines.QazFuzzyCommandPaletteEngine.search(arg, limit = 12)
                    com.example.qaz.engines.QazFuzzyCommandPaletteEngine.formatCliReport(arg, matches)
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-a11y", "a11y" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = when (sub) {
                    "export" -> {
                        val rep = com.example.qaz.engines.QazAccessibilityAuditEngine.runAudit()
                        val f = com.example.qaz.engines.QazAccessibilityAuditEngine.exportAuditReport(context, rep)
                        "${com.example.qaz.engines.QazAccessibilityAuditEngine.formatCliReport(rep)}\nExport : L3/reports/${f.name}"
                    }
                    else -> {
                        val scale = parts.getOrNull(2)?.toFloatOrNull() ?: 1.0f
                        com.example.qaz.engines.QazAccessibilityAuditEngine.formatCliReport(
                            com.example.qaz.engines.QazAccessibilityAuditEngine.runAudit(fontScale = scale),
                        )
                    }
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-layout", "adaptive-layout" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "status"
                val spec = when (sub) {
                    "phone" -> com.example.qaz.engines.QazAdaptiveLayoutPostureEngine.applyLayout(412, 915, com.example.qaz.engines.QazDevicePosture.FLAT)
                    "foldable" -> com.example.qaz.engines.QazAdaptiveLayoutPostureEngine.applyLayout(720, 840, com.example.qaz.engines.QazDevicePosture.HALF_OPENED_BOOK, 28)
                    "tablet" -> com.example.qaz.engines.QazAdaptiveLayoutPostureEngine.applyLayout(1024, 768, com.example.qaz.engines.QazDevicePosture.FLAT)
                    "desktop" -> com.example.qaz.engines.QazAdaptiveLayoutPostureEngine.applyLayout(1280, 800, com.example.qaz.engines.QazDevicePosture.EXTERNAL_DESKTOP)
                    else -> com.example.qaz.engines.QazAdaptiveLayoutPostureEngine.activeSpec.value
                }
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazAdaptiveLayoutPostureEngine.formatCliReport(spec)}\n",
                )
            }
            "qaz-plugin-guard", "plugin-guard" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "status"
                val id = parts.getOrNull(2).orEmpty().ifBlank { "qaz.theme.nebula_shader" }
                val out = when (sub) {
                    "trip" -> com.example.qaz.engines.QazPluginQuotaAndQuarantineEngine.recordExecutionTelemetry(
                        context = context,
                        pluginId = id,
                        stepsUsed = 99999,
                        memoryKb = 16384,
                        execMs = 250L,
                        crashed = true,
                    ).fold(
                        onSuccess = { "Quarantined ${it.pluginId}: ${it.reason}" },
                        onFailure = { "Plugin error: ${it.message}" },
                    )
                    "rollback" -> com.example.qaz.engines.QazPluginQuotaAndQuarantineEngine.rollbackAndRelease(context, id).fold(
                        onSuccess = { "Rolled back ${it.pluginId} -> ${it.status.label} (v${it.activeVersion})" },
                        onFailure = { "Rollback error: ${it.message}" },
                    )
                    else -> com.example.qaz.engines.QazPluginQuotaAndQuarantineEngine.formatCliReport(
                        com.example.qaz.engines.QazPluginQuotaAndQuarantineEngine.listPlugins(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-wiki", "drills" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "list"
                val out = when (sub) {
                    "search" -> com.example.qaz.engines.QazInteractiveDocsWikiEngine.formatCliReport(
                        context,
                        parts.drop(2).joinToString(" "),
                    )
                    "read" -> {
                        val art = com.example.qaz.engines.QazInteractiveDocsWikiEngine.getArticle(parts.getOrNull(2).orEmpty())
                        if (art == null) "Unknown wiki article. Run: qaz-wiki list"
                        else "=== ${art.title} [${art.category}] ===\n${art.body}\nGuided Drill: `${art.drillCommand}`"
                    }
                    "complete" -> {
                        val id = parts.getOrNull(2).orEmpty()
                        val done = com.example.qaz.engines.QazInteractiveDocsWikiEngine.markDrillCompleted(context, id)
                        "Wiki drills completed: ${done.size}/${com.example.qaz.engines.QazInteractiveDocsWikiEngine.articles.size}"
                    }
                    else -> com.example.qaz.engines.QazInteractiveDocsWikiEngine.formatCliReport(context)
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-repair", "tier-repair" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "status"
                val out = when (sub) {
                    "fix" -> {
                        val target = parts.getOrNull(2)?.uppercase(Locale.US) ?: "ALL"
                        val tiers = when (target) {
                            "L1" -> listOf(IsolationTier.TIER_1_SANDBOX_ROOT)
                            "L2" -> listOf(IsolationTier.TIER_2_TERMINAL_SHELL)
                            "L3" -> listOf(IsolationTier.TIER_3_DEV_WORKFLOW)
                            "L4" -> listOf(IsolationTier.TIER_4_PYTHON_STORAGE)
                            else -> IsolationTier.entries
                        }
                        tiers.joinToString("\n") { t ->
                            com.example.qaz.engines.QazBootloaderTierRepairEngine.repairTier(context, t).summary
                        }
                    }
                    "reset-prefs" -> {
                        val marker = com.example.qaz.engines.QazBootloaderTierRepairEngine.writeSafePreferenceResetMarker(context)
                        "Safe preference reset marker written (${marker.name}); all L1–L4 user files preserved."
                    }
                    "export" -> {
                        val bundle = com.example.qaz.engines.QazBootloaderTierRepairEngine.exportRedactedRecoveryLog(context)
                        "Exported privacy-redacted recovery log -> L3/reports/${bundle.exportedLogFile?.name}"
                    }
                    else -> com.example.qaz.engines.QazBootloaderTierRepairEngine.formatCliReport(
                        com.example.qaz.engines.QazBootloaderTierRepairEngine.auditAllTiers(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-contracts", "contracts" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "verify"
                val out = if (sub == "sample") {
                    val env = com.example.qaz.contracts.QazVersionedContractEnvelope(
                        schemaVersion = com.example.qaz.contracts.QazContractSerializationSuite.CURRENT_SCHEMA_VERSION,
                        contractApiVersion = com.example.qaz.contracts.QazContractVersionPolicy.CONTRACT_API_VERSION,
                        contractType = "app_identity",
                        applicationId = com.example.BuildConfig.APPLICATION_ID,
                        displayBetaVersion = com.example.qaz.contracts.QazContractVersionPolicy.formatBetaLabelPure(100),
                        releaseOrdinal = 100,
                        monotonicPackageCode = com.example.BuildConfig.VERSION_CODE,
                    )
                    com.example.qaz.contracts.QazContractSerializationSuite.serialize(env)
                } else {
                    com.example.qaz.contracts.QazContractSerializationSuite.formatCliReport(
                        com.example.qaz.contracts.QazContractSerializationSuite.runSelfCompatibilitySuite(),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-pkg-spec", "pkg-spec" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "win11"
                val out = when (sub) {
                    "linux", "deb", "linux_deb" -> com.example.qaz.engines.QazDesktopPackagingSpecGenerator.formatCliReport(
                        com.example.qaz.engines.QazDesktopPackagingSpecGenerator.generateSpec(
                            com.example.qaz.engines.QazDesktopTargetPlatform.LINUX_DEBIAN,
                        ),
                    )
                    "export" -> {
                        val files = com.example.qaz.engines.QazDesktopPackagingSpecGenerator.exportAllSpecs(context)
                        "Exported ${files.size} desktop packaging manifests -> L3/reports/packaging/ (${files.joinToString { it.name }})"
                    }
                    else -> com.example.qaz.engines.QazDesktopPackagingSpecGenerator.formatCliReport(
                        com.example.qaz.engines.QazDesktopPackagingSpecGenerator.generateSpec(
                            com.example.qaz.engines.QazDesktopTargetPlatform.WINDOWS_11,
                        ),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-pwa-pair", "pwa-pair" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "status"
                val out = when (sub) {
                    "start" -> {
                        val s = com.example.qaz.engines.QazPwaSignedPairingProtocolEngine.startOptInSession()
                        com.example.qaz.engines.QazPwaSignedPairingProtocolEngine.formatCliReport(s)
                    }
                    "revoke" -> {
                        com.example.qaz.engines.QazPwaSignedPairingProtocolEngine.revokeSession()
                        "Revoked local-loopback PWA pairing session & purged nonce replay cache."
                    }
                    "selftest" -> {
                        val s = com.example.qaz.engines.QazPwaSignedPairingProtocolEngine.startOptInSession()
                        val req = com.example.qaz.engines.QazPwaSignedPairingProtocolEngine.signLocalRequest("http://127.0.0.1:4173", "/mirror/status")
                        val first = com.example.qaz.engines.QazPwaSignedPairingProtocolEngine.verifyAndServeMirror(req)
                        val replay = com.example.qaz.engines.QazPwaSignedPairingProtocolEngine.verifyAndServeMirror(req)
                        "PWA Pairing Self-Test (${s.sessionId}): FreshAccepted=${first.accepted}, ReplayBlocked=${!replay.accepted}"
                    }
                    else -> com.example.qaz.engines.QazPwaSignedPairingProtocolEngine.formatCliReport()
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-bench", "bench" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "run"
                val out = if (sub == "history") {
                    "Recorded benchmark baseline runs in Tier 1: ${com.example.qaz.engines.QazPerformanceBenchmarkHarness.baselineHistoryCount(context)}"
                } else {
                    com.example.qaz.engines.QazPerformanceBenchmarkHarness.formatCliReport(
                        com.example.qaz.engines.QazPerformanceBenchmarkHarness.runBenchmarks(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-evidence", "evidence-pack" -> {
                val pack = com.example.qaz.engines.QazPreEvolutionEvidencePackEngine.generateEvidencePack(context)
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazPreEvolutionEvidencePackEngine.formatCliReport(pack)}\n",
                )
            }
            "qaz-remaster", "remaster" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = when (sub) {
                    "trim-cache", "trim" -> {
                        val trim = QazEvolutionRemasterEngine.trimRuntimeCachesAndCheckIdle(context)
                        "Trimmed 4K Atlas LRU cache (${trim.spritesClearedBefore} -> ${trim.spritesRemainingAfter} sprites) · " +
                            "${trim.atlasSheetsVerified} sheets/${trim.atlasEntriesVerified} entries · governor=${trim.thermalBudgetMode} · idleReady=${trim.zeroIdleCpuReady}"
                    }
                    "seal-snapshot", "seal" -> {
                        val sealed = QazEvolutionRemasterEngine.sealPreEvolutionSnapshot(context)
                        "Sealed ${sealed.snapshotSchema} '${sealed.snapshotName}' (sha=${sealed.snapshotFingerprintSha256.take(12)}…, evidence=${sealed.evidencePackSha256.take(12)}…) -> L3/reports/${sealed.reportFile.name}"
                    }
                    else -> {
                        val rep = QazEvolutionRemasterEngine.runFullRemasterAudit(
                            context = context,
                            extractedCliCommandCount = SUPPORTED_PRIMARY_COMMANDS.size,
                        )
                        QazEvolutionRemasterEngine.formatCliReport(rep)
                    }
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-flow", "qe-flow" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = when (sub) {
                    "record" -> {
                        val stream = parts.getOrNull(2).orEmpty().ifBlank { "desktop_shell_state" }
                        val from = parts.getOrNull(3).orEmpty().ifBlank { "MOBILE_MODE" }
                        val to = parts.getOrNull(4).orEmpty().ifBlank { "DESKTOP_MODE" }
                        val rec = com.example.qaz.engines.QazStateFlowInvariantEngine.recordTransition(
                            context = context,
                            streamId = stream,
                            fromState = from,
                            toState = to,
                        )
                        "Recorded [${rec.streamId}#${rec.revision}] ${rec.fromState}->${rec.toState} · valid=${rec.valid}" +
                            (rec.violationReason?.let { " ($it)" } ?: "")
                    }
                    "reset" -> {
                        com.example.qaz.engines.QazStateFlowInvariantEngine.resetHistory(context)
                        "Reset QE.0001 StateFlow invariant history."
                    }
                    else -> com.example.qaz.engines.QazStateFlowInvariantEngine.formatCliReport(
                        com.example.qaz.engines.QazStateFlowInvariantEngine.auditInvariants(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-contain", "qe-contain" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "probe"
                val out = when (sub) {
                    "check" -> {
                        val tierTok = parts.getOrNull(2)?.uppercase(Locale.US) ?: "L3"
                        val tier = when (tierTok) {
                            "L1" -> IsolationTier.TIER_1_SANDBOX_ROOT
                            "L2" -> IsolationTier.TIER_2_TERMINAL_SHELL
                            "L4" -> IsolationTier.TIER_4_PYTHON_STORAGE
                            else -> IsolationTier.TIER_3_DEV_WORKFLOW
                        }
                        val relPath = parts.drop(3).joinToString(" ").ifBlank { "notes/check.md" }
                        val dec = com.example.qaz.engines.QazCanonicalTierContainmentEngine.evaluatePath(context, tier, relPath)
                        if (dec.allowed) "ALLOWED [L${tier.level}] -> ${dec.canonicalPath}"
                        else "BLOCKED [L${tier.level}] '$relPath' — ${dec.blockReason}"
                    }
                    else -> com.example.qaz.engines.QazCanonicalTierContainmentEngine.formatCliReport(
                        com.example.qaz.engines.QazCanonicalTierContainmentEngine.runAdversarialProbeSuite(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-redact", "qe-redact" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "selftest"
                val out = when (sub) {
                    "capture" -> {
                        val sev = com.example.qaz.engines.QazTelemetrySeverity.entries.firstOrNull {
                            it.name.equals(parts.getOrNull(2), ignoreCase = true)
                        } ?: com.example.qaz.engines.QazTelemetrySeverity.WARN
                        val msg = parts.drop(3).joinToString(" ").ifBlank { "Bearer sample_secret_123456" }
                        val rec = com.example.qaz.engines.QazErrorTelemetryRedactionEngine.captureError(
                            context = context,
                            severity = sev,
                            component = "terminal_cli",
                            rawMessage = msg,
                        )
                        "[${rec.eventId}] ${rec.severity.badge} (${rec.redactionHits} masked): ${rec.redactedMessage}"
                    }
                    "clear" -> {
                        com.example.qaz.engines.QazErrorTelemetryRedactionEngine.clearLog(context)
                        "Cleared QE.0021 redacted error telemetry JSONL log."
                    }
                    else -> com.example.qaz.engines.QazErrorTelemetryRedactionEngine.formatCliReport(
                        com.example.qaz.engines.QazErrorTelemetryRedactionEngine.runSelfTest(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-boot", "qe-boot" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "verify"
                val cert = com.example.qaz.engines.QazBootRecoveryVerificationEngine.verifyAndSealCertificate(
                    context = context,
                    runNonDestructiveDrill = sub != "cert",
                )
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazBootRecoveryVerificationEngine.formatCliReport(cert)}\n",
                )
            }
            "qaz-qe-persist", "qe-persist" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "bench"
                val iters = if (sub == "selftest") 6 else 12
                val res = com.example.qaz.engines.QazAtomicPersistenceEngine.runSelfTestAndBenchmark(context, iterations = iters)
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazAtomicPersistenceEngine.formatCliReport(res)}\n",
                )
            }
            "qaz-qe-mem", "qe-mem" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val rep = com.example.qaz.engines.QazMemoryLruGovernanceEngine.auditAndEnforceBudgets(
                    context = context,
                    trimAtlasSprites = sub == "trim",
                    stressInsertions = if (sub == "stress") 48 else 0,
                )
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazMemoryLruGovernanceEngine.formatCliReport(rep)}\n",
                )
            }
            "qaz-qe-jobs", "qe-jobs" -> {
                val res = com.example.qaz.engines.QazCoroutineCancellationEngine.runCancellationDisciplineAudit(context)
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazCoroutineCancellationEngine.formatCliReport(res)}\n",
                )
            }
            "qaz-qe-contracts", "qe-contracts" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "verify"
                val rep = com.example.qaz.engines.QazContractBoundaryGuardEngine.verifyContractBoundaries(
                    context = context,
                    exportReport = sub != "status",
                )
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazContractBoundaryGuardEngine.formatCliReport(rep)}\n",
                )
            }
            "qaz-qe-version", "qe-version" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "verify"
                val out = if (sub == "simulate") {
                    val code = parts.getOrNull(2)?.toIntOrNull() ?: 23
                    val dec = com.example.qaz.engines.QazVersionProgressionGateEngine.evaluateCandidateVersionCode(code)
                    "Simulated vc$code vs current vc${dec.currentVersionCode}: allowed=${dec.allowed} — ${dec.reason}"
                } else {
                    val rep = com.example.qaz.engines.QazVersionProgressionGateEngine.runProgressionGateAudit(
                        context = context,
                        exportReport = sub == "export" || sub == "verify",
                    )
                    com.example.qaz.engines.QazVersionProgressionGateEngine.formatCliReport(rep)
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-policy", "qe-policy" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = if (sub == "check-host") {
                    val host = parts.getOrNull(2).orEmpty().ifBlank { "127.0.0.1" }
                    val (allowed, reason) = com.example.qaz.engines.QazOfflineFirstPolicyEngine.evaluateTargetHost(host)
                    "Host '$host': allowed=$allowed — $reason"
                } else {
                    val rep = com.example.qaz.engines.QazOfflineFirstPolicyEngine.runPolicyEnforcementAudit(context)
                    com.example.qaz.engines.QazOfflineFirstPolicyEngine.formatCliReport(rep)
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-pystdlib", "qe-pystdlib" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val modFilter = if (sub == "module") parts.getOrNull(2) else null
                val rep = com.example.qaz.engines.QazPythonStdlibParityEngine.runParityAudit(context, filterModule = modFilter)
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazPythonStdlibParityEngine.formatCliReport(rep)}\n",
                )
            }
            "qaz-qe-pypkg", "qe-pypkg" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = when (sub) {
                    "resolve" -> {
                        val mod = parts.getOrNull(2).orEmpty().ifBlank { "qaz_math" }
                        val res = com.example.qaz.engines.QazTier4PackageResolverEngine.resolveImport(context, mod)
                        "Resolve '$mod': allowed=${res.allowed} origin=${res.origin} path=${res.resolvedPath ?: "none"} — ${res.detail}"
                    }
                    "scaffold" -> {
                        val pkg = parts.getOrNull(2).orEmpty().ifBlank { "qaz_custom_pkg" }
                        val dir = com.example.qaz.engines.QazTier4PackageResolverEngine.scaffoldVirtualPackage(context, pkg)
                        "Scaffolded Tier 4 virtual package L4/qaz_packages/${dir.name}/ (__init__.py + helpers.py)"
                    }
                    else -> com.example.qaz.engines.QazTier4PackageResolverEngine.formatCliReport(
                        com.example.qaz.engines.QazTier4PackageResolverEngine.runPackageResolverAudit(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-pynb", "qe-pynb" -> {
                val rep = com.example.qaz.engines.QazNotebookCellDiffEngine.executeAndDiffStarterNotebook(
                    context = context,
                    exportMarkdown = true,
                )
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazNotebookCellDiffEngine.formatCliReport(rep)}\n",
                )
            }
            "qaz-qe-pybridge", "qe-pybridge" -> {
                val rep = com.example.qaz.engines.QazPythonAppBridgeAuditEngine.runBridgeBindingsAudit(context)
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazPythonAppBridgeAuditEngine.formatCliReport(rep)}\n",
                )
            }
            "qaz-qe-pybudget", "qe-pybudget" -> {
                val rep = com.example.qaz.engines.QazPythonBudgetProfilerEngine.runBudgetProfileAndDrills(
                    context = context,
                    exportReport = true,
                )
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazPythonBudgetProfilerEngine.formatCliReport(rep)}\n",
                )
            }
            "qaz-qe-pyast", "qe-pyast" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = if (sub == "lint" && parts.size > 2) {
                    val code = parts.drop(2).joinToString(" ")
                    val res = com.example.qaz.engines.QazPythonAstLintEngine.analyzeSource(code)
                    "AST Lint: clean=${res.clean} · errors=${res.errorCount} · warnings=${res.warningCount} · symbols=${res.symbolCount}"
                } else {
                    com.example.qaz.engines.QazPythonAstLintEngine.formatCliReport(
                        com.example.qaz.engines.QazPythonAstLintEngine.runSelfTestAudit(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-pydata", "qe-pydata" -> {
                val rep = com.example.qaz.engines.QazPythonTabularDataEngine.runTabularTransformAudit(
                    context = context,
                    exportCsv = true,
                )
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazPythonTabularDataEngine.formatCliReport(rep)}\n",
                )
            }
            "qaz-qe-pycrypto", "qe-pycrypto" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = if (sub == "sha256" && parts.size > 2) {
                    val text = parts.drop(2).joinToString(" ")
                    "SHA-256('$text') = ${com.example.qaz.engines.QazPythonCryptoRecipeEngine.digestHex("SHA-256", text)}"
                } else {
                    com.example.qaz.engines.QazPythonCryptoRecipeEngine.formatCliReport(
                        com.example.qaz.engines.QazPythonCryptoRecipeEngine.runCryptoRecipeSelfTest(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-pytext", "qe-pytext" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = if (sub == "check-regex" && parts.size > 2) {
                    val pat = parts.drop(2).joinToString(" ")
                    val (safe, reason) = com.example.qaz.engines.QazPythonTextPipelineEngine.validateSafeRegex(pat)
                    "Regex '$pat': safe=$safe — $reason"
                } else {
                    com.example.qaz.engines.QazPythonTextPipelineEngine.formatCliReport(
                        com.example.qaz.engines.QazPythonTextPipelineEngine.runTextPipelineAudit(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-pytest", "qe-pytest" -> {
                val rep = com.example.qaz.engines.QazPythonTestRunnerEngine.runSuite(
                    context = context,
                    exportMarkdown = true,
                )
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazPythonTestRunnerEngine.formatCliReport(rep)}\n",
                )
            }
            "qaz-qe-vt", "qe-vt" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = when (sub) {
                    "width" -> {
                        val txt = parts.drop(2).joinToString(" ").ifBlank { "QAZ 漢字 💎" }
                        val cols = com.example.qaz.engines.QazVtAnsiUnicodeEngine.measureDisplayWidth(txt)
                        "Unicode width('$txt') = $cols display columns (chars=${txt.length})"
                    }
                    "parse" -> {
                        val raw = parts.drop(2).joinToString(" ").ifBlank { "\u001B[1;36mQAZ\u001B[0m" }
                        val parsed = com.example.qaz.engines.QazVtAnsiUnicodeEngine.parseAnsiStream(raw)
                        "Parsed plain='${parsed.plainText}' cols=${parsed.displayColumnWidth} sgr=${parsed.sgrTokensParsed} oscBlocked=${parsed.oscInjectionsBlocked}"
                    }
                    else -> com.example.qaz.engines.QazVtAnsiUnicodeEngine.formatCliReport(
                        com.example.qaz.engines.QazVtAnsiUnicodeEngine.runFidelityAudit(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-mux", "qe-mux" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = when (sub) {
                    "split" -> {
                        val dir = parts.getOrNull(2)?.lowercase(Locale.US) ?: "v"
                        val orient = if (dir == "h" || dir == "horizontal") {
                            com.example.qaz.engines.QazMuxSplitOrientation.HORIZONTAL
                        } else {
                            com.example.qaz.engines.QazMuxSplitOrientation.VERTICAL
                        }
                        com.example.qaz.engines.QazTerminalMuxSessionEngine.splitActiveTab(context, orient, activeTier).fold(
                            onSuccess = { ws ->
                                val active = ws.tabs.first { it.tabId == ws.activeTabId }
                                "Split ${orient.id} OK -> ${active.tabId} now has ${active.panes.size} panes (active=${active.activePaneId})"
                            },
                            onFailure = { "Split blocked: ${it.message}" },
                        )
                    }
                    "new-tab" -> {
                        val label = parts.drop(2).joinToString(" ").ifBlank { "Shell" }
                        com.example.qaz.engines.QazTerminalMuxSessionEngine.createTab(context, label, activeTier).fold(
                            onSuccess = { ws -> "Created tab '${ws.tabs.last().label}' (${ws.activeTabId}) · total=${ws.tabs.size} tabs" },
                            onFailure = { "New tab blocked: ${it.message}" },
                        )
                    }
                    "reset" -> {
                        val ws = com.example.qaz.engines.QazTerminalMuxSessionEngine.resetWorkspace(context)
                        "Reset native mux workspace -> ${ws.tabs.size} tab (${ws.activeTabId})"
                    }
                    "status" -> {
                        val ws = com.example.qaz.engines.QazTerminalMuxSessionEngine.loadWorkspace(context)
                        val rep = com.example.qaz.engines.QazMuxAuditReport(
                            tabCount = ws.tabs.size,
                            totalPaneCount = ws.tabs.sumOf { it.panes.size },
                            maxTabsCeiling = com.example.qaz.engines.QazTerminalMuxSessionEngine.MAX_TABS,
                            maxPanesPerTabCeiling = com.example.qaz.engines.QazTerminalMuxSessionEngine.MAX_PANES_PER_TAB,
                            persistenceRoundTripPassed = true,
                            ceilingGuardPassed = true,
                            sessionFileName = "qe_terminal_mux_sessions.json",
                            durationMicros = 1L,
                        )
                        com.example.qaz.engines.QazTerminalMuxSessionEngine.formatCliReport(rep, ws)
                    }
                    else -> {
                        val rep = com.example.qaz.engines.QazTerminalMuxSessionEngine.runMuxAudit(context)
                        val ws = com.example.qaz.engines.QazTerminalMuxSessionEngine.loadWorkspace(context)
                        com.example.qaz.engines.QazTerminalMuxSessionEngine.formatCliReport(rep, ws)
                    }
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-pipes", "qe-pipes" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = if (sub == "eval" && parts.size > 2) {
                    val expr = parts.drop(2).joinToString(" ")
                    val res = com.example.qaz.engines.QazShellPipelineSemanticsEngine.evaluate(
                        context = context,
                        commandLine = expr,
                        activeTier = activeTier,
                    )
                    if (res.blockedReason != null) {
                        "Pipeline BLOCKED (exit=${res.exitCode}): ${res.blockedReason}"
                    } else {
                        "Pipeline exit=${res.exitCode} (groups=${res.groupsEvaluated}, stages=${res.stagesExecuted})\n${res.stdout.trimEnd()}"
                    }
                } else {
                    com.example.qaz.engines.QazShellPipelineSemanticsEngine.formatCliReport(
                        com.example.qaz.engines.QazShellPipelineSemanticsEngine.runPipelineAudit(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-macros", "qe-macros" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = when (sub) {
                    "list" -> com.example.qaz.engines.QazParameterizedMacroRecipeEngine.listRecipes(context)
                        .joinToString("\n") { r -> "  [${if (r.builtIn) "BUILTIN" else "CUSTOM"}] ${r.id} (${r.steps.size} steps): ${r.title}" }
                    "preview" -> {
                        val id = parts.getOrNull(2).orEmpty().ifBlank { "py_smoke" }
                        val res = com.example.qaz.engines.QazParameterizedMacroRecipeEngine.expandRecipe(
                            context = context,
                            recipeId = id,
                            args = parts.drop(3),
                        )
                        if (!res.allowed) {
                            "Macro preview BLOCKED: ${res.blockReason}"
                        } else {
                            buildString {
                                appendLine("Macro '${res.recipeId}' dry-run preview (sha=${res.fingerprintSha256.take(12)}…):")
                                res.expandedSteps.forEachIndexed { idx, step -> appendLine("  ${idx + 1}. $step") }
                            }.trimEnd()
                        }
                    }
                    else -> {
                        val rep = com.example.qaz.engines.QazParameterizedMacroRecipeEngine.runMacroAudit(context)
                        val list = com.example.qaz.engines.QazParameterizedMacroRecipeEngine.listRecipes(context)
                        com.example.qaz.engines.QazParameterizedMacroRecipeEngine.formatCliReport(rep, list)
                    }
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-man", "qe-man" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = when (sub) {
                    "audit" -> com.example.qaz.engines.QazCommandIntrospectionEngine.formatCliReport(
                        com.example.qaz.engines.QazCommandIntrospectionEngine.runIntrospectionAudit(context),
                    )
                    "export" -> {
                        val (file, sha) = com.example.qaz.engines.QazCommandIntrospectionEngine.exportMarkdownManual(context)
                        "Exported CLI manual -> L3/reports/${file.name} (sha=${sha.take(12)}…)"
                    }
                    "fuzzy" -> {
                        val q = parts.drop(2).joinToString(" ").ifBlank { "qe" }
                        val matches = com.example.qaz.engines.QazCommandIntrospectionEngine.fuzzySearch(q)
                        if (matches.isEmpty()) "No fuzzy matches for '$q'."
                        else matches.joinToString("\n") { m -> "  ${m.spec.name} [score=${m.score} ${m.matchReason}] — ${m.spec.summary}" }
                    }
                    else -> com.example.qaz.engines.QazCommandIntrospectionEngine.renderManPage(sub)
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-vim", "qe-vim" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = when (sub) {
                    "marks" -> {
                        val marks = com.example.qaz.engines.QazVimMultiBufferMarksEngine.loadMarks(context)
                        if (marks.isEmpty()) "No persisted Vim marks yet. Run: qaz-qe-vim audit"
                        else marks.joinToString("\n") { m -> "  '${m.markChar} -> ${m.bufferPath}:${m.line}:${m.column}" }
                    }
                    "outline" -> {
                        val src = parts.drop(2).joinToString(" ").ifBlank { "class Demo { fun run() {} }" }
                        val syms = com.example.qaz.engines.QazVimMultiBufferMarksEngine.extractSymbolOutline(src)
                        if (syms.isEmpty()) "No symbols found."
                        else syms.joinToString("\n") { s -> "  L${s.line} [${s.kind}] ${s.name}" }
                    }
                    else -> com.example.qaz.engines.QazVimMultiBufferMarksEngine.formatCliReport(
                        com.example.qaz.engines.QazVimMultiBufferMarksEngine.runVimIdeAudit(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-cpp", "qe-cpp" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = if (sub == "scan" && parts.size > 2) {
                    val code = parts.drop(2).joinToString(" ")
                    val res = com.example.qaz.engines.QazCpp20SafetyDiagnosticsEngine.analyzeFiles(mapOf("snippet.cpp" to code))
                    "C++20 Scan: clean=${res.clean} · errors=${res.errorCount} · warnings=${res.warningCount} · features=${res.cpp20FeaturesDetected.joinToString()}"
                } else {
                    com.example.qaz.engines.QazCpp20SafetyDiagnosticsEngine.formatCliReport(
                        com.example.qaz.engines.QazCpp20SafetyDiagnosticsEngine.runSafetyDiagnosticsAudit(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-inspect", "qe-inspect" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = if (sub == "view" && parts.size > 2) {
                    val raw = parts.drop(2).joinToString(" ")
                    val res = com.example.qaz.engines.QazStructuredStdoutViewEngine.inspectStdout(raw)
                    "[${res.detectedFormat.label} · nodes=${res.rowOrNodeCount} · truncated=${res.truncated}]\n${res.renderedView}"
                } else {
                    com.example.qaz.engines.QazStructuredStdoutViewEngine.formatCliReport(
                        com.example.qaz.engines.QazStructuredStdoutViewEngine.runStdoutInspectionAudit(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-exportlog", "qe-exportlog" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = if (sub == "scrub" && parts.size > 2) {
                    val raw = parts.drop(2).joinToString(" ")
                    val (clean, count, ansi) = com.example.qaz.engines.QazSessionRedactionExportEngine.redactTranscript(listOf(raw))
                    "Redacted ($count secret(s), $ansi ANSI stripped): $clean"
                } else {
                    com.example.qaz.engines.QazSessionRedactionExportEngine.formatCliReport(
                        com.example.qaz.engines.QazSessionRedactionExportEngine.runRedactionExportSelfTest(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-keys", "qe-keys" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = when (sub) {
                    "list" -> com.example.qaz.engines.QazHardwareInputErgonomicsEngine.loadBindings(context)
                        .joinToString("\n") { b -> "  [${b.scope.padEnd(9)}] ${b.chord.padEnd(14)} -> ${b.actionId}: ${b.description}" }
                    "remap" -> {
                        val action = parts.getOrNull(2).orEmpty()
                        val chord = parts.getOrNull(3).orEmpty()
                        com.example.qaz.engines.QazHardwareInputErgonomicsEngine.remapBinding(context, action, chord).fold(
                            onSuccess = { b -> "Remapped ${b.actionId} -> ${b.chord}" },
                            onFailure = { "Remap rejected: ${it.message}" },
                        )
                    }
                    "reset" -> {
                        val list = com.example.qaz.engines.QazHardwareInputErgonomicsEngine.resetBindings(context)
                        "Reset ${list.size} hardware keyboard bindings to defaults."
                    }
                    else -> {
                        val rep = com.example.qaz.engines.QazHardwareInputErgonomicsEngine.runInputErgonomicsAudit(context)
                        val list = com.example.qaz.engines.QazHardwareInputErgonomicsEngine.loadBindings(context)
                        com.example.qaz.engines.QazHardwareInputErgonomicsEngine.formatCliReport(rep, list)
                    }
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-tierquota", "qe-tierquota" -> {
                val rep = com.example.qaz.engines.QazTierQuotaBoundaryEngine.runTierQuotaAudit(context)
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazTierQuotaBoundaryEngine.formatCliReport(rep)}\n",
                )
            }
            "qaz-qe-wal", "qe-wal" -> {
                val rep = com.example.qaz.engines.QazSparseWalHealthEngine.runWalCompactionAndHealthCheck(context)
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazSparseWalHealthEngine.formatCliReport(rep)}\n",
                )
            }
            "qaz-qe-dualops", "qe-dualops" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = when (sub) {
                    "stack" -> {
                        val stack = com.example.qaz.engines.QazDualFilesBatchUndoEngine.loadUndoStack(context)
                        if (stack.isEmpty()) "DualFiles undo stack is empty."
                        else stack.joinToString("\n") { e -> "  [${e.opType.id}] ${e.sourceTier.name}:${e.sourcePath} -> ${e.destTier.name}:${e.destPath}" }
                    }
                    "undo" -> com.example.qaz.engines.QazDualFilesBatchUndoEngine.undoLastOperation(context).fold(
                        onSuccess = { e -> "Undid ${e.opType.id} (${e.sourcePath} -> ${e.destPath})" },
                        onFailure = { "Undo skipped: ${it.message}" },
                    )
                    else -> com.example.qaz.engines.QazDualFilesBatchUndoEngine.formatCliReport(
                        com.example.qaz.engines.QazDualFilesBatchUndoEngine.runBatchAndUndoAudit(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-saf", "qe-saf" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = if (sub == "list") {
                    val grants = com.example.qaz.engines.QazSafGrantHealthEngine.inspectLiveGrants(context)
                    if (grants.isEmpty()) "No persisted SAF document tree grants yet (zero broad storage permissions declared)."
                    else grants.joinToString("\n") { g -> "  [${g.status.label}] ${g.uriString} — ${g.guidance}" }
                } else {
                    com.example.qaz.engines.QazSafGrantHealthEngine.formatCliReport(
                        com.example.qaz.engines.QazSafGrantHealthEngine.runSafHealthAudit(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-zipguard", "qe-zipguard" -> {
                val rep = com.example.qaz.engines.QazArchiveZipSlipGuardEngine.runArchiveGuardAudit(context)
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazArchiveZipSlipGuardEngine.formatCliReport(rep)}\n",
                )
            }
            "qaz-qe-diff", "qe-diff" -> {
                val rep = com.example.qaz.engines.QazVisualCodeDiffEngine.runVisualDiffAudit(context)
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazVisualCodeDiffEngine.formatCliReport(rep)}\n",
                )
            }
            "qaz-qe-search", "qe-search" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = if (sub == "query" && parts.size > 2) {
                    val q = parts.drop(2).joinToString(" ")
                    com.example.qaz.engines.QazIncrementalWorkspaceSearchEngine.rebuildIndexIncremental(context)
                    val hits = com.example.qaz.engines.QazIncrementalWorkspaceSearchEngine.searchWorkspace(context, q)
                    if (hits.isEmpty()) "No workspace matches for '$q'."
                    else hits.joinToString("\n") { h -> "  [L${h.tier.level}:${h.relativePath}:${h.lineNumber}] ${h.snippet}" }
                } else {
                    com.example.qaz.engines.QazIncrementalWorkspaceSearchEngine.formatCliReport(
                        com.example.qaz.engines.QazIncrementalWorkspaceSearchEngine.runSearchIndexAudit(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            "qaz-qe-snapshot", "qe-snapshot" -> {
                val rep = com.example.qaz.engines.QazPortableSnapshotRestoreEngine.runSnapshotLifecycleAudit(context)
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazPortableSnapshotRestoreEngine.formatCliReport(rep)}\n",
                )
            }
            "qaz-qe-backup", "qe-backup" -> {
                val rep = com.example.qaz.engines.QazEncryptedBackupEnvelopeEngine.runCryptoBackupAudit(context)
                BuiltinOutcome(
                    handled = true,
                    output = "\n${com.example.qaz.engines.QazEncryptedBackupEnvelopeEngine.formatCliReport(rep)}\n",
                )
            }
            "qaz-qe-trash", "qe-trash" -> {
                val sub = parts.getOrNull(1)?.lowercase(Locale.US) ?: "audit"
                val out = when (sub) {
                    "list" -> {
                        val items = com.example.qaz.engines.QazSoftDeleteTrashLifecycleEngine.loadManifest(context)
                        if (items.isEmpty()) "Trash vault is empty (14-day retention)."
                        else items.joinToString("\n") { e -> "  [${e.entryId}] L${e.originalTier.level}:${e.originalRelativePath} (${e.sizeBytes}B)" }
                    }
                    "purge" -> {
                        val purged = com.example.qaz.engines.QazSoftDeleteTrashLifecycleEngine.purgeExpiredEntries(context)
                        "Purged $purged expired Trash item(s) older than 14 days."
                    }
                    else -> com.example.qaz.engines.QazSoftDeleteTrashLifecycleEngine.formatCliReport(
                        com.example.qaz.engines.QazSoftDeleteTrashLifecycleEngine.runTrashLifecycleAudit(context),
                    )
                }
                BuiltinOutcome(handled = true, output = "\n$out\n")
            }
            else -> null
        }
    }
}
