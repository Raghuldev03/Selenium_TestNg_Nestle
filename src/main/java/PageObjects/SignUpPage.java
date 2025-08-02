package PageObjects;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SignUpPage {
	private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;
    
    By signUpLinkLocator = By.xpath("//a[@href='/info/sign-me-up' and text()='Sign up']");

    public SignUpPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.js = (JavascriptExecutor) driver;
    }

    public void navigateToSignupPage() {
        try {
        	WebElement signUpLink = wait.until(ExpectedConditions.visibilityOfElementLocated(signUpLinkLocator));
            js.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", signUpLink);
            Thread.sleep(1000); 
            js.executeScript("arguments[0].click();", signUpLink);
            System.out.println("✅ Clicked on 'Sign up' link successfully.");
        } catch (Exception e) {
            System.out.println("❌ Failed to click on 'Sign up' link: " + e.getMessage());
        }
    }
    public void fillForm(String firstName, String lastName, String email) {
        driver.findElement(By.id("edit-first-name")).sendKeys(firstName);
        driver.findElement(By.id("edit-last-name")).sendKeys(lastName);
        driver.findElement(By.id("edit-email")).sendKeys(email);
    }

    public void clickSubmit() {
        driver.findElement(By.id("edit-send-submit")).click();
    }

    public void clickTermsCheckbox() {
        List<WebElement> iframes = driver.findElements(By.tagName("iframe"));
        boolean checkboxClicked = false;

        for (WebElement iframe : iframes) {
            try {
                driver.switchTo().frame(iframe);

                List<WebElement> checkboxes = driver.findElements(By.id("edit-tnc-agreement"));
                if (!checkboxes.isEmpty()) {
                    WebElement checkbox = checkboxes.get(0);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", checkbox);
                    if (!checkbox.isSelected()) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", checkbox);
                        System.out.println("✅ Checkbox clicked inside iframe.");
                    } else {
                        System.out.println("⚠️ Checkbox already selected.");
                    }
                    checkboxClicked = true;
                    driver.switchTo().defaultContent();
                    break;
                }

                // Try clicking label span if checkbox is hidden
                List<WebElement> spanElements = driver.findElements(By.xpath("//*[@id='edit-3-submit']/div[2]/div[1]/label/span"));
                if (!spanElements.isEmpty()) {
                    WebElement span = spanElements.get(0);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", span);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", span);
                    System.out.println("✅ Span label clicked as fallback.");
                    checkboxClicked = true;
                    driver.switchTo().defaultContent();
                    break;
                }

                driver.switchTo().defaultContent();
            } catch (Exception e) {
                driver.switchTo().defaultContent();
                System.out.println("⚠️ Skipped one iframe due to error.");
            }
        }

        if (!checkboxClicked) {
            try {
                WebElement checkbox = driver.findElement(By.id("edit-tnc-agreement"));
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", checkbox);
                if (!checkbox.isSelected()) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", checkbox);
                    System.out.println("✅ Checkbox clicked directly.");
                }
                checkboxClicked = true;
            } catch (Exception e) {
                System.out.println("❌ Checkbox not found outside iframe.");
            }
        }

        if (!checkboxClicked) {
            throw new RuntimeException("❌ Failed to click the Terms & Conditions checkbox.");
        }
    }
}
