package PageObjects;

import java.time.Duration;
import java.util.ArrayList;
import java.util.concurrent.TimeoutException;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

public class BrandPage {
	WebDriver driver;
    WebDriverWait wait;
    
    
    public BrandPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this); 
    }
	public void scrollToBottom() throws InterruptedException {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight)");
        Thread.sleep(1500);
    }

	public void scrollToTop() {
		((JavascriptExecutor) driver).executeScript("window.scrollTo(0, 0);");
	}
	
	public void hoverAndClickLinkedInIcon() throws InterruptedException {
	    scrollToBottom();

	    try {
	        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

	        // Step 1: Hover on the main LinkedIn icon
	        WebElement icon = wait.until(ExpectedConditions.visibilityOfElementLocated(
	            By.cssSelector("a.social-icon[aria-label='Linkedin']")));

	        Actions actions = new Actions(driver);
	        actions.moveToElement(icon).perform();
	        System.out.println("🖱️ Hovered on LinkedIn icon");

	        // Step 2: Wait for the real link that appears on hover
	        WebElement nestedLink = wait.until(ExpectedConditions.elementToBeClickable(
	            By.xpath("//a[contains(@href,'linkedin.com') and contains(text(),'Nestlé Corporate')]")));

	        // Step 3: Save main window handle
	        String originalWindow = driver.getWindowHandle();

	        // Step 4: Click the nested link (opens in new tab)
	        nestedLink.click();
	        System.out.println("🔗 Clicked on 'Nestlé Corporate' link");

	        // Step 5: Wait for new window and switch
	        wait.until(driver -> driver.getWindowHandles().size() > 1);

	        for (String windowHandle : driver.getWindowHandles()) {
	            if (!windowHandle.equals(originalWindow)) {
	                driver.switchTo().window(windowHandle);
	                break;
	            }
	        }

	        System.out.println("🌐 Switched to new tab: " + driver.getTitle());

	        // Optional small validation
	        Assert.assertTrue(driver.getCurrentUrl().contains("linkedin.com"),
	            "❌ Not redirected to LinkedIn.");

	        // Step 6: Close new tab and return
	        driver.close();
	        driver.switchTo().window(originalWindow);
	        System.out.println("🔙 Switched back to original tab");

	    } catch (Exception e) {
	        System.err.println("❌ Hover and LinkedIn link click failed: " + e.getMessage());
	        Assert.fail("LinkedIn hover click and tab switch failed.");
	    }
	}
	
	public void hoverAndClickInstagramIcon() throws InterruptedException {
	    scrollToBottom();

	    try {
	        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

	        WebElement instagramIcon = wait.until(ExpectedConditions.visibilityOfElementLocated(
	            By.cssSelector("a.social-icon[aria-label='Instagram']")
	        ));

	        Actions actions = new Actions(driver);
	        actions.moveToElement(instagramIcon).perform();
	        System.out.println("🖱️ Hovered on Instagram icon");

	        // Step 2: Wait for the actual link to appear (revealed on hover)
	        WebElement instagramLink = wait.until(ExpectedConditions.visibilityOfElementLocated(
	            By.xpath("//a[contains(@href,'instagram.com') and contains(text(),'Nestlé Careers')]")
	        ));

	        wait.until(ExpectedConditions.elementToBeClickable(instagramLink));
	        Thread.sleep(1500); // Let hover animation settle
	        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", instagramLink);
	        System.out.println("🔗 Clicked Instagram 'Nestlé Careers' link");

	        ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
	        if (tabs.size() > 1) {
	            driver.switchTo().window(tabs.get(1)); // Go to new tab
	            System.out.println("🆕 Switched to new tab: " + driver.getTitle());
	            Thread.sleep(3000);

	            driver.close();
	            driver.switchTo().window(tabs.get(0)); 
	            System.out.println("↩️ Switched back to original tab.");
	        }

	    } catch (Exception e) {
	        System.err.println("❌ Hover and click on Instagram failed: " + e.getMessage());
	        Assert.fail("Failed to click Instagram Careers link.");
	    }
	}
	public void scrollToBrandSection() {
        try {
            WebElement section = driver.findElement(By.cssSelector("section[id*='brand-']"));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({behavior: 'smooth'});", section);
            System.out.println("📍 Scrolled to brand category section");
        } catch (Exception e) {
            System.err.println("❌ Unable to scroll to brand section: " + e.getMessage());
        }
    }

    public void clickBrandImpactTab() {
        WebElement brandImpactTab = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//a[@href='#brand-impact' and contains(.,'Brand impact')]")));
        brandImpactTab.click();
        System.out.println("🖱️ Clicked on 'Brand impact' tab");
    }

    public boolean isUpdatedHeadingVisible() {
        WebElement heading = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//h2[contains(text(),'We are Nestlé') and contains(.,'Good food, Good life')]")));
        return heading.isDisplayed();
    }

    public String getUpdatedHeadingText() {
        WebElement heading = driver.findElement(
            By.xpath("//h2[contains(text(),'We are Nestlé') and contains(.,'Good food, Good life')]"));
        return heading.getText().trim();
    }
    // vedio 
    public void scrollToVideoSection() {
        WebElement videoDiv = wait.until(ExpectedConditions.presenceOfElementLocated(
            By.cssSelector("div.video-embed-field-launch-modal")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({behavior:'smooth'});", videoDiv);
    }

    public void clickVideoTriggerDiv() {
        WebElement videoDiv = wait.until(ExpectedConditions.elementToBeClickable(
            By.cssSelector("div.video-embed-field-launch-modal")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", videoDiv);
        System.out.println("▶️ Triggered video modal via div");
    }

    public boolean isVideoIframeVisible() throws TimeoutException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("iframe[src*='youtube.com']")));
		return true;
    }

    public void closeVideoModal() {
        WebElement closeBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("cboxClose")));
        closeBtn.click();
        System.out.println("❌ Closed video modal");
    }
}