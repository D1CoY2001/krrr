package ru.krrr.test;

import io.qameta.allure.Issue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.krrr.data.DataHelper;
import ru.krrr.page.PaymentPage;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

class ExpiryTest extends BaseTest {
    private static final String REQUIRED = "Поле обязательно для заполнения";
    private static final String FORMAT = "Неверный формат";
    private static final String WRONG_TERM = "Неверно указан срок действия карты";
    private static final String EXPIRED = "Истёк срок действия карты";

    private void checkRejected(DataHelper.CardInfo card, String label, String message) {
        var before = DbState.now();

        new PaymentPage().open()
                .pay(card)
                .shouldShowError(label, message);

        before.assertUnchanged();
    }

    @Test
    @DisplayName("TC-12: месяц - пустое поле")
    @Issue("4")
    void emptyMonth() {
        checkRejected(DataHelper.withMonth(DataHelper.approvedCard(), ""), "Месяц", REQUIRED);
    }

    @Test
    @DisplayName("TC-13: месяц - 00")
    @Issue("5")
    void monthZero() {
        checkRejected(DataHelper.withMonth(DataHelper.approvedCard(), "00"), "Месяц", WRONG_TERM);
    }

    @Test
    @DisplayName("TC-18: месяц - прошедший месяц текущего года")
    void pastMonthOfCurrentYear() {
        assumeTrue(LocalDate.now().getMonthValue() > 1,
                "В январе прошедшего месяца текущего года не существует");
        var card = DataHelper.withMonth(DataHelper.approvedCard(), DataHelper.month(-1));
        checkRejected(DataHelper.withYear(card, DataHelper.year(0)), "Месяц", EXPIRED);
    }

    @Test
    @DisplayName("TC-19: год - пустое поле")
    @Issue("4")
    void emptyYear() {
        checkRejected(DataHelper.withYear(DataHelper.approvedCard(), ""), "Год", REQUIRED);
    }

    static Stream<Arguments> invalidExpiry() {
        var card = DataHelper.approvedCard();
        return Stream.of(
                Arguments.of("TC-14: месяц - 13", DataHelper.withMonth(card, "13"), "Месяц", WRONG_TERM),
                Arguments.of("TC-15: месяц - 1 цифра", DataHelper.withMonth(card, "1"), "Месяц", FORMAT),
                Arguments.of("TC-16: месяц - буквы", DataHelper.withMonth(card, "ab"), "Месяц", FORMAT),
                Arguments.of("TC-17: месяц - спецсимволы", DataHelper.withMonth(card, "@#"), "Месяц", FORMAT),
                Arguments.of("TC-20: год - 00", DataHelper.withYear(card, "00"), "Год", EXPIRED),
                Arguments.of("TC-21: год - прошлый год", DataHelper.withYear(card, DataHelper.year(-1)), "Год", EXPIRED),
                Arguments.of("TC-22: год - текущий + 6 лет", DataHelper.withYear(card, DataHelper.year(6)), "Год", WRONG_TERM),
                Arguments.of("TC-23: год - текущий + 7 лет", DataHelper.withYear(card, DataHelper.year(7)), "Год", WRONG_TERM),
                Arguments.of("TC-24: год - 1 цифра", DataHelper.withYear(card, "2"), "Год", FORMAT),
                Arguments.of("TC-25: год - буквы", DataHelper.withYear(card, "ab"), "Год", FORMAT),
                Arguments.of("TC-26: год - спецсимволы", DataHelper.withYear(card, "@#"), "Год", FORMAT));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidExpiry")
    void invalidExpiry(String name, DataHelper.CardInfo card, String label, String message) {
        checkRejected(card, label, message);
    }
}