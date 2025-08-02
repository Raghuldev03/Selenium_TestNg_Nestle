package PageObjects;

import java.io.File;
import java.time.Duration;
import java.util.List;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class NutritionPage {
    WebDriver driver;
    WebDriverWait wait;
    private String downloadDir;

    private By NutritonMenu = By.xpath("//a[@role='button' and contains(text(), 'Nutrition')]");
    private By NutritonPopupGoTo = By.xpath("//a[@href='/nutrition-health' and contains(., 'Go to')]");
    private By downloadLink = By.xpath("//a[contains(@href, 'creating-shared-value-nestle-2024.pdf')]");
    

    public NutritionPage(WebDriver driver, String downloadDir) {
        this.driver = driver;
        this.downloadDir = downloadDir;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15)); // 💥 Important!
       
    }


    private By socialIcon(String platform) {
        return By.cssSelector("a.social-share-item--" + platform);
    }

    public void clickNutritionMenuItem() {
        wait.until(ExpectedConditions.elementToBeClickable(NutritonMenu)).click();
    }

    public void clickGoToNutritionInPopup() {
        wait.until(ExpectedConditions.elementToBeClickable(NutritonPopupGoTo)).click();
    }

    public boolean clickAndVerifySocialIcon(String platform) throws InterruptedException {
        List<WebElement> icons = driver.findElements(socialIcon(platform));
        if (icons.isEmpty()) return false;

        String mainWindow = driver.getWindowHandle();
        icons.get(0).click();
        Thread.sleep(3000); // Allow tab to open

        for (String handle : driver.getWindowHandles()) {
            if (!handle.equals(mainWindow)) {
                driver.switchTo().window(handle);
                boolean match = driver.getCurrentUrl().contains(platform);
                driver.close();
                driver.switchTo().window(mainWindow);
                return match;
            }
        }

        driver.switchTo().window(mainWindow);
        return false;
    }
    public void scrollToSocialIcons() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("document.querySelector('section[id*=social]').scrollIntoView({ behavior: 'smooth' });");
    }

    public void scrollToDownloadSection() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("document.querySelector('section a[href*=\".pdf\"]').scrollIntoView({ behavior: 'smooth' });");
    }


    public boolean downloadNutritionPDF() throws InterruptedException {
        ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, 1000);");
        Thread.sleep(2000);

        WebElement link = wait.until(ExpectedConditions.visibilityOfElementLocated(downloadLink));
        if (!link.isDisplayed()) return false;

        String pdfUrl = link.getAttribute("href");
        String fileName = pdfUrl.substring(pdfUrl.lastIndexOf("/") + 1);
        File file = new File(downloadDir + File.separator + fileName);

        if (file.exists()) file.delete(); // Cleanup before download

        link.click();

        // Wait max 20s for file to appear
        for (int i = 0; i < 20; i++) {
            if (file.exists()) return true;
            Thread.sleep(1000);
        }

        return false;
    }
}
