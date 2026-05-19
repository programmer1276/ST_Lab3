package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

// Page Object для страницы сброса пароля https://github.com/password_reset
public class PasswordResetPage extends BasePage {

    public PasswordResetPage(WebDriver driver) {
        super(driver);
    }

    // Проверяет, что страница сброса пароля успешно открылась
    public boolean isResetPageLoaded() {
        return wait.until(d -> !d.findElements(By.xpath(
            "//input[@name='email']"                                           
            + " | //form[contains(@action,'password_reset')]"                   
            + " | //h1[contains(normalize-space(),'Reset') or contains(normalize-space(),'password')]" 
            + " | //input[@type='email']"                                       
        )).isEmpty()); 
    }
}
