package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * ЭХЛЭЛИЙН тестүүд — ангиудын ДУНДААС авсан "аюулгүй" утгууд.
 *
 * <p>Эдгээр бүгд ногоон. Гэхдээ Лаб 9, 11-ийн сургамжийг сана:
 * хамралт өндөр, тест ногоон байлаа гээд код зөв гэсэн үг БИШ.
 * Таны ажил: спецификациас ЗААГ утгын тестүүд нэмж зөрүүг илрүүлэх.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        // Лаб 11-ийн 'сул assert'-ын жишээ: чиглэлийг л шалгаж байна, ХЭМЖЭЭГ биш.
        // Спецификаци яг хэд гэж хэлж байгааг тестээр шалгах нь ТАНЫ даалгавар.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    // ---------------------------------------------------------------
    // Спецификациас гаргасан тестүүд (test-design.md, Хэсэг 3: T1-T25).
    // Хүлээгдэх утга бүр СПЕЦИФИКАЦИАС — кодоос биш.
    // ---------------------------------------------------------------

    @ParameterizedTest(name = "{0}: basePrice({1}) = {2}")
    @DisplayName("basePrice: ангиудын зааг утгууд (BVA)")
    @CsvSource({
        "T2, 0, 0",
        "T3, 5, 0",
        "T4, 6, 5000",
        "T5, 17, 5000",
        "T6, 18, 10000",
        "T7, 64, 10000",
        "T8, 65, 4000",
        "T9, 120, 4000"
    })
    void basePriceAtBoundaries(String id, int age, int expected) {
        assertEquals(expected, tp.basePrice(age), id + ": basePrice(" + age + ")");
    }

    @ParameterizedTest(name = "{0}: basePrice({1}) = {2}")
    @DisplayName("basePrice: анги бүрийн төлөөлөгч (EP)")
    @CsvSource({
        "T11, 3, 0",
        "T12, 10, 5000",
        "T13, 40, 10000",
        "T14, 80, 4000"
    })
    void basePriceClassRepresentatives(String id, int age, int expected) {
        assertEquals(expected, tp.basePrice(age), id + ": basePrice(" + age + ")");
    }

    @ParameterizedTest(name = "basePrice({0}) -> IllegalArgumentException")
    @DisplayName("basePrice: хүчингүй нас (T1, T10)")
    @ValueSource(ints = {-1, 121})
    void basePriceRejectsInvalidAge(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    @ParameterizedTest(name = "{0}: finalPrice({1}, {2}, {3}) = {4}")
    @DisplayName("finalPrice: weekend нэмэгдэл ба бүлгийн хөнгөлөлт")
    @CsvSource({
        "T16, 30, false, 1, 10000",
        "T17, 30, false, 9, 10000",
        "T18, 30, false, 10, 8500",
        "T19, 30, true, 1, 12000",
        "T20, 30, true, 10, 10200",
        "T21, 10, true, 1, 6000",
        "T22, 70, true, 10, 4080",
        "T23, 3, true, 10, 0"
    })
    void finalPriceWeekendAndGroup(String id, int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize),
            id + ": finalPrice(" + age + ", " + weekend + ", " + groupSize + ")");
    }

    @Test
    @DisplayName("T15: finalPrice groupSize 0 (F1/F2 зааг) -> IllegalArgumentException")
    void finalPriceRejectsGroupSizeZero() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @ParameterizedTest(name = "finalPrice({0}, false, 1) -> IllegalArgumentException")
    @DisplayName("finalPrice: хүчингүй нас (T24, T25)")
    @ValueSource(ints = {-1, 121})
    void finalPriceRejectsInvalidAge(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(age, false, 1));
    }
}
