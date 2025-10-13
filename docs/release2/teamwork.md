# Planning and coordination

How did your team plan and coordinate project work during the project so far, and what did you learn from this experience? (200 – 300 words).

You can use the questions below to guide your reflection:

## 1. Roles & Responsibilities

How did your team agree on roles and responsibilities at the start of the project? Did this help your planning?

We established two key roles early on: Waldems as scrum master for daily meetings and and as system architect to maintain a holistic view of the application architecture. The architect role emerged as essential for coordinating how the different modules (core, persistence, ui) would communicate, especially with the MVVM pattern requiring consistent implementation across components.

## 2. Sprint Planning

How did your team plan sprints? What helped your planning, and what was difficult?

Sprint planning happened during our daily 10-minute scrum meetings on Discord. What helped most was the flexibility to adjust plans on the fly - if someone hit a blocker or discovered new complexity, we could reassign work or reprioritize during the next standup. The daily touchpoints meant we weren't locked into a rigid week-long plan. What was difficult was estimating effort for architectural work like implementing the MVVM pattern, which required more learning and experimentation than initially expected.

## 3. Task Allocation & Balance

How did you assign tasks and responsibilities during sprints? Was the workload balanced fairly across team members?

Tasks were delegated during scrum meetings based on people's availability and interests. Some team members took on more work than others as a result of varying schedules and commitments, but we always came to agreement before making decisions - no one was overloaded without consent. The system architect role naturally implied more responsibility and work for Waldems, but this was accepted by the team as necessary for maintaining architectural coherence.

## 4. Coordination During Sprint

How did you keep track of progress and handle tasks that depended on others being finished first (dependencies)? Which tools did you use, and how well did they support coordination?

We tracked progress through multiple channels: daily scrum meetings where everyone gave status updates, the project board showing issue progress, and checking out each other's branches to see implementation details. Having Waldems as high-level architect and coordinator helped delegate dependencies effectively. We believe it's important to have at least one person with a holistic overview of the application to see overarching opportunities and mistakes that might not be visible to individual developers working in their own domain. 

## 5. Adjustments to the Plan

Did you need to adjust your sprint plan while working? What caused the change, and how did you coordinate it?

The sprint plan was adjusted very often based on people's schedules and evolving technical understanding. We spent more time than originally planned because architectural decisions like the MVVM pattern required more work, learning, and experimentation than expected. Adjustments were coordinated through daily scrum meetings where we discussed blockers and reprioritized tasks. 

## 6. Agile Practices in Use

Which Agile practices did your team actually use? How did they support—or limit—your planning and coordination?

Our most-used agile practices were: **Kanban board** for tracking issues and maintaining a backlog, **user stories** implemented as GitHub issues with acceptance criteria, **work-delegation board** for clearer overview of work assignments, **daily scrum meetings** (10 minutes), **sprints** for each assignment via GitHub milestones, **sprint retrospective** after assignment 1 to reflect on mistakes, **trunk-based development** for continuous integration, and **pair programming** to develop shared understanding. These practices supported coordination by providing multiple overlapping views of progress (board + meetings + branches) and enabling quick adjustments.

## 7. Cohesion & Learning

Which planning or coordination practice helped your team the most across the project, and why? What did your team learn from it?

The **Kanban board** was the single most useful practice because it facilitated multiple agile practices in one central place: gave overview of what everyone was doing (like a scrum meeting in persistent form), showed all user stories and what remained to implement, provided all issues with label filtering to find relevant ones, allowed milestone filtering to see sprint-specific work, and enabled quick backlog additions when problems arose. We learned that a well-structured project board can replace many coordination meetings and serve as a single source of truth for project status.

## 8. Challenges & Improvements

What was your biggest planning or coordination challenge, and what concrete change will you try next time?

Our biggest challenge was delegating work effectively while developing mutual understanding of the application architecture. Even with a system architect role, daily scrums, and project boards, coordinating a multi-module MVVM application was difficult. We found that **pair programming** helped not because work was done faster, but because it was an effective way to share knowledge and explain concepts, which improved collaboration later. **Concrete changes for next time:** (1) Create more detailed sprint plans with explicit architectural diagrams and module contracts before starting work, and (2) improve code review practices in pull requests as another knowledge-sharing mechanism like pair programming. Better upfront architectural documentation would reduce coordination overhead during implementation.

**Evaluation:** Your reflection will be evaluated based on clarity, specificity, and evidence of learning. Strong reflections give concrete examples (not just general statements), connect to teamwork practices, and suggest ways to improve
