# Лаб 15 — гүйцэтгэх заавар (commit-ийг өөрөө хийнэ)

Энэ хавтсыг (`lab15-stages/`) **репоны гадна** задал, жишээ нь `~/Downloads/lab15-stages/`.
Репод энэ хавтас ч, `00-ZAAVAR.md` ч, `fill_readme.py` ч орох ёсгүй.

Доорх бүх командыг репоны хавтаснаас ажиллуулна:

```bash
cd "$HOME/Documents/4A/F.CSA313-Чанарын баталгаа ба туршилт/lab/lab15-review-ci"
ST=~/Downloads/lab15-stages        # stage хавтасны зам
```

| Stage хавтас | Хэзээ хуулах |
|---|---|
| `01-pr1/` | Хэсэг 2: multiply/divide + тестүүд |
| `02-pr1-review-fix/` | Хэсэг 3: review-ийн засвар + `review-ai.md` |
| `03-pr2-bad/` | Хэсэг 4: зориуд муу `Percent_Of` |
| `04-pr2-style/` | Алхам 4а: зөвхөн хэв маяг |
| `05-pr2-green/` | Алхам 4б: percentOf-ийн тестүүд |
| `06-pr3-docs/README.md` | PR #3: тайлан |

## Хуваарь (commit-ууд өдрүүдэд тархана)

| Хэзээ | Юу |
|---|---|
| Лхагва 12/16 орой | Хэсэг 1: репо, starter commit, ruleset, шууд push-ийн шалгалт |
| Пүрэв 12/17 | PR #1: 2 commit + PR нээх |
| Пүрэв орой / Баасан өглөө (≥1 цагийн дараа) | Өөрийн review (inline 4 сэтгэгдэл) → засварын 2 commit → хариулт → merge |
| Баасан 12/18 (лекцийн дараа) | PR #2: 3 commit, commit бүрийн дараа CI дуустал хүлээнэ → merge |
| Бямба 12/19 | PR #3: README → merge → Teams-д илгээж **Turn in** |
| Ням 12/20 | Нөөц өдөр |

---

## Хэсэг 1 — Репо + хамгаалагдсан main

```bash
mkdir -p results
java -version 2>&1 | tee results/versions.txt && mvn -version 2>&1 | tee -a results/versions.txt
mvn -B verify 2>&1 | tee results/mvn-verify-start.txt
# Хүлээгдэх: You have 0 Checkstyle violations / Tests run: 4 / All coverage checks have been met / BUILD SUCCESS
```

GitHub дээр **public**, хоосон (README-гүй) `lab15-sqat` репо үүсгэ. Дараа нь (`results/`-ийг эхний commit-д БҮҮ оруул, тэр нь PR #1-ээр орно):

```bash
git init -b main
git add -- . ':!results'
git status            # results/ "Untracked" хэвээр байх ёстой
git commit -m "chore: starter project with CI gates"
git remote add origin https://github.com/mendamar0517/lab15-sqat.git
git push -u origin main
# "refusing to allow ... without workflow scope" гарвал: gh auth login (workflow эрхтэй)
```

1. **Actions** таб дээр `ci` ногоон болохыг хүлээ.
2. **Settings → Rules → Rulesets → New branch ruleset**: Name `protect-main`, Enforcement **Active**, Target **Include default branch**. Идэвхжүүл:
   - Require a pull request before merging → Required approvals **0**
   - Require status checks to pass → **Add checks** → `build`; мөн **Require branches to be up to date before merging**
   - Block force pushes
   - Bypass list **хоосон** → Create.
3. Шууд push-ийн шалгалт:

```bash
echo "test" >> README.md && git commit -am "test: direct push to main"
git push 2>&1 | tee results/direct-push-rejected.txt   # GH013 ... эсвэл declined
git reset --hard origin/main                            # results/ untracked тул устахгүй
cat results/direct-push-rejected.txt
```

---

## Хэсэг 2 — PR #1 (Пүрэв)

```bash
git checkout -b feature/multiply-divide
git add results/versions.txt results/mvn-verify-start.txt results/direct-push-rejected.txt
git commit -m "chore(results): add environment and branch protection evidence"
```

Хэсэг хугацааны дараа:

```bash
cp -R "$ST/01-pr1/." .
mvn -B verify 2>&1 | tee results/mvn-verify-pr1.txt   # Tests run: 12, 0 violations, BUILD SUCCESS
git add src results/mvn-verify-pr1.txt
git commit -m "feat: add multiply and divide with boundary tests"
git push -u origin feature/multiply-divide
```

**PR гарчиг:** `feat: multiply and divide with tests`
**PR тайлбар** (хуулж тавь):

```markdown
## Юу өөрчилсөн
Calculator-т `multiply(int, int)` ба `divide(int, int)` методуудыг нэмсэн. `divide` нь хуваагч 0 үед `IllegalArgumentException("0-д хуваах боломжгүй")` шиднэ. Мөн Хэсэг 1-ийн нотолгоо (`results/versions.txt`, `mvn-verify-start.txt`, `direct-push-rejected.txt`) энэ PR-аар орж байна, учир нь main хамгаалагдсан.

## Яагаад
Starter кодын TODO-г биелүүлж тооны машины дөрвөн үндсэн үйлдлийг бүрдүүлэх зорилготой. 0-д хуваахыг тодорхой exception-оор зохицуулснаар `ArithmeticException`-ий оронд дуудагчид утга учиртай мессеж өгнө.

## Хэрхэн тестэлсэн
Лекц 8-ын BVA-аар: `multiply`-д эерэг, 0 (хоёр талд), нэг сөрөг, хоёр сөрөг гэсэн 4 тест; `divide`-д үлдэгдэлгүй хуваалт, таслагдах хуваалт `divide(-7, 2) == -3`, сөрөг хуваагч, `assertThrows`-оор 0-д хуваах гэсэн 4 тест нэмсэн. Локал дээр `mvn -B verify` ногоон (Checkstyle 0 зөрчил, 12 тест, хамралтын хаалга давсан), гаралт нь `results/mvn-verify-pr1.txt`-д бий.
```

CI ногоон болтол хүлээ. **Энд merge БҮҮ хий.**

---

## Хэсэг 3 — Өөрийн review (PR нээснээс ≥1 цагийн дараа)

PR → **Files changed** → мөрийн дугаарын хажуугийн **+** → сэтгэгдэл → **Start a review** (дараагийнх нь **Add review comment**) → эцэст нь **Review changes → Comment → Submit review**.

| # | Файл / мөр | Inline сэтгэгдэл |
|---|---|---|
| H1 | `Calculator.java` — `return a / b;` | `[Correctness/BVA] divide(Integer.MIN_VALUE, -1) үед юу буцаах вэ? int overflow болж Integer.MIN_VALUE буцаах байх — энэ хязгаарын тохиолдлыг тест ч, Javadoc ч хамрахгүй байна.` |
| H2 | `CalculatorTest.java` — `assertThrows(...)` мөр | `[Tests] assertThrows зөвхөн exception-ий төрлийг шалгаж байна. Мессеж "0-д хуваах боломжгүй" өөрчлөгдсөн ч тест ногоон хэвээр үлдэнэ — сул тест биш үү? (Лаб 11)` |
| H3 | `Calculator.java` — `* Хоёр тооны бүхэл хуваалт.` мөр | `[Readability] Сөрөг тооны үед үр дүн 0 руу таслагддаг (-7 / 2 == -3, -4 биш). Дуудагч үүнийг Javadoc-оос мэдэх боломжгүй байна.` |
| H4 | `CalculatorTest.java` — `multiplyByZero` дахь 2 дахь `assertEquals` | `[Tests] Нэг тестэд хоёр assert байна; эхнийх нь унавал хоёр дахь нь ажиллахгүй. Хоёр тест болгон салгах уу?` |

**AI review:** `review-ai.md` (02 stage-д бэлэн). Агуулгыг уншиж, шийдвэр бүртэй санал нийлэхгүй бол өөрийн үгээр засаарай.

Засварын commit-ууд (H1–H3, A1, A3, A4):

```bash
cp -R "$ST/02-pr1-review-fix/." .
mvn -B verify 2>&1 | tee results/mvn-verify-pr1.txt   # Tests run: 13
git add src results/mvn-verify-pr1.txt
git commit -m "test: pin divide overflow and exception message after review"
git push
```

Хэсэг хугацааны дараа:

```bash
git add review-ai.md
git commit -m "docs: add AI review output and decisions"
git push
```

Сэтгэгдэл бүрт **Reply** (дараа нь **Resolve conversation**):

- **H1:** `Зассан: divideMinValueByMinusOneOverflows тест нэмж, overflow-ийн зан төлөвийг Javadoc-д баримтжууллаа (<commit hash>).`
- **H2:** `Зассан: assertThrows-ийн буцаасан exception-ий getMessage()-ийг assertEquals-оор шалгадаг боллоо (<commit hash>).`
- **H3:** `Зассан: Javadoc-д 0 руу таслагддаг гэдгийг divide(-7, 2) == -3 жишээтэй нэмлээ (<commit hash>).`
- **H4:** `Няцаасан: хоёр assert нь нэг л BVA шинж чанарыг (0 аль ч талд байх) шалгадаг; assert-ийн мессеж аль тал нь унасныг харуулах тул салгах шаардлагагүй гэж үзэв.`

`<commit hash>`-ийг бодит богино hash-аар (`git log --oneline -1`) соль. CI ногоон → **Squash and merge**.

---

## Хэсэг 4 — PR #2 (Баасан). Commit бүрийн дараа CI дуустал хүлээ!

```bash
git checkout main && git pull
git checkout -b feature/percent

# Commit 1 — улаан (Checkstyle)
cp -R "$ST/03-pr2-bad/." .
mvn -B verify 2>&1 | tee results/pr2-1-checkstyle.txt   # You have 6 Checkstyle violations
git add src results/pr2-1-checkstyle.txt
git commit -m "feat: percent (deliberately bad)"
git push -u origin feature/percent
```

PR нээ (гарчиг `feat: percentOf with CI gate demonstration`), CI улаан болж merge товч түгжигдэхийг ажигла.

```markdown
## Юу өөрчилсөн
Calculator-т `percentOf(int a, int b)` (a нь b-ийн хэдэн хувь) нэмж байна. Эхний commit зориуд хэв маягийн зөрчилтэй, тестгүй.

## Яагаад
CI-ийн гурван хаалгыг (Checkstyle → Surefire → JaCoCo) нэг нэгээр нь унагаж, улаан CI merge-ийг хэрхэн хаадгийг харуулах зорилготой. Commit бүрийн Checks-ийн дүн PR-ын түүхэнд үлдэнэ.

## Хэрхэн тестэлсэн
Commit бүрийн өмнө `mvn -B verify` локалаар ажиллуулж `results/pr2-1..3`-д хадгалсан. Эцсийн commit-д `percentOf`-д b == 0 салааг оролцуулан 3 тест нэмж, гурван хаалгыг бүгдийг нь давуулна.
```

```bash
# Commit 2 — улаан (JaCoCo), хэв маяг л засна
cp -R "$ST/04-pr2-style/." .
mvn -B verify 2>&1 | tee results/pr2-2-coverage.txt     # lines covered ratio is 0.70 ...
git add src results/pr2-2-coverage.txt
git commit -m "style: fix percentOf naming, braces and operator spacing"
git push
```

```bash
# Commit 3 — ногоон
cp -R "$ST/05-pr2-green/." .
mvn -B verify 2>&1 | tee results/pr2-3-green.txt        # Tests run: 16, All coverage checks have been met
git add src results/pr2-3-green.txt
git commit -m "test: cover percentOf including zero divisor branch"
git push
```

(Сонголттой) `return 0;` мөрөнд inline сэтгэгдэл: `[Design] divide 0-д exception шиддэг бол percentOf 0 буцаадаг — зөрүүтэй биш үү?` → хариу: `Даалгаврын тодорхойлолтоор зориуд; Javadoc-д ялгааг тэмдэглэсэн.`
CI ногоон → **Squash and merge**.

---

## PR #3 — тайлан (Бямба)

```bash
git checkout main && git pull
git checkout -b docs/report
cp "$ST/06-pr3-docs/README.md" README.md
python3 "$ST/fill_readme.py"          # @@...@@ тэмдэглэгээг results/-ийн бодит мөрөөр солино
git diff README.md                    # уншиж шалга
grep -n "@@\|\[\.\.\.\]\|<commit" README.md   # хоосон гарах ёстой
```

- PR-ын дугаар 1, 2, 3 биш бол README дахь холбоосыг зас.
- `review-ai.md`-ийн шийдвэрийг өөрчилсөн бол README-ийн хүснэгтийг таарууул.

```bash
git add README.md
git commit -m "docs: lab 15 report"
git push -u origin docs/report
```

PR (гарчиг `docs: lab 15 report`; юу / яагаад / хэрхэн шалгасан гэсэн 3 хэсэгтэй богино тайлбар) → CI ногоон → **Squash and merge**.

## Илгээхийн өмнө

- [ ] Репо public, ruleset Active, branch болон PR-ыг устгаагүй, force push хийгээгүй
- [ ] PR #1, #2, #3 merged; PR #1-д 4 inline сэтгэгдэл + хариулт; PR #2-т 3 commit (улаан → улаан → ногоон)
- [ ] `results/`-д 7 файл: versions, mvn-verify-start, direct-push-rejected, mvn-verify-pr1, pr2-1, pr2-2, pr2-3 (+ review-ai.md үндсэн хавтсанд)
- [ ] `target/`, `.docx`, `lab15-stages/` репод ороогүй
- [ ] Teams Assignment → линк хавсаргах → **Turn in**
