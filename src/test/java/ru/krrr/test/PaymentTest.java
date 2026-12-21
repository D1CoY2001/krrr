package ru.krrr.test;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.krrr.data.DataHelper;
import ru.krrr.data.Db;
import ru.krrr.page.PaymentPage;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentTest extends BaseTest {

    private static void assertApprovedRecorded(long payments, long orders) {
        assertEquals(payments + 1, Db.count("payment_entity"));
        assertEquals(orders + 1, Db.count("order_entity"));
        var payment = Db.last("payment_entity");
        assertEquals("APPROVED", payment.get("status"));
        assertEquals(4500000L, ((Number) payment.get("amount")).longValue());
        assertEquals(payment.get("transaction_id"), Db.last("order_entity").get("payment_id"));
    }

    @Test
    @DisplayName("TC-01: Успешная оплата картой APPROVED")
    void approvedCard() {
        long payments = Db.count("payment_entity");
        long orders = Db.count("order_entity");

        new PaymentPage()
                .pay(DataHelper.approvedCard())
                .shouldBeApproved();

        assertApprovedRecorded(payments, orders);
    }

    @Test
    @DisplayName("TC-02: Срок действия - текущий месяц и год")
    void currentMonthAndYear() {
        long payments = Db.count("payment_entity");
        long orders = Db.count("order_entity");
        var card = DataHelper.withYear(
                DataHelper.withMonth(DataHelper.approvedCard(), DataHelper.month(0)),
                DataHelper.year(0));

        new PaymentPage().pay(card).shouldBeApproved();

        assertApprovedRecorded(payments, orders);
    }

    @Test
    @DisplayName("TC-03: Срок действия - максимальный допустимый (+5 лет)")
    void maxExpiry() {
        long payments = Db.count("payment_entity");
        long orders = Db.count("order_entity");
        var card = DataHelper.withYear(DataHelper.approvedCard(), DataHelper.year(5));

        new PaymentPage().pay(card).shouldBeApproved();

        assertApprovedRecorded(payments, orders);
    }

    @Test
    @DisplayName("TC-04: Отклонённая карта DECLINED")
    void declinedCard() {
        long payments = Db.count("payment_entity");
        long orders = Db.count("order_entity");

        new PaymentPage()
                .pay(DataHelper.declinedCard())
                .shouldBeDeclined();

        assertEquals(payments + 1, Db.count("payment_entity"));
        assertEquals("DECLINED", Db.last("payment_entity").get("status"));
        assertEquals(orders, Db.count("order_entity"));
    }

    @Test
    @DisplayName("TC-05: Карта не из тестового набора")
    void unknownCard() {
        long orders = Db.count("order_entity");

        new PaymentPage()
                .pay(DataHelper.withNumber(DataHelper.approvedCard(), "9999 9999 9999 9999"))
                .shouldBeDeclined();

        assertEquals(orders, Db.count("order_entity"));
    }

    @Test
    @DisplayName("TC-06: Номер карты из одних нулей")
    void zeroCardNumber() {
        long orders = Db.count("order_entity");

        new PaymentPage()
                .pay(DataHelper.withNumber(DataHelper.approvedCard(), "0000 0000 0000 0000"))
                .shouldBeDeclined();

        assertEquals(orders, Db.count("order_entity"));
    }

    @Test
    @DisplayName("TC-39: CVC - нули 000")
    void cvcZeros() {
        long payments = Db.count("payment_entity");
        long orders = Db.count("order_entity");

        new PaymentPage()
                .pay(DataHelper.withCvc(DataHelper.approvedCard(), "000"))
                .shouldBeApproved();

        assertApprovedRecorded(payments, orders);
    }
}
