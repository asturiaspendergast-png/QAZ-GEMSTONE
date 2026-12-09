# Vera Bishop — Archive Inventory and Integrity Manifest v2

**Inventory date:** 2026-10-20  
**Scope:** Notion archive consolidation, canonical numbered scripts, Build 211, selected roadmaps/workbooks, and searchable text exports from historical ZIP bundles.

## Notion pages

- Main project dashboard: `https://app.notion.com/p/3cab95cdbef881c0a0c2cdffee27c0c1?pvs=204`
- Complete Documentation & Source Code Archive: `https://app.notion.com/p/3ffb95cdbef8819c99ebd16c644666f1?pvs=204`
- Historical Versions & Archive Source Exports: `https://app.notion.com/p/3ffb95cdbef88149a506ca9b5cee9c57?pvs=204`
- Build 211 implementation record: `https://app.notion.com/p/3ffb95cdbef881a78887ec5c690fd33a?pvs=204`
- Source Recovery & Roadmap Ledger: `https://app.notion.com/p/3cab95cdbef881feb51fcf0abf73af6b?pvs=204`

## Direct Notion text attachments

### Canonical / current Build 211 record

- `VERA_BISHOP_MASTER_SOURCE_DOCUMENT_001-260_v2.md` — complete consolidated master; recoverable numbered source scripts 001–210, Build 211 authored revision and source/tests, recovery register 212–260.
- `VERA_ALL_SCRIPTS_ORDERED.txt` — canonical ordered script source 001–210.
- `VERA_REVIEWED_SCRIPTS_TO_ATTENTION.txt` — reviewed subset, separate from the full numbered archive.
- `Improving_Veras_Personality.txt` — separate source note; not silently merged into code.
- `VERA_BISHOP_BUILD_211_COMPLETE_SOURCE_ARCHIVE.md` — complete text anthology of the Build 211 package's text-based source, tests, documentation, configuration, and manifest files except the master source document attached separately.
- `VERA_BISHOP_ARCHIVE_MANIFEST_2026-10-20.md` — earlier inventory snapshot; superseded in completeness notes by this v2 manifest.

### Searchable PDF text extractions

- `TEXT_EXTRACTION_Vera_Long_Horizon_Cognitive_Platform_Roadmap_v2.md` — extracted text from the 23-page roadmap v2 PDF.
- `TEXT_EXTRACTION_Vera_Long_Horizon_Cognitive_Platform_Script_Workbook.md` — extracted text from the 216-page Script Workbook PDF.
- `TEXT_EXTRACTION_Vera_Bishop_Advanced_Roadmap_Architecture.md` — extracted text from the 18-page Advanced Roadmap Architecture PDF.

These are searchable derived text, not visual replacements for the PDFs. The Blueprint PDF extraction yielded only a tiny amount of text and is not claimed as a complete transcription.

### Historical archive text exports

All items below are decoded, searchable exports of text/source members from distinct ZIP files. Their own headers record archive identity/hash information and per-file path/hash/size/checksum metadata. Parts should be kept together and in order.

**`VeraBishopadvancedwork.zip` — 5 parts**
- `VeraBishopadvancedwork_zip_part01_of_05.md`
- `VeraBishopadvancedwork_zip_part02_of_05.md`
- `VeraBishopadvancedwork_zip_part03_of_05.md`
- `VeraBishopadvancedwork_zip_part04_of_05.md`
- `VeraBishopadvancedwork_zip_part05_of_05.md`

**`VERA_FULL_REVIEWED_SCRIPT_BUNDLE.zip` — 2 parts**
- `VERA_FULL_REVIEWED_SCRIPT_BUNDLE_zip_part01_of_02.md`
- `VERA_FULL_REVIEWED_SCRIPT_BUNDLE_zip_part02_of_02.md`

**`vera_reviewed_scripts_to_attention.zip` — 1 part**
- `vera_reviewed_scripts_to_attention_zip_part01_of_01.md`

**`Vera_Long_Horizon_Cognitive_Platform_Starter_Scaffold.zip` — 1 part**
- `Vera_Long_Horizon_Cognitive_Platform_Starter_Scaffold_zip_part01_of_01.md`

**`vera_live_v4.5.zip` — 2 parts**
- `vera_live_v4_5_zip_part01_of_02.md`
- `vera_live_v4_5_zip_part02_of_02.md`

**`vera_live_v4.6.zip` — 2 parts**
- `vera_live_v4_6_zip_part01_of_02.md`
- `vera_live_v4_6_zip_part02_of_02.md`

**`vera_live_v4.7.zip` — 2 parts**
- `vera_live_v4_7_zip_part01_of_02.md`
- `vera_live_v4_7_zip_part02_of_02.md`

**`VProadmap.zip` — 1 part**
- `VProadmap_zip_part01_of_01.md`

**Historical export catalog**
- `VERA_BISHOP_HISTORICAL_ARCHIVE_TEXT_EXPORT_CATALOG.md`

## Source integrity and status rules

- The ordered script archive identifies a canonical numbered sequence of scripts 001–210. The older Workbook describes 208 starter/interface files. Preserve this discrepancy exactly instead of reconciling it silently.
- Build 211 Runtime Lifecycle Kernel is newly implemented work, recorded as a conversation revision. It is not being claimed as historical source recovered from a past archive.
- Build 211 reported validation: 20 automated tests passed; `compileall` completed successfully for the recorded package directories. This does not demonstrate a complete end-to-end cognitive cycle or human-level intelligence.
- Entries 212–260 remain recovery-required in the current master unless original artifacts are found or newly authored work is explicitly labeled as such.
- Vera Live v4.5, v4.6, and v4.7 are preserved as three distinct historical snapshots, never automatically merged into the canonical ordered source.
- The advanced work, reviewed, scaffold, and roadmap archives are likewise preserved as independent sources pending path/hash reconciliation.

## Raw binary upload limitation

The Notion binary File Upload API route was attempted, but `api.notion.com` failed DNS resolution from this execution environment (`curl: Could not resolve host: api.notion.com`). Therefore, **the raw ZIP and PDF binaries themselves are not claimed as uploaded to Notion**. Their relevant decoded UTF-8 source/documentation content is attached as searchable text in the Notion pages linked above. The original local ZIP/PDF files must remain the byte-preserving sources of record and should be imported as binaries when a working upload route is available.

Text export constraints: wrapper headings and code fences are added for each archive member. The file content is preserved as text where it decodes cleanly, but the Markdown export is not byte-identical to a ZIP. Non-text binary archive members are not represented as source code. Check the listed archive hash against the original ZIP and the individual file hash against the original member before using an export for forensic reconstruction.

## Representative local artifact SHA-256 inventory

| Local path | Bytes | SHA-256 |
|---|---:|---|
| `/mnt/data/VERA_BISHOP_MASTER_SOURCE_DOCUMENT_001-260_v2.md` | 170586 | `7cac95c0dfe5d6dd78be5cd54ae4068e9c29684c6c8ac9c776630d2a6946bd4c` |
| `/mnt/data/VERA_BISHOP_MASTER_SOURCE_DOCUMENT_001-260.md` | 145986 | `b7411b0902a8253be1d82cc3692c29f29f7a231ea6aaf56929c36be7a1224359` |
| `/mnt/data/files/VERA_ALL_SCRIPTS_ORDERED.txt` | 111739 | `1fb0699e6779935704a690e67227fed1bc7db39908510cf130bce0ca647caadc` |
| `/mnt/data/VERA_FULL_REVIEWED_SCRIPT_BUNDLE.zip` | 274030 | `31a9feda6d03cef5737ad68bd6dae37f1b75489ffa1ec1f8465204804f05551a` |
| `/mnt/data/vera_reviewed_scripts_to_attention.zip` | 24920 | `fd4858b6ebbc99725f56e2a70b42050f4a4a445677dac6228cbc5fb75b3ccec0` |
| `/mnt/data/VeraBishopadvancedwork.zip` | 3695897 | `ea6d2e8acf4cf82efb0257cef04a0003db6d5d346a728fb3821e14bbbcc0d446` |
| `/mnt/data/Vera_Long_Horizon_Cognitive_Platform_Starter_Scaffold.zip` | 91493 | `5abca8256fee5b4176d5197a0aa8f2a37adb10d1f700031d3ef100d9b82ce18e` |
| `/mnt/data/VERA_BISHOP_BUILD_211_RUNTIME_KERNEL.zip` | 141478 | `ef1003c56dc8762e44b812439914132a4799dea971addf177b82a65352bec596` |
| `/mnt/data/Vera_Long_Horizon_Cognitive_Platform_Roadmap_v2.pdf` | 395580 | `d174d94a527c65580720bd281f298f3559f0c0a39038355c21c18a415bb895e1` |
| `/mnt/data/Vera_Long_Horizon_Cognitive_Platform_Script_Workbook.pdf` | 213161 | `fb164ca402c6e6b216db85e298f8933ad7b3921be21dd0421ff2afd906272394` |
| `/mnt/data/vera_build_audit/vera_live_v4.5.zip` | 63300 | `b6c04c16a1baf1734dc874810b14caae48e42f28485d308a8be0f68b18ca0535` |
| `/mnt/data/vera_build_audit/vera_live_v4.6.zip` | 73443 | `92e9d5c9a7c57e087f1149da624967b37f6f8060ed67ff453f862ae67620c9cd` |
| `/mnt/data/vera_build_audit/vera_live_v4.7.zip` | 76659 | `28ed4db068149d9584f9e99fe4dcbfbfdd2b1e6b32e715fc88c3a75d33fea7dd` |
| `/mnt/data/vera_build_audit/VERA_REVIEWED_SCRIPTS_TO_ATTENTION.txt` | 37447 | `108df2b3f42c2b1ab406fa1aad25a02f4f8e41b33acb6f8fdf9ff9be01c69684` |

## Recommended final reconciliation workflow

1. Keep original local archives immutable.
2. Verify archive-level SHA-256 values before comparison.
3. Compare duplicate paths by file hash and diff, and record renamed/moved modules explicitly.
4. Assign each code copy a source state: authoritative canonical, historical version, conversation revision, proposed, or missing/recovery-required.
5. Do not mark a module implemented/integrated solely because a file exists.
6. Preserve and retest all code changes in an executable version-control repository when one is connected.
