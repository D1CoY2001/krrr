package ru.krrr.test;

import io.qameta.allure.Issue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.krrr.data.DataHelper;
import ru.krrr.page.PaymentPage;

import java.util.stream.Stream;

class HolderCvcTest extends BaseTest {
    private static final String REQUIRED = "Поле обязательно для заполнения";
    private static final String FORMAT = "Неверный формат";
    private static final String HOLDER = "Владелец";
    private static final String CVC = "CVC/CVV";

    private void checkRejected(DataHelper.CardInfo card, String label, String message) {
        var before = DbState.now();

        new PaymentPage().open()
                .pay(card)
                .shouldShowError(label, message);

        before.assertUnchanged();
    }

    @Test
    @DisplayName("TC-27: владелец - пустое поле")
    @Issue("4")
    void emptyHolder() {
        checkRejected(DataHelper.withHolder(DataHelper.approvedCard(), ""), HOLDER, REQUIRED);
    }

    static Stream<Arguments> holdersWithInvalidChars() {
        var card = DataHelper.approvedCard();
        return Stream.of(
                Arguments.of("TC-28: владелец - кириллица", DataHelper.withHolder(card, "Иван Петров")),
                Arguments.of("TC-29: владелец - цифры", DataHelper.withHolder(card, "12345")),
                Arguments.of("TC-30: владелец - спецсимволы", DataHelper.withHolder(card, "!@#$%")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("holdersWithInvalidChars")
    @Issue("6")
    void holderWithInvalidChars(String name, DataHelper.CardInfo card) {
        checkRejected(card, HOLDER, FORMAT);
    }

    static Stream<Arguments> invalidHolders() {
        var card = DataHelper.approvedCard();
        return Stream.of(
                Arguments.of("TC-31: владелец - один символ", DataHelper.withHolder(card, "I"), FORMAT),
                Arguments.of("TC-32: владелец - 100 символов", DataHelper.withHolder(card, "A".repeat(100)), FORMAT),
                Arguments.of("TC-33: владелец - только пробелы", DataHelper.withHolder(card, "   "), REQUIRED));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidHolders")
    void invalidHolder(String name, DataHelper.CardInfo card, String message) {
        checkRejected(card, HOLDER, message);
    }

    @Test
    @DisplayName("TC-34: CVC - пустое поле")
    @Issue("4")
    void emptyCvc() {
        checkRejected(DataHelper.withCvc(DataHelper.approvedCard(), ""), CVC, REQUIRED);
    }

    static Stream<Arguments> invalidCvc() {
        var card = DataHelper.approvedCard();
        return Stream.of(
                Arguments.of("TC-35: CVC - 2 цифры", DataHelper.withCvc(card, "12")),
                Arguments.of("TC-36: CVC - 1 цифра", DataHelper.withCvc(card, "1")),
                Arguments.of("TC-37: CVC - буквы", DataHelper.withCvc(card, "abc")),
                Arguments.of("TC-38: CVC - спецсимволы", DataHelper.withCvc(card, "@#$")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidCvc")
    void invalidCvc(String name, DataHelper.CardInfo card) {
        checkRejected(card, CVC, FORMAT);
    }
}