# Development log

This is the shared record of the fork's implementation progress. Append dated entries for meaningful changes, noting commit/PR references, build and test results, known blockers, and the next step. Distinguish reported or planned work from independently verified results; do not mark a task complete without evidence.

## 2026-12-31 — Initial project documentation

- Fork: [jroot2/forge_draft_league](https://github.com/jroot2/forge_draft_league).
- Default branch: `master`. Pre-documentation repository head inspected: [`a1d3b25ee013`](https://github.com/jroot2/forge_draft_league/commit/a1d3b25ee01381faec8902c6eb011a7ecc1ba7b4).
- The development environment has been published, as reported by the project owner. Its configuration and compilation results have not been independently verified here.
- GitHub inspection found no open pull requests, workflow runs or published releases in this fork at the time of this entry. This does not establish whether an environment-local build has succeeded.
- Added the project overview and Rogue Draft design revision 2.5 (30 December 2026), preserving the existing design text and its distinctions between established directions, provisional rules and open decisions. Detailed League Mode requirements have yet to be documented.
- Documentation only; no Forge application code was changed.

## First milestone — Working unmodified Forge baseline

- [x] Forge fork exists and is accessible on GitHub.
- [ ] Verify that the baseline matches official upstream Forge.
- [ ] Verify the build environment and dependencies.
- [ ] Compile the desktop version for Windows.
- [ ] Compile the Android APK.
- [ ] Install and smoke-test both builds (including normal gameplay).
- [ ] Establish automated GitHub builds for repeatable testing.
- [ ] Tag the verified baseline.

Do not start gameplay or interface changes before the baseline milestone is complete.

## Later milestones

- [ ] Port League Mode, based on agreed requirements.
- [ ] Implement Rogue Draft, beginning with the prototype described in its design document.
- [ ] Establish a reliable, repeatable upstream synchronisation and regression-testing workflow.

**Next step:** verify and compile the unmodified desktop and Android baseline; record the actual results here.
