package ru.netology.web;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class AppOrderTest {

    private WebDriver driver;

    @BeforeAll
    static void setUpAll() {
        WebDriverManager.chromedriver().setup();
    }

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--no-sandbox");
        if (System.getenv("CI") != null) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
        driver.get("http://localhost:9999");
    }

    @AfterEach
    void tearDown() {
        driver.quit();
        driver = null;
    }

    @Test
    void shouldHappyPathTest() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Василий Иванов");
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+79271234567");
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        // ждём появления сообщения об успехе
        WebElement success = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("[data-test-id=order-success]")));

        assertEquals("Ваша заявка успешно отправлена! Наш менеджер свяжется с вами в ближайшее время.", success.getText().trim());
    }

    // Задание 2

    // Невалидный номер телефона - 5 символов

    @Test
    void shouldShowValidationOnInvalidPhone5SymbolsNeg() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Василий Иванов");
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("12345"); // невалидный телефон
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".input_invalid")));

        // телефон должен быть подсвечен
        assertTrue(form.findElement(By.cssSelector("[data-test-id=phone]"))
                .getAttribute("class").contains("input_invalid"));

        // имя при этом должно остаться валидным (без класса)
        assertFalse(form.findElement(By.cssSelector("[data-test-id=name]"))
                .getAttribute("class").contains("input_invalid"));
    }

    // Невалидный номер телефона - 1 символ

    @Test
    void shouldShowValidationOnInvalidPhone1symbolNeg() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Василий Иванов");
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("1"); // невалидный телефон
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".input_invalid")));

        // телефон должен быть подсвечен
        assertTrue(form.findElement(By.cssSelector("[data-test-id=phone]"))
                .getAttribute("class").contains("input_invalid"));

        // имя при этом должно остаться валидным
        assertFalse(form.findElement(By.cssSelector("[data-test-id=name]"))
                .getAttribute("class").contains("input_invalid"));
    }

    // Невалидный номер телефона - 12 символов
    @Test
    void shouldShowValidationOnInvalidPhone12symbolsNeg() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Василий Иванов");
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+790312345678"); // невалидный телефон
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".input_invalid")));

        // телефон должен быть подсвечен
        assertTrue(form.findElement(By.cssSelector("[data-test-id=phone]"))
                .getAttribute("class").contains("input_invalid"));

        // имя при этом должно остаться валидным
        assertFalse(form.findElement(By.cssSelector("[data-test-id=name]"))
                .getAttribute("class").contains("input_invalid"));
    }

    // Невалидный номер телефона - пустота

    @Test
    void shouldShowValidationOnInvalidPhoneEmptyNeg() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Василий Иванов");
        // Номер телефона оставляем пустым
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".input_invalid")));

        // телефон должен быть подсвечен
        assertTrue(form.findElement(By.cssSelector("[data-test-id=phone]"))
                .getAttribute("class").contains("input_invalid"));

        // имя при этом должно остаться валидным
        assertFalse(form.findElement(By.cssSelector("[data-test-id=name]"))
                .getAttribute("class").contains("input_invalid"));
    }

    // Невалидный номер телефона - пробел

    @Test
    void shouldShowValidationOnInvalidPhoneBackspaceNeg() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Василий Иванов");
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys(" ");//Пробел
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".input_invalid")));

        // телефон должен быть подсвечен
        assertTrue(form.findElement(By.cssSelector("[data-test-id=phone]"))
                .getAttribute("class").contains("input_invalid"));

        // имя при этом должно остаться валидным
        assertFalse(form.findElement(By.cssSelector("[data-test-id=name]"))
                .getAttribute("class").contains("input_invalid"));
    }

    // Невалидный номер телефона - спецсимволы

    @Test
    void shouldShowValidationOnInvalidPhoneSpecialCharactersNeg() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Василий Иванов");
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("<//@%$>*");//Спецсимволы
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".input_invalid")));

        // телефон должен быть подсвечен
        assertTrue(form.findElement(By.cssSelector("[data-test-id=phone]"))
                .getAttribute("class").contains("input_invalid"));

        // имя при этом должно остаться валидным
        assertFalse(form.findElement(By.cssSelector("[data-test-id=name]"))
                .getAttribute("class").contains("input_invalid"));
    }

    // Невалидный номер телефона - эмодзи

    @Test
    void shouldShowValidationOnInvalidPhoneEmojiNeg() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Василий Иванов");
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("✅");//Эмодзи
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".input_invalid")));

        // телефон должен быть подсвечен
        assertTrue(form.findElement(By.cssSelector("[data-test-id=phone]"))
                .getAttribute("class").contains("input_invalid"));

        // имя при этом должно остаться валидным
        assertFalse(form.findElement(By.cssSelector("[data-test-id=name]"))
                .getAttribute("class").contains("input_invalid"));
    }


    // Невалидное имя - цифра в имени

    @Test
    void shouldShowValidationOnInvalidNameNeg() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Вас1лий Иванов"); // невалидное имя
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+79151234567");
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".input_invalid")));

        // телефон должен быть валидным
        assertFalse(form.findElement(By.cssSelector("[data-test-id=phone]"))
                .getAttribute("class").contains("input_invalid"));

        // имя при этом должно быть подсвечено
        assertTrue(form.findElement(By.cssSelector("[data-test-id=name]"))
                .getAttribute("class").contains("input_invalid"));
    }

    // Невалидное имя - латиница

    @Test
    void shouldShowValidationOnInvalidNameLatinNeg() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Maria Lopez"); // латиница
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+79151234567");
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".input_invalid")));

        // телефон должен быть валидным
        assertFalse(form.findElement(By.cssSelector("[data-test-id=phone]"))
                .getAttribute("class").contains("input_invalid"));

        // имя при этом должно быть подсвечено
        assertTrue(form.findElement(By.cssSelector("[data-test-id=name]"))
                .getAttribute("class").contains("input_invalid"));
    }

    // Имя из одной буквы

    @Test
    void shouldShowValidationOnInvalidName1SymbolPos() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("О"); // валидное имя из одной буквы, например имя русского китайца "О".
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+79151234567");
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        // ждём появления сообщения об успехе
        WebElement success = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("[data-test-id=order-success]")));

        assertEquals("Ваша заявка успешно отправлена! Наш менеджер свяжется с вами в ближайшее время.", success.getText().trim());
    }

    // Составное имя

    @Test
    void shouldShowValidationOnInvalidNameBigNamePos() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Мария Кармен Хуана Родригес Гарсия Лопес"); // валидное составное имя.
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+79151234567");
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        // ждём появления сообщения об успехе
        WebElement success = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("[data-test-id=order-success]")));

        assertEquals("Ваша заявка успешно отправлена! Наш менеджер свяжется с вами в ближайшее время.", success.getText().trim());
    }

    // Составное имя слишком длинное - более 150 символов
    //Тест упал. Нет ограничений по длине имени

    @Test
    void shouldShowValidationOnInvalidNameBigBigNameNeg() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Мария Кармен Хуана Тереза Изабелла Фернандес де ла Крус Гарсия Лопес Мартинес Руис Санчес Перес Ортега Вальдес Кабрера Моралес Хименес Веласкес"); // Имя из 179 символов
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+79151234567");
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".input_invalid")));

        // телефон должен быть валидным
        assertFalse(form.findElement(By.cssSelector("[data-test-id=phone]"))
                .getAttribute("class").contains("input_invalid"));

        // имя при этом должно быть подсвечено
        assertTrue(form.findElement(By.cssSelector("[data-test-id=name]"))
                .getAttribute("class").contains("input_invalid"));
    }

    // Имя с дефисом

    @Test
    void shouldShowValidationOnInvalidNameWithHyphenPos() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Жан-Жак Руссо"); // валидное имя с дефисом
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+79151234567");
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        // ждём появления сообщения об успехе
        WebElement success = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("[data-test-id=order-success]")));

        assertEquals("Ваша заявка успешно отправлена! Наш менеджер свяжется с вами в ближайшее время.", success.getText().trim());
    }

    // Имя с двумя дефисоми подряд
    // Тест упал: нет проверки на двойной дефис
    @Test
    void shouldShowValidationOnInvalidNameWithTwiceHyphenNeg() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Жан--Жак Руссо");
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+79151234567");
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".input_invalid")));

        // телефон должен быть валидным
        assertFalse(form.findElement(By.cssSelector("[data-test-id=phone]"))
                .getAttribute("class").contains("input_invalid"));

        // имя при этом должно быть подсвечено
        assertTrue(form.findElement(By.cssSelector("[data-test-id=name]"))
                .getAttribute("class").contains("input_invalid"));
    }

    // Валидное имя с апострофом
    // Тест падает: имена с апострофом не предусмотрены
    @Test
    void shouldShowValidationOnInvalidNameWithApostrophePos() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Сара О'Коннор");
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+79151234567");
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        // ждём появления сообщения об успехе
        WebElement success = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("[data-test-id=order-success]")));

        assertEquals("Ваша заявка успешно отправлена! Наш менеджер свяжется с вами в ближайшее время.", success.getText().trim());
    }

    // Спецсимволы в имени
    @Test
    void shouldShowValidationOnInvalidNameSpecialCharactersNeg() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("\\<*'%$#@");
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+79151234567");
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".input_invalid")));

        // телефон должен быть валидным
        assertFalse(form.findElement(By.cssSelector("[data-test-id=phone]"))
                .getAttribute("class").contains("input_invalid"));

        // имя при этом должно быть подсвечено
        assertTrue(form.findElement(By.cssSelector("[data-test-id=name]"))
                .getAttribute("class").contains("input_invalid"));
    }

    // JS всавка в поле имя

    @Test
    void shouldShowValidationOnInvalidNameScriptNeg() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("<script>alert(1)</script>");
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+79151234567");
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".input_invalid")));

        // телефон должен быть валидным
        assertFalse(form.findElement(By.cssSelector("[data-test-id=phone]"))
                .getAttribute("class").contains("input_invalid"));

        // имя при этом должно быть подсвечено
        assertTrue(form.findElement(By.cssSelector("[data-test-id=name]"))
                .getAttribute("class").contains("input_invalid"));
    }

    // Пустота в поле имя
    @Test
    void shouldShowValidationOnInvalidNameEmptyNeg() {
        WebElement form = driver.findElement(By.tagName("form"));
        // в поле имя ничего не вводим
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+79151234567");
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".input_invalid")));

        // телефон должен быть валидным
        assertFalse(form.findElement(By.cssSelector("[data-test-id=phone]"))
                .getAttribute("class").contains("input_invalid"));

        // имя при этом должно быть подсвечено
        assertTrue(form.findElement(By.cssSelector("[data-test-id=name]"))
                .getAttribute("class").contains("input_invalid"));
    }

    @Test
    void shouldErrorWithoutAgreementTest() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Василий Иванов");
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+79271234567");
        // чекбокс НЕ отмечаем — сразу жмём кнопку
        form.findElement(By.tagName("button")).click();

        // ждём появления ошибки у чекбокса
        WebElement checkboxError = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("[data-test-id=agreement].input_invalid")));

        assertEquals(
                "Я соглашаюсь с условиями обработки и использования моих персональных данных и разрешаю сделать запрос в бюро кредитных историй",
                checkboxError.getText().trim()
        );
    }

    // Проверка текста сообщения об ошибке в поле имя
    // Тест падет. В тексте есть ошибка: Имя и Фамилия указаныЕ неверно. Допустимы только русские буквы, пробелы и дефисы.
    @Test
    void shouldNameFieldErrorTextTest() {
        WebElement form = driver.findElement(By.tagName("form"));
        // невалидное имя — цифры и латиница вместо русского текста
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Vasiliy123");
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+79271234567");
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        // ждём появления ошибки у поля «Имя»
        WebElement nameError = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("[data-test-id=name].input_invalid")));

        // ожидаем грамотный текст ошибки — тест упадёт, если в сообщении опечатка
        assertEquals(
                "Имя и фамилия указаны неверно. Допустимы только русские буквы, пробелы и дефисы.",
                nameError.getText().trim()
        );
        System.out.println("Фактический текст ошибки: [" + nameError.getText() + "]");
    }

    // Проверка текста об ошибке в поле номер телефона
    @Test
    void shouldPhoneFieldErrorTextTest() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Василий Иванов");
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+79abcdefxyz");
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        WebElement phoneError = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("[data-test-id=phone] .input__sub")));

        // ожидаем грамотный текст — тест упадёт при наличии опечатки в сообщении
        assertEquals(
                "Телефон указан неверно. Должно быть 11 цифр, например, +79012345678.",
                phoneError.getText().trim()
        );
        System.out.println("Фактический текст ошибки: [" + phoneError.getText() + "]");
    }

    // Проверка текста об ошибке, если не заполнено поле телефон

    @Test
    void shouldEmptyPhoneErrorTextTest() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Василий Иванов");
        // телефон НЕ заполняем
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        WebElement phoneError = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("[data-test-id=phone] .input__sub")));

        assertEquals(
                "Поле обязательно для заполнения",
                phoneError.getText().trim()
        );
    }

    // Проверка текста об ошибке, если не заполнено поле имя
    @Test
    void shouldEmptyNameErrorTextTest() {
        WebElement form = driver.findElement(By.tagName("form"));
        // имя НЕ заполняем
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+79271234567");
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        WebElement nameError = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("[data-test-id=name] .input__sub")));

        assertEquals(
                "Поле обязательно для заполнения",
                nameError.getText().trim()
        );
    }
}