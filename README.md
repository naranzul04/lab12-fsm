# Лаборатори №12: Загварт суурилсан тест ба мини model checker

**Овог нэр:** А. Наранзул  
**Оюутны код:** B222270823  
**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба туршилт (2026)

## Орчны мэдээлэл

```text
$ java -version
openjdk version "17.0.16" 2025-07-15
OpenJDK Runtime Environment Temurin-17.0.16+8 (build 17.0.16+8)
OpenJDK 64-Bit Server VM Temurin-17.0.16+8 (build 17.0.16+8, mixed mode, sharing)

$ mvn -version
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: C:\ProgramData\chocolatey\lib\maven\apache-maven-3.9.16
Java version: 17.0.16, vendor: Eclipse Adoptium, runtime: C:\Program Files\Eclipse Adoptium\jdk-17.0.16.8-hotspot
Default locale: en_US, platform encoding: Cp1252
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## Хэсэг A: FSM (Mermaid)

Диаграм нь `GumballMachine.java`-ийн толгойн спецификациас гаргасан. 3 төлөв, 4 event. `READY + turnCrank` нь guard-аараа хоёр өөр шилжилт тул нийт **13 шилжилт + эхлэлийн 2**. `refill(n <= 0)` нь аль ч төлөвийг өөрчлөхгүй тул хүснэгтэд нэг мөрөөр орно.

Тооллого: IDLE 4, READY 5, SOLD_OUT 4.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs += n (true)

    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / hasCoin=false, зоос буцаана (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана
    READY --> READY : refill(n) [n > 0] / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)
```

`refill(n <= 0)`: дурын төлөв дээр өөр рүүгээ буцна, буцаах утга `false`, `gumballs` / `state` / `hasCoin` өөрчлөгдөхгүй.

## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

### Шилжилтийн хүснэгт

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
| :- | :--- | :--- | :--- | :--- | :--- |
| Эхлэл 1 | `[*]` | `new GumballMachine(n)` | `[n > 0]` | `IDLE` | `newMachine_nGreaterThanZero_goesToIdle` |
| Эхлэл 2 | `[*]` | `new GumballMachine(n)` | `[n == 0]` | `SOLD_OUT` | `newMachine_nEqualsZero_goesToSoldOut` |
| 1 | `IDLE` | `insertCoin` | — | `READY` | `idle_insertCoin_goesToReady` |
| 2 | `IDLE` | `ejectCoin` | — | `IDLE` | `idle_ejectCoin_staysIdle` |
| 3 | `IDLE` | `turnCrank` | — | `IDLE` | `idle_turnCrank_staysIdle` |
| 4 | `IDLE` | `refill(n)` | `[n > 0]` | `IDLE` | `idle_refillPositive_staysIdle` |
| 5 | `READY` | `insertCoin` | — | `READY` | `ready_insertCoin_staysReady` |
| 6 | `READY` | `ejectCoin` | — | `IDLE` | `ready_ejectCoin_goesToIdle` |
| 7 | `READY` | `turnCrank` | `[gumballs > 1]` | `IDLE` | `ready_turnCrank_gumballsGreaterThanOne_goesToIdle` |
| 8 | `READY` | `turnCrank` | `[gumballs == 1]` | `SOLD_OUT` | `ready_turnCrank_gumballsEqualsOne_goesToSoldOut` |
| 9 | `READY` | `refill(n)` | `[n > 0]` | `READY` | `ready_refillPositive_staysReady` |
| 10 | `SOLD_OUT` | `insertCoin` | — | `SOLD_OUT` | `soldOut_insertCoin_staysSoldOut` |
| 11 | `SOLD_OUT` | `ejectCoin` | — | `SOLD_OUT` | `soldOut_ejectCoin_staysSoldOut` |
| 12 | `SOLD_OUT` | `turnCrank` | — | `SOLD_OUT` | `soldOut_turnCrank_staysSoldOut` |
| 13 | `SOLD_OUT` | `refill(n)` | `[n > 0]` | `IDLE` | `soldOut_refillPositive_goesToIdle` |
| Нэмэлт | Дурын төлөв | `refill(n)` | `[n <= 0]` | Өөрчлөлтгүй (`false`) | `anyState_refillNonPositive_unchanged` |

### Тестийн ажиллуулалт (`results/mvn-test-B.txt`)

Нийт **16** тест ажиллаж (`Tests run: 16, Failures: 1, Errors: 0, Skipped: 0`), `ready_turnCrank_gumballsEqualsOne_goesToSoldOut` тестийн 119-р мөр дээр `assertFalse(machine.hasCoin())` унаж (`expected: <false> but was: <true>`), кодын алдааг шууд илрүүлсэн.

```text
[INFO] Results:
[INFO] 
[ERROR] Failures: 
[ERROR]   GumballMachineTest.ready_turnCrank_gumballsEqualsOne_goesToSoldOut:119 expected: <false> but was: <true>
[INFO] 
[ERROR] Tests run: 16, Failures: 1, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD FAILURE
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  7.133 s
[INFO] Finished at: 2026-12-05T19:59:31+08:00
[INFO] ------------------------------------------------------------------------
```

## Хэсэг C: Мини bounded model checker ба сөрөг жишээ

### Инвариант ба хайлтын хүрээ
* **Инвариант `I1`:** `gumballs >= 0` (бохь хэзээ ч сөрөг тоотой болохгүй).
* **Инвариант `I2`:** `state == SOLD_OUT <=> gumballs == 0` (`SOLD_OUT` төлөв болон `0` үлдэгдэл харилцан эквивалент).
* **Инвариант `I3`:** `hasCoin == true <=> state == READY` (`READY` төлөвт л зоос хадгалагдсан байна).
* **Хайлтын хүрээ:** Эхлэлийн бохийн тоо `0, 1, 3`, үйлдлүүд `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)`, хайлтын гүн `0..5`. Нийт `4095` дарааллыг шалгасан.

### Алдаатай үеийн гаралт (`results/checker-bug.txt`)

```text
Checked sequences: 4095
Violations found: 196
Shortest counterexample: initialGumballs=1, sequence=[insertCoin, turnCrank], violated=I3 (hasCoin == true <=> state == READY) (state=SOLD_OUT, hasCoin=true, gumballs=0)
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0, Time elapsed: 0.233 s <<< FAILURE! -- in mn.edu.must.sqat.ExplorerTest
[ERROR] Failures: 
[ERROR]   ExplorerTest.exploreBoundedModel:35 Invariant violation(s) found! Shortest: initialGumballs=1, sequence=[insertCoin, turnCrank], violated=I3 (hasCoin == true <=> state == READY) (state=SOLD_OUT, hasCoin=true, gumballs=0) ==> expected: <0> but was: <196>
```

### Сөрөг жишээний шинжилгээ ба яагаад шилжилтийн тестээс өөр вэ?
* `initialGumballs=1` үед `insertCoin` хийж `READY` төлөвт орсноор `hasCoin=true`, `gumballs=1` болно. Дараа нь `turnCrank` хийхэд сүүлийн бохь гарч `gumballs=0` ба `state=SOLD_OUT` болсон ч `hasCoin=true` хэвээр үлдэж `I3` зөрчигдсөн (`196` зөрчилтэй дараалал олдсон).
* Шилжилтийн тест дан шилжилтийг хардаг бол model checker нь үйлдлийн дарааллыг системтэй хайж, сүүлийн бохь гарах үеийн төлөвийн хослолыг автоматаар илрүүлдэг давуу талтай.

## Хэсэг D: Регресс тест, засвар ба баталгаажуулалт

### D1: Регресс тест (`results/mvn-test-regression-red.txt`)
`GumballMachineTest` дотор `regression_initialOne_insertCoinThenTurnCrank_clearsHasCoin` тестийг нэмж, `GumballMachine.java`-г засахгүйгээр ажиллуулахад `hasCoin` цэвэрлэгдээгүй тул улаан (`BUILD FAILURE`) гарсан.

```text
[ERROR] Failures: 
[ERROR]   GumballMachineTest.ready_turnCrank_gumballsEqualsOne_goesToSoldOut:119 expected: <false> but was: <true>
[ERROR]   GumballMachineTest.regression_initialOne_insertCoinThenTurnCrank_clearsHasCoin:158 expected: <false> but was: <true>
[INFO] 
[ERROR] Tests run: 17, Failures: 2, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD FAILURE
```

### D2: Засвар ба эцсийн баталгаажуулалт (`results/checker-clean.txt`, `results/mvn-test-final.txt`)
`GumballMachine.turnCrank()` дотор `gumballs == 0` болж `SOLD_OUT` төлөв рүү шилжих хэсэгт `hasCoin = false;` нэмж засварласан. Засварын дараа `ExplorerTest` дээр `4095` дарааллаас `0` зөрчил гарч, `mvn clean test` дээр бүх **18** тест амжилттай давлаа.

```text
Checked sequences: 4095
Violations found: 0
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.237 s -- in mn.edu.must.sqat.ExplorerTest
[INFO] Running mn.edu.must.sqat.GumballMachineTest
[INFO] Tests run: 17, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.120 s -- in mn.edu.must.sqat.GumballMachineTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
```

## Дүгнэлт

* **FSM ба шилжилтийн тест:** Төлөв, event, guard-ыг тодорхойлсноор кодын бүтцийг загварчлах болон стандарт шилжилтийн тест бичих үндэс бүрдсэн.
* **Bounded model checking ба регресс:** `0..5` гүнд `4095` дараалал шалгаж, `initialGumballs=1` үеийн `[insertCoin, turnCrank]` сөрөг жишээгээр `I3` инвариантын алдааг илрүүлэн, эхлээд унадаг регресс тест бичиж, дараа нь кодыг засварлан `0` зөрчилтэй болгож баталгаажууллаа.
* **Хязгаарлалт:** Хайлт нь зөвхөн `0..5` гүн, сонгосон `0, 1, 3` эхлэлийн утга болон `refill(2)` үйлдлээр хязгаарлагдсан тул түүнээс илүү гүн эсвэл өөр оролтын утгуудыг бүрэн хамарсан гэж үзэхгүй.
