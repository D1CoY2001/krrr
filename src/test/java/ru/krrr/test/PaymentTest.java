package ru.krrr.test;

import org.junit.jupiter.api.Test;
import ru.krrr.data.DataHelper;
import ru.krrr.data.Db;
import ru.krrr.page.PaymentPage;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentTest {

    @Test
    void approvedCard() {
        long payments = Db.count("payment_entity");
        long orders = Db.count("order_entity");

        new PaymentPage().open()
                .pay(DataHelper.approvedCard())
                .shouldBeApproved();

        assertEquals(payments + 1, Db.count("payment_entity"));
        assertEquals(orders + 1, Db.count("order_entity"));
        var payment = Db.last("payment_entity");
        assertEquals("APPROVED", payment.get("status"));
        assertEquals(4500000L, ((Number) payment.get("amount")).longValue());
        assertEquals(payment.get("transaction_id"), Db.last("order_entity").get("payment_id"));
    }

    @Test
    void declinedCard() {
        long payments = Db.count("payment_entity");

        new PaymentPage().open()
                .pay(DataHelper.declinedCard())
                .shouldBeDeclined();

        assertEquals(payments + 1, Db.count("payment_entity"));
        var payment = Db.last("payment_entity");
        assertEquals("DECLINED", payment.get("status"));
        assertEquals(payment.get("transaction_id"), Db.last("order_entity").get("payment_id"));
    }

    @Test
    void invalidCardNumber() {
        long payments = Db.count("payment_entity");
        long orders = Db.count("order_entity");

        var page = new PaymentPage().open()
                .pay(DataHelper.withNumber(DataHelper.approvedCard(), "1111 2222 3333 444"));

        page.shouldShowError("Номер карты", "Неверный формат");
        assertEquals(payments, Db.count("payment_entity"));
        assertEquals(orders, Db.count("order_entity"));
    }

    @Test
    void shortCvc() {
        long payments = Db.count("payment_entity");

        var page = new PaymentPage().open()
                .pay(DataHelper.withCvc(DataHelper.approvedCard(), "12"));

        page.shouldShowError("CVC/CVV", "Неверный формат");
        assertEquals(payments, Db.count("payment_entity"));
    }

    @Test
    void expiredYear() {
        long payments = Db.count("payment_entity");

        var page = new PaymentPage().open()
                .pay(DataHelper.withYear(DataHelper.approvedCard(), DataHelper.year(-1)));

        page.shouldShowError("Год");
        assertEquals(payments, Db.count("payment_entity"));
    }

    @Test
    void monthZero() {
        long payments = Db.count("payment_entity");

        var page = new PaymentPage().open()
                .pay(DataHelper.withMonth(DataHelper.approvedCard(), "00"));

        page.shouldShowError("Месяц");
        assertEquals(payments, Db.count("payment_entity"));
    }
}