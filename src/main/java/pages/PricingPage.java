package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

// Page Object для страницы тарифов https://github.com/pricing
public class PricingPage extends BasePage {

    public PricingPage(WebDriver driver) {
        super(driver);
    }

    // Проверяет, что страница Pricing открылась
    public boolean isPricingPageLoaded() {
        return wait.until(d -> !d.findElements(By.xpath(
            "//main"                                        
            + " | //h1[string-length(normalize-space())>0]" 
            
        )).isEmpty()); 
    }
}
