# Forge Draft & League — Project documentation

This folder contains the fork-specific project requirements and development record, separate from upstream Forge documentation.

## Agreed project scope

1. Port NeoForge's League Mode to regular Forge, retaining Forge's existing visual style rather than importing a redesigned interface. Faithfully port the pinned six-division NeoForge League Mode, as agreed on 1 January 2027, including both Standard and Commander. See [League Mode requirements](League_Mode_Design.md).
2. Develop Rogue Draft according to [Rogue Draft — Preliminary Game Design](Rogue_Draft_Design.md). Established directions in that document are the requirements; proposals and outstanding decisions are not finalised.
3. Keep the fork easy to update as upstream Forge evolves.

Android phones are the primary target; desktop builds on Windows are also intended for development and gameplay testing.

## Development record

See [DEVELOPMENT_LOG.md](DEVELOPMENT_LOG.md) for milestones, verified build and test results, outstanding work and blockers.

Before implementation, consult the relevant design document and the latest development log. Keep the log current when meaningful work is completed, including the relevant commit or pull request and tests actually performed. Update design documents only when design decisions have been explicitly agreed. Do not treat proposals as approved requirements.

See [League_Mode_Design.md](League_Mode_Design.md) for the approved reference version and [League_Porting_Audit.md](League_Porting_Audit.md) for the technical porting record.
