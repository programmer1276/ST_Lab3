package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

// Page Object для страницы About https://github.com/about
public class AboutPage extends BasePage {

    public AboutPage(WebDriver driver) {
        super(driver);
    }

    // Проверяет, что страница About открылась (есть основной контент)
    public boolean isAboutPageLoaded() {
        return wait.until(d -> !d.findElements(By.xpath(
            "//main" 
            + " | //article" 
            + " | //section" 
        )).isEmpty()); 
    }
}
