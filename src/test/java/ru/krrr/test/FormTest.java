package ru.krrr.test;

import io.qameta.allure.Issue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.krrr.data.DataHelper;
import ru.krrr.data.Db;
import ru.krrr.page.PaymentPage;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FormTest extends BaseTest {
    private static final String REQUIRED = "Поле обязательно для заполнения";

    @Test
    @DisplayName("TC-40: пустая форма")
    @Issue("4")
    void emptyForm() {
        var before = DbState.now();

        var page = new PaymentPage().open()
                .pay(new DataHelper.CardInfo("", "", "", "", ""));

        assertAll(
                () -> page.shouldShowError("Номер карты", REQUIRED),
                () -> page.shouldShowError("Месяц", REQUIRED),
                () -> page.shouldShowError("Год", REQUIRED),
                () -> page.shouldShowError("Владелец", REQUIRED),
                () -> page.shouldShowError("CVC/CVV", REQUIRED));
        before.assertUnchanged();
    }

    @Test
    @DisplayName("TC-41: нули по шаблону во всех цифровых полях")
    @Issue("5")
    void zerosInAllFields() {
        var before = DbState.now();

        var page = new PaymentPage().open()
                .pay(new DataHelper.CardInfo("0000 0000 0000 0000", "00", "00", DataHelper.holder(), "000"));

        assertAll(
                () -> page.shouldShowError("Месяц", "Неверно указан срок действия карты"),
                () -> page.shouldShowError("Год", "Истёк срок действия карты"));
        before.assertUnchanged();
    }

    @Test
    @DisplayName("TC-42: данные карты не хранятся в БД")
    void cardDataIsNotStored() {
        var card = DataHelper.withCvc(DataHelper.withHolder(DataHelper.approvedCard(), "IVAN PETROV"), "123");

        new PaymentPage().open()
                .pay(card)
                .shouldBeApproved();

        List<String> leaks = new ArrayList<>();
        for (String table : List.of("payment_entity", "credit_request_entity", "order_entity")) {
            for (var row : Db.all(table)) {
                row.forEach((column, value) -> {
                    if (value != null && isCardData(String.valueOf(value), card)) {
                        leaks.add(table + "." + column);
                    }
                });
            }
        }
        assertTrue(leaks.isEmpty(), "Данные карты найдены в БД: " + leaks);
    }

    private static boolean isCardData(String v, DataHelper.CardInfo c) {
        return v.contains(c.number())
                || v.contains(c.number().replace(" ", ""))
                || v.contains(c.holder())
                || v.equals(c.cvc())
                || v.equals(c.month())
                || v.equals(c.year())
                || v.equals(c.month() + "/" + c.year())
                || v.equals(c.month() + c.year());
    }
}