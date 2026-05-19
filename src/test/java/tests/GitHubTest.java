package tests;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.LoginPage;
import pages.RepositoryPage;
import pages.SearchResultsPage;

// Тестовый класс. Наследует BaseTest — получает driver, setUp и tearDown
public class GitHubTest extends BaseTest {

    // Проверяет, что поиск репозиториев возвращает результаты
    // Тоже, как говорили на паре, searchQuery передаётся параметром из testng.xml и не захардкожен
    @Test(priority = 1, description = "Проверка функции поиска репозиториев")
    @Parameters({"searchQuery"})
    public void testSearchRepository(@Optional("selenium") String searchQuery) {
        HomePage home = new HomePage(driver);
        home.open();
        SearchResultsPage results = home.searchForRepository(searchQuery);
        Assert.assertTrue(results.areResultsDisplayed(), "Результаты поиска не отображены.");
    }

    // Проверяет переход в репозиторий из списка результатов
    @Test(priority = 1, description = "Переход в репозиторий из списка результатов")
    public void testOpenRepoFromSearch() {
        HomePage home = new HomePage(driver);
        home.open();
        SearchResultsPage results = home.searchForRepository("SeleniumHQ/selenium");
        RepositoryPage repoDetails = results.clickFirstResult();
        String repoName = repoDetails.getRepositoryName();
        Assert.assertNotNull(repoName, "Имя репозитория должно быть указано на странице.");
    }

    // Проверяет, что неверные данные при входе дают сообщение об ошибке
    @Test(priority = 1, description = "Неудачная попытка входа с неверными данными")
    public void testFailedLogin() {
        HomePage home = new HomePage(driver);
        home.open();
        LoginPage login = home.clickSignIn();
        login.loginAs("wrongUserRandom31415", "wrongPassword834");
        String errorMessage = login.getErrorMessage();
        Assert.assertTrue(errorMessage.contains("Incorrect username or password."),
            "Сообщение об ошибке не совпадает или отсутствует.");
    }

    // Проверяет, что несуществующий запрос возвращает пустую страницу результатов
    @Test(priority = 1, description = "Поиск с несуществующим запросом возвращает пустой результат")
    public void testEmptySearchResults() {
        HomePage home = new HomePage(driver);
        home.open();
        SearchResultsPage results = home.searchForRepository("asdfghjkl1234560000_doesnotexist");
        Assert.assertTrue(results.isEmptyStateDisplayed(), "Сообщение о пустом результате поиска не найдено.");
    }

    // Проверяет переход на страницу сброса пароля по ссылке "Forgot password"
    @Test(priority = 1, description = "Переход на страницу сброса пароля (Forgot password)")
    public void testForgotPasswordLink() {
        HomePage home = new HomePage(driver);
        home.open();
        LoginPage login = home.clickSignIn();
        pages.PasswordResetPage resetPage = login.clickForgotPassword();
        Assert.assertTrue(resetPage.isResetPageLoaded(), "Страница сброса пароля не открылась.");
    }

    // Проверяет переход на страницу тарифов Pricing
    @Test(priority = 1, description = "Переход на страницу с тарифами (Pricing)")
    public void testNavigateToPricing() {
        HomePage home = new HomePage(driver);
        home.open();
        pages.PricingPage pricing = home.clickPricing();
        Assert.assertTrue(pricing.isPricingPageLoaded(), "Страница Pricing не открылась.");
    }

    // Проверяет переход на страницу About
    @Test(priority = 1, description = "Отображение страницы About Github")
    public void testNavigateToAboutPage() {
        HomePage home = new HomePage(driver);
        home.open();
        pages.AboutPage aboutPage = home.clickAbout();
        Assert.assertTrue(aboutPage.isAboutPageLoaded(), "Страница About не открылась.");
    }

    // Проверяет переход на страницу Enterprise
    @Test(priority = 1, description = "Отображение страницы Enterprise")
    public void testNavigateToEnterprisePage() {
        HomePage home = new HomePage(driver);
        home.open();
        pages.EnterprisePage enterprisePage = home.clickEnterprise();
        Assert.assertTrue(enterprisePage.isEnterprisePageLoaded(), "Страница Enterprise не открылась.");
    }

    // Проверяет переход на страницу регистрации Sign up
    @Test(priority = 1, description = "Переход на страницу регистрации (Sign up)")
    public void testNavigateToSignUp() {
        HomePage home = new HomePage(driver);
        home.open();
        pages.SignUpPage signUp = home.clickSignUp();
        Assert.assertTrue(signUp.isSignUpPageLoaded(), "Страница регистрации не открылась.");
    }

    // Проверяет фильтрацию результатов по языку программирования
    // Еще раз повторю, что фильтр применяется через клик в UI, не через URL
    // Ну и searchQuery и language передаются параметрами без хардкода
    @Test(priority = 1, description = "Фильтр по языку")
    @Parameters({"searchQuery", "language"})
    public void testFilterByLanguage(@Optional("selenium") String searchQuery, @Optional("Java") String language) {
        HomePage home = new HomePage(driver);
        home.open();
        SearchResultsPage results = home.searchWithLanguageFilter(searchQuery, language);
        Assert.assertTrue(results.areResultsDisplayed(), "Результаты поиска с фильтром по языку не отображены.");
        Assert.assertTrue(results.isLanguageFilterApplied(language),
            "Фильтр по языку " + language + " не применился или результаты не соответствуют.");
    }

    // Проверяет сортировку результатов по количеству звёзд по убыванию
    // аналогично фильтрк по языку, тут все через клик и передается параметр searchQuery без хардкода
    @Test(priority = 1, description = "Сортировка по звездам")
    @Parameters({"searchQuery"})
    public void testSortByStars(@Optional("selenium") String searchQuery) {
        HomePage home = new HomePage(driver);
        home.open();
        SearchResultsPage results = home.searchWithSortByStars(searchQuery);
        Assert.assertTrue(results.areResultsDisplayed(), "Результаты поиска с сортировкой по звездам не отображены.");
        Assert.assertTrue(results.isSortedByStarsDescending(),
            "Сортировка по звездам (по убыванию) не применена или порядок результатов некорректен.");
    }

    // Проверяет, что вкладка Issues в репозитории открывается
    @Test(priority = 1, description = "Переход на вкладку Issues в репозитории")
    public void testRepositoryIssuesTab() {
        HomePage home = new HomePage(driver);
        home.open();
        SearchResultsPage results = home.searchForRepository("SeleniumHQ/selenium");
        RepositoryPage repo = results.clickFirstResult();
        repo.clickIssuesTab();
        Assert.assertTrue(repo.isIssuesTabLoaded(), "Вкладка Issues не открылась.");
    }

    // Проверяет, что вкладка Pull Requests в репозитории открывается
    @Test(priority = 1, description = "Проверка вкладки Pull Requests")
    public void testRepositoryPullRequestsTab() {
        HomePage home = new HomePage(driver);
        home.open();
        SearchResultsPage results = home.searchForRepository("SeleniumHQ/selenium");
        RepositoryPage repo = results.clickFirstResult();
        repo.clickPullRequestsTab();
        Assert.assertTrue(repo.isPullRequestsTabLoaded(), "Вкладка Pull Requests не открылась.");
    }

    // Ищет репозиторий torvalds/linux и проверяет наличие ссылок Open/Closed на вкладке PR
    @Test(priority = 1, description = "Поиск Linux и проверка Open/Closed")
    public void testLinuxRepoOpenClosed() {
        HomePage home = new HomePage(driver);
        home.open();
        SearchResultsPage results = home.searchForRepository("torvalds/linux");
        RepositoryPage repo = results.clickFirstResult();
        repo.clickPullRequestsTab();
        Assert.assertTrue(repo.hasOpenAndClosedLinks(), "Статусы Open/Closed не найдены");
    }

    // Читает логин GitHub из JVM-свойства (-DGITHUB_USER) или переменной окружения
    private String getUsername() {
        String user = System.getProperty("GITHUB_USER");
        if (user == null || user.isEmpty()) {
            user = System.getenv("GITHUB_USER");
        }
        return user;
    }

    // Читает пароль GitHub из JVM-свойства (-DGITHUB_PASS) или переменной окружения
    private String getPassword() {
        String pass = System.getProperty("GITHUB_PASS");
        if (pass == null || pass.isEmpty()) {
            pass = System.getenv("GITHUB_PASS");
        }
        return pass;
    }

    // E2E тест авторизации: логин + ожидание ручного ввода 2FA кода
    // Этот тест авторизации поэтому выполнятся с priority = 2
    @Test(priority = 2, description = "E2E успешная авторизация")
    public void testSuccessfulLoginE2E() {
        String user = getUsername();
        String pass = getPassword();

        if (user != null && pass != null) {
            HomePage home = new HomePage(driver);
            home.open();
            LoginPage login = home.clickSignIn();
            login.loginAs(user, pass);

            System.out.println(">>> ОЖИДАНИЕ ручного ввода 2FA (60 секунд)... Введите код в открывшемся браузере!");

            new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(60))
                .until(d -> {
                    boolean hasLoginForm = !d.findElements(By.xpath("//input[@name='login']")).isEmpty();
                    boolean hasTotpForm  = !d.findElements(By.xpath("//input[@name='app_totp'] | //input[@id='app_totp']")).isEmpty();
                    return !hasLoginForm && !hasTotpForm;
                });

            System.out.println(">>> АВТОРИЗАЦИЯ УСПЕШНА, ДАЛЬШЕ ТЕСТЫ ПОЙДУТ В ЗАЛОГИНЕННОМ АККАУНТЕ!");

            Assert.assertTrue(driver.findElements(By.xpath("//input[@name='login']")).isEmpty(),
                "Авторизация не удалась");
        } else {
            Assert.fail("ОШИБКА: Учетные данные (GITHUB_USER и GITHUB_PASS) не предоставлены! Тест должен выполняться с авторизацией.");
        }
    }

    // Ставит звёздочку на репозиторий SeleniumHQ/selenium (требует залогиненности)
    // Выполняется после priority=2 (авторизация уже пройдена)
    @Test(priority = 3, description = "Добавление в избранное (Star)")
    public void testStarRepository() {
        String user = getUsername();
        if (user != null) {
            HomePage home = new HomePage(driver);
            home.open();
            SearchResultsPage results = home.searchForRepository("SeleniumHQ/selenium");
            RepositoryPage repo = results.clickFirstResult();

            if (repo.isStarred()) {
                repo.clickUnstar();
                try { Thread.sleep(2000); } catch(Exception ignored) {}
            }

            repo.clickStar();
            Assert.assertTrue(repo.isStarred(), "Репозиторий не был добавлен в избранное");
        } else {
            Assert.fail("ОШИБКА: Учетные данные (GITHUB_USER и GITHUB_PASS) не предоставлены! Тест должен выполняться с авторизацией.");
        }
    }
}
