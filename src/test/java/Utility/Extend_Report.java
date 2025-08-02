package Utility;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class Extend_Report {

    public static ExtentReports extent;
    public static ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    public static void initIfNeeded() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter("Reports/ExtentReport.html");
            extent = new ExtentReports();
            extent.attachReporter(spark);
            System.out.println("📘 Extent report initialized.");
        }
    }
    public static void flushReport() {
        if (extent != null) {
            extent.flush();
            System.out.println("📘 Extent report flushed to disk.");
        }
    }
    public static ExtentTest getTest() {
        return test.get();
    }

    public static void setTest(ExtentTest extentTest) {
        test.set(extentTest);
    }
}
