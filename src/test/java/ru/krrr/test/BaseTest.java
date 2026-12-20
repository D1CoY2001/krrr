package ru.krrr.test;

import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.BeforeAll;
import ru.krrr.data.Db;

import static org.junit.jupiter.api.Assertions.assertEquals;

abstract class BaseTest {

    @BeforeAll
    static void setUpAllure() {
        SelenideLogger.addListener("AllureSelenide",
                new AllureSelenide().screenshots(true).savePageSource(true));
    }

    record DbState(long payments, long orders) {
        static DbState now() {
            return new DbState(Db.count("payment_entity"), Db.count("order_entity"));
        }

        void assertUnchanged() {
            assertEquals(payments, Db.count("payment_entity"));
            assertEquals(orders, Db.count("order_entity"));
        }
    }
}