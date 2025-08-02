package PageObjects;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.*;
import java.time.Duration;
import java.util.List;

public class InvestorsPage {

	WebDriver driver;
    WebDriverWait wait;
    private JavascriptExecutor js;
    
    private By InvestorsMenu = By.xpath("//a[@role='button' and contains(text(), 'Investors')]");
    private By InvestorsPopupGoTo = By.xpath("//a[@href='/investors' and contains(., 'Go to')]");

    public InvestorsPage(WebDriver driver, String downloadDir) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.js = (JavascriptExecutor) driver;
    }

	public void clickInvestersMenuItem() {
		wait.until(ExpectedConditions.elementToBeClickable(InvestorsMenu)).click();
    }

    public boolean isInvestorsPopupVisible() {
        try {
            WebElement popupButton = wait.until(ExpectedConditions.visibilityOfElementLocated(InvestorsPopupGoTo));
            return popupButton.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void clickGoToInvestersInPopup() {
        wait.until(ExpectedConditions.elementToBeClickable(InvestorsPopupGoTo)).click();
    }

    public boolean isOnInvestorsPage() {
        return wait.until(ExpectedConditions.urlContains("/investors"));
    }
    
    public void clickPublicationsLink() {
        WebElement pubLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(@href, '/investors/publications/publications')]")));
        js.executeScript("arguments[0].scrollIntoView(true);", pubLink);
        js.executeScript("arguments[0].click();", pubLink);
    }

    public void click2024Tab() {
        WebElement tab2024 = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(text(), '2024')]")));
        js.executeScript("arguments[0].scrollIntoView(true);", tab2024);
        js.executeScript("arguments[0].click();", tab2024);
    }
 // InvestorsPage.java
    public void navigateToBarclaysEvent() throws InterruptedException {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Scroll and click "All events"
        WebElement allEventsButton = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//a[@href='/investors/events' and contains(text(),'All events')]")));
        js.executeScript("arguments[0].scrollIntoView(true);", allEventsButton);
        allEventsButton.click();

        // Wait and click next button
        WebElement nextButton = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//button[contains(@class,'btn-next') and @aria-disabled='false']")));
        js.executeScript("arguments[0].scrollIntoView(true);", nextButton);
        js.executeScript("arguments[0].click();", nextButton);

        // Wait and click 2024 radio button
        WebElement radio2024 = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//input[@type='radio' and contains(@id,'edit-year') and @value='3']")));
        js.executeScript("arguments[0].click();", radio2024);

        // Wait and click the Barclays event link
        WebElement barclaysLink = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//a[contains(@href,'barclays-global-consumer-staples-conference-2024')]")));
        js.executeScript("arguments[0].click();", barclaysLink);
    }

}
