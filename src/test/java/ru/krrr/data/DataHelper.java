package ru.krrr.data;

import net.datafaker.Faker;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DataHelper {
    private static final Faker FAKER = new Faker(Locale.ENGLISH);

    private DataHelper() {
    }

    public record CardInfo(String number, String month, String year, String holder, String cvc) {
    }

    public static String approvedNumber() {
        return "1111 2222 3333 4444";
    }

    public static String declinedNumber() {
        return "5555 6666 7777 8888";
    }

    public static String month(int shiftMonths) {
        return LocalDate.now().plusMonths(shiftMonths).format(DateTimeFormatter.ofPattern("MM"));
    }

    public static String year(int shiftYears) {
        return LocalDate.now().plusYears(shiftYears).format(DateTimeFormatter.ofPattern("yy"));
    }

    public static String holder() {
        String first = FAKER.name().firstName().replaceAll("[^A-Za-z]", "");
        String last = FAKER.name().lastName().replaceAll("[^A-Za-z]", "");
        return first + " " + last;
    }

    public static String cvc() {
        return FAKER.numerify("###");
    }

    public static CardInfo validCard(String number) {
        return new CardInfo(number, month(0), year(1), holder(), cvc());
    }

    public static CardInfo approvedCard() {
        return validCard(approvedNumber());
    }

    public static CardInfo declinedCard() {
        return validCard(declinedNumber());
    }

    public static CardInfo withNumber(CardInfo card, String number) {
        return new CardInfo(number, card.month(), card.year(), card.holder(), card.cvc());
    }

    public static CardInfo withMonth(CardInfo card, String month) {
        return new CardInfo(card.number(), month, card.year(), card.holder(), card.cvc());
    }

    public static CardInfo withYear(CardInfo card, String year) {
        return new CardInfo(card.number(), card.month(), year, card.holder(), card.cvc());
    }

    public static CardInfo withHolder(CardInfo card, String holder) {
        return new CardInfo(card.number(), card.month(), card.year(), holder, card.cvc());
    }

    public static CardInfo withCvc(CardInfo card, String cvc) {
        return new CardInfo(card.number(), card.month(), card.year(), card.holder(), cvc);
    }
}
