package ru.krrr.test;

import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.Issue;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.krrr.data.DataHelper;
import ru.krrr.data.Db;
import ru.krrr.page.PaymentPage;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class PaymentTest {

    @BeforeAll
    static void setUpAllure() {
        SelenideLogger.addListener("AllureSelenide",
                new AllureSelenide().screenshots(true).savePageSource(true));
    }

    static Stream<Arguments> approvedCards() {
        return Stream.of(
                Arguments.of("TC-01: успешная оплата картой APPROVED",
                        DataHelper.approvedCard()),
                Arguments.of("TC-02: срок действия - текущий месяц и год",
                        DataHelper.approvedCard().withMonth(DataHelper.month(0)).withYear(DataHelper.year(0))),
                Arguments.of("TC-03: срок действия - максимальный (+5 лет)",
                        DataHelper.approvedCard().withYear(DataHelper.year(5))));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("approvedCards")
    void approvedPayment(String name, DataHelper.CardInfo card) {
        long payments = Db.count("payment_entity");
        long orders = Db.count("order_entity");

        new PaymentPage().open()
                .pay(card)
                .shouldBeApproved();

        assertEquals(payments + 1, Db.count("payment_entity"));
        assertEquals(orders + 1, Db.count("order_entity"));
        var payment = Db.last("payment_entity");
        var order = Db.last("order_entity");
        assertEquals("APPROVED", payment.get("status"));
        assertEquals(4500000L, ((Number) payment.get("amount")).longValue());
        assertNotNull(payment.get("transaction_id"));
        assertEquals(payment.get("transaction_id"), order.get("payment_id"));
        assertNull(order.get("credit_id"));
    }

    @Test
    @DisplayName("TC-04: отклонённая карта DECLINED")
    @Issue("3")
    void declinedCard() {
        long payments = Db.count("payment_entity");
        long orders = Db.count("order_entity");

        new PaymentPage().open()
                .pay(DataHelper.declinedCard())
                .shouldBeDeclined();

        assertEquals(payments + 1, Db.count("payment_entity"));
        assertEquals("DECLINED", Db.last("payment_entity").get("status"));
        assertEquals(orders, Db.count("order_entity"));
    }

    static Stream<Arguments> unknownCards() {
        return Stream.of(
                Arguments.of("TC-05: карта не из тестового набора", "9999 9999 9999 9999"),
                Arguments.of("TC-06: номер из одних нулей", "0000 0000 0000 0000"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("unknownCards")
    @Issue("9")
    void unknownCardIsRejected(String name, String number) {
        long approved = Db.countByStatus("payment_entity", "APPROVED");
        long orders = Db.count("order_entity");

        new PaymentPage().open()
                .pay(DataHelper.approvedCard().withNumber(number))
                .shouldBeDeclined();

        assertEquals(approved, Db.countByStatus("payment_entity", "APPROVED"));
        assertEquals(orders, Db.count("order_entity"));
    }

    @Test
    void invalidCardNumber() {
        long payments = Db.count("payment_entity");
        long orders = Db.count("order_entity");

        var page = new PaymentPage().open()
                .pay(DataHelper.approvedCard().withNumber("1111 2222 3333 444"));

        page.shouldShowError("Номер карты", "Неверный формат");
        assertEquals(payments, Db.count("payment_entity"));
        assertEquals(orders, Db.count("order_entity"));
    }

    @Test
    void shortCvc() {
        long payments = Db.count("payment_entity");

        var page = new PaymentPage().open()
                .pay(DataHelper.approvedCard().withCvc("12"));

        page.shouldShowError("CVC/CVV", "Неверный формат");
        assertEquals(payments, Db.count("payment_entity"));
    }

    @Test
    void expiredYear() {
        long payments = Db.count("payment_entity");

        var page = new PaymentPage().open()
                .pay(DataHelper.approvedCard().withYear(DataHelper.year(-1)));

        page.shouldShowError("Год");
        assertEquals(payments, Db.count("payment_entity"));
    }

    @Test
    void monthZero() {
        long payments = Db.count("payment_entity");

        var page = new PaymentPage().open()
                .pay(DataHelper.approvedCard().withMonth("00"));

        page.shouldShowError("Месяц");
        assertEquals(payments, Db.count("payment_entity"));
    }
}