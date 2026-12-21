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

class CardNumberTest extends BaseTest {

    @Test
    @DisplayName("TC-07: номер - пустое поле")
    @Issue("4")
    void emptyNumber() {
        var before = DbState.now();

        new PaymentPage().open()
                .pay(DataHelper.withNumber(DataHelper.approvedCard(), ""))
                .shouldShowError("Номер карты", "Поле обязательно для заполнения");

        before.assertUnchanged();
    }

    static Stream<Arguments> wrongLengthNumbers() {
        return Stream.of(
                Arguments.of("TC-08: номер - 15 цифр", "1111 2222 3333 444"),
                Arguments.of("TC-09: номер - 1 цифра", "1"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("wrongLengthNumbers")
    void wrongLengthNumber(String name, String number) {
        var before = DbState.now();

        new PaymentPage().open()
                .pay(DataHelper.withNumber(DataHelper.approvedCard(), number))
                .shouldShowError("Номер карты", "Неверный формат");

        before.assertUnchanged();
    }

    static Stream<Arguments> nonDigitNumbers() {
        return Stream.of(
                Arguments.of("TC-10: номер - латинские буквы", "abcd efgh ijkl mnop"),
                Arguments.of("TC-11: номер - спецсимволы", "!@#$ %^&* ()_+ ?<>:"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("nonDigitNumbers")
    void nonDigitNumber(String name, String number) {
        var before = DbState.now();

        new PaymentPage().open()
                .pay(DataHelper.withNumber(DataHelper.approvedCard(), number))
                .shouldRejectInput("Номер карты", "Неверный формат");

        before.assertUnchanged();
    }
}