package PageObjects;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class MediaPage {
	WebDriver driver;
    WebDriverWait wait;

    private By MediaMenu = By.xpath("//a[@role='button' and contains(text(), 'Media')]");
    private By mediaPopupGoTo = By.xpath("//a[@href='/media' and contains(., 'Go to')]");
    
    public MediaPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
       
    }

    public void clickmediaMenuItem() {
        wait.until(ExpectedConditions.elementToBeClickable(MediaMenu)).click();
    }

    public void clickGoTomediaInPopup() {
        wait.until(ExpectedConditions.elementToBeClickable(mediaPopupGoTo)).click();
    }
    
    public void clickLoadMore() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            WebElement loadMoreButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[@rel='next' and span[text()='Load more']]")));

            js.executeScript("arguments[0].scrollIntoView(true);", loadMoreButton);
            Thread.sleep(1000); // tiny pause before click
            js.executeScript("arguments[0].click();", loadMoreButton);

            System.out.println("🟢 Clicked on 'Load more' button. Waiting for content to load...");
            Thread.sleep(3000); // wait 3 seconds after clicking
        } catch (Exception e) {
            System.out.println("❌ 'Load more' button not found or not clickable.");
            e.printStackTrace();
        }
    }

    public void openAskNestleAndSearchFAQ() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            JavascriptExecutor js = (JavascriptExecutor) driver;

            // Scroll & click Ask Nestlé link
            WebElement askNestleLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[@href='/ask-nestle' and contains(@class, 'related-quick-link')]")));
            js.executeScript("arguments[0].scrollIntoView(true);", askNestleLink);
            askNestleLink.click();

            System.out.println("🟢 Clicked 'Ask Nestlé (FAQs)' link. Waiting for navigation...");
            Thread.sleep(5000); // Wait for page navigation

            // Verify URL contains 'ask-nestle'
            String currentUrl = driver.getCurrentUrl();
            if (!currentUrl.contains("ask-nestle")) {
                throw new IllegalStateException("URL doesn't contain 'ask-nestle': " + currentUrl);
            }

            // Enter text into input field
            WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
            	    By.xpath("/html/body/div[4]/div[1]/div/div[3]/main/div[2]/div/div/div/div/div/div[2]/div/div/div[2]/div/div[2]/div[1]/div[1]/form/div/div[1]/input")));

            searchInput.sendKeys("water");

            // Click 'Quick Search' button
            WebElement quickSearchBtn = driver.findElement(
                By.cssSelector("button[data-drupal-selector='edit-submit-faq-search']"));
            quickSearchBtn.click();

            System.out.println("✅ Typed 'water' and clicked 'Quick Search'. Waiting for results...");
            Thread.sleep(5000); // Wait for results to load

        } catch (Exception e) {
            System.out.println("❌ Failed to complete Ask Nestlé flow.");
            e.printStackTrace();
            throw new RuntimeException("Ask Nestlé flow failed", e);
        }
    }

}
