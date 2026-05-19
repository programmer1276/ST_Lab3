package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

// Page Object для страницы логина https://github.com/login
public class LoginPage extends BasePage {

    // Поле ввода логина/email — два варианта атрибута name
    private final By loginInput = By.xpath("//input[@name='login' or @type='text']");

    // Поле ввода пароля
    private final By passwordInput = By.xpath("//input[@name='password' or @type='password']");

    // Кнопка отправки формы "Sign in"
    private final By submitButton = By.xpath("//input[@name='commit' or @type='submit']");

    // Блок с сообщением об ошибке 
    private final By errorMessage = By.xpath("//div[contains(@class, 'flash-error')]//div");

    // Ссылка "Forgot password?", она ведёт на страницу сброса пароля
    private final By forgotPasswordLink = By.xpath("//a[contains(@href, '/password_reset')]");

    public LoginPage(WebDriver driver) {
        super(driver); 
    }

    // Вводит логин и пароль, нажимает кнопку входа
    public void loginAs(String username, String password) {
        type(loginInput, username);   
        type(passwordInput, password); 
        click(submitButton);         
    }

    // Кликает "Forgot password?" и возвращает объект страницы сброса пароля
    public PasswordResetPage clickForgotPassword() {
        click(forgotPasswordLink);        
        return new PasswordResetPage(driver); 
    }

    // Получает текст сообщения об ошибке
    public String getErrorMessage() {
        return waitForElementVisible(errorMessage).getText();
    }
}
