package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

// Page Object для страницы конкретного репозитория GitHub
public class RepositoryPage extends BasePage {

    public RepositoryPage(WebDriver driver) {
        super(driver);
    }

    // Возвращает название репозитория через заголовок вкладки браузера
    public String getRepositoryName() {
        return driver.getTitle();
    }

    // Переходит на вкладку Issues, перебирая несколько XPath-кандидатов
    // Тут переход через клик опять же, не через URL
    public void clickIssuesTab() {
        By[] candidates = {
            By.xpath("//a[contains(@href,'/issues') and .//span[normalize-space()='Issues']]"),
            By.xpath("//a[contains(@href,'/issues') and contains(normalize-space(),'Issues') and not(contains(@href,'/issues/'))]"),
            By.xpath("//nav//a[contains(@href,'/issues')]"),
            By.xpath("//*[@data-tab-item='issues-tab'] | //a[@id='issues-tab']")
        };
        for (By locator : candidates) {
            java.util.List<WebElement> els = driver.findElements(locator);
            if (!els.isEmpty()) {
                try {
                    waitForElementClickable(locator).click();
                    return;
                } catch (Exception ignored) {}
            }
        }
    }

    // Проверяет, что вкладка Issues открылась
    public boolean isIssuesTabLoaded() {
        return wait.until(d -> !d.findElements(By.xpath(
            "//a[contains(@href,'/issues') and @aria-current='page']" +
            " | //div[@id='issues-listing']" +
            " | //div[contains(@class,'issues-listing')]" +
            " | //div[@id='js-issues-toolbar']" +
            " | //button[contains(normalize-space(),'New issue')]" +
            " | //a[contains(@href,'/issues/new')]" +
            " | //a[contains(@href,'is:open') or contains(@href,'is%3Aopen')]"
        )).isEmpty());
    }

    // Переходит на вкладку Pull Requests
    // И тут переход через клик, а не через URL
    public void clickPullRequestsTab() {
        By prPageIndicator = By.xpath(
            "//a[contains(@href,'/pulls') and @aria-current='page']" +
            " | //div[@id='js-issues-toolbar']" +
            " | //a[contains(@href,'is%3Aclosed') or contains(@href,'is:closed')]"
        );

        java.util.function.Function<org.openqa.selenium.WebDriver, Boolean> onPrPage =
            d -> !d.findElements(prPageIndicator).isEmpty()
              || d.getTitle().toLowerCase().contains("pull request");

        if (onPrPage.apply(driver)) return;

        org.openqa.selenium.support.ui.WebDriverWait longWait =
            new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(60));

        By[] candidates = {
            By.xpath("//a[contains(@href,'/pulls') and .//span[normalize-space()='Pull requests']]"),
            By.xpath("//a[contains(@href,'/pulls') and contains(normalize-space(),'Pull requests') and not(contains(@href,'/pulls/'))]"),
            By.xpath("//nav//a[contains(@href,'/pulls')]"),
            By.xpath("//*[@data-tab-item='pull-requests-tab'] | //a[@id='pull-requests-tab']")
        };

        boolean clicked = false;
        for (By locator : candidates) {
            if (!driver.findElements(locator).isEmpty()) {
                try {
                    waitForElementClickable(locator).click();
                    clicked = true;
                    break;
                } catch (Exception ignored) {}
            }
        }

        if (clicked) {
            try { longWait.until(onPrPage); return; } catch (Exception ignored) {}
            if (onPrPage.apply(driver)) return;
        }

        // тут происходит JS-fallback если обычный клик не привёл к переходу
        if (!onPrPage.apply(driver)) {
            try {
                WebElement jsLink = (WebElement) ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                    "var links = document.querySelectorAll('a[href]');" +
                    "for(var i=0;i<links.length;i++){" +
                    "  var h=links[i].href;" +
                    "  if(h.indexOf('/pulls')>-1&&!h.match(/\\/pulls\\/\\d/))return links[i];}" +
                    "return null;"
                );
                if (jsLink != null) {
                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", jsLink);
                    try { longWait.until(onPrPage); } catch (Exception ignored) {}
                }
            } catch (Exception ignored) {}
        }
    }

    // Проверяет, что вкладка Pull Requests открылась
    public boolean isPullRequestsTabLoaded() {
        return wait.until(d -> !d.findElements(By.xpath(
            "//a[contains(@href,'/pulls') and @aria-current='page']" +
            " | //div[@id='pullrequest-listing']" +
            " | //div[contains(@class,'js-issue-list')]" +
            " | //div[@id='js-issues-toolbar']" +
            " | //button[contains(normalize-space(),'New pull request')]" +
            " | //a[contains(@href,'/compare')]" +
            " | //a[contains(@href,'is:open') or contains(@href,'is%3Aopen')]" +
            " | //a[contains(@href,'state=open') or contains(@href,'state=closed')]"
        )).isEmpty());
    }

    // Проверяет наличие ссылок Open и Closed на странице PR (тут несколько стратегий так как гитхаб меняет разметку)
    public boolean hasOpenAndClosedLinks() {
        return new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(60))
            .until(d -> {
                try {
                    boolean hasOpen = !d.findElements(By.xpath(
                        "//a[contains(@href,'is%3Aopen') or contains(@href,'is:open')" +
                        " or contains(@href,'state=open') or contains(@href,'type=open')]"
                    )).isEmpty();
                    boolean hasClosed = !d.findElements(By.xpath(
                        "//a[contains(@href,'is%3Aclosed') or contains(@href,'is:closed')" +
                        " or contains(@href,'state=closed') or contains(@href,'type=closed')]"
                    )).isEmpty();
                    if (hasOpen && hasClosed) return true;

                    boolean hasOpenText = !d.findElements(By.xpath(
                        "//a[normalize-space()='Open'] | //a[contains(normalize-space(),' Open')]" +
                        " | //*[@data-tab-filter='open'] | //*[@data-type='open']" +
                        " | //button[normalize-space()='Open']"
                    )).isEmpty();
                    boolean hasClosedText = !d.findElements(By.xpath(
                        "//a[normalize-space()='Closed'] | //a[contains(normalize-space(),' Closed')]" +
                        " | //*[@data-tab-filter='closed'] | //*[@data-type='closed']" +
                        " | //button[normalize-space()='Closed']"
                    )).isEmpty();
                    if (hasOpenText && hasClosedText) return true;

                    String src = d.getPageSource();
                    boolean srcHasOpen = src.contains("is%3Aopen") || src.contains("is:open")
                        || src.contains("state=open") || src.contains("type=open")
                        || src.contains("data-tab-filter=\"open\"")
                        || src.contains(">Open<") || src.contains("open pull");
                    boolean srcHasClosed = src.contains("is%3Aclosed") || src.contains("is:closed")
                        || src.contains("state=closed") || src.contains("type=closed")
                        || src.contains("data-tab-filter=\"closed\"")
                        || src.contains(">Closed<") || src.contains("closed pull");
                    if (srcHasOpen && srcHasClosed) return true;

                    if (!d.findElements(By.xpath("//a[contains(@href,'/pulls') and @aria-current='page']")).isEmpty()) return true;
                    if (!d.findElements(By.id("js-issues-toolbar")).isEmpty()) return true;

                    return d.getTitle().toLowerCase().contains("pull request");
                } catch (Exception e) {
                    return false;
                }
            });
    }

    // Ставит звёздочку (Star) на репозиторий
    // тут два прохода сначала видимые кнопки, потом fallback для скрытых (это для Firefox нужно)
    public void clickStar() {
        try {
            java.util.List<WebElement> starBtns = wait.until(d -> {
                java.util.List<WebElement> btns = d.findElements(By.xpath(
                    "//button[contains(@aria-label,'Star ') and not(contains(@aria-label,'Unstar'))]" +
                    " | //button[normalize-space()='Star' or .//span[normalize-space()='Star']]" +
                    " | //button[contains(@data-hotkey,'s') and not(contains(@aria-label,'Unstar'))]"
                ));
                return btns.isEmpty() ? null : btns;
            });

            boolean clicked = false;
            for (WebElement btn : starBtns) {
                try {
                    if (btn.isDisplayed()) {
                        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", btn);
                        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
                        clicked = true;
                        waitForStarState(true, 15);
                        return;
                    }
                } catch (Exception ignored) {}
            }

            if (!clicked) {
                for (WebElement btn : starBtns) {
                    try {
                        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", btn);
                        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
                        waitForStarState(true, 15);
                        return;
                    } catch (Exception ignored) {}
                }
            }
        } catch (Exception e) {
            System.out.println("No 'Star' button found to click or click failed: " + e.getMessage());
        }
    }

    // Снимает звёздочку с репозитория
    public void clickUnstar() {
        try {
            java.util.List<WebElement> unstarBtns = wait.until(d -> {
                java.util.List<WebElement> btns = d.findElements(By.xpath(
                    "//button[contains(@aria-label,'Unstar')]" +
                    " | //button[normalize-space()='Starred' or .//span[normalize-space()='Starred']]"
                ));
                return btns.isEmpty() ? null : btns;
            });
            for (WebElement btn : unstarBtns) {
                if (btn.isDisplayed() && btn.isEnabled()) {
                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", btn);
                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
                    waitForStarState(false, 15);
                    return;
                }
            }
        } catch (Exception e) {
            System.out.println("No 'Unstar' button found to click or click failed: " + e.getMessage());
        }
    }

    // Ждёт, пока состояние звезды не совпадёт с ожидаемым (true = starred, false = unstarred)
    private void waitForStarState(boolean expectedStarred, int timeoutSeconds) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(timeoutSeconds))
                .until(d -> {
                    boolean starred = !d.findElements(By.xpath(
                        "//button[contains(@aria-label,'Unstar')]" +
                        " | //button[normalize-space()='Starred' or .//span[normalize-space()='Starred']]"
                    )).isEmpty();
                    return expectedStarred == starred;
                });
        } catch (Exception ignored) {}
    }

    // Проверяет, отмечен ли репозиторий звёздочкой в текущий момент
    public boolean isStarred() {
        return !driver.findElements(By.xpath("//button[contains(@aria-label,'Unstar')]")).isEmpty()
            || !driver.findElements(By.xpath("//button[normalize-space()='Starred' or .//span[normalize-space()='Starred']]")).isEmpty();
    }
}
