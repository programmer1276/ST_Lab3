package pages; 

import org.openqa.selenium.By;                             
import org.openqa.selenium.WebDriver;                       
import org.openqa.selenium.WebElement;                      
import org.openqa.selenium.support.ui.ExpectedConditions;   
import org.openqa.selenium.support.ui.WebDriverWait;        

import java.time.Duration; 

// Родительский класс для всех страниц
// Содержит общие поля и вспомогательные методы, которые используются в каждой странице
public class BasePage {
    protected WebDriver driver; 
    protected WebDriverWait wait; 

    public BasePage(WebDriver driver) {   
        this.driver = driver;              
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20)); 
    }                                      

    // Ждёт пока элемент станет видимым
    protected WebElement waitForElementVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)); 
    }

    // Ждёт пока элемент станет кликабельным
    protected WebElement waitForElementClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator)); 
    }

    // дожидается кликабельности и кликает по элементу
    protected void click(By locator) {
        waitForElementClickable(locator).click();
    }

    // находит поле ввода, очищает его и пишет текст
    protected void type(By locator, String text) {
        WebElement element = waitForElementVisible(locator); 
        element.clear();     
        element.sendKeys(text); 
    }
}
