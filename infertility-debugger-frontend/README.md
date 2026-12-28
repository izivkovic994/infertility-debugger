# Infertility Debugger frontend

Angular 22 application for entering a couple's case and reading the provisional assessment the backend returns. Behavior is defined by the approved [frontend specification](../app-specification/specifications/04-frontend/frontend-workflows-input-and-results.md).

## Run it locally

Needs Java 21 and Node 24.15 or later. `node start.mjs` in the repository root starts everything. To start the parts separately, use two terminals:

```powershell
cd infertility-debugger-backend; .\mvnw.cmd spring-boot:run   # API on http://127.0.0.1:8080
cd infertility-debugger-frontend; npm install; npm start      # http://localhost:4200
```

Open `http://localhost:4200` exactly. The backend accepts browser calls from no other address, so `http://127.0.0.1:4200` does not work.

## Commands

| Command | Purpose |
|---|---|
| `npm start` | Development server |
| `npm test` | Unit tests; add `-- --watch=false` for one run |
| `npm run build` | Production build into `dist/` |
| `npm run fixtures` | Refresh the stored backend responses used by the tests; needs a running backend |

## Structure

| Folder | Content |
|---|---|
| `src/app/model` | Case and record types, the 36 inputs, the structure of a case file, the seven vignettes, number and record checks |
| `src/app/api` | Request builder, API client, contract types |
| `src/app/case` | Case state, start screen, input search, record editor |
| `src/app/results` | Results by female partner, male partner and couple, and all fixed wording |
| `src/app/shared` | Parts of both pages, such as the sections of the partners and the couple |
| `src/testing` | Test scenarios and their real backend responses |

- The case and result live in memory only. Nothing is written to browser storage or the address. Only "Save case" writes a file, with the entered records and no result; `src/app/model/case-file-reader.ts` checks a file completely before it is opened.
- The frontend contains no medical reasoning. It shows what the backend returns.
- `input-catalog.spec.ts` fails when the inputs, choices, limits or units differ from the backend files.
