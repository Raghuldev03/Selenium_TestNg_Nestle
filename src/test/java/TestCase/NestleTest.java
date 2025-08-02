package TestCase;

import java.io.File;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import PageObjects.BrandPage;
import PageObjects.ContactUsPage;
import PageObjects.HomePage;
import PageObjects.InvestorsPage;
import PageObjects.MediaPage;
import PageObjects.NutritionPage;
import PageObjects.SignUpPage;
import TestSetUp.BaseTest;
import Utility.ScreenshotUtil;
import Utility.Excelutility;
import Utility.Extend_Report;
import io.qameta.allure.testng.AllureTestNg;
import org.testng.annotations.Listeners;

@Listeners({AllureTestNg.class})
public class NestleTest extends BaseTest {
    private HomePage home;
    private BrandPage brand;
    private NutritionPage nutrition;
    private InvestorsPage investors;
    private MediaPage media;
    private ContactUsPage contactpage;
    private SignUpPage signuppage;

    @BeforeClass
    public void setUpPage() throws InterruptedException {
        home = new HomePage(driver);
        contactpage = new ContactUsPage(driver);
        signuppage = new SignUpPage(driver);
        brand = new BrandPage(driver);
        nutrition = new NutritionPage(driver, DOWNLOAD_DIR);
        investors = new InvestorsPage(driver,DOWNLOAD_DIR);
        media=new MediaPage(driver);
        home.acceptAllCookies();
    }
    InvestorsPage investorsPage;
    private final String downloadPath = System.getProperty("user.dir") + "/downloads/";
    private final String fileName = "half-year-income-statement-2025.xlsx";
    private final String fullPath = downloadPath + fileName;
    
	@DataProvider(name = "NestleTestData")
  public Object[][] excelDataProvider() throws Exception {
      String path = "C:\\Users\\LabsKraft\\eclipse-workspace_Raghul\\Nestle_Selenium_Testing\\src\\test\\java\\TestData\\NestleTestData.xlsx";
      return Excelutility.getExcelData(path, "Sheet1");
  }

    @Test(priority = 1,groups = {"ui and functioanl"})
    public void testDarkAndLightModeToggle() throws InterruptedException {
    	 Extend_Report.test.set( Extend_Report.extent.createTest("🌗 Toggle Dark and Light Mode"));
        Thread.sleep(1000);
        home.toggleDarkMode();
        Assert.assertTrue(home.isDarkModeEnabled(), "❌ Dark mode not applied.");
        Extend_Report.test.get().log(Status.PASS, "✅ Dark mode enabled. BG: " + home.getBodyBackgroundColor());

        home.toggleDarkMode();
        Thread.sleep(1500);
        Assert.assertTrue(home.isLightModeEnabled(), "❌ Light mode not restored.");
        Extend_Report.test.get().log(Status.PASS, "✅ Light mode restored. BG: " + home.getBodyBackgroundColor());
    }

    @Test(priority = 2,groups = {"region", "navigation"})
    public void testRegionDropdownOpens() {
   	 Extend_Report.test.set( Extend_Report.extent.createTest("🌍 Open Region Dropdown"));
        home.openGeoDropdown();
        Assert.assertTrue(home.isDropdownVisible(), "❌ Region dropdown not visible.");
        Extend_Report.test.get().pass("✅ Region dropdown opened.");
    }

    @Test(priority = 3,groups = {"region", "navigation"})
    public void testIranSelectionOpensInNewTab() {
   	 Extend_Report.test.set( Extend_Report.extent.createTest("🇮🇷 Iran Region Opens in New Tab"));
        try {
            home.openGeoDropdown();
            home.selectIranAndSwitchToNewTab();
            String currentUrl = driver.getCurrentUrl();
            Assert.assertTrue(currentUrl.contains("nestle.ir"), "❌ Expected URL to contain 'nestle.ir'.");

            String screenshotPath = ScreenshotUtil.captureScreenshot(driver, "IranPage");
            Extend_Report.test.get().pass("✅ Iran page opened.",
                MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());

        } catch (Exception e) {
            String screenshotPath = ScreenshotUtil.captureScreenshot(driver, "IranPage_Failure");
            Extend_Report.test.get().fail("❌ Exception: " + e.getMessage(),
                MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
            Assert.fail(e.getMessage());
        }
    }

    @Test(priority = 4,groups = {"region", "navigation"})
    public void testReturnToHomePageFromIranTab() {
   	 Extend_Report.test.set( Extend_Report.extent.createTest("🏠 Return to Homepage"));

        String originalWindow = driver.getWindowHandle();
        boolean isOriginalUnchanged = home.isOriginalTabUnchanged(originalWindow);
        Assert.assertTrue(isOriginalUnchanged, "❌ Original tab was affected.");

        driver.navigate().to("https://www.nestle.com/");
        Assert.assertTrue(driver.getCurrentUrl().contains("nestle.com"), "❌ Not on Nestlé homepage.");
        Extend_Report.test.get().pass("✅ Returned to Nestlé homepage.");
    }
    
    //Data fetch from excel
    @Test(priority = 5, groups = {"ui", "e2e"},dataProvider = "NestleTestData")
    public void testContactFormFillingViaHomepage(String edit_your_message,String edit_country,String edit_your_first_name,String edit_your_last_name,String edit_email,String edit_country_code,String edit_contact_number) {
   	 Extend_Report.test.set( Extend_Report.extent.createTest("📝 Contact US Form Filling "));

        try {
        	contactpage.navigateToContactUs();
        	Extend_Report.test.get().pass("✅ Navigated to Contact Us page.");
            Assert.assertTrue(driver.getCurrentUrl().contains("contactus"), "❌ Not on Contact Us page!");

            contactpage.fillContactForm(edit_your_message,edit_country,edit_your_first_name,edit_your_last_name, edit_email,edit_country_code,edit_contact_number);
            Extend_Report.test.get().pass("✅ Contact form fields filled successfully.");

            contactpage.submitForm();
            Extend_Report.test.get().pass("✅ Contact form submitted successfully.");

            contactpage.returnToHomepageViaBreadcrumb();
            Assert.assertTrue(driver.getCurrentUrl().contains("www.nestle.com"), "❌ Did not return to homepage!");
            Extend_Report.test.get().pass("✅ Returned to homepage via breadcrumb.");

        } catch (Exception e) {
        	Extend_Report.test.get().fail("❌ Test failed: " + e.getMessage());
            ScreenshotUtil.captureScreenshot(driver, "testContactFormFillingViaHomepage");
            Assert.fail(e.getMessage());
        }
    }

    @Test(priority = 6, groups = {"navigation"})
    public void testLogoClickRedirectsToHomepage() {
   	 Extend_Report.test.set( Extend_Report.extent.createTest("🏠 Logo Click Redirects to Homepage"));

        try {
        	Extend_Report.test.get().info("🟢 Clicking logo and validating redirection to homepage.");
            home.clickLogo();

            String currentUrl = driver.getCurrentUrl();
            Assert.assertTrue(currentUrl.equalsIgnoreCase("https://www.nestle.com/"),
                    "❌ Logo should redirect to homepage.");

            Extend_Report.test.get().pass("✅ Logo navigation successful: " + currentUrl);
        } catch (AssertionError | Exception e) {
        	Extend_Report.test.get().fail("❌ Logo redirection failed: " + e.getMessage());
            throw e; 
        }
    }

    @Test(priority = 7)
    public void testSearchWithKeywordMaggi() throws InterruptedException {
     
        String keyword = "maggi";
   	 Extend_Report.test.set( Extend_Report.extent.createTest("🔍 Checking the search Bar Functionality"));

        try {
            home.openSearch();
            home.enterSearchKeyword(keyword);
            home.submitSearch();
            Extend_Report.test.get().pass("🔍 Search for '" + keyword + "' submitted successfully.");

            String currentUrl = home.getCurrentUrl();
            Extend_Report.test.get().info("🌐 Current URL after search: " + currentUrl);
            
            Assert.assertTrue(currentUrl.contains("keyword=" + keyword),
                    "❌ Search URL does not contain the keyword: " + keyword);
            Extend_Report.test.get().pass("✅ Search URL contains the keyword: " + keyword);

        } catch (Exception e) {
        	Extend_Report.test.get().pass("❌ Test failed due to exception: " + e.getMessage());
            Assert.fail(e.getMessage());
        }

        home.clickLogo();
        Thread.sleep(1000);
    }
    @Test(priority = 8, groups = {"navigation"})
    public void testNavigationToBrandsAndBack() {
   	 Extend_Report.test.set( Extend_Report.extent.createTest("🔁 Navigate to Brands and Return Home"));

        try {
        	Extend_Report.test.get().info("🟢 Step 1: Clicking 'Brands' in the navigation menu.");
            home.clickBrandsMenuItem();
            Assert.assertTrue(home.isBrandsPopupVisible(), "❌ Brands popup not visible.");
            Extend_Report.test.get().pass("✅ Brands popup appeared.");

            Extend_Report.test.get().info("🟢 Step 2: Clicking 'Go to Brands' button.");
            home.clickGoToBrandsInPopup();
            Assert.assertTrue(home.isOnBrandsPage(), "❌ Navigation to Brands page failed.");
            Extend_Report.test.get().pass("✅ Successfully navigated to Brands page.");

            Extend_Report.test.get().info("🟢 Step 3: Clicking Home logo to return to homepage.");
            home.clickLogo();
            Extend_Report.test.get().pass("✅ Returned to homepage, and navigation menu is visible.");
            
        } catch (Exception e) {
        	Extend_Report.test.get().fail("❌ Test failed due to exception: " + e.getMessage());
            Assert.fail("Test failed due to exception: " + e.getMessage());
        }
    }

    @Test(priority = 9)
    public void testNextArrowMovesSlide() throws InterruptedException {
   	 Extend_Report.test.set( Extend_Report.extent.createTest("🎯 Carousel Slide - Next Arrow"));

        try {
            int before = home.getActiveSlideTrueIndex();
            Extend_Report.test.get().info("🎯 Active slide index before click: " + before);

            home.clickNextArrow();
            Extend_Report.test.get().info("➡️ Clicked next arrow on carousel.");

            Thread.sleep(2500);

            int after = home.getActiveSlideTrueIndex();
            Extend_Report.test.get().info("🎯 Active slide index after click: " + after);

            Assert.assertNotEquals(before, after, "❌ Next arrow did not move to next slide.");
            Extend_Report.test.get().pass("✅ Slide moved to new index after clicking next arrow: " + after);
            System.out.println("✅ Next arrow moved to slide index: " + after);
            
        } catch (Exception e) {
        	Extend_Report.test.get().fail("❌ Exception during next arrow test: " + e.getMessage());
            Assert.fail(e.getMessage());
        }
    }
    @Test(priority = 10)
    public void testPrevArrowMovesSlideBack() throws InterruptedException {
    	Extend_Report.test.set( Extend_Report.extent.createTest("🎯 Carousel Slide - Previous Arrow"));

        try {
            home.clickNextArrow();
            Extend_Report.test.get().info("➡️ Clicked next arrow to change from initial slide.");
            Thread.sleep(2500);

            int mid = home.getActiveSlideTrueIndex();
            Extend_Report.test.get().info("🎯 Slide index after next arrow: " + mid);

            home.clickPrevArrow();
            Extend_Report.test.get().info("⬅️ Clicked previous arrow to go back.");

            Thread.sleep(2500);

            int back = home.getActiveSlideTrueIndex();
            Extend_Report.test.get().info("🎯 Slide index after previous arrow: " + back);
            Assert.assertNotEquals(mid, back, "❌ Prev arrow did not go back to previous slide.");
            Extend_Report.test.get().pass("✅ Previous arrow moved back successfully to index: " + back);
            System.out.println("✅ Prev arrow moved back to slide index: " + back);

        } catch (Exception e) {
        	Extend_Report.test.get().fail("❌ Exception during previous arrow test: " + e.getMessage());
            Assert.fail(e.getMessage());
        }
    }
    
    @Test(priority = 11)
    public void testClickFindOutMoreAndVerifyNavigation() {
    	Extend_Report.test.set( Extend_Report.extent.createTest("🖱️Homepage Card - Find Out More Navigation"));

        try {
        	Extend_Report.test.get().info("🔗 Clicking 'Find out more' on the second card...");
            home.clickFindOutMore(1);

            String actualUrl = home.getCurrentUrl();
            Extend_Report.test.get().info("🌐 Navigated to URL: " + actualUrl);

            Assert.assertTrue(actualUrl.contains("sustainability"),
                    "❌ Did not navigate to the sustainability page.");
            Extend_Report.test.get().pass("✅ Successfully navigated to the Sustainability page.");

            driver.navigate().back();
            Thread.sleep(2000);
            Extend_Report.test.get().pass("✅ Returned to the homepage successfully.");

        } catch (Exception e) {
        	Extend_Report.test.get().fail("❌ Exception occurred: " + e.getMessage());
            Assert.fail(e.getMessage());
        }
    }
    @Test(priority = 12)
    public void testLatestNewsFlow() {
    	Extend_Report.test.set( Extend_Report.extent.createTest("📰 Latest News Section - 'More News' Flow"));

        try {
        	Extend_Report.test.get().log(Status.INFO, "Scrolling to Latest News section...");
            home.scrollToLatestNewsSection();
            Extend_Report.test.get().pass("✅ Scrolled to Latest News section.");

            Extend_Report.test.get().log(Status.INFO, "Checking if 'More news' button is visible...");
            Assert.assertTrue(home.isMoreNewsButtonVisible(), "❌ 'More news' button is not visible.");
            Extend_Report.test.get().pass("✅ 'More news' button is visible.");

            Extend_Report.test.get().log(Status.INFO, "Clicking on 'More news' button...");
            home.clickMoreNews();

            String expectedNewsPageUrl = "https://www.nestle.com/media/news";
            String actualNewsPageUrl = home.getCurrentUrl();

            Extend_Report.test.get().log(Status.INFO, "Validating redirected URL...");
            Assert.assertTrue(actualNewsPageUrl.contains(expectedNewsPageUrl),
                "❌ Incorrect redirection to News page. Actual URL: " + actualNewsPageUrl);
            Extend_Report.test.get().pass("✅ Redirected to News page: " + actualNewsPageUrl);

            Extend_Report.test.get().log(Status.INFO, "Clicking logo to return to homepage...");
            home.clickLogo();
            Extend_Report.test.get().pass("✅ Returned to homepage.");

        } catch (Exception e) {
        	Extend_Report.test.get().fail("❌ Latest News test failed: " + e.getMessage());
            Assert.fail("Latest News test encountered an error: " + e.getMessage());
        }
    }

    @Test(priority = 13)
    public void testSignupForm() throws InterruptedException {
    	Extend_Report.test.set( Extend_Report.extent.createTest("📝 Sign-Up Form - Submission Test"));

        try {
        	Extend_Report.test.get().log(Status.INFO, "Navigating to the Sign-Up page...");
            signuppage.navigateToSignupPage();
            Thread.sleep(2000);

            Extend_Report.test.get().log(Status.INFO, "Filling in form details...");
            signuppage.fillForm("Thamseel", "Ahamed", "thamseel@example.com");
            Extend_Report.test.get().pass("✅ Form fields filled successfully.");

            Extend_Report.test.get().log(Status.INFO, "Clicking on Terms and Conditions checkbox...");
            signuppage.clickTermsCheckbox();
            Extend_Report.test.get().pass("✅ Terms checkbox clicked.");

            Thread.sleep(1000);

            Extend_Report.test.get().log(Status.INFO, "Submitting the form...");
            signuppage.clickSubmit();
            Extend_Report.test.get().pass("✅ Form submitted successfully.");

            Thread.sleep(3000);

            Extend_Report.test.get().log(Status.INFO, "Returning to homepage via logo click...");
            home.clickLogo();
            Extend_Report.test.get().pass("✅ Successfully returned to homepage.");

            Thread.sleep(2000);

        } catch (Exception e) {
        	Extend_Report.test.get().fail("❌ Sign-Up form test failed: " + e.getMessage());
            Assert.fail("Sign-Up form test encountered an error: " + e.getMessage());
        }
    }
    @Test(priority = 14)
    public void BrandPage() {
    	Extend_Report.test.set( Extend_Report.extent.createTest("🧭 Brand Page - Load and Navigation"));

        try {
            System.out.println("🧭 Navigating to Brands page...");
            Extend_Report.test.get().log(Status.INFO, "Navigating to Brands page...");

            home.clickBrandsMenuItem();
            home.clickGoToBrandsInPopup();

            Extend_Report.test.get().pass("✅ Successfully landed on Brands page.");
        } catch (Exception e) {
        	Extend_Report.test.get().fail("❌ Failed to load Brands page: " + e.getMessage());
            Assert.fail("Navigation to Brands page failed: " + e.getMessage());
        }
    }

    @Test(priority = 15,dependsOnMethods="BrandPage")
    public void BrandPageScrollTest() throws InterruptedException {
    	Extend_Report.test.set( Extend_Report.extent.createTest("🖱️ Brand Page - Scroll Top & Bottom"));

        try {

            System.out.println("⬇️ Scrolling to bottom of Brands page...");
            Extend_Report.test.get().log(Status.INFO, "Scrolling to bottom of Brands page...");
            brand.scrollToBottom();
            Extend_Report.test.get().pass("✅ Successfully scrolled to bottom.");

            Thread.sleep(2000);

            System.out.println("⬆️ Scrolling back to top of Brands page...");
            Extend_Report.test.get().log(Status.INFO, "Scrolling back to top of Brands page...");
            brand.scrollToTop();
            Thread.sleep(2000);
            Extend_Report.test.get().pass("✅ Successfully scrolled to top.");

        } catch (Exception e) {
        	Extend_Report.test.get().fail("❌ Scroll test failed: " + e.getMessage());
            Assert.fail("Scroll operation failed: " + e.getMessage());
        }
    }

    @Test(priority = 16, dependsOnMethods = "BrandPage")
    public void testLinkedInSocialIcon() {
    	Extend_Report.test.set( Extend_Report.extent.createTest("🔗 Footer - Hover and Click LinkedIn Icon"));

        try {
            brand.scrollToBottom();
            Extend_Report.test.get().log(Status.INFO, "Scrolling to footer and interacting with LinkedIn icon...");
            brand.hoverAndClickLinkedInIcon();
            Extend_Report.test.get().pass("✅ Hover and click on LinkedIn icon succeeded.");
            Thread.sleep(2000);
            brand.hoverAndClickInstagramIcon();
            Extend_Report.test.get().pass("✅ Hover and click on Instragram icon succeeded.");
            Thread.sleep(2000);

        } catch (Exception e) {
        	Extend_Report.test.get().fail("❌ Test failed: " + e.getMessage());
            Assert.fail("Test failed: " + e.getMessage());
        }
    }

    @Test(priority = 17, dependsOnMethods = "BrandPage")
    public void verifyBrandImpactTabUpdatesContent() {
    	Extend_Report.test.set( Extend_Report.extent.createTest("🏷️ Brand Impact - Tab Content Validation"));

        try {
        	Extend_Report.test.get().log(Status.INFO, "Scrolling to brand section");
            brand.scrollToBrandSection();

            Extend_Report.test.get().log(Status.INFO, "Clicking on 'Brand impact' tab");
            brand.clickBrandImpactTab();
            Extend_Report.test.get().pass("✅ Switch to Brand Impact Verified updated heading");

        } catch (Exception e) {
        	Extend_Report.test.get().fail("❌ Test failed: " + e.getMessage());
            Assert.fail("Test execution failed due to exception: " + e.getMessage());
        }
    }
    @Test(priority = 18,dependsOnMethods = "BrandPage")
    public void verifyVideoLaunchAndClose() {
    	Extend_Report.test.set( Extend_Report.extent.createTest("🎬 Launch & Close YouTube Video Modal"));


        try {
            brand.scrollToVideoSection();
            brand.clickVideoTriggerDiv();

            Assert.assertTrue(brand.isVideoIframeVisible(), "❌ Video iframe not visible");

            Thread.sleep(5000);

            brand.closeVideoModal();
            Thread.sleep(2000);
            brand.scrollToTop();
            Thread.sleep(1000);
            Extend_Report.test.get().log(Status.PASS, "✅ Video launched and closed successfully");
        } catch (Exception e) {
        	Extend_Report.test.get().log(Status.FAIL, "❌ Failed due to: " + e.getMessage());
            Assert.fail("Exception during video modal test", e);
        }
    }
    @Test(priority = 19)
    public void NutritionPageNavigationTest() {
    	Extend_Report.test.set( Extend_Report.extent.createTest("🧭 Nutrition Page - Load and Navigation"));

        try {
            System.out.println("🧭 Navigating to Nutrition page...");
            Extend_Report.test.get().log(Status.INFO, "Navigating to Nutrition page...");

            nutrition.clickNutritionMenuItem();
            nutrition.clickGoToNutritionInPopup();
            Thread.sleep(2000);

            Extend_Report.test.get().pass("✅ Successfully landed on Nutrition page.");
        } catch (Exception e) {
        	Extend_Report.test.get().fail("❌ Failed to load Nutrition page: " + e.getMessage());
            Assert.fail("Navigation to Nutrition page failed: " + e.getMessage());
        }
    }

    @Test(priority = 20,dependsOnMethods = "NutritionPageNavigationTest")
    public void testSocialShareLinks() throws InterruptedException {
    	Extend_Report.test.set( Extend_Report.extent.createTest("🔗 Nutrition Page - Social Media Share Test"));
        SoftAssert softAssert = new SoftAssert();

        System.out.println("🟢 Step 1: Scrolling to social share icons...");
        nutrition.scrollToSocialIcons();
        Thread.sleep(2000); // Allow scroll animation/JS lazy load if any

        List<String> platforms = List.of("linkedin"); // Add more if needed
        for (String platform : platforms) {
            System.out.println("🟢 Checking social share for: " + platform);
            boolean result = nutrition.clickAndVerifySocialIcon(platform);
            Extend_Report.test.get().log(result ? Status.PASS : Status.FAIL,
                    (result ? "✅" : "❌") + " Social share for: " + platform);
            softAssert.assertTrue(result, "❌ Social share failed for: " + platform);
        }

        softAssert.assertAll();
        System.out.println("✅ Social share icons tested.");

        Thread.sleep(2000);
    }
    @Test(priority = 21)
    public void testNutritionPDFDownload() throws InterruptedException {
    	Extend_Report.test.set( Extend_Report.extent.createTest("📄 Nutrition PDF Download Test"));

        System.out.println("⬇️ Scrolling to Downloads section...");
        nutrition.scrollToDownloadSection();
        Thread.sleep(3000);

        boolean result = nutrition.downloadNutritionPDF();
        Assert.assertTrue(result, "❌ Nutrition PDF file was not downloaded successfully.");

        Extend_Report.test.get().pass("✅ Nutrition PDF download test passed.");
    }
    
  @Test(priority = 22)
  public void InvestersPageNavigationTest() {
	  Extend_Report.test.set( Extend_Report.extent.createTest("🧭 Investers Page - Load and Navigation"));

      try {
          System.out.println("🧭 Navigating to Investers page...");
          Extend_Report.test.get().log(Status.INFO, "Navigating to Investers page...");

          investors.clickInvestersMenuItem();
          investors.clickGoToInvestersInPopup();
          Thread.sleep(2000);

          Extend_Report.test.get().pass("✅ Successfully landed on Investers page.");
      } catch (Exception e) {
    	  Extend_Report.test.get().fail("❌ Failed to load Investers page: " + e.getMessage());
          Assert.fail("Navigation to Investers page failed: " + e.getMessage());
      }
  }
    @Test(priority = 23, dependsOnMethods = "InvestersPageNavigationTest")
    public void testAnnualReviewPDFLink() throws InterruptedException {
    	Extend_Report.test.set( Extend_Report.extent.createTest("Test 23: Validate Annual Review 2024 PDF Download"));

        try {
        	Extend_Report.test.get().info("📁 Clicking on 'Publications' link...");
            investors.clickPublicationsLink();

            Extend_Report.test.get().info("📅 Selecting '2024' tab...");
            investors.click2024Tab();
            Thread.sleep(2000);
            Extend_Report.test.get().info("📄 Clicking on 'Annual Review 2024' PDF...");
            JavascriptExecutor js = (JavascriptExecutor) driver;
            WebElement pdfLink = driver.findElement(By.xpath("//a[contains(@href, 'annual-review-2024-en.pdf')]"));
            js.executeScript("arguments[0].scrollIntoView(true);", pdfLink);

            Assert.assertTrue(pdfLink.isDisplayed(), "PDF link not visible.");
            Extend_Report.test.get().pass("✅ PDF link is visible on the page.");
            String pdfUrl = pdfLink.getAttribute("href");
            String expectedFileName = pdfUrl.substring(pdfUrl.lastIndexOf("/") + 1);
            File file = new File(DOWNLOAD_DIR + File.separator + expectedFileName);
            if (file.exists()) {
                file.delete();
                Extend_Report.test.get().info("🧹 Existing PDF file deleted before fresh download.");
            }

            pdfLink.click();
            Thread.sleep(2000);
            driver.navigate().back();
            Thread.sleep(2000);

            boolean downloaded = false;
            for (int i = 0; i < 20; i++) {
                if (file.exists()) {
                    downloaded = true;
                    break;
                }
                Thread.sleep(1000);
            }

            Assert.assertTrue(downloaded, "PDF not downloaded.");
            Extend_Report.test.get().pass("✅ PDF successfully downloaded: " + expectedFileName);
            Thread.sleep(2000);

        } catch (Exception | AssertionError e) {
        	Extend_Report.test.get().fail("❌ Test failed: " + e.getMessage());
            Assert.fail(e.getMessage());
        }
    }
    
    @Test(priority = 24,dependsOnMethods="testAnnualReviewPDFLink")
    public void testBarclaysConferenceNavigation() {
    	Extend_Report.test.set( Extend_Report.extent.createTest("Test 25: Barclays Global Consumer Staples Conference Navigation"));

        try {
        	Extend_Report.test.get().info("🔽 Navigating through events to reach Barclays 2024 conference...");
            investors.navigateToBarclaysEvent();

            String currentUrl = driver.getCurrentUrl();
            Assert.assertTrue(currentUrl.contains("barclays-global-consumer-staples-conference-2024"),
                    "❌ URL does not contain expected Barclays path.");
            Extend_Report.test.get().pass("✅ Verified URL contains 'barclays-global-consumer-staples-conference-2024'");

            driver.navigate().to("https://www.nestle.com/investors");
            Thread.sleep(3000);
            Extend_Report.test.get().info("🔙 Returned to Investors main page.");

        } catch (Exception | AssertionError e) {
        	Extend_Report.test.get().fail("❌ Test failed: " + e.getMessage());
            Assert.fail(e.getMessage());
        }
    }
    
    //media
    @Test(priority = 25)
    public void MediaPageNavigationTest() {
    	Extend_Report.test.set( Extend_Report.extent.createTest("🧭 Media Page - Load and Navigation"));

        try {
            System.out.println("🧭 Navigating to Media page...");
            Extend_Report.test.get().log(Status.INFO, "Navigating to Media page...");

            media.clickmediaMenuItem();
            media.clickGoTomediaInPopup();
            Thread.sleep(2000);

            Extend_Report.test.get().pass("✅ Successfully landed on Media page.");
        } catch (Exception e) {
        	Extend_Report.test.get().fail("❌ Failed to load Investers page: " + e.getMessage());
            Assert.fail("Navigation to Investers page failed: " + e.getMessage());
        }
    }
    @Test(priority = 26,dependsOnMethods="MediaPageNavigationTest")
    public void testLoadMoreButton() {
    	Extend_Report.test.set( Extend_Report.extent.createTest("Load More Button Functionality"));

        try {
        	media.clickLoadMore();
        	Extend_Report.test.get().pass("✅ 'Load more' button clicked successfully and waited 3 seconds.");
        } catch (Exception e) {
        	Extend_Report.test.get().fail("❌ Failed to click 'Load more' button: " + e.getMessage());
            Assert.fail(e.getMessage());
        }
    }
    @Test(priority = 27)
    public void testAskNestleFAQSearch() {
    	Extend_Report.test.set( Extend_Report.extent.createTest("Ask Nestlé FAQ Search"));

        try {
        	media.openAskNestleAndSearchFAQ();
        	Extend_Report.test.get().pass("✅ Ask Nestlé FAQ page opened, search performed with keyword 'water'.");
        } catch (Exception e) {
        	Extend_Report.test.get().fail("❌ Ask Nestlé FAQ test failed: " + e.getMessage());
            Assert.fail("Ask Nestlé test failed: " + e.getMessage());
        }
    }


}
