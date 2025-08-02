package TestSetUp;

import com.google.gson.Gson;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.*;

import Utility.Extend_Report;

import java.io.File;
import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;

public class BaseTest {

    public static WebDriver driver;
    public static final String DOWNLOAD_DIR = System.getProperty("user.dir") + File.separator + "downloads";
    private static final String COOKIE_FILE_PATH = System.getProperty("user.dir") + "/src/test/java/Utility/cf_cookie.json";

    @BeforeClass
    public void setUp() throws InterruptedException {
        // ✅ Initialize Extent report if not already done
        Extend_Report.initIfNeeded();

        System.out.println("🌐 Launching browser with custom ChromeOptions...");

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);

        // Download Preferences
        File downloadFolder = new File(DOWNLOAD_DIR);
        if (!downloadFolder.exists()) downloadFolder.mkdir();

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", DOWNLOAD_DIR);
        prefs.put("download.prompt_for_download", false);
        prefs.put("profile.default_content_settings.popups", 0);
        prefs.put("plugins.always_open_pdf_externally", true);
        options.setExperimentalOption("prefs", prefs);

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();

        driver.get("https://www.nestle.com");
        injectCloudflareCookie();

        System.out.println("✅ Browser launched and configured.");
    }

    public void injectCloudflareCookie() {
        try {
            File cookieFile = new File(COOKIE_FILE_PATH);
            if (!cookieFile.exists()) {
                System.out.println("⚠️ Cookie file not found at: " + COOKIE_FILE_PATH);
                return;
            }

            Gson gson = new Gson();
            Map<String, String> cookieMap = gson.fromJson(new FileReader(cookieFile), Map.class);
            String cfValue = cookieMap.get("cf_clearance");

            if (cfValue != null && !cfValue.isEmpty()) {
                driver.manage().deleteAllCookies();

                Cookie cfCookie = new Cookie.Builder("cf_clearance", cfValue)
                        .domain("www.nestle.com")
                        .path("/")
                        .isSecure(true)
                        .isHttpOnly(true)
                        .build();

                driver.manage().addCookie(cfCookie);
                System.out.println("🔐 cf_clearance cookie injected: " + cfValue);

                driver.navigate().refresh();
                Thread.sleep(3000);
            } else {
                System.out.println("❌ cf_clearance value is missing in cookie JSON.");
            }

        } catch (Exception e) {
            System.out.println("❌ Exception during cookie injection:");
            e.printStackTrace();
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            System.out.println("🧹 Browser session ended.");
        }
        Extend_Report.flushReport();
    }
}
