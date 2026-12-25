package com.example;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class ShopLabSearchTest {

    private static final String PRODUCTS_URL =
            "https://shoplab-platform-399284160033.us-east1.run.app/products";
    private static final String SEARCH_TERM = "headphones";
    private static final String EXPECTED_PRODUCT = "Wireless Bluetooth Headphones";

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeMethod
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        String chromeBinary = System.getenv("CHROME_BIN");
        if (chromeBinary != null && !chromeBinary.isBlank()) {
            options.setBinary(chromeBinary);
        }

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @Test
    public void searchForHeadphonesDisplaysMatchingProduct() {
        driver.get(PRODUCTS_URL);

        WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[data-testid='product-search-input']")));
        searchBox.sendKeys(SEARCH_TERM);

        wait.until(ExpectedConditions.urlContains("q=" + SEARCH_TERM));
        wait.until(ExpectedConditions.numberOfElementsToBe(
                By.cssSelector("[data-testid='product-card']"), 1));

        WebElement productName = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid='product-name']")));

        Assert.assertEquals(productName.getText(), EXPECTED_PRODUCT);
        Assert.assertEquals(
                driver.findElements(By.cssSelector("[data-testid='product-card']")).size(),
                1,
                "Search should display exactly one matching product");
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
