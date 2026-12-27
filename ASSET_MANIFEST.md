# Kaşifci Asset Manifest

Branch: `feature/offline-adaptive-core`
Status: release audit in progress. This manifest deliberately distinguishes confirmed license files from assets whose provenance is not yet evidenced.

## Fonts

| Asset | In-app path | License evidence | Release status |
|---|---|---|---|
| Fredoka | `app/src/main/res/font/fredoka.ttf` | OFL text included at `app/src/main/res/raw/fredoka_ofl.txt` | Verify font binary version/hash against the included upstream OFL release |
| Nunito | `app/src/main/res/font/nunito.ttf` | OFL text included at `app/src/main/res/raw/nunito_ofl.txt` | Verify font binary version/hash against the included upstream OFL release |

## Raster images — provenance not yet verified

The following files are present in the Android drawable resources. A filename or presence in the repository is not proof of ownership or license.

| Asset | In-app path | Current evidence | Required action |
|---|---|---|---|
| Animal game image | `app/src/main/res/drawable/img_game_animals.jpg` | No source/license record located in the current audit | Identify original creator/source and license, or replace with original commissioned/generated artwork |
| Number game image | `app/src/main/res/drawable/img_game_numbers.jpg` | No source/license record located in the current audit | Identify original creator/source and license, or replace with original commissioned/generated artwork |
| Shapes game image | `app/src/main/res/drawable/img_game_shapes.jpg` | No source/license record located in the current audit | Identify original creator/source and license, or replace with original commissioned/generated artwork |
| Hero world image | `app/src/main/res/drawable/img_hero_world.jpg` | No source/license record located in the current audit | Identify original creator/source and license, or replace with original commissioned/generated artwork |

## Vector launcher resources

| Asset | In-app path | Review |
|---|---|---|
| Launcher background | `app/src/main/res/drawable/ic_launcher_background.xml` | Review as project-authored vector; retain source history |
| Launcher foreground | `app/src/main/res/drawable/ic_launcher_foreground.xml` | Review as project-authored vector; retain source history |

## Acceptance criteria before public release

- Every shipped image/font has a named source, exact version, license, and required attribution.
- Font binary hashes/versions match the corresponding license distribution.
- Unverified raster images are replaced or documented with acceptable rights evidence.
- No third-party logos, characters, music, or media are included without permission.
- Optimized assets are checked on phone, tablet, and Android TV layouts.
- The final release package includes this manifest and any required notices.

**Release gate:** Do not describe the asset set as fully copyright-cleared until every row above has evidence and the audit is signed off.
