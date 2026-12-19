# CourseOrchard - rules for AI assistants

Read this before changing anything in this repository.

## Project
- Java 21+ (the course uses 25), Maven, JUnit 6, Mockito 5. No other libraries without asking.
- Packages: `com.courseorchard.<feature>.<layer>` with layers `model`, `service`, `repository`, `persistence`.
- Services get their dependencies in the constructor. Time always comes from an injected `Clock`.
- Rule violations throw `BusinessRuleException`; missing things throw `NotFoundException`.

## Tests
- One test class per class under test, same package, under `backend/src/test/java`.
- Use the in-memory repositories (`InMemory...Repository`) as fakes. Use Mockito only for listeners
  and outside systems (email).
- A fixed clock: `Clock.fixed(Instant.parse("2026-12-16T09:00:00Z"), ZoneOffset.UTC)`.
- Every test checks a result or an exception. A test without an assertion is not a test.
- Run: `mvn -q test -Dtest=<ClassName>` then `mvn verify` before you say you are done.

## Never
- Change the public API of an existing class without saying so first.
- Weaken or delete an existing test to make the build green.
- Put secrets, real e-mails or personal data in code or tests.

## Spring (from v1.5)
- Services stay plain Java; they are created in `config/ServiceConfig` as `@Bean` methods.
- Controllers live in `<feature>/web`, return records (views), never entities.
- An API change starts with the contract (`spec.md` or the plan, section 6) and an acceptance test.
- Commit after every green step; one feature per branch.

## React (from v2.0)
- TypeScript strict. Components in `features/<area>`, shared ones in `components/`, pure helpers in `lib/`.
- Page filters live in the URL (`useSearchParams`), so a search can be shared and survives a reload.
- Tests with Vitest + Testing Library through `renderAt(url)`; fake `fetch` with `jsonResponse`.
- Before "done": `npm run lint`, `npm test`, `npm run build`.

## Security (from v2.5)
- Never log passwords, tokens, Authorization headers or full request bodies of /auth.
- Every endpoint has a rule in SecurityConfig; a new public endpoint is a decision, written in the PR.
- Secrets only from environment variables.

## Delivery (from v3.0)
- Docker images: two stages, non-root, health checks. Compose files must stay valid for dev and prod.
- CI (.github/workflows/ci.yml) must stay green; add a check before you add a feature that needs it.
- Base images and GitHub Actions: only versions that exist and that you checked (tag on Docker Hub / release on GitHub).
