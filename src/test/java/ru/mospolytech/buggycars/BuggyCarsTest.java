package ru.mospolytech.buggycars;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BuggyCarsTest extends BrowserTest {
    private final String username = "qa_yakuba_" + UUID.randomUUID().toString().substring(0, 10);
    private final String password = "Qa!7" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    private String first = "Test";
    private boolean registrationAttempted;
    private boolean registered;
    private static final By REG_FORM = By.cssSelector(".my-form form");
    private static final By REG_BUTTON = By.cssSelector(".my-form button[type='submit']");
    private static final By ROWS = By.cssSelector("table tbody tr");
    private static final By VOTE = By.xpath("//button[normalize-space()='Vote!']");

    private void registerPage() {
        click(By.linkText("Register"));
        visible(By.id("username"));
    }

    private void form(String login, String last, String confirmation) {
        fill(By.id("username"), login);
        fill(By.id("firstName"), first);
        fill(By.id("lastName"), last);
        fill(By.id("password"), password);
        fill(By.id("confirmPassword"), confirmation);
    }

    private void overall() {
        click(By.cssSelector("a[href='/overall']"));
        visible(ROWS);
    }

    private String firstModel() {
        overall();
        return visible(By.cssSelector("table tbody tr td:nth-child(3) a")).getText();
    }

    private void openModel() {
        click(By.linkText("View more"));
        waitText("Specification");
    }

    private void doRegistration() {
        registrationAttempted = true;
        registerPage();
        form(username, "Student", password);
        click(REG_BUTTON);
        String result = visible(By.cssSelector(".my-form .result")).getText();
        System.out.println("Регистрация: " + result);
        registered = result.contains("Registration is successful");
        assertTrue(registered, "Ожидалось успешное создание тестовой учётной записи: " + result);
    }

    private void ensureAccount() {
        if (!registrationAttempted) doRegistration();
        Assumptions.assumeTrue(registered, "Тестовая учётная запись не создана");
    }

    private void login(String user, String pass) {
        fill(By.cssSelector(LOGIN), user);
        fill(By.cssSelector("input[name='password']"), pass);
        click(By.xpath("//button[normalize-space()='Login']"));
    }

    private void loginDemo() {
        ensureAccount();
        driver.get(BASE + "/");
        login(username, password);
        visible(By.linkText("Profile"));
    }

    @Test @Order(1) @DisplayName("TC-01 Главная страница")
    void dashboard() {
        assertEquals("Buggy Cars Rating", driver.getTitle());
        waitText("Popular Make");
        waitText("Popular Model");
        waitText("Overall Rating");
        System.out.println("Главная: три раздела рейтинга отображаются.");
    }

    @Test @Order(2) @DisplayName("TC-02 Общий рейтинг")
    void overallRating() {
        overall();
        String headers = visible(By.cssSelector("table thead")).getText();
        for (String column : List.of("Make", "Model", "Rank", "Votes", "Engine"))
            assertTrue(headers.contains(column), "Нет столбца " + column);
        assertFalse(all(ROWS).isEmpty());
        System.out.println("Заголовки: " + headers.replace("\n", " ") + "; строк: " + all(ROWS).size());
    }

    @Test @Order(3) @DisplayName("TC-03 Пагинация")
    void pagination() {
        overall();
        String initial = visible(ROWS).getText();
        click(By.linkText("»"));
        waitText("page 2 of");
        wait.until(d -> !d.findElement(ROWS).getText().equals(initial));
        String second = visible(ROWS).getText();
        click(By.linkText("«"));
        waitText("page 1 of");
        wait.until(d -> d.findElement(ROWS).getText().equals(initial));
        assertNotEquals(initial, second);
        System.out.println("Первая и вторая страницы различаются; возврат на первую успешен.");
    }

    @Test @Order(4) @DisplayName("TC-04 Карточка автомобиля")
    void modelDetails() {
        String model = firstModel();
        openModel();
        assertTrue(body().contains(model));
        assertTrue(body().contains("Engine:"));
        assertTrue(body().contains("Max Speed:"));
        assertTrue(body().contains("Votes:"));
        System.out.println("Карточка " + model + ": двигатель, скорость, голоса.");
    }

    @Test @Order(5) @DisplayName("TC-05 Голосование гостя")
    void guestVote() {
        firstModel();
        openModel();
        waitText("You need to be logged in to vote.");
        assertTrue(all(VOTE).stream().noneMatch(WebElement::isDisplayed));
        System.out.println("Гость видит требование авторизации; кнопка голосования отсутствует.");
    }

    @Test @Order(6) @DisplayName("TC-06 Пустая регистрация")
    void emptyRegistration() {
        registerPage();
        assertTrue(visible(REG_FORM).isDisplayed());
        assertFalse(visible(REG_BUTTON).isEnabled());
        fill(By.id("username"), "temp");
        erase(By.id("username"));
        waitText("Login is required");
        assertFalse(visible(REG_BUTTON).isEnabled());
        System.out.println("Пустой логин: Login is required; Register недоступна.");
    }

    @Test @Order(7) @DisplayName("TC-07 Несовпадение паролей")
    void passwordMismatch() {
        registerPage();
        form("qa_validation", "Student", password + "x");
        waitText("Passwords do not match");
        assertFalse(visible(REG_BUTTON).isEnabled());
        System.out.println("Passwords do not match; Register недоступна.");
    }

    @Test @Order(8) @DisplayName("TC-08 Сообщение для пустой фамилии")
    void lastNameValidation() {
        registerPage();
        form("qa_validation", "Student", password);
        erase(By.id("lastName"));
        WebElement group = visible(By.id("lastName")).findElement(By.xpath(".."));
        wait.until(d -> group.getText().contains("is required"));
        String message = group.findElement(By.cssSelector(".alert")).getText();
        assertFalse(visible(REG_BUTTON).isEnabled());
        System.out.println("Под полем Last Name отображается: " + message);
        assertEquals("Last Name is required", message, "Подсказка должна относиться к фамилии");
    }

    @Test @Order(9) @DisplayName("TC-09 Неверная авторизация")
    void invalidLogin() {
        login("qa_absent_" + UUID.randomUUID().toString().substring(0, 8), "Qa!7" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        waitText("Invalid username/password");
        assertTrue(all(By.linkText("Profile")).isEmpty());
        System.out.println("Invalid username/password; вход отклонён.");
    }

    @Test @Order(10) @DisplayName("TC-10 Регистрация")
    void successfulRegistration() {
        doRegistration();
    }

    @Test @Order(11) @DisplayName("TC-11 Успешная авторизация")
    void successfulLogin() {
        loginDemo();
        waitText("Hi, " + first);
        assertTrue(body().contains("Hi, " + first));
        assertTrue(visible(By.linkText("Logout")).isDisplayed());
        System.out.println("Вход выполнен; Profile и Logout доступны.");
    }

    @Test @Order(12) @DisplayName("TC-12 Редактирование профиля")
    void updateProfile() {
        loginDemo();
        click(By.linkText("Profile"));
        fill(By.id("firstName"), "Updated");
        click(By.xpath("//button[normalize-space()='Save']"));
        waitText("The profile has been saved successful");
        first = "Updated";
        click(By.linkText("Logout"));
        login(username, password);
        visible(By.linkText("Profile"));
        waitText("Hi, " + first);
        click(By.linkText("Profile"));
        wait.until(ExpectedConditions.attributeToBe(By.id("firstName"), "value", first));
        assertEquals(first, visible(By.id("firstName")).getDomProperty("value"));
        System.out.println("Имя Updated сохранено и присутствует после повторного входа.");
    }

    @Test @Order(13) @DisplayName("TC-13 Голосование пользователя")
    void registeredVoting() {
        loginDemo();
        String model = firstModel();
        openModel();
        WebElement vote = visible(VOTE);
        assertTrue(vote.isEnabled());
        assertTrue(visible(By.id("comment")).isDisplayed());
        assertFalse(body().contains("You need to be logged in to vote."));
        System.out.println("Для " + model + " доступно голосование; голос не отправлялся.");
    }

    @Test @Order(14) @DisplayName("TC-14 Выход из аккаунта")
    void logout() {
        loginDemo();
        click(By.linkText("Logout"));
        visible(By.cssSelector(LOGIN));
        assertTrue(all(By.linkText("Profile")).isEmpty());
        assertTrue(visible(By.linkText("Register")).isDisplayed());
        System.out.println("После выхода восстановлена форма входа.");
    }
}
