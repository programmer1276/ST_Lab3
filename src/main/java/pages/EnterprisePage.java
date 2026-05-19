package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

// Page Object для страницы Enterprise https://github.com/enterprise
public class EnterprisePage extends BasePage {

    public EnterprisePage(WebDriver driver) {
        super(driver); 
    }

    // Проверяет, что страница Enterprise открылась
    public boolean isEnterprisePageLoaded() {
        return wait.until(d -> !d.findElements(By.xpath(
            "//main"         
            + " | //article" 
            + " | //section" 
        )).isEmpty()); 
    }
}
