package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;            
import org.openqa.selenium.JavascriptExecutor; 
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

// Page Object для главной страницы https://github.com/
// Тут все методы работы с главной страницей: поиск, навигация, клики по ссылкам
public class HomePage extends BasePage {

    // Локатор кнопки/иконки поиска в хедере GitHub
    // Здесь перечислено несколько вариантов XPath — GitHub меняет вёрстку, поэтому надо использовать первый подходящий
    private final By searchButton = By.xpath(
        "//button[contains(@class,'header-search-button')]"        
        + " | //summary[contains(@class,'header-search-button')]"  
        + " | //button[@aria-label='Search or jump to...']"        
        + " | //button[@aria-label='Search or jump to…']"          
        + " | //button[contains(@aria-label,'Search')]"            
        + " | //input[@type='text' and contains(@placeholder,'Search')]" 
        + " | //input[@type='search']"                            
    );

    // Локатор поля ввода текста поиска (появляется после клика по кнопке поиска)
    private final By searchInput = By.xpath(
        "//input[@name='query-builder-test']"              
        + " | //input[contains(@placeholder,'Search')]"   
        + " | //input[@aria-label='Search GitHub']"        
        + " | //input[contains(@id,'query-builder')]"      
        + " | //input[@type='search']"                     
        + " | //input[@role='combobox']"                   
        + " | //input[@data-target='query-builder.input']" 
        + " | //input[contains(@aria-label,'Search or jump')]" 
        + " | //dialog//input[@type='text']"               
    );

    // Ссылка "Sign in" в хедере
    private final By signInLink = By.xpath(
        "//a[@href='/login']"                                                      
        + " | //a[contains(@href,'/login') and contains(normalize-space(),'Sign in')]" 
        + " | //a[normalize-space()='Sign in']"                                     
    );

    // Ссылка "Sign up" — кнопка регистрации
    private final By signUpLink = By.xpath("//a[contains(@href,'/signup') and contains(normalize-space(),'Sign up')]");

    // Ссылка "Pricing" в навигации
    private final By pricingLink = By.xpath("//a[contains(@href,'/pricing') and contains(normalize-space(),'Pricing')]");

    // Ссылка "About" в навигации
    private final By aboutLink = By.xpath("//a[contains(@href,'/about') and contains(normalize-space(),'About')]");

    // Ссылка "Enterprise" в навигации
    private final By enterpriseLink = By.xpath("//a[contains(@href,'/enterprise') and contains(normalize-space(),'Enterprise')]");

    // Вкладка "Repositories" на странице результатов поиска
    private final By repositoriesTab = By.xpath(
        "//a[contains(@href,'type=repositories') and "
        + "(contains(normalize-space(),'Repositories') or contains(@data-hydro-click,'repositories'))]"
    );

    public HomePage(WebDriver driver) {
        super(driver); 
    }

    // Тут, как мы говорили на паре, надо оставить первую инициализацию URL — единственный driver.get() во всём проекте — только здесь
    public void open() {
        driver.get("https://github.com/");
    }

    // Выполняет поиск репозитория по строке query
    // Мы говорили еще, что вместто URL — клики, я это исправил
    public SearchResultsPage searchForRepository(String query) {
        WebElement button = waitForElementClickable(searchButton); 
        boolean isInputField = "input".equals(button.getTagName()); 

        if (!isInputField) {   
            button.click();    
        }

        WebElement input;
        if (isInputField) {          
            input = button;          
        } else {
            try {
                input = waitForElementVisible(searchInput); 
            } catch (Exception e) {
                driver.findElement(By.tagName("body")).sendKeys("/"); 
                input = waitForElementVisible(searchInput);           
            }
        }
        input.clear();          
        input.sendKeys(query);  
        input.sendKeys(Keys.ENTER); 

        
        try {
            waitForElementClickable(repositoriesTab).click(); 
        } catch (Exception ignored) {} 

        return new SearchResultsPage(driver); 
    }

    // Поиск + фильтр по языку(фильтр через клик тоже реализовал, не URL)
    public SearchResultsPage searchWithLanguageFilter(String query, String language) {
        SearchResultsPage results = searchForRepository(query);
        results.applyLanguageFilterByClick(language);       
        return results; 
    }

    // Поиск + сортировка по звёздам(этот фильтр через клик тоже реализовал, не URL)
    public SearchResultsPage searchWithSortByStars(String query) {
        SearchResultsPage results = searchForRepository(query); 
        results.applySortByMostStarsByClick();     
        return results; 
    }

    // Клик по ссылке "Sign in" — переходим на страницу логина
    public LoginPage clickSignIn() {
        java.util.List<WebElement> links = driver.findElements(By.xpath("//a[contains(@href,'/login')]")); 
        for (WebElement link : links) { 
            try {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", link); 
                return new LoginPage(driver); 
            } catch (Exception ignored) {} 
        }
        click(signInLink);           
        return new LoginPage(driver);
    }

    // Клик по "Sign up" — переходим на страницу регистрации
    public SignUpPage clickSignUp() {
        java.util.List<WebElement> links = driver.findElements(By.xpath("//a[contains(@href,'/signup')]"));
        for (WebElement link : links) {
            try {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", link);
                return new SignUpPage(driver);
            } catch (Exception ignored) {}
        }
        click(signUpLink);
        return new SignUpPage(driver);
    }

    // Клик по "Pricing"
    public PricingPage clickPricing() {
        click(pricingLink);       
        return new PricingPage(driver);
    }

    // Клик по "About" — с проверкой видимости и JS-кликом
    public AboutPage clickAbout() {
        java.util.List<WebElement> elements = driver.findElements(aboutLink); 
        for (WebElement el : elements) {
            if (el.isDisplayed()) { 
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el); 
                try { wait.until(ExpectedConditions.stalenessOf(el)); } catch (Exception ignored) {}
                return new AboutPage(driver);
            }
        }
        click(aboutLink); 
        return new AboutPage(driver);
    }

    // Клик по "Enterprise" так же как в About
    public EnterprisePage clickEnterprise() {
        java.util.List<WebElement> elements = driver.findElements(enterpriseLink);
        for (WebElement el : elements) {
            if (el.isDisplayed()) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
                try { wait.until(ExpectedConditions.stalenessOf(el)); } catch (Exception ignored) {}
                return new EnterprisePage(driver);
            }
        }
        click(enterpriseLink);
        return new EnterprisePage(driver);
    }
}
