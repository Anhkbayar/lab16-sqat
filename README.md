# Лаб 16 — Эцсийн нэгтгэсэн даалгавар

F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026 намар)

Кино театрын тасалбарын үнийн логик (TicketPricing) — спецификацитай,
гэхдээ хэрэгжүүлэлтэд ХЭД ХЭДЭН алдаа нуугдсан.

## Урсгал

1. **Тест дизайн** — `test-design.md`-д EP/BVA хүснэгт бөглөх
2. **Репо + CI** — branch protection, гурван хаалгатай `mvn -B verify`
3. **PR #1** — спецификациас тестүүд бичих → улаан → алдаа баримтжуулж засах → ногоон
4. **PR #2** — PIT mutation score хэмжиж сайжруулах
5. **Review** — `review-checklist.md`-ээр

## Командууд

```bash
mvn verify                                     # 3 хаалга: checkstyle + тест + хамралт(80%)
mvn test-compile org.pitest:pitest-maven:mutationCoverage   # тайлан: target/pit-reports/index.html (test-compile-гүй бол «No mutations found»)
```

Дэлгэрэнгүйг лабораторийн удирдамжаас харна уу.

## Олдсон алдаанууд (PR #1)

Эх сурвалж: `results/mvn-test-red.txt` (33 тест, 6 унасан). 6 унасан тест = 3 алдаа (кодын 3 өөр байрлал).

| Алдаа № | Мөр/код (`TicketPricing.java`) | Спецификаци юу гэдэг | Тест яаж барив | Төрөл |
|---------|--------------------------------|----------------------|----------------|-------|
| 1 | 36: `if (age <= 6)` | 0-5 нас — 0 төгрөг; 6-17 нас — 5000 | `basePriceAtBoundaries` T4: «T4: basePrice(6) ==> expected: <5000> but was: <0>» | Зааг (off-by-one, 5/6) |
| 2 | 42: `if (age > 65)` | 65-120 нас (ахмад) — 4000 | `basePriceAtBoundaries` T8: «T8: basePrice(65) ==> expected: <4000> but was: <10000>» | Зааг (`>` vs `>=`, 64/65) |
| 3 | 55: `price = price + price / 20;` | weekend бол суурь үнэ дээр **20%** нэмэгдэл (`/ 20` = 5%) | `finalPriceWeekendAndGroup` T19: «T19: finalPrice(30, true, 1) ==> expected: <12000> but was: <10500>» (мөн T20, T21, T22) | Тогтмол (буруу коэффициент) |

Эхлэлийн 8 тест яагаад барьсангүй: тэд ангийн ДУНДААС (3, 12, 30, 70 нас) утга авсан тул 5/6, 64/65 заагийг огт шалгаагүй;
`weekendCostsMore` нь зөвхөн чиглэлийг (`>`) шалгадаг сул assert тул 10500 > 10000 гэж ногоон гарсан.

## Mutation score (PR #2)

| Хэмжилт | Код | Тестүүд | Generated | Killed | Score | Нотолгоо |
|---------|-----|---------|-----------|--------|-------|----------|
| Эхлэл | алдаатай (starter) | эхлэлийн 8 тест | 31 | 23 | 74% | `results/pit-start.txt` |
| PR #2 өмнө | зассан (PR #1) | 8 + T1–T25 (33 тест) | 31 | 31 | 100% | `results/pit-before.txt` |
| PR #2 дараа | зассан | 33 тест (өөрчлөлтгүй) | 31 | 31 | 100% | `results/pit-after.txt` |

**Амьд мутант үлдээгүй тул шинэ тест нэмээгүй.** PR #1-ийн зааг тестүүд эхлэлд амьд байсан 8 мутантыг бүгдийг нь аль хэдийн алсан.
Нотолгоо: `results/pit-kill-matrix.txt` (`-DfullMutationMatrix=true`) — мутант бүрийг ямар тест алсан;
«only PR #1 tests kill this» гэсэн 8 мөр = эхлэлийн 8 тестийн АЛЬ Ч НЬ алж чаддаггүй мутантууд (31 − 23 = 8):

| Мөр | Мутант | Юу болж хувирав | Алсан тест | Яагаад эхлэлийн тест алсангүй |
|-----|--------|-----------------|------------|-------------------------------|
| 33 | ConditionalsBoundary | `age < 0` → `age <= 0` | T2 `basePrice(0)` | 0 настай тест байгаагүй |
| 33 | ConditionalsBoundary | `age > 120` → `age >= 120` | T9 `basePrice(120)` | 120 настай тест байгаагүй |
| 33 | RemoveConditional (ORDER_ELSE) | `age > 120` шалгалт устсан | T10 `basePrice(121)`, T25 | 120-оос дээш насны тест байгаагүй |
| 36 | ConditionalsBoundary | `age <= 5` → `age < 5` | T3 `basePrice(5)` | 3 нас = ангийн дунд, 5/6 зааг шалгагдаагүй |
| 39 | ConditionalsBoundary | `age <= 17` → `age < 17` | T5 `basePrice(17)` | 12 нас = ангийн дунд |
| 42 | ConditionalsBoundary | `age >= 65` → `age > 65` | T8 `basePrice(65)` | 70 нас = ангийн дунд |
| 55 | Math | `price / 5` → `price * 5` | T19–T22 (яг үнэ) | `weekendCostsMore` зөвхөн `>`-г шалгадаг сул assert |
| 57 | RemoveConditional (ORDER_IF) | `groupSize >= 10` → үргэлж true | T16, T17, T19, T21 | groupSize < 10 үед үнийг ЯГ шалгасан тест байгаагүй |

5 ConditionalsBoundary + 1 ORDER_ELSE + 1 ORDER_IF + 1 Math = `pit-start.txt`-ийн SURVIVED тоонуудтай яг таарна.
Сургамж: мөрийн хамралт эхнээсээ 100% байсан ч score 74% — мутант алах нь хамралт биш, ЗААГ утга ба ЯГ assert-аас хамаарна.
