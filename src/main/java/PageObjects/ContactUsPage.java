package PageObjects;

import java.time.Duration;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

public class ContactUsPage {
    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;

    public ContactUsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.js = (JavascriptExecutor) driver;
    }

    public void navigateToContactUs() {
        WebElement contactLink = wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Contact us")));
        js.executeScript("arguments[0].scrollIntoView(true);", contactLink);
        js.executeScript("arguments[0].click();", contactLink);
    }

    public void fillContactForm(String edit_your_message,String edit_country,String edit_your_first_name,String edit_your_last_name,String edit_email,String edit_country_code,String edit_contact_number) {
        wait.until(ExpectedConditions.urlContains("contactus"));

        new Select(wait.until(ExpectedConditions.elementToBeClickable(By.id("edit-question-about")))).selectByIndex(1);
        driver.findElement(By.id("edit-your-message")).sendKeys(edit_your_message);
        new Select(driver.findElement(By.id("edit-country"))).selectByVisibleText(edit_country);
        driver.findElement(By.id("edit-your-first-name")).sendKeys(edit_your_first_name);
        driver.findElement(By.id("edit-your-last-name")).sendKeys(edit_your_last_name);

        WebElement emailRadio = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("input[id*='edit-email-me']")));
        js.executeScript("arguments[0].scrollIntoView(true);", emailRadio);
        js.executeScript("arguments[0].click();", emailRadio);

        driver.findElement(By.cssSelector("input[id*='edit-email']")).sendKeys(edit_email);
        driver.findElement(By.cssSelector("input[id*='edit-country-code']")).sendKeys(edit_country_code);
        driver.findElement(By.cssSelector("input[id*='edit-contact-number']")).sendKeys(edit_contact_number);

        WebElement checkboxLabel = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//label[contains(., 'Nestlé will protect my data')]")));
        js.executeScript("arguments[0].scrollIntoView(true);", checkboxLabel);
        js.executeScript("arguments[0].click();", checkboxLabel);
    }

    public void submitForm() {
        WebElement finalSendButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//form//section[2]//button[contains(@class,'button')]")));
        js.executeScript("arguments[0].scrollIntoView(true);", finalSendButton);
        js.executeScript("arguments[0].click();", finalSendButton);
    }

    public void returnToHomepageViaBreadcrumb() {
        WebElement homeBreadcrumb = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[@id='main']//ol/li[1]/a")));
        js.executeScript("arguments[0].scrollIntoView(true);", homeBreadcrumb);
        js.executeScript("arguments[0].click();", homeBreadcrumb);
    }
}
