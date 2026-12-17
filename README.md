# Лаб 15 — Git workflow, PR review, CI

F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026 намар)

- **Оюутан:** О.Мэнд-Амар
- **Оюутны код:** B232270001
- **GitHub:** [mendamar0517](https://github.com/mendamar0517)
- **Гүйцэтгэсэн хувилбар:** ганцаарчилсан (Хэсэг 3-ын нөөц хувилбар: өөрийн review + AI review)

### Орчин (`results/versions.txt`)

```text
openjdk version "17.0.19" 2026-04-21
OpenJDK Runtime Environment Homebrew (build 17.0.19+0)
OpenJDK 64-Bit Server VM Homebrew (build 17.0.19+0, mixed mode, sharing)
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: /opt/homebrew/Cellar/maven/3.9.16/libexec
Java version: 17.0.19, vendor: Homebrew, runtime: /opt/homebrew/Cellar/openjdk@17/17.0.19/libexec/openjdk.jdk/Contents/Home
Default locale: en_MN, platform encoding: UTF-8
OS name: "mac os x", version: "27.2.1", arch: "aarch64", family: "mac"
```

Maven төсөл: энгийн тооны машин + гурван хаалгатай CI.

## CI-ийн хаалганууд (`mvn -B verify`)

1. **Checkstyle** — кодын хэв маяг (`checkstyle.xml`), зөрчил байвал шууд улаан
2. **Surefire** — нэгжийн тестүүд, нэг ч тест унавал улаан
3. **JaCoCo** — шугамын хамралт **80%-иас доош** бол улаан

Локал ажиллуулах: `mvn -B verify`

## Хэсэг 1. Хамгаалагдсан main

`main` branch дээр идэвхтэй (Enforcement: Active) ruleset-ийн тохиргоо:

| Тохиргоо | Утга |
|----------|------|
| Target | `main` (default branch) |
| Require a pull request before merging | идэвхтэй, Required approvals = 0 (ганцаарчилсан: GitHub автор өөрийн PR-ыг approve хийлгэдэггүй) |
| Require status checks to pass | идэвхтэй, шаардлагатай check: `build` |
| Require branches to be up to date before merging | идэвхтэй |
| Block force pushes | идэвхтэй |
| Bypass list | хоосон |

`main` руу шууд push хийх оролдлого татгалзагдсан (`results/direct-push-rejected.txt`):

```text
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: Review all repository rules at https://github.com/mendamar0517/lab15-sqat/rules?ref=refs%2Fheads%2Fmain
remote:
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
error: failed to push some refs to 'https://github.com/mendamar0517/lab15-sqat.git'
```

Иймээс `results/` болон README-ийн бүх өөрчлөлт зөвхөн Pull Request-ээр орсон.

## Хэсэг 2–3. PR #1 — multiply, divide ба review

- **PR #1:** https://github.com/mendamar0517/lab15-sqat/pull/1
- `multiply` (4 тест: эерэг, 0, нэг сөрөг, хоёр сөрөг) ба `divide` (тасалдах хуваалт `-7 / 2 == -3`, сөрөг хуваагч, `assertThrows`-оор 0-д хуваах) нэмсэн.
- Локал баталгаажуулалт (`results/mvn-verify-pr1.txt`):

```text
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[INFO] All coverage checks have been met.
[INFO] BUILD SUCCESS
```

Review-г ганцаарчилсан хувилбараар гүйцэтгэсэн: PR нээснээс 1 цагаас доошгүй хугацааны дараа өөрийн PR-аа `review-checklist.md`-ийн 6 чиглэлээр дахин уншиж, олдвор бүрийг тухайн мөрөн дээр inline сэтгэгдлээр бичсэн. Мөн diff-ийг AI туслахад өгч review хийлгэсэн; гаралт ба шийдвэрүүд `review-ai.md`-д бий.

### Review-ийн олдворууд (inline сэтгэгдлүүд)

| # | Олдвор (файл:мөр) | Checklist-ийн чиглэл | Авторын хариу |
|---|-------------------|----------------------|---------------|
| H1 | `Calculator.java`, `return a / b;` — `divide(Integer.MIN_VALUE, -1)` overflow болж `Integer.MIN_VALUE` буцаана, тест байхгүй. | 1. Зөв байдал (хязгаарын утга, BVA) | **Зассан:** `divideMinValueByMinusOneOverflows` тест нэмж, зан төлөвийг Javadoc-д баримтжуулсан. |
| H2 | `CalculatorTest.java`, `divideByZeroThrows` — exception-ий төрлийг л шалгаж, мессежийг шалгахгүй. | 2. Тестүүд (сул тест) | **Зассан:** `assertEquals("0-д хуваах боломжгүй", ex.getMessage())` нэмсэн. |
| H3 | `Calculator.java`, `divide`-ийн Javadoc — сөрөг тооны үед 0 руу таслагддаг нь бичигдээгүй. | 3. Уншигдах байдал | **Зассан:** Javadoc-д `divide(-7, 2) == -3` жишээтэй тайлбар нэмсэн. |
| H4 | `CalculatorTest.java`, `multiplyByZero` — нэг тестэд хоёр assert; эхнийх нь унавал хоёр дахь нь тайлагнагдахгүй. | 2. Тестүүд | **Няцаасан:** хоёр assert нэг л BVA шинж чанарыг (0 аль ч талд байх) шалгадаг тул нэг тестэд байх нь утга төгөлдөр. |

Засварууд PR #1-д тусдаа commit-оор нэмэгдэж, CI дахин ногоон болсны дараа Squash and merge хийсэн.

## Хэсэг 4. PR #2 — улаан CI-г зориуд үзэх

- **PR #2:** https://github.com/mendamar0517/lab15-sqat/pull/2
- 3 commit: Checkstyle улаан → JaCoCo улаан → ногоон. Commit бүрийн Checks-ийн дүн PR-ын түүхэнд хадгалагдсан.

**1-р commit — Checkstyle-ийн хаалга унав** (`results/pr2-1-checkstyle.txt`):

```text
[INFO] There are 6 errors reported by Checkstyle 9.3 with checkstyle.xml ruleset.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[41,19] (naming) MethodName: Name 'Percent_Of' must match pattern '^[a-z][a-zA-Z0-9]*$'.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[42,9] (blocks) NeedBraces: 'if' construct must use '{}'s.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[43,17] (whitespace) WhitespaceAround: '*' is not followed by whitespace.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[43,17] (whitespace) WhitespaceAround: '*' is not preceded with whitespace.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[43,23] (whitespace) WhitespaceAround: '/' is not followed by whitespace.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[43,23] (whitespace) WhitespaceAround: '/' is not preceded with whitespace.
[INFO] BUILD FAILURE
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-checkstyle-plugin:3.3.1:check (checkstyle-check) on project lab15-review-ci: You have 6 Checkstyle violations. -> [Help 1]
```

**2-р commit — хэв маягийг зассан, JaCoCo-гийн хаалга унав** (`results/pr2-2-coverage.txt`):

```text
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[WARNING] Rule violated for bundle lab15-review-ci: lines covered ratio is 0.70, but expected minimum is 0.80
[INFO] BUILD FAILURE
```

**3-р commit — `percentOf`-д 3 тест (b == 0 салааг оролцуулан) нэмсний дараа ногоон** (`results/pr2-3-green.txt`):

```text
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
[INFO] All coverage checks have been met.
[INFO] BUILD SUCCESS
```

**Яагаад эхний логт JaCoCo гараагүй вэ?** Maven-ий default lifecycle нь үе шатуудыг дарааллаар нь (`validate → compile → test → package → verify`) гүйцэтгэдэг бөгөөд нэг үе шат унавал дараагийнх нь эхлэхгүй. Checkstyle-ийн `check` goal `validate` үе шатанд холбогдсон тул хэв маягийн зөрчил илэрмэгц build зогсож, `test` үе шатны Surefire ч, `verify` үе шатны JaCoCo `check` ч ажиллаагүй. Хэв маягийг зассаны дараа л тестүүд ажиллаж, `verify` үе шатанд хамралтын хаалга (10 мөрөөс 7 = 0.70 < 0.80) шалгагдсан. Өөрөөр хэлбэл хаалганууд нь хамгийн хямд, хурдан шалгалтаас эхлэн давхарласан шүүлтүүр юм.

## Дүгнэлт

Review нь CI-ийн барьж чадахгүй утгын түвшний асуудлуудыг олсон: `divide(Integer.MIN_VALUE, -1)`-ийн overflow, exception-ий мессежийг шалгадаггүй сул тест, таслалтын чиглэл баримтжуулагдаагүй байдал — эдгээр нь Checkstyle-ийг давж, тест ногоон, хамралт 100% байхад ч үлдэх байсан. Харин CI нь хүний анзаарахгүй өнгөрөх механик алдааг тогтмол, алдаагүй барьсан: PR #2-т `Percent_Of` нэр, `{}`-гүй `if`, операторын орчмын зай зэрэг 6 зөрчил, мөн тестгүй 3 мөрийн улмаас хамралт 0.70 болсныг нэг ч алгасалгүй илрүүлсэн. Хамралт өндөр байх нь тестийн чанарыг баталдаггүйг H2 олдвор харуулсан — мөр бүрийг гүйцэтгэсэн ч мессежийг шалгаагүй тест сул хэвээр байв. Лекц 15-ын "жижиг PR, түргэн эргэлт" зарчим батлагдсан: PR бүрийн кодын өөрчлөлт 100 мөрөөс бага тул review-г нэг суултаар бүрэн хийж, CI-ийн улаан дохиог аль commit, аль хаалга үүсгэснийг шууд тодорхойлох боломжтой байсан. Ганцаараа review хийхэд завсарлага авах нь чухал байсан бөгөөд кодыг бичих үеийн таамаглалаасаа салж "өөр хүний нүдээр" уншихад хязгаарын тохиолдлууд илүү тод харагдсан. AI review нь хурдан эхний шүүлтүүр болж байгаа ч олдвор бүрийг шүүн хянах шаардлагатайг харуулсан. Энэ процессыг (хамгаалагдсан main, PR, ногоон CI) курсын болон дипломын төслүүддээ хэрэглэнэ, ялангуяа Checkstyle ба хамралтын хаалгыг эхнээс нь тохируулах нь хожим нь засахаас хамаагүй хямд.

## Нэмэлт даалгавар: AI ба хүний review-ийн харьцуулалт

| Олдвор | Хүн (H) | AI (A) | Үр дүн |
|--------|:-------:|:------:|--------|
| `MIN_VALUE / -1` overflow | H1 | A1 | хүлээн зөвшөөрсөн |
| Exception-ий мессеж шалгагдаагүй | H2 | A3 | хүлээн зөвшөөрсөн |
| Таслалтын чиглэл баримтжуулагдаагүй | H3 | A4 | хүлээн зөвшөөрсөн |
| `multiplyByZero` дахь хоёр assert | H4 | — | няцаасан |
| `multiply` overflow (`multiplyExact`) | — | A2 | няцаасан (хамрах хүрээ) |
| Оролтыг null эсэхээр шалгах | — | A5 | худал дохио |
| `divide` `double` буцаах | — | A6 | худал дохио |
| Методуудыг `static` болгох | — | A7 | няцаасан (хамрах хүрээ) |

AI нь хүний олсон гол гурван олдворыг (H1–H3) бүгдийг нь олсон бөгөөд нэмэлтээр `multiply`-ийн overflow-ийн асуудлыг дэвшүүлсэн. Гэвч арга хэмжээ шаардсан 7 олдвороос 2 нь (A5 — `int` primitive null байх боломжгүй, A6 — даалгаврын гэрээг эвдэх) тодорхой худал дохио байсан нь ≈29% бөгөөд Лекц 15-д дурдсан ~25%-тай ойролцоо гарсан. Хүн харин тестийн бүтцийн тухай (H4) AI-д байгаагүй асуулт гаргасан. Иймээс AI-г эхний шүүлтүүр болгон ашиглах нь үр дүнтэй боловч олдвор бүрийг хүлээн авах эсэхийг хүн шийдэж, үндэслэлээ баримтжуулах шаардлагатай.

## Review

PR бүрийг `review-checklist.md`-ээр шалгана.
