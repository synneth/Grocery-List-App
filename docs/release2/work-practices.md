# Work Practices

## Daily Scrum Meetings

We held daily 10-minute scrum meetings via Discord to maintain alignment and plan our work.

**Format:**
- Daily standup (10 minutes)
- Each member shares: What they worked on, what they're working on next, any blockers
- Weekly planning discussions for upcoming sprint work
- Quick architectural decisions and design discussions

**Scrum Master:** Waldems 


## Pair Programming

We used pair programming when possible.

Pair programming sessions were scheduled when team members were available. We found it valuable for maintaining code quality and spreading knowledge across the team, though not all work required pairing.

## Work Delegation

In addition to pair programming, we delegated tasks that could be completed independently. This allowed parallel work and gave team members autonomy.

**Delegation approach:**
- Tasks assigned via GitHub issues on the work delegation board
- Each member owned their assigned issues
- Regular check-ins during daily scrums to track progress
- Pull requests reviewed by other team members before merging


## System Architect Role

As the project grew in complexity, we found it necessary to have someone with a holistic view of the application architecture to coordinate how different components communicate.

**Role: System Architect (Waldems)**

**Responsibilities:**
- Maintain architectural vision across all modules (core, persistence, ui)
- Coordinate component communication
- Review design decisions for consistency with overall architecture
- Guide module boundaries and dependency management

**Why this was necessary:**
- Multi-module Maven project required clear boundaries between modules
- UI, service, and persistence layers needed coordinated design
- MVVM pattern required consistent implementation across views

**Trade-offs:**
- Waldems took on more work and responsibility
- Required more coordination overhead

**Benefits:**
- Faster decision-making on architectural questions
- Consistent patterns across the codebase
- Clear direction when integrating new features


## Retrospective

Our work practices evolved throughout the project:

**What worked:**
- Daily scrums kept everyone aligned with minimal time investment
- Pair programming improved code quality and knowledge sharing
- Having a designated architect increased direction and efficency
- Work delegation board made it clear who owned what

**What we'd improve:**
- Better load balancing (architect role added significant responsibility)
- More explicit architectural planning earlier

