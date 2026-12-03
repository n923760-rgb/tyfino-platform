# Previous Live channel starts on playback

## Task and authority

- Task `TYFINO-20261203-previous-live-start`, implementation, opened on 2026-12-02 UTC under the owner's Premium Experience Program. Implementation and sequential self-review by Codex.
- Repository `n923760-rgb/tyfino-platform`; official base `091f8129967a6f61f512e7a28fd6b8856fd72a15`, tree `f31354302ffdb02a68f10ee94cc3128343de239c`; branch `fix/previous-live-actual-start`.
- Scope: actual start of an existing foreground Live session, the previous-channel pair and its regression proof. The existing playback contract, account separation, retry behavior and one-player model apply. Protected release, signing, merge and production actions require specific owner authorization.

## Confirmed behavior and correction

The previous-channel pair was changed in Media3's first `STATE_READY` callback. A lifecycle `ON_STOP` releases the player. The next `ON_START` prepares a fresh player with automatic play disabled, so it can reach `STATE_READY` without playing. A correctly prepared but unplayed stream could therefore replace the last successful Live channel. The playback contract requires a successful start to change the pair.

The callback now records the Live selection on the first `isPlaying` event from the current player with the current account ID and generation. Release or exit prevents a late event from committing. The existing catalog and episode history paths also rely on the real start event. The regression exercises `PlaybackScreen` using a local synthetic HLS stream, forces a paused lifecycle return, compares the previous pair at `STATE_READY`, starts the player explicitly, then verifies the previous-channel target and action.

## Validation record

| Check | Result |
| --- | --- |
| Official base Validate [44578092681](https://github.com/n923760-rgb/tyfino-platform/actions/runs/44578092681) | PASS, 7/7 jobs on the base SHA |
| Local `git diff --check` and environment declaration | PASS |
| Existing local TV bundle preflight suite | PASS, 10 synthetic tests |
| Local Android Gradle | BLOCKED, the pinned Gradle download could not connect and the environment has no Android SDK or KVM |
| Managed Android instrumentation and full Validate on the change | Tracked by the task PR for its exact head SHA |
| Physical device, production signing and customer release | NOT RUN |

Physical device acceptance continues in [#234](https://github.com/n923760-rgb/tyfino-platform/issues/234).
