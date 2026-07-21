# FX App — GenAI Team Sprint
# FX App — GenAI 团队冲刺

## Team Copilot
## Copilot 小组

A **running full-stack skeleton** (MySQL + Spring Boot + HTML/CSS/JS). Your team grows it into
一个**可直接运行的全栈骨架**（MySQL + Spring Boot + HTML/CSS/JS）。你们的小组会在今天下午

a working currency-exchange app this afternoon by shipping features — using AI to go fast, and
通过持续交付功能，把它扩展成一个可用的货币兑换应用。用 AI 提速，同时用

**git to stay in sync**. The whole point: *how far can a team get in one afternoon, with every
**git 保持协同一致**。核心目标是：*一个下午里，团队在每个功能都真正可用的前提下，

feature actually working?*
究竟能走多远？*

> ## The one rule
> ## 唯一规则
> **A feature is done only when it WORKS and is MERGED to `main`.**
> **一个功能只有在“能运行”并且“已合并到 `main`”时，才算完成。**
> "Works" = a teammate ran the app and ticked every acceptance criterion. A merge that breaks
> “能运行”= 队友实际跑过应用并逐条勾选所有验收标准。一次把 `main` 搞坏的合并会拖累
> `main` costs the whole team — so verify, then merge. Working-and-merged is the only score.
> 全队进度，所以先验证，再合并。唯一计分标准是：可运行并已合并。

---

## 1. Run it
## 1. 运行项目

```bash
docker compose up --build      # MySQL (seeded) + backend + front end, one command
```

- App + front end → **http://localhost:8080/** (Welcome) and `/currencies.html` (sample feature)
  应用与前端入口 → **http://localhost:8080/**（欢迎页）和 `/currencies.html`（样例功能）。
- Checks: `/health` → `{"status":"UP"}` · `/api/health/db` → table counts (`currency:8, account:20, fx_rate:30, transfer:200`)
  健康检查：`/health` → `{"status":"UP"}` · `/api/health/db` → 表计数（`currency:8, account:20, fx_rate:30, transfer:200`）。
- MySQL is published on host **3307** (not 3306, so it won't clash with your local MySQL). Stop: `docker compose down` (`-v` also wipes the DB).
  MySQL 暴露在宿主机 **3307** 端口（不是 3306，避免和本地 MySQL 冲突）。停止：`docker compose down`（加 `-v` 会清空数据库）。
- *Windows/JAVA_HOME:* if `./mvnw` picks the wrong JDK, set `JAVA_HOME` to JDK 21 for the session. Docker sidesteps this.
  *Windows/JAVA_HOME：*如果 `./mvnw` 选错 JDK，把当前会话的 `JAVA_HOME` 指到 JDK 21。用 Docker 可绕开这个问题。

## 2. Set up the team repo (first 15 min, together)
## 2. 初始化团队仓库（前 15 分钟一起完成）

1. **Owner:** create an empty GitHub repo, push this skeleton (`git init … git push -u origin main`),
   **Owner：**创建空 GitHub 仓库，推送本骨架代码（`git init … git push -u origin main`），
   then **Settings → Collaborators** (add teammates) and **Branches → protect `main`** (require a PR + 1 review).
   然后在 **Settings → Collaborators** 添加队友，并在 **Branches → protect `main`** 开启保护（要求 PR + 1 次 review）。
2. **Everyone:** clone it, run `docker compose up`, confirm the Welcome page loads *before* building anything.
   **所有人：**先 clone 仓库并运行 `docker compose up`，在开始开发前确认欢迎页能打开。
3. Agree who takes which requirement (see the `docs/01…10` files) so two people don't build the same one. *(The instructor tracks all teams in `docs/progress-tracker.csv`.)*
   先约定每个人负责哪个需求（见 `docs/01…10`），避免两个人做同一个。*（讲师会在 `docs/progress-tracker.csv` 跟踪所有小组。）*

## 3. Ship a feature (repeat all afternoon)
## 3. 交付一个功能（下午循环执行）

```
git switch main && git pull              # start from the freshest main
git switch -c feat/NN-slug               # one branch per requirement (each doc starts with this)
   …build it (AI + hand-code — both allowed)…
./mvnw verify                            # run the full test suite yourself (§7) — must be green
docker compose up  → tick every AC       # then verify each AC against the live app
git commit -am "feat(NN): …" && git push
   open a PR → list the ACs → a teammate runs it, ticks them, approves & merges
git switch main && git pull              # everyone pulls the merged main
```

Small branches, merged often. Pull `main` before you branch **and** before you PR — that's where
分支要小、合并要勤。在创建分支前**和**发 PR 前都先拉取 `main`，这样你会在自己机器上

you catch conflicts on your machine instead of the reviewer's.
提前发现冲突，而不是把冲突留给 reviewer。

## 4. Working with AI (go fast, don't get burned)
## 4. 与 AI 协作（提速但不翻车）

You may hand-code, but when you let the AI write a whole feature, use this loop:
你可以手写代码；但若让 AI 产出整块功能，请用这条循环：

**describe precisely → generate → verify → refine.** Give it the acceptance criteria (with the
**精确描述 → 生成 → 验证 → 细化。**把验收标准给清楚（尤其是

exact numbers — it can't guess `1.0818`), let it implement, then check **each AC against the
精确数字，AI 不会自己猜出 `1.0818`），让它实现后，再对照运行中的应用逐条检查

running app**. If something's wrong, first ask *"was my brief unambiguous?"* — usually it wasn't;
**每一条 AC**。如果结果不对，先问自己：*“我的描述是否足够无歧义？”* 通常答案是否定的；

sharpen the criterion and regenerate rather than silently patching. *Your output quality tracks
与其悄悄打补丁，不如把标准写清楚后重新生成。*输出质量基本由你的需求描述质量决定。*

your brief quality.* The `AGENTS.md` file tells your assistant the house rules.
`AGENTS.md` 文件定义了你助手需要遵守的团队规则。

## 5. The rules every feature obeys (the constitution)
## 5. 每个功能都要遵守的规则（团队宪章）

- **Stack is fixed:** Spring Boot 3.3 / Java 21 / MySQL / plain HTML-CSS-JS from `resources/static`. No frontend framework, no new heavy deps.
  **技术栈固定：**Spring Boot 3.3 / Java 21 / MySQL / `resources/static` 下的原生 HTML-CSS-JS。不要上前端框架，不要加重型依赖。
- **Checkpoints (never invent numbers):** EUR/USD 2026-01-12 = **1.0818**; fee tiers retail `<1000`→1.0%, `1000–9999`→0.5%, `≥10000`→0.25%, min **1.00**; "latest rate" = max `rateDate` per pair.
  **基准数据（禁止自造数字）：**EUR/USD 在 2026-01-12 = **1.0818**；零售费率分层 `<1000`→1.0%、`1000–9999`→0.5%、`≥10000`→0.25%，最低费 **1.00**；“最新汇率”= 每个货币对 `rateDate` 最大值。
- **No stack traces to the browser** — errors return clean JSON (`server.error.include-stacktrace=never` is already set; extend `com.fx.web.ApiExceptionHandler`).
  **浏览器端禁止堆栈信息**：错误必须返回干净 JSON（`server.error.include-stacktrace=never` 已设置；按需扩展 `com.fx.web.ApiExceptionHandler`）。
- **Build only what the requirement asks** — respect its *Out of scope*; don't gold-plate.
  **只做需求要求的内容**：严格遵守 *Out of scope*，不要过度设计。
- **Copy the sample slice:** `com.fx.sample` (Currency → repository → controller) + `currencies.html`/`.js` is your pattern for every feature — it shows **both** a read (`GET`) and a write (`POST` + `jdbc.update` INSERT + a form).
  **照抄样例切片：**`com.fx.sample`（Currency → repository → controller）+ `currencies.html`/`.js` 是每个功能的模板，里面同时演示了读（`GET`）和写（`POST` + `jdbc.update` INSERT + 表单）。

## 6. Definition of Done (every requirement — no exceptions)
## 6. 完成定义（每个需求都必须满足，无例外）

A requirement is **done** only when **all** of these hold. This *is* the checklist a reviewer
一个需求只有在**以下全部成立**时才算**完成**。这就是 reviewer 在 PR 上要执行的检查清单：

runs on your PR:

1. **On the `feat/NN-…` branch:** `./mvnw verify` is **green** (unit + contract + DB
   **在 `feat/NN-…` 分支上：**`./mvnw verify` 必须**绿色通过**（unit + contract + DB
   integration — every test passes, none skipped), **and** `docker compose up` runs, **and**
   integration，所有测试通过且没有 skipped），并且 `docker compose up` 可运行，并且
   you have ticked **every acceptance criterion** in the requirement doc against the live app.
   你已经在运行中的应用上勾选了需求文档中的**每一条验收标准**。
   *(No Docker on your machine? `./mvnw test` runs the fast Docker-free subset; CI runs the
   *（如果本机没 Docker？可先跑 `./mvnw test` 的无 Docker 快速子集；其余由 CI 执行，
   rest — see §7.)*
   见 §7。）*
2. **The new behaviour has tests** and they pass (see §7 for what to add and how to run it).
   **新增行为有对应测试**且测试通过（具体加什么、怎么跑见 §7）。
3. **A teammate reviewed the PR:** they checked out your branch, ran `./mvnw verify` (green),
   **有队友 review 了 PR：**他/她检出你的分支，跑了 `./mvnw verify`（绿色），
   ran the app, and **re-ticked every AC** themselves — then approved.
   跑起应用后亲自**重新勾选每条 AC**，然后 approve。
4. **Merged to `main`** through that PR (never a direct push to `main`).
   通过该 PR **合并到 `main`**（绝不直接推送到 `main`）。
5. **`main` is still green after the merge:** on a **fresh clone**, `./mvnw verify` passes and
   **合并后 `main` 仍然绿色：**在**全新 clone** 上，`./mvnw verify` 通过，
   `docker compose up` works — and the CI checks on the PR are green — your feature broke
   `docker compose up` 正常，且该 PR 的 CI 检查是绿色，说明你的功能没有破坏他人。
   nobody else's.

**Not done:** an AC you didn't check · a skipped or failing test · "works on my laptop" but not
**不算完成：**有 AC 未检查 · 有测试跳过或失败 · “我机器上可以”但新 clone 不行 ·

on a fresh clone · code merged without a review. Record it as **MERGED** in
未经 review 就合并。只有以上五项全满足，才能在

`docs/progress-tracker.csv` only once all five are true.
`docs/progress-tracker.csv` 中标记为 **MERGED**。

## 7. Tests — the three tiers, what to add, and how to run them
## 7. 测试体系：三层测试、该加什么、怎么运行

The skeleton ships one worked example of **each** tier on the sample Currency feature. You
骨架项目在 Currency 样例上给出了**每一层**测试的范例。今天不需要深挖原理，

don't need to understand them deeply today — **copy the matching example** when your feature
当你的功能需要某层测试时，**照着对应范例复制**即可。

needs that tier.

| Tier | Runs with | Needs Docker? | Copy this example | Add it when your feature… |
|---|---|---|---|---|
| **Unit / contract** | `./mvnw test` | no | `CurrencyControllerTest`, `CurrencyContractTest` | …adds any endpoint or calculation (**always**) |
| **DB integration** | `./mvnw verify` | **yes** | `CurrencyRepositoryIT` (Testcontainers → real MySQL) | …has real SQL: a query or a write (01, 04, 06, 07, 08) |
| **Full-stack smoke** | CI job / `docker compose up` + curl | **yes** | the `smoke` job in `.github/workflows/ci.yml` | …runs automatically on every push — you rarely touch it |

**What every feature must add:**
**每个功能必须补齐：**

- **Every new REST endpoint** → a **web-slice test** (`@WebMvcTest`, mock the repo): a
  **每个新增 REST 接口** → 一个 **web-slice test**（`@WebMvcTest`，mock repo）：
  **happy path** *and* **one failure path** (bad input → 400, unknown → 404).
  必须有**成功路径**和**一个失败路径**（坏输入 → 400，未知对象 → 404）。
- **Every calculation / business rule** (fees, conversion, "latest per pair") → a **unit
  **每个计算/业务规则**（手续费、换汇、“每货币对最新值”）→ 一个 **unit test**，
  test** covering the normal case **and the boundaries** (each fee tier edge *and* the min-fee floor).
  覆盖正常场景**和边界场景**（每个费率档位边界 + 最低手续费下限）。
- **Real SQL** (a tricky query, a write) → optionally a **DB integration test** (`*IT`, copy
  **真实 SQL**（复杂查询或写入）→ 建议加 **DB integration test**（`*IT`，参考
  `CurrencyRepositoryIT`) so it's checked against a real MySQL, not a mock.
  `CurrencyRepositoryIT`），确保是在真实 MySQL 上验证而非 mock。
- **FE-only** (09, 10) and the **DB-seed** feature (06) have no unit test — verify in the
  **纯前端**（09、10）和 **DB seed** 功能（06）没有 unit test，要通过浏览器/
  browser / via `/api/health/db` and **say so in the PR**.
  `/api/health/db` 验证，并在 PR 中**明确说明**。
- **Bar:** the code you add is covered — rule of thumb **≥ 70% line coverage on backend logic
  **标准：**你新增的代码应有覆盖，经验线是**后端新增逻辑行覆盖率 ≥ 70%**。
  you write**. **No PR merges with a failing or skipped test.**
  **任何失败或 skipped 测试都不能合并 PR。**

### Verify locally after you finish a change (before you open the PR)
### 本地完成改动后的验证（开 PR 前）

You need **JDK 21** and **Docker Desktop running** (the DB-integration and smoke tiers spin up
你需要 **JDK 21** 且 **Docker Desktop 正在运行**（DB integration 和 smoke 都会拉起

real containers).
真实容器）。

**One-time preflight** (do it once before class — the first Maven run downloads dependencies,
**一次性预检查**（课前做一次即可；首次 Maven 运行会下载依赖，需要联网）：

needs internet):
```bash
./mvnw -v            # confirm Java 21  (Windows: set JAVA_HOME to your JDK 21 for the session)
docker ps            # confirm Docker Desktop is running
docker pull mysql:8  # pre-pull so the first DB test isn't a slow surprise
```

**Every time you finish a change**, run this from the repo root and watch it all pass:
**每次改动完成后**，在仓库根目录执行以下命令并确保全部通过：

```bash
# 1) fast tier — unit + contract (no Docker)
./mvnw test

# 2) full tier — adds the Testcontainers DB integration test (needs Docker)
./mvnw verify

# 3) smoke — boot the whole stack and hit it like a user would
docker compose up --build -d
curl -s localhost:8080/health                 # {"status":"UP"}
curl -s localhost:8080/api/health/db          # currency:8, account:20, fx_rate:30, transfer:200
curl -s localhost:8080/api/currencies         # your data, €/£/¥ rendering correctly
#   …plus a curl for the endpoint your change added, and click through the page in a browser…
docker compose down -v                        # stop + reset the DB when you're done
```

Only when **all three pass** and you've ticked every acceptance criterion is the change ready to
只有当**三层都通过**，并且你已勾选完所有验收标准，这次改动才可以提交、推送并发起 PR

commit, push, and open a PR (see §6, Definition of Done).
（见 §6 完成定义）。

**Gotcha — "port is already allocated":** a leftover container is still up. Clear it with
**常见报错：“port is already allocated”：**通常是残留容器还在运行。先执行

`docker compose down -v`, then retry. (App is on **8080**, the DB on **3307**.)
`docker compose down -v`，再重试。（应用端口 **8080**，数据库端口 **3307**。）

**Docker running → the DB test runs; Docker not running → it skips** and `./mvnw verify`
**Docker 运行中 → DB 测试会执行；Docker 未运行 → DB 测试会跳过**，此时 `./mvnw verify`

still succeeds (it won't block you). So just **start Docker Desktop** if you want the DB tier
仍可成功（不会阻塞你）。如果你希望 DB 层真的跑起来，请先**启动 Docker Desktop**。

to actually execute. And **CI runs all three tiers on every push**, so the DB and smoke tests
另外，**CI 在每次 push 都会跑三层测试**，因此无论你本地环境如何，DB 和 smoke 都会

always gate your PR regardless of your local setup.
作为 PR 的硬门禁。

## 8. The requirements → `docs/`
## 8. 需求列表 → `docs/`

Each is one branch → PR → merge. **01–05 are sequenced** (each builds on the last); **06–10 run
每个需求都按“一条分支 → 一个 PR → 一次合并”推进。**01–05 是串行**（后者依赖前者）；

in parallel** (each is a single layer — DB, API, or FE — so different people can own them at once;
**06–10 可并行**（每个需求只落在单一层：DB、API 或 FE，因此可由不同人同时推进；

they overlap only lightly).
相互重叠较少）。

| # | Requirement | Layer | Order |
|---|---|---|---|
| [01](docs/01-rates-listing.md) | Rates listing | DB→API→FE | sequenced (foundation) |
| [02](docs/02-pair-lookup.md) | Single-pair lookup | API+FE | sequenced (needs 01) |
| [03](docs/03-conversion-calculator.md) | Conversion calculator | API+FE | sequenced (needs 01) |
| [04](docs/04-transfers.md) | Record & list transfers | DB-write→API→FE | sequenced (needs 03) |
| [05](docs/05-validation-errors.md) | Validation & error handling | API+FE | sequenced (needs 02–04) |
| [06](docs/06-db-currency-pairs.md) | Tradeable-pairs table | **DB only** | parallel |
| [07](docs/07-api-stats.md) | Market-stats endpoint | **API only** | parallel |
| [08](docs/08-api-rate-history.md) | Rate-history endpoint | **API only** | parallel |
| [09](docs/09-fe-about-page.md) | About page | **FE only** | parallel |
| [10](docs/10-fe-currencies-filter.md) | Filter the currencies list | **FE only** | parallel |

Land 01–04 working and you've had a strong afternoon. Nobody's expected to reach 10.
如果 01–04 都能稳定落地，你们这个下午已经非常成功；没人要求一定做到 10。

**Lost? Open [`docs/sprint-flow.html`](docs/sprint-flow.html) in a browser** — an interactive map
**不确定下一步？在浏览器打开 [`docs/sprint-flow.html`](docs/sprint-flow.html)**，那里有完整交互流程图：

of the whole flow (fork → branch → build → test → verify → PR → CI → review → merge) and a live
fork → branch → build → test → verify → PR → CI → review → merge，并配有实时进度看板。

board of what's done and what's next.

---

<details>
<summary><strong>Instructor notes / 讲师备注</strong> (not part of the student flow / 不属于学生执行流程)</summary>

- **~15 min theory** on GenAI-for-code: great at boilerplate/wiring you haven't learned yet;
  **约 15 分钟理论讲解：**GenAI 很擅长你暂时不熟的模板代码与连线，但也会高置信度产出错误数字，
  burns you with confidently-wrong numbers and silent scope creep. It's a fast junior, not an oracle.
  以及悄悄扩 scope。它是“很快的初级工程师”，不是神谕。
- **Mob 01 together** first (de-risks the loop, avoids the first home-page conflict, puts a working
  先一起 mob 完成 **01**（给全流程降风险，避免第一个首页冲突，并确保在一小时内把一个可用功能
  feature on `main` inside the hour), then fan out.
  合并到 `main`），再分工扩散。
- **Engineer one merge conflict per team** (put two people on 02 + a parallel FE item) and coach the
  **每组刻意制造一次冲突并解决**（例如两人同时做 02 + 一个并行 FE 需求），再指导冲突解决；
  resolution — a resolved conflict is a better outcome than a clean feature.
  “解决过冲突”的产出通常比“看起来很干净但没经历协作问题”的产出更有训练价值。
- **Assessment lens:** working merges on `main` (does a fresh clone run?) > git health (PRs, reviews,
  **评估视角：**`main` 上可运行的合并（新 clone 能否直接跑） > git 卫生（PR、review、
  a resolved conflict, green `main`) > verification discipline (did they catch the AI's misses?) >
  冲突解决、`main` 持续绿） > 验证纪律（是否抓到了 AI 漏洞） > 团队协作。
  coordination. Say so at the start and the end.
  这些标准在开场和收尾都要明确传达。
- Same skeleton-plus-specs shape as the Week-3 neo-capstone — this is the rehearsal.
  这一套“骨架 + 规格文档”的形态与第 3 周 neo-capstone 一致，这次是正式演练。
</details>
