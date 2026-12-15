# Звіт з лабораторної роботи № 4

**Тема:** Розгалужені алгоритми\
**Виконав:** Концевенко Кирило, група КН-1025\
**Варіант:** 12 (Система: Доступ до обладнання)\
**Репозиторій:**  [kontsevenko-khpi-oop-java-1](https://github.com/Vander1ch/kontsevenko-khpi-oop-java-1.git) **Гілка:** `lab04`\
**Pull Request:**  \[https://github.com/Vander1ch/kontsevenko-khpi-oop-java-1/pull/3\]

## Мета

Метою роботи є проєктування та реалізація розгалуженого алгоритму мовою Java для системи контролю доступу до обладнання (варіант № 12) за формальною специфікацією: з побудовою таблиці рішень, схеми розгалужень, визначенням пріоритету перевірок та проведенням граничного тестування й покрокового налагодження.

## Обов'язковий рівень варіант V12

Реалізовано обов'язковий рівень (варіант № 12 — «Доступ до обладнання»).

## Аналіз задачі

### Вхідні дані, пороги та категорії

Система приймає чотири вхідні параметри:

- `role` (`String`) — роль користувача. Допустимі значення: `"operator"`, `"technician"`, `"guest"`.
- `mode` (`String`) — режим роботи обладнання. Допустимі значення: `"normal"`, `"maintenance"`.
- `emergency` (`boolean`) — ознака аварійного стану обладнання (`true` / `false`).
- `fault` (`boolean`) — ознака технічної несправності (`true` / `false`).

Специфікація категорій та пріоритетів рішень (згори донизу):

| Категорія | Умова або комбінація предикатів | Пріоритет | Результат (дія) |
| :--- | :--- | :---: | :--- |
| `invalid` | `role ∉ {operator, technician, guest}` або `mode ∉ {normal, maintenance}` (включно з `null` чи порожнім рядком) | 1 | `reject-input` (відхилити вхідні дані) |
| `emergency-block` | Дані коректні та `emergency == true` (незалежно від `fault`, `mode` і `role`) | 2 | `block-equipment` (аварійне блокування) |
| `unavailable` | Дані коректні, `emergency == false` та `fault == true` | 3 | `wait-repair` (обладнання недоступне через несправність) |
| `maintenance-allowed` | Дані коректні, без аварії й несправності, `mode == "maintenance"` і `role == "technician"` | 4 | `allow-access` (доступ дозволено) |
| `maintenance-denied` | Дані коректні, без аварії й несправності, `mode == "maintenance"` і `role ∈ {operator, guest}` | 4 | `deny-access` (доступ заборонено) |
| `normal-allowed` | Дані коректні, без аварії й несправності, `mode == "normal"` і `role ∈ {operator, technician}` | 5 | `allow-access` (доступ дозволено) |
| `normal-denied` | Дані коректні, без аварії й несправності, `mode == "normal"` і `role == "guest"` | 5 | `deny-access` (доступ заборонено) |

### Таблиця рішень

Позначка `—` означає, що значення умови не впливає на результат правила через вищий пріоритет попередніх перевірок.

| Умова або дія | R1 | R2 | R3 | R4 | R5 | R6 | R7 |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| `role` та `mode` допустимі | ні | так | так | так | так | так | так |
| Аварія (`emergency == true`) | — | так | ні | ні | ні | ні | ні |
| Несправність (`fault == true`) | — | — | так | ні | ні | ні | ні |
| Режим `mode` | — | — | — | `maintenance` | `maintenance` | `normal` | `normal` |
| Роль `role` | — | — | — | `technician` | `operator` / `guest` | `operator` / `technician` | `guest` |
| **Категорія** | `invalid` | `emergency-block` | `unavailable` | `maintenance-allowed` | `maintenance-denied` | `normal-allowed` | `normal-denied` |
| **Дія** | `reject-input` | `block-equipment` | `wait-repair` | `allow-access` | `deny-access` | `allow-access` | `deny-access` |

### Блок-схема

Логіка переходу між гілками відповідає порядку правил у таблиці рішень:

```
                       [ Початок ]
                            |
                            v
               < validRole && validMode ? >
                  |                    |
                 ні                   так
                  |                    |
                  v                    v
            [ invalid ]        < emergency == true ? >
                                  |               |
                                 так              ні
                                  |               |
                                  v               v
                        [ emergency-block ]  < fault == true ? >
                                                |             |
                                               так            ні
                                                |             |
                                                v             v
                                         [ unavailable ]  < mode == "maintenance" ? >
                                                             |                   |
                                                            так                  ні
                                                             |                   |
                                                             v                   v
                                                   < role == "technician" ? >  < role == "guest" ? >
                                                      |               |           |             |
                                                     так              ні         так            ні
                                                      |               |           |             |
                                                      v               v           v             v
                                           [maintenance-allowed] [maintenance-denied] [normal-denied] [normal-allowed]

Граничні набори даних
Для перевірки повноти та взаємовиключності сформовано 10 тестових наборів, які покривають усі гілки, спеціальні комбінації пріоритетів та default-гілки switch:

Невідома роль (superuser) разом з аварією (emergency = true) — перевірка пріоритету валідації над аварією (invalid).

Невідомий режим (standby) за коректної ролі (operator) — перевірка відхилення некоректного режиму (invalid).

Одночасні аварія (emergency = true) і несправність (fault = true) — перевірка пріоритету emergency-block над unavailable.

Лише несправність (emergency = false, fault = true) для technician — перехід у unavailable.

technician у режимі maintenance (без аварії/несправності) — єдина дозволена роль у техобслуговуванні (maintenance-allowed).

operator у режимі maintenance — заборона доступу в техобслуговуванні (maintenance-denied).

guest у режимі maintenance — заборона доступу в техобслуговуванні (maintenance-denied).

guest у режимі normal — заборона доступу гостю (normal-denied).

operator у режимі normal — стандартний дозвіл (normal-allowed).

technician у режимі normal — стандартний дозвіл (normal-allowed).

Структура класів
Програма міститься у пакеті ua.khpi.oop1.lab04 у файлі DecisionController.java:

DecisionController — головний клас програми:

DecisionResult (private record) — незмінна структура для збереження пари значень category та action.

TestCase (private record) — структура опису одного тестового набору (name, role, mode, emergency, fault, expectedCategory, expectedAction).

main(String[] args) — формує масив тестових наборів і послідовно запускає їх перевірку.

runCase(TestCase tc) — нормалізує вхідні рядки, обчислює іменовані логічні предикати, виконує класифікацію та звіряє фактичний результат з очікуваним.

Алгоритми та опис програми
Порядок умов
Перевірки вибудувані за спаданням пріоритету:

Першою виконується перевірка !validInputs. Якщо роль або режим не входять до переліку допустимих, алгоритм одразу повертає invalid, не допускаючи спрацювання правил аварії чи прав доступу для невідомого суб'єкта.

Далі перевіряється hasEmergency (validInputs && tc.emergency), що перехоплює аварійну ситуацію навіть за наявності fault == true.

Наступною йде hasFault (validInputs && !tc.emergency && tc.fault), яка переводить систему в стан unavailable.

Лише за відсутності аварії та несправності гілки else if ("maintenance".equals(normalizedMode)) та else розмежовують права доступу для конкретних ролей.

Використання if і switch
Конструкція switch у стрілковій формі (case ... ->) використана для перевірки дискретних ключів normalizedRole та normalizedMode на належність до множини дозволених рядкових констант із обов'язковою гілкою default -> false, а також для визначення права доступу в режимі normal. Стрілкова форма виключає наскрізне виконання (fall-through) без потреби у break.

Конструкція if - else if - else з явними фігурними дужками використана для послідовної перевірки впорядкованих за пріоритетом складених предикатів (!validInputs, hasEmergency, hasFault та перевірка режиму maintenance).

Компіляція і запуск
Компіляція та запуск виконуються з кореня репозиторію без використання сторонніх систем складання:
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out src\main\java\ua\khpi\oop1\lab04\DecisionController.java
java -cp out ua.khpi.oop1.lab04.DecisionController

Тестування і визначення набору даних
Результати всіх гілок
Вхідні дані (role, mode, emergency, fault)Очікувана категорія / діяФактичний результатСтатус1superuser, normal, true, falseinvalid / reject-inputinvalid / reject-inputPASS2operator, standby, false, falseinvalid / reject-inputinvalid / reject-inputPASS3operator, normal, true, trueemergency-block / block-equipmentemergency-block / block-equipmentPASS4technician, normal, false, trueunavailable / wait-repairunavailable / wait-repairPASS5technician, maintenance, false, falsemaintenance-allowed / allow-accessmaintenance-allowed / allow-accessPASS6operator, maintenance, false, falsemaintenance-denied / deny-accessmaintenance-denied / deny-accessPASS7guest, maintenance, false, falsemaintenance-denied / deny-accessmaintenance-denied / deny-accessPASS8guest, normal, false, falsenormal-denied / deny-accessnormal-denied / deny-accessPASS9operator, normal, false, falsenormal-allowed / allow-accessnormal-allowed / allow-accessPASS10technician, normal, false, falsenormal-allowed / allow-accessnormal-allowed / allow-accessPASS

Висновки
У ході лабораторної роботи спроєктовано та реалізовано розгалужений алгоритм керування доступом до обладнання для варіанта № 12 мовою Java. Побудовано таблицю рішень та схему переходів, які забезпечують повноту й взаємовиключність усіх можливих комбінацій вхідних параметрів. Застосування іменованих булевих предикатів, конструкції if - else if - else у порядку спадання пріоритетів та стрілкової форми switch дозволило уникнути недосяжних гілок і помилок наскрізного виконання. Проведене тестування на 10 контрольних наборах та покрокове налагодження підтвердили повну відповідність реалізації специфікації завдання.
```
