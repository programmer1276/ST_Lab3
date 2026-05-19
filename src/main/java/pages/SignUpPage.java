package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

// Page Object для страницы регистрации https://github.com/signup
public class SignUpPage extends BasePage {

    public SignUpPage(WebDriver driver) {
        super(driver); 
    }

    // Проверяет, что страница регистрации успешно открылась
    public boolean isSignUpPageLoaded() {
        return wait.until(d -> !d.findElements(By.xpath(
            "//input[@name='user[login]']"                              
            + " | //input[@id='email']"                               
            + " | //input[@name='email']"                               
            + " | //form[contains(@action,'signup') or contains(@action,'join')]" 
        )).isEmpty()); 
    }
}
