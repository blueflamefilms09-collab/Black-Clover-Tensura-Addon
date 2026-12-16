# Admin skill testing (6.28.0, standing owner rule)

Every skill, past, present and future, can be tested and bug-reproduced by operators. Nothing per skill is needed: the tools read the skill registry.

- `/skilltest list [filter]`, `grant <player> <id>`, `grant_all <player> [filter]` (cap 300), `revoke`, `cooldowns <player>`, `refill <player>`, `mastery <player> <id> <n|max>`, `check <player> <id>` (permission 2, server side).
- Game rule `nusmpAdminSkillTest` (default false): operators get cooldowns cleared and magicule refilled once a second.
- Self-test `skill.admin`: every registered skill of the mod can be looked up by its typed id and makes a default instance.
- Rule for new work: a new skill needs no admin code; only keep it registered in `NUSkills` (or the registry) and the self-test proves it is testable.
- Cost: one command per use; the rule is one pass over an operator's skills (<= 400) per second per operator.
