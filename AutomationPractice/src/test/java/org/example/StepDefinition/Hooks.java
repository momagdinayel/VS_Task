package org.example.StepDefinition;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import java.time.Duration;

public class Hooks {
    public static WebDriver driver;
    @Before
    public static void open_browser(){
        // Selenium Manager (built into Selenium 4.6+) downloads the matching chromedriver automatically.
        // Run headless in CI with: mvn test -Dheadless=true
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        driver=new ChromeDriver(options);
        if (!headless) {
            driver.manage().window().setSize(new Dimension(1024,768));
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(8));
    }

    @After
    public static void quit_browser() {
        if (driver != null) {
            driver.quit();
        }
    }
}
