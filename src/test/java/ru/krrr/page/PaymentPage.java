package ru.krrr.page;

import com.codeborne.selenide.SelenideElement;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import java.time.Duration;
import ru.krrr.data.DataHelper;

public class PaymentPage {
    private final SelenideElement buyButton = $$("button").findBy(exactText("Купить"));
    private final SelenideElement continueButton = $$("button").findBy(text("Продолжить"));
    private final SelenideElement okNotification = $(".notification_status_ok.notification_visible");
    private final SelenideElement errorNotification = $(".notification_status_error.notification_visible");

    private SelenideElement field(String label) {
        return $x("//span[@class='input__top'][text()='" + label + "']/following-sibling::span//input");
    }

    private SelenideElement fieldError(String label) {
        return $x("//span[@class='input__top'][text()='" + label
                + "']/following-sibling::span[contains(@class,'input__sub')]");
    }

    public PaymentPage open() {
        com.codeborne.selenide.Selenide.open("http://localhost:8080");
        return this;
    }

    public PaymentPage pay(String number, String month, String year, String owner, String cvc) {
        buyButton.click();
        field("Номер карты").setValue(number);
        field("Месяц").setValue(month);
        field("Год").setValue(year);
        field("Владелец").setValue(owner);
        field("CVC/CVV").setValue(cvc);
        continueButton.click();
        return this;
    }

    public PaymentPage pay(DataHelper.CardInfo card) {
        return pay(card.number(), card.month(), card.year(), card.holder(), card.cvc());
    }
    public void shouldBeApproved() {
        okNotification.shouldBe(visible, Duration.ofSeconds(15));
        okNotification.$(".notification__title").shouldHave(exactText("Успешно"));
        okNotification.$(".notification__content").shouldHave(exactText("Операция одобрена Банком."));
    }

    public void shouldBeDeclined() {
        errorNotification.shouldBe(visible, Duration.ofSeconds(15));
        errorNotification.$(".notification__title").shouldHave(exactText("Ошибка"));
        errorNotification.$(".notification__content")
                .shouldHave(exactText("Ошибка! Банк отказал в проведении операции."));
    }

    public void shouldShowError(String label) {
        fieldError(label).shouldBe(visible);
    }

    public void shouldShowError(String label, String message) {
        fieldError(label).shouldBe(visible).shouldHave(exactText(message));
    }

    public void shouldRejectInput(String label, String message) {
        String value = field(label).getValue();
        if (value == null || value.isEmpty()) {
            return;
        }
        shouldShowError(label, message);
    }
}