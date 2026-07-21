# Warm-up checklist — prove the pipeline before you build
# 热身检查清单 — 在开始开发前先验证整条流水线

Before anyone writes a feature, every team runs the **whole loop once with a trivial change**.
在任何人开始写功能前，每个小组都要先用一个**非常小的改动完整跑一遍流程**。

The goal isn't the code — it's to prove *repo → branch → PR → CI → merge* works end-to-end, so
目标不是代码本身，而是验证 *repo → branch → PR → CI → merge* 能端到端跑通，这样

you hit the setup snags now, not mid-feature. Aim: everyone at ✅ within the first 30–40 minutes.
你会在现在就暴露环境和流程问题，而不是做到一半才踩坑。目标：前 30–40 分钟内全员达到 ✅。

---

## The steps (do them in order)
## 操作步骤（按顺序执行）

**1 · Create the repo + invite the team**
**1 · 创建仓库并邀请团队成员**

One member (the **owner**) creates an **empty** GitHub repo `fx-app-<team>` (no README).
由一位成员（**owner**）创建一个**空的** GitHub 仓库 `fx-app-<team>`（不要勾选 README）。

Then **Settings → Collaborators** → add every teammate by username. Teammates **accept** the
然后进入 **Settings → Collaborators**，按用户名添加所有队友。队友需要**接受**邀请（

invite (email or the repo's notifications). *Don't protect `main` yet — that comes after step 2.*
邮箱或仓库通知都可以看到）。*先不要保护 `main` 分支，保护要在第 2 步之后再做。*

**2 · Push the skeleton as the initial commit**
**2 · 推送骨架项目作为初始提交**

Owner downloads the skeleton **zip**, unzips it, and pushes it to `main`:
owner 下载骨架项目 **zip**，解压后推送到 `main`：

```bash
cd fx-app
git init && git add -A && git commit -m "chore: fx-app skeleton"
git branch -M main
git remote add origin https://github.com/<owner>/fx-app-<team>.git
git push -u origin main
```

Now turn protection on: **Settings → Branches → protect `main`** (require a PR + 1 review).
现在再开启分支保护：**Settings → Branches → protect `main`**（要求 PR + 1 次 review）。

Everyone else: `git clone` the repo and run `docker compose up` once to confirm it starts.
其余成员：`git clone` 该仓库，并运行一次 `docker compose up`，确认服务能启动。

**3 · First branch, one-line change, push**
**3 · 建第一个分支，改一行，推送**

Each member proves they can branch and push. Make a *trivial* visible change — e.g. add your
每位成员都要证明自己可以创建分支并推送。做一个*很小但可见*的改动，例如把你们

team name to the top of `README.md`.
小组名加到 `README.md` 顶部。

```bash
git switch main && git pull
git switch -c chore/hello-<yourname>
#   …edit README.md: add "## Team <name>" …
git commit -am "chore: hello from <name>"
git push -u origin chore/hello-<yourname>
```

**4 · Open a PR → watch CI go green**
**4 · 提交 PR → 观察 CI 变绿**

Open a pull request into `main`. On the **Actions** tab, watch the CI checks (**test** + **smoke**)
向 `main` 发起一个 pull request。在 **Actions** 页签里观察 CI 检查（**test** + **smoke**）

run and turn **green** ✅. (Red? Read the log — that's the point of doing this now.)
运行并变成**绿色** ✅。（如果是红色？读日志，这正是现在做热身的意义。）

**5 · Merge to main**
**5 · 合并回 main**

A teammate **approves** the PR (branch protection requires it), then **merge**. Everyone:
一位队友先 **approve** 该 PR（分支保护会要求这一步），然后执行 **merge**。所有人：

```bash
git switch main && git pull
```

**6 · ✅ Warm-up complete**
**6 · ✅ 热身完成**

The pipeline works: you can branch, push, pass CI, review, and merge. **Now start the real
说明这条流水线可用了：你们可以分支、推送、通过 CI、评审和合并。**现在开始真正需求**，

requirements** in [`01-rates-listing.md`](01-rates-listing.md) → and track them in
从 [`01-rates-listing.md`](01-rates-listing.md) 开始，并在

`progress-tracker.csv`.
`progress-tracker.csv` 中追踪进度。

---

## Instructor tracking grid (all 10 teams)
## 讲师跟踪表（10 个小组）

Tick each cell as a team clears it. A team is "green" (ready for real work) at the ✅ column.
每当一个小组完成某一步，就勾选对应格子。✅ 列被勾选，表示该组已“绿灯”（可进入真实开发）。

| Team | 1 · Repo + collaborators | 2 · Skeleton pushed | 3 · Branch + push | 4 · CI green | 5 · Merged to main | ✅ Ready |
|------|:---:|:---:|:---:|:---:|:---:|:---:|
| 1.  | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| 2.  | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| 3.  | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| 4.  | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| 5.  | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| 6.  | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| 7.  | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| 8.  | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| 9.  | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| 10. | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |

---

## Watch for these (the usual snags)
## 常见问题提醒（高频踩坑）

- **Invite not accepted** → teammate can't push. Check email / GitHub notifications first.
	**邀请未接受** → 队友无法推送。先检查邮箱或 GitHub 通知。
- **Protected `main` before the first push** → owner's initial push is blocked. Push *then* protect.
	**第一次推送前就保护了 `main`** → owner 的初始推送会被拦截。先推送，再开启保护。
- **`docker compose up` port clash** → `docker compose down -v` (app 8080, DB 3307).
	**`docker compose up` 端口冲突** → 先执行 `docker compose down -v`（应用 8080，数据库 3307）。
- **JAVA_HOME wrong (Windows)** → set it to JDK 21 for the session.
	**`JAVA_HOME` 配错（Windows）** → 当前会话改为 JDK 21。
- **CI red on first PR** → almost always a setup issue surfacing exactly when it should. Read the log.
	**第一个 PR 的 CI 变红** → 通常正是该在这个阶段暴露的环境问题。看日志定位。
