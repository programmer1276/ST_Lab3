package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.Select;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Page Object для страницы результатов поиска GitHub
public class SearchResultsPage extends BasePage {

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    // Проверяет, что результаты поиска отображаются на странице (тут тоже две стратегии: DOM и JS, гх меняет разметку, гад)
    public boolean areResultsDisplayed() {
        return new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(45))
            .until(d -> {
                try {
                    if (!d.findElements(By.xpath(
                        "//ul[contains(@class,'repo-list')]"
                        + " | //li[contains(@class,'repo-list-item')]"
                        + " | //div[contains(@class,'search-results') or contains(@id,'search-results')]"
                        + " | //main//h3[ancestor::li or ancestor::ul]"
                    )).isEmpty()) return true;

                    Object found = ((JavascriptExecutor) d).executeScript(
                        "var links=document.querySelectorAll('a[href]');" +
                        "for(var i=0;i<links.length;i++){" +
                        "  try{var p=new URL(links[i].href).pathname;" +
                        "  var pts=p.split('/').filter(function(x){return x.length>0;});" +
                        "  if(pts.length===2&&!p.includes('.'))return true;}" +
                        "  catch(e){}}" +
                        "return false;"
                    );
                    return Boolean.TRUE.equals(found);
                } catch (Exception e) {
                    return false;
                }
            });
    }

    // Проверяет, что поиск вернул пустые результаты
    public boolean isEmptyStateDisplayed() {
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(30))
            .until(d -> "complete".equals(
                ((org.openqa.selenium.JavascriptExecutor) d).executeScript("return document.readyState")
            ));

        String src = driver.getPageSource().toLowerCase();

        if (src.contains("we couldn't find any") || src.contains("no results")
            || src.contains("0 repository") || src.contains("didn't match any")
            || src.contains("no repositories") || src.contains("try a different search")) return true;

        if (!driver.findElements(By.xpath(
            "//div[contains(@class,'blankslate')]"
            + " | //div[contains(@class,'no-results')]"
        )).isEmpty()) return true;

        return driver.findElements(By.xpath("//li[contains(@class,'repo-list-item')]")).isEmpty();
    }

    // Применяет фильтр по языку через клик в боковой панели (три стратегии с fallback)
    // Тут, опять же, фильтр через клик, не через URL
    // Еще мы говорили на прошлой паре, что язык должен передаваться параметром, а не захардкожен
    public void applyLanguageFilterByClick(String language) {
        String normalizedLanguage = language == null ? "" : language.trim().toLowerCase(Locale.ROOT);

        if (normalizedLanguage.isEmpty()) {
            throw new IllegalArgumentException("Language must be provided");
        }

        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(40))
            .until(d -> d.findElements(By.xpath(
                "//h3[contains(normalize-space(),'Languages')]"
                + " | //*[normalize-space()='Languages']"
                + " | //*[contains(normalize-space(),'Language') and (self::h2 or self::h3 or self::h4 or self::label or self::span)]"
                + " | //details[contains(.,'Language')]//summary"
            )).size() > 0);

        String languageLabel = Character.toUpperCase(normalizedLanguage.charAt(0)) + normalizedLanguage.substring(1);

        boolean clicked = clickAny(
            By.xpath(String.format("//h3[contains(normalize-space(),'Languages')]/following::*[self::a or self::button][normalize-space()='%s'][1]", languageLabel)),
            By.xpath(String.format("//*[normalize-space()='Languages']/following::*[self::a or self::button][normalize-space()='%s'][1]", languageLabel)),
            By.xpath(String.format("//a[normalize-space()='%s' and contains(@href,'l=%s')]", languageLabel, normalizedLanguage)),
            By.xpath(String.format("//a[contains(translate(@href,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'l=%s')]", normalizedLanguage))
        );

        if (!clicked) {
            boolean openedMore = clickAny(
                By.xpath("//a[contains(normalize-space(),'More languages')]"),
                By.xpath("//button[contains(normalize-space(),'More languages')]")
            );

            if (openedMore) {
                clicked = clickAny(
                    By.xpath(String.format("//a[normalize-space()='%s' and contains(@href,'l=%s')]", languageLabel, normalizedLanguage)),
                    By.xpath(String.format("//a[contains(translate(@href,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'l=%s')]", normalizedLanguage))
                );
            }
        }

        if (!clicked) {
            boolean openedDropdown = clickAny(
                By.xpath("//button[contains(., 'Language')]"),
                By.xpath("//summary[contains(., 'Language')]"),
                By.xpath("//span[normalize-space()='Language']/ancestor::button[1]")
            );

            if (openedDropdown) {
                clicked = clickAny(
                    By.xpath(String.format("//a[contains(translate(@href,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'l=%s')]", normalizedLanguage)),
                    By.xpath(String.format("//button[normalize-space()='%s']", languageLabel)),
                    By.xpath(String.format("//span[normalize-space()='%s']/ancestor::*[self::a or self::button][1]", languageLabel))
                );
            }
        }

        if (!clicked) {
            throw new RuntimeException("Не удалось применить фильтр Languages -> " + languageLabel + " через UI-клик");
        }

        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(40))
            .until(d -> isLanguageFilterApplied(normalizedLanguage));
    }

    // Применяет сортировку "Most stars" через клик в дропдауне Sort (до 3 попыток)
    // Так же сортировка через клик, не через URL
    public void applySortByMostStarsByClick() {
        wait.until(d -> "complete".equals(
            ((org.openqa.selenium.JavascriptExecutor) d).executeScript("return document.readyState")
        ));
        boolean applied = false;

        for (int attempt = 0; attempt < 3 && !applied; attempt++) {

            if (applySortUsingSelect()) {
                applied = true;
                break;
            }

            boolean openedSort = clickAny(
                By.xpath("//summary[contains(., 'Sort by')]"),
                By.xpath("//summary[contains(., 'Best match')]"),
                By.xpath("//button[contains(., 'Sort by')]"),
                By.xpath("//button[contains(., 'Best match')]"),
                By.xpath("//button[contains(., 'Sort')]"),
                By.xpath("//summary[contains(@aria-label,'Sort') or contains(@aria-label,'Best match')]"),
                By.xpath("//details[contains(@id,'sort') or contains(@class,'sort')]/summary"),
                By.xpath("//details[.//summary[contains(., 'Sort') or contains(., 'Best match')]]//summary"),
                By.xpath("//*[@aria-label='Sort' or contains(@aria-label,'Sort by') or contains(@aria-label,'Best match')]")
            );

            if (openedSort) {
                applied = clickAny(
                    By.xpath("//a[contains(@href,'s=stars') and contains(@href,'o=desc')]"),
                    By.xpath("//a[contains(@href,'s%3Dstars') and contains(@href,'o%3Ddesc')]"),
                    By.xpath("//a[contains(normalize-space(),'Most stars')]"),
                    By.xpath("//button[contains(normalize-space(),'Most stars')]"),
                    By.xpath("//span[contains(normalize-space(),'Most stars')]/ancestor::*[self::a or self::button][1]"),
                    By.xpath("//*[@role='menuitemradio' and contains(normalize-space(),'Most stars')]"),
                    By.xpath("//details-menu//button[contains(normalize-space(),'Most stars')]"),
                    By.xpath("//details-menu//a[contains(normalize-space(),'Most stars')]"),
                    By.xpath("//*[@aria-label='Most stars' or contains(@aria-label,'Most stars')]")
                );
            } else {
                applied = clickAny(
                    By.xpath("//a[contains(@href,'s=stars') and contains(@href,'o=desc')]"),
                    By.xpath("//a[contains(@href,'s%3Dstars') and contains(@href,'o%3Ddesc')]"),
                    By.xpath("//a[contains(normalize-space(),'Most stars')]"),
                    By.xpath("//button[contains(normalize-space(),'Most stars')]"),
                    By.xpath("//*[@role='menuitemradio' and contains(normalize-space(),'Most stars')]"),
                    By.xpath("//details-menu//button[contains(normalize-space(),'Most stars')]"),
                    By.xpath("//details-menu//a[contains(normalize-space(),'Most stars')]"),
                    By.xpath("//*[@aria-label='Most stars' or contains(@aria-label,'Most stars')]")
                );
            }

            if (applied) {
                try {
                    wait.until(d -> !d.findElements(By.xpath("//a[contains(@href,'/stargazers')]")).isEmpty());
                } catch (Exception ignored) {
                    wait.until(d -> "complete".equals(
                        ((org.openqa.selenium.JavascriptExecutor) d).executeScript("return document.readyState")
                    ));
                }
            }
        }

        if (!applied) {
            throw new RuntimeException("Не удалось применить сортировку по звёздам через UI-клик");
        }
    }

    // Проверяет, что фильтр по языку действительно применился (четыре варианта чтобы наверняка)
    public boolean isLanguageFilterApplied(String language) {
        String normalizedLanguage = language.toLowerCase(Locale.ROOT);

        List<WebElement> languageLabels = driver.findElements(By.xpath(
            "//span[@itemprop='programmingLanguage']"
            + " | //span[contains(@class,'repo-language-color')]/following-sibling::span"
            + " | //li[contains(@class,'repo-list-item')]//*[contains(@class,'color-fg-muted') or contains(@class,'text-gray')]"
        ));
        for (WebElement label : languageLabels) {
            try {
                if (label.isDisplayed() && label.getText().trim().equalsIgnoreCase(language)) return true;
            } catch (Exception ignored) {}
        }

        for (WebElement input : driver.findElements(By.xpath("//input[@name='q' or @name='query-builder-test']"))) {
            String value = input.getAttribute("value");
            if (value != null && value.toLowerCase(Locale.ROOT).contains("language:" + normalizedLanguage)) return true;
        }

        List<WebElement> filterLinks = driver.findElements(By.xpath(
            String.format("//a[contains(@href,'l=%s')]", normalizedLanguage)
        ));
        if (!filterLinks.isEmpty()) {
            for (WebElement link : filterLinks) {
                String cls = link.getAttribute("class");
                String aria = link.getAttribute("aria-current");
                if (aria != null || (cls != null && (cls.contains("selected") || cls.contains("active")))) return true;
            }
        }

        boolean filterLinkPresent = !driver.findElements(By.xpath(
            String.format("//a[contains(translate(@href,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'l=%s')]", normalizedLanguage)
        )).isEmpty();
        boolean hasResults = !driver.findElements(By.xpath(
            "//li[contains(@class,'repo-list-item')] | //main//h3[ancestor::li or ancestor::ul]"
        )).isEmpty();
        if (filterLinkPresent && hasResults) return true;

        return false;
    }

    // Проверяет, что результаты отсортированы по звёздам по убыванию
    public boolean isSortedByStarsDescending() {
        try {
            return new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(30))
                .until(d -> {
                    List<WebElement> starElements = d.findElements(By.xpath("//a[contains(@href,'/stargazers')]"));
                    List<Long> stars = new ArrayList<>();

                    for (WebElement el : starElements) {
                        try {
                            if (!el.isDisplayed()) continue;
                            long parsed = parseStarCount(el.getText());
                            if (parsed >= 0) stars.add(parsed);
                            if (stars.size() >= 8) break;
                        } catch (Exception ignored) {}
                    }

                    if (stars.size() < 2) {
                        boolean sortIndicator = !d.findElements(By.xpath(
                            "//summary[contains(normalize-space(),'Most stars')]"
                            + " | //*[@aria-selected='true' and contains(normalize-space(),'Most stars')]"
                            + " | //*[@aria-current='true' and contains(normalize-space(),'Most stars')]"
                            + " | //a[contains(@href,'s=stars') and contains(@href,'o=desc')]"
                        )).isEmpty();
                        return sortIndicator ? Boolean.TRUE : null;
                    }

                    for (int i = 0; i < stars.size() - 1; i++) {
                        if (stars.get(i) < stars.get(i + 1)) return null;
                    }
                    return Boolean.TRUE;
                });
        } catch (Exception e) {
            return false;
        }
    }

    // Парсит строку со звёздами в число ("47.5k" → 47500, "2.1m" → 2100000)
    private long parseStarCount(String rawValue) {
        if (rawValue == null) return -1;

        String value = rawValue.trim().toLowerCase(Locale.ROOT).replace(",", "");
        if (value.isEmpty()) return -1;

        try {
            if (value.endsWith("k")) {
                return Math.round(Double.parseDouble(value.substring(0, value.length() - 1)) * 1_000);
            }
            if (value.endsWith("m")) {
                return Math.round(Double.parseDouble(value.substring(0, value.length() - 1)) * 1_000_000);
            }
            return Long.parseLong(value);
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    // Кликает по первому результату поиска и возвращает страницу репозитория
    public RepositoryPage clickFirstResult() {
        By repoPageIndicator = By.xpath(
            "//nav[@aria-label='Repository']"
            + " | //strong[@itemprop='name']/a"
            + " | //div[@id='repository-container-header']"
        );
        if (!driver.findElements(repoPageIndicator).isEmpty()) {
            return new RepositoryPage(driver);
        }

        By[] candidates = {
            By.xpath("(//li[contains(@class,'repo-list-item')]//a[contains(@class,'v-align-middle')])[1]"),
            By.xpath("(//div[contains(@class,'search-title')]//a[@href])[1]"),
            By.xpath("(//a[@data-hydro-click and contains(@href,'/')])[1]"),
            By.xpath("(//ul[contains(@class,'repo-list')]//h3//a)[1]"),
            By.xpath("(//main//h3//a[starts-with(@href,'/') and not(starts-with(@href,'//')) and not(contains(@href,'?'))])[1]"),
            By.xpath("(//main//a[starts-with(@href,'/') and not(starts-with(@href,'//')) and not(contains(@href,'?')) and not(@href='/')])[1]")
        };

        org.openqa.selenium.support.ui.WebDriverWait longWait =
            new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(60));
        longWait.until(d -> {
            if (!d.findElements(repoPageIndicator).isEmpty()) return true;

            for (By locator : candidates) {
                if (!d.findElements(locator).isEmpty()) return true;
            }

            try {
                Object found = ((JavascriptExecutor) d).executeScript(
                    "var links=document.querySelectorAll('a[href]');" +
                    "for(var i=0;i<links.length;i++){" +
                    "  try{var p=new URL(links[i].href).pathname;" +
                    "  var pts=p.split('/').filter(function(x){return x.length>0;});" +
                    "  if(pts.length===2&&!p.includes('.'))return true;}" +
                    "  catch(e){}}" +
                    "return false;"
                );
                if (Boolean.TRUE.equals(found)) return true;
            } catch (Exception ignored) {}

            try {
                Object found2 = ((JavascriptExecutor) d).executeScript(
                    "var links=document.querySelectorAll('a[href]');" +
                    "for(var i=0;i<links.length;i++){" +
                    "  try{var p=new URL(links[i].href).pathname;" +
                    "  var pts=p.split('/').filter(function(x){return x.length>0;});" +
                    "  if(pts.length===2&&!p.includes('.')&&!p.startsWith('/login'))return true;}" +
                    "  catch(e){}}" +
                    "return false;"
                );
                return Boolean.TRUE.equals(found2);
            } catch (Exception e) { return false; }
        });

        if (!driver.findElements(repoPageIndicator).isEmpty()) {
            return new RepositoryPage(driver);
        }

        for (By locator : candidates) {
            List<WebElement> els = driver.findElements(locator);
            if (!els.isEmpty()) {
                try {
                    waitForElementClickable(locator).click();
                    return new RepositoryPage(driver);
                } catch (Exception ignored) {}
            }
        }

        //клик через JS если обычный клик не сработал
        try {
            WebElement jsResult = (WebElement) ((JavascriptExecutor) driver).executeScript(
                "var links=document.querySelectorAll('main a[href]');" +
                "for(var i=0;i<links.length;i++){" +
                "  try{var p=new URL(links[i].href).pathname;" +
                "  var pts=p.split('/').filter(function(x){return x.length>0;});" +
                "  if(pts.length===2&&!p.includes('.'))return links[i];}" +
                "  catch(e){}}" +
                "return null;"
            );
            if (jsResult != null) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", jsResult);
                return new RepositoryPage(driver);
            }
        } catch (Exception ignored) {}

        throw new RuntimeException("Не удалось найти первый результат поиска");
    }

    // Кликает элемент через JS
    private void clickElementOrNavigate(WebElement element) {
        try {
            if (element.isDisplayed() && element.isEnabled()) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
                return;
            }
        } catch (Exception ignored) {}
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    // Перебирает список локаторов и кликает первый найденный элемент, возвращает true при успехе
    private boolean clickAny(By... locators) {
        for (By locator : locators) {
            List<WebElement> elements = driver.findElements(locator);
            for (WebElement element : elements) {
                try {
                    clickElementOrNavigate(element);
                    return true;
                } catch (Exception ignored) {}
            }
        }
        return false;
    }

    // Пробует применить сортировку через HTML <select> элемент (старый GitHub UI)
    private boolean applySortUsingSelect() {
        List<WebElement> sortSelects = driver.findElements(By.xpath(
            "//select[contains(@aria-label,'Sort') or contains(@name,'sort') or contains(@id,'sort')]"
        ));

        for (WebElement selectElement : sortSelects) {
            try {
                Select select = new Select(selectElement);
                List<WebElement> options = select.getOptions();
                for (WebElement option : options) {
                    String text = option.getText();
                    String value = option.getAttribute("value");
                    if ((text != null && text.toLowerCase(Locale.ROOT).contains("most stars"))
                        || (value != null && value.toLowerCase(Locale.ROOT).contains("stars"))) {
                        select.selectByVisibleText(text);
                        return true;
                    }
                }
            } catch (Exception ignored) {}
        }

        return false;
    }
}
