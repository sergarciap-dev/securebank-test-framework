package securebank.utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import securebank.config.ConfigManager;

import java.time.Duration;

public class DriverManager {

    private static final ThreadLocal<WebDriver> driverThread = new ThreadLocal<>();

    public static WebDriver getDriver() {
        return driverThread.get();
    }

    public static void initDriver() {
        ConfigManager config = ConfigManager.getInstance();
        String browser = config.get("browser");

        // Permite sobreescribir con -Dheadless=true/false o usar browser.headless del
        // config
        String sysHeadless = System.getProperty("headless");
        boolean headless = sysHeadless != null
                ? Boolean.parseBoolean(sysHeadless)
                : config.getBoolean("browser.headless");

        boolean maximize = config.getBoolean("browser.window.maximize");
        int timeout = config.getInt("app.timeout");

        WebDriver driver;

        switch (browser.toLowerCase()) {
            case "firefox" -> {
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions ffOptions = new FirefoxOptions();
                if (headless)
                    ffOptions.addArguments("--headless");
                driver = new FirefoxDriver(ffOptions);
            }
            case "edge" -> {
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                if (headless) {
                    edgeOptions.addArguments("--headless=new");
                    edgeOptions.addArguments("--window-size=1920,1080");
                }
                edgeOptions.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--disable-gpu");
                driver = new EdgeDriver(edgeOptions);
            }
            default -> {
                WebDriverManager.chromedriver().setup();
                ChromeOptions chOptions = new ChromeOptions();
                if (headless) {
                    chOptions.addArguments("--headless=new");
                    chOptions.addArguments("--window-size=1920,1080");
                }
                chOptions.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--disable-gpu");
                chOptions.addArguments("--remote-allow-origins=*");
                driver = new ChromeDriver(chOptions);
            }
        }

        if (maximize && !headless) {
            driver.manage().window().maximize();
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(timeout));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(timeout * 2));
        driver.manage().deleteAllCookies();

        driverThread.set(driver);
    }

    public static void quitDriver() {
        WebDriver driver = driverThread.get();
        if (driver != null) {
            driver.quit();
            driverThread.remove();
        }
    }
}