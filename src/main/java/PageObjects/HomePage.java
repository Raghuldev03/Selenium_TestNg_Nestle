package PageObjects;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

public class HomePage {
	WebDriver driver;
    WebDriverWait wait;
    
    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this); 
    }


    By cookieBanner = By.id("onetrust-banner-sdk");
    By acceptCookies = By.id("onetrust-accept-btn-handler");
    By cookieSettings = By.id("onetrust-pc-btn-handler");
    private By darkModeToggle = By.cssSelector("label[aria-label='Toggle Dark Mode']");
    private By logo = By.cssSelector("a.logo");
    private By brandsMenu = By.xpath("//a[@role='button' and contains(text(), 'Brands')]");
    private By brandsPopupGoTo = By.xpath("//a[@href='/brands' and contains(., 'Go to')]");
    private By searchToggle = By.xpath("//button[contains(@class,'search-toggle') or contains(@aria-label,'Search')]");
    private By searchInput = By.cssSelector("input.ui-autocomplete-input");
    
    @FindBy(css = "button.slick-next")
    WebElement nextArrow;

    @FindBy(css = "button.slick-prev")
    WebElement prevArrow;
    
    private By moreNewsButton = By.xpath("//a[contains(text(),'More news') or contains(text(),'See all news')]");
    
    @FindBy(css = "section[data-testid='latest-news'] article")
    private List<WebElement> newsArticles;

    @FindBy(xpath = "//article//a[contains(text(),'Half-year results 2025')]")
    private WebElement articleLink;

    @FindBy(css = "a.logo")
    private WebElement logoLink;
    
    // cookies
    
    public boolean isCookieBannerVisible() {
        return driver.findElements(cookieBanner).size() > 0 &&
               driver.findElement(cookieBanner).isDisplayed();
    }
    public void acceptAllCookies() {
        if (isCookieBannerVisible()) {
            System.out.println("✅ Cookies Banner visible.");
            Assert.assertTrue(driver.findElement(cookieBanner).isDisplayed(), "❌ Cookie banner should be visible before clicking.");
            wait.until(ExpectedConditions.elementToBeClickable(acceptCookies)).click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(cookieBanner));
            boolean isBannerGone = driver.findElements(cookieBanner).isEmpty() ||
                                   !driver.findElement(cookieBanner).isDisplayed();
            Assert.assertTrue(isBannerGone, "❌ Cookie banner should be invisible after accepting.");
            
            System.out.println("✅ Cookie banner successfully dismissed.");
        } else {
            System.out.println("ℹ️ Cookie Banner not present, possibly already accepted.");
        }
    }
    // toggle
    public void toggleDarkMode() {
        driver.findElement(darkModeToggle).click();
    }

    public boolean isDarkModeEnabled() {
        String bgColor = getBodyBackgroundColor();
        return bgColor.equals("rgba(36, 37, 37, 1)") || bgColor.contains("36, 37, 37");
    }
    
    public boolean isLightModeEnabled() {
        String bg = getBodyBackgroundColor();
        return bg.contains("255, 255, 255") || bg.contains("248, 248, 248"); // adjust if needed
    }
    
    public String getBodyBackgroundColor() {
        WebElement body = driver.findElement(By.tagName("body"));
        return body.getCssValue("background-color");
    }
    //globalsite
    public void openGeoDropdown() {
        By geoDropdown = By.xpath("//*[@id='block-da-vinci-code-globallinksmenu']/div/div/span/a/span/span");
        WebElement dropdown = wait.until(ExpectedConditions.presenceOfElementLocated(geoDropdown));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dropdown);
    }

    public boolean isDropdownVisible() {
        try {
            By listContainer = By.id("mCSB_1_container");
            WebElement container = wait.until(ExpectedConditions.visibilityOfElementLocated(listContainer));
            return container.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    public void selectIranAndSwitchToNewTab() {
        By iranLink = By.xpath("//a[contains(@href, 'nestle.ir') and contains(text(),'Iran')]");
        WebElement iran = wait.until(ExpectedConditions.presenceOfElementLocated(iranLink));

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", iran);
        wait.until(ExpectedConditions.elementToBeClickable(iran));

        String originalWindow = driver.getWindowHandle();
        int initialTabCount = driver.getWindowHandles().size();

        iran.click();

        // Wait for the new tab to open
        wait.until(driver -> driver.getWindowHandles().size() > initialTabCount);

        // Switch to new tab
        for (String handle : driver.getWindowHandles()) {
            if (!handle.equals(originalWindow)) {
                driver.switchTo().window(handle);
                break;
            }
        }

        // Close the previous (original) tab
        driver.switchTo().window(originalWindow);
        driver.close(); // Closes the original tab

        // Switch back to the Iran tab (now only one should be open)
        for (String handle : driver.getWindowHandles()) {
            driver.switchTo().window(handle);
            break; // Only one tab should remain
        }

        // Final validation
        wait.until(ExpectedConditions.urlContains("nestle.ir"));
    }


    public boolean isIranPageLoadedCorrectly() {
        String currentUrl = driver.getCurrentUrl();
        String currentTitle = driver.getTitle();

        boolean urlCorrect = currentUrl.startsWith("https://www.nestle.ir") || currentUrl.startsWith("http://www.nestle.ir");
        boolean isPersian = currentTitle.matches(".*[\\u0600-\\u06FF]+.*");

        return urlCorrect && isPersian;
    }

    public boolean isOriginalTabUnchanged(String originalWindowHandle) {
        try {
            driver.switchTo().window(originalWindowHandle);
            String originalTitle = driver.getTitle();
            return originalTitle.toLowerCase().contains("nestl"); // Handles "Nestlé" or similar
        } catch (Exception e) {
            return false;
        }
    }
    
    public void clickLogo() {
        WebElement logoElement = wait.until(ExpectedConditions.elementToBeClickable(logo));
        logoElement.click();
    }
 // Click the 'Brands' menu item
    public void clickBrandsMenuItem() {
        wait.until(ExpectedConditions.elementToBeClickable(brandsMenu)).click();
    }

    public boolean isBrandsPopupVisible() {
        try {
            WebElement popupButton = wait.until(ExpectedConditions.visibilityOfElementLocated(brandsPopupGoTo));
            return popupButton.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void clickGoToBrandsInPopup() {
        wait.until(ExpectedConditions.elementToBeClickable(brandsPopupGoTo)).click();
    }

    public boolean isOnBrandsPage() {
        return wait.until(ExpectedConditions.urlContains("/brands"));
    }
    
    
    // search
    public void openSearch() {
        try {
            WebElement toggle = wait.until(ExpectedConditions.elementToBeClickable(searchToggle));
            toggle.click();
        } catch (TimeoutException | ElementClickInterceptedException e) {
            System.out.println("⚠️ Search icon not clickable, using JS click...");
            try {
                WebElement toggle = driver.findElement(searchToggle);
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", toggle);
            } catch (Exception ex) {
                throw new TimeoutException("❌ Failed to click search toggle.");
            }
        }
    }

    public void enterSearchKeyword(String keyword) {
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(searchInput));
        input.clear();
        input.sendKeys(keyword);
    }

    public void submitSearch() {
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(searchInput));
        input.sendKeys(Keys.ENTER);
    }
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
    public void navigateBack() {
        driver.navigate().back();
    }

 //Carsouls
    public void clickNextArrow() {
        dismissFloatingElements();
        scrollToView(nextArrow);
        wait.until(ExpectedConditions.elementToBeClickable(nextArrow)).click();
    }

    public void clickPrevArrow() {
        dismissFloatingElements();
        scrollToView(prevArrow);
        wait.until(ExpectedConditions.elementToBeClickable(prevArrow)).click();
    }

    public int getActiveSlideTrueIndex() {
        List<WebElement> slides = driver.findElements(By.cssSelector(".slick-slide"));
        int totalDots = getTotalDots();

        for (WebElement slide : slides) {
            String classes = slide.getAttribute("class");
            String hidden = slide.getAttribute("aria-hidden");

            if (classes.contains("slick-active") && "false".equals(hidden)) {
                String indexAttr = slide.getAttribute("data-slick-index");
                try {
                    return Integer.parseInt(indexAttr) % totalDots;
                } catch (NumberFormatException e) {
                    System.out.println("⚠️ Invalid slick index format: " + indexAttr);
                }
            }
        }
        return -1;
    }


    public int getTotalDots() {
        return driver.findElements(By.cssSelector(".slick-dots li")).size();
    }

    private void dismissFloatingElements() {
        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
            WebElement floatingFront = driver.findElement(By.cssSelector(".ot-floating-button__front"));
            js.executeScript("arguments[0].style.display='none';", floatingFront);
        } catch (NoSuchElementException ignored) {}

        try {
            WebElement floatingOpen = driver.findElement(By.cssSelector(".ot-floating-button__open"));
            js.executeScript("arguments[0].style.display='none';", floatingOpen);
        } catch (NoSuchElementException ignored) {}
    }

    private void scrollToView(WebElement element) {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        } catch (Exception e) {
            System.out.println("⚠️ Scroll failed: " + e.getMessage());
        }
    }
    public void clickFindOutMore(int cardIndex) {
        dismissFloatingElements();

        By buttonSelector = By.cssSelector(".card-item__more"); // Corrected from .cta-link or <a>
        List<WebElement> findOutMoreButtons = driver.findElements(buttonSelector);
        System.out.println("🔍 Total 'Find out more' buttons found: " + findOutMoreButtons.size());

        if (findOutMoreButtons.size() <= cardIndex) {
            throw new IllegalArgumentException("❌ 'Find out more' button not found at index " + cardIndex);
        }

        WebElement button = findOutMoreButtons.get(cardIndex);
        scrollToView(button);

        try {
            wait.until(ExpectedConditions.elementToBeClickable(button)).click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
        }

        wait.until(ExpectedConditions.urlContains("sustainability"));
    }
    public WebElement getHomepageCard(int index) {
        String xpath = "(//div[contains(@class,'card__content')])[" + (index + 1) + "]";
        By cardLocator = By.xpath(xpath);
        wait.until(ExpectedConditions.visibilityOfElementLocated(cardLocator));
        return driver.findElement(cardLocator);
    }
    public void waitForHomepageCardsToLoad() {
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.cssSelector(".card__content")));
    }
    //MoreNews


    public boolean isMoreNewsButtonVisible() {
        try {
            WebElement button = wait.until(ExpectedConditions.visibilityOfElementLocated(moreNewsButton));
            scrollToView(button);
            return button.isDisplayed();
        } catch (TimeoutException | NoSuchElementException e) {
            System.out.println("❌ 'More news' button not found or not visible: " + e.getMessage());
            return false;
        }
    }
    public void scrollToLatestNewsSection() {
        try {
            WebElement section = driver.findElement(By.cssSelector("section.latest-news, section.media"));
            scrollToView(section);
        } catch (NoSuchElementException e) {
            System.out.println("⚠️ Latest news section not found: " + e.getMessage());
        }
    }

    public void clickMoreNews() {
        wait.until(ExpectedConditions.elementToBeClickable(moreNewsButton)).click();
    }

    public int getNewsArticleCount() {
        wait.until(ExpectedConditions.visibilityOfAllElements(newsArticles));
        return newsArticles.size();
    }

    public void clickArticle() {
        wait.until(ExpectedConditions.elementToBeClickable(articleLink)).click();
    }
}

