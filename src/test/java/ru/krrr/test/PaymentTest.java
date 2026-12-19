package ru.krrr.test;

import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.*;
import ru.krrr.data.Db;
import ru.krrr.page.PaymentPage;
import static com.codeborne.selenide.Selenide.closeWebDriver;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentTest {
    @BeforeAll
    static void setup() { Configuration.browser = "chrome"; }

    @AfterEach
    void tearDown() { closeWebDriver(); }

    @Test
    void approvedCard() {
        long payments = Db.count("payment_entity");
        long orders = Db.count("order_entity");

        new PaymentPage().open()
                .pay("1111 2222 3333 4444", "12", "27", "IVAN IVANOV", "123")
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
                .pay("5555 6666 7777 8888", "12", "27", "IVAN IVANOV", "123")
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
                .pay("1111 2222 3333 444", "12", "27", "IVAN IVANOV", "123");

        page.shouldShowError("Номер карты", "Неверный формат");
        assertEquals(payments, Db.count("payment_entity"));
        assertEquals(orders, Db.count("order_entity"));
    }

    @Test
    void shortCvc() {
        long payments = Db.count("payment_entity");

        var page = new PaymentPage().open()
                .pay("1111 2222 3333 4444", "12", "27", "IVAN IVANOV", "12");

        page.shouldShowError("CVC/CVV", "Неверный формат");
        assertEquals(payments, Db.count("payment_entity"));
    }

    @Test
    void expiredYear() {
        long payments = Db.count("payment_entity");

        var page = new PaymentPage().open()
                .pay("1111 2222 3333 4444", "12", "20", "IVAN IVANOV", "123");

        page.shouldShowError("Год");
        assertEquals(payments, Db.count("payment_entity"));
    }

    @Test
    void monthZero() {
        long payments = Db.count("payment_entity");

        var page = new PaymentPage().open()
                .pay("1111 2222 3333 4444", "00", "27", "IVAN IVANOV", "123");

        page.shouldShowError("Месяц");
        assertEquals(payments, Db.count("payment_entity"));
    }
}