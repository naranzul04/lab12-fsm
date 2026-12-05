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
| Нэмэлт | Дурын төлөв | `refill(n)` | `[n <= 0]` | Өөрчлөлтгүй (`false`) | `anyState_refillNonPositive_returnsFalse` |

*(Тэмдэглэл: Хүснэгт дэх тестийн нэрсийг өөрийн `GumballMachineTest.java` доторх бодит `@Test` методуудын нэртэй яг тулгаж шалгаарай.)*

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
