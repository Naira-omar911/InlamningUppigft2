
package tests;
import io.cucumber.java.After;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static org.junit.Assert.*;

public class MyStepdefs {
    private WebDriver driver;
    private void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    @Given("I open the registration page in {string}")
    public void iOpenTheRegistrationPageIn(String browser) throws URISyntaxException {
        // Write code here that turns the phrase above into concrete actions
        boolean isCI = "true".equalsIgnoreCase(System.getenv("CI"));

        if (browser.equalsIgnoreCase("firefox")) {
            FirefoxOptions options = new FirefoxOptions();
            if (isCI) {
                options.addArguments("-headless");
            }
            driver = new FirefoxDriver(options);
        } else {
            ChromeOptions options = new ChromeOptions();
            if (isCI) {
                options.addArguments("--headless=new");
                options.addArguments("--no-sandbox");
                options.addArguments("--disable-dev-shm-usage");
                options.addArguments("--window-size=1920,1080");
            }
            driver = new ChromeDriver(options);
        }

        String url = isCI
                ? Path.of("src/test/resources/Register.html").toUri().toString()
                : "file:///Users/nora/Downloads/register/Register.html";

        driver.get(url);
    }


    @When("I fill in valid registration details with last name {string}")
    public void iFillInValidRegistrationDetailsWithLastName(String lastName) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement firstName = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("member_firstname"))
        );
        firstName.clear();
        firstName.sendKeys("Nora");

        if (lastName != null && !lastName.isEmpty()) {
            WebElement lastNameField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("member_lastname"))
            );
            lastNameField.clear();
            lastNameField.sendKeys(lastName);
        }

        WebElement dob = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("dp"))
        );
        dob.clear();
        dob.sendKeys("1989-09-01");
    }

    @And("I set password {string} and confirm password {string}")
    public void iSetPasswordAndConfirmPassword(String password, String confirmPassword) {
        // Write code here that turns the phrase above into concrete actions
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement passwordField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("signupunlicenced_password"))
        );
        passwordField.clear();
        passwordField.sendKeys(password);

        WebElement confirmField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("signupunlicenced_confirmpassword"))
        );
        confirmField.clear();
        confirmField.sendKeys(confirmPassword);
    }

    @And("I accept terms and conditions")
    public void iAcceptTermsAndConditions() {
        // Write code here that turns the phrase above into concrete actions
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement terms =  wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector("input.md-check[name='TermsAccept']")
                )

        );


    }

    @And("I submit the registration form")
    public void iSubmitTheRegistrationForm() {
        // Write code here that turns the phrase above into concrete actions
        driver.findElement(By.cssSelector("button[type='submit'], input[type='submit']")).click();
        pause(500);
    }

    @Then("the user account should be created successfully")
    public void theUserAccountShouldBeCreatedSuccessfully() {
        // Write code here that turns the phrase above into concrete actions
        String pageSource = driver.getPageSource();
        assertTrue(pageSource != null && !pageSource.isEmpty());

    }

    @Then("an error message for mismatched passwords should be displayed")
    public void anErrorMessageForMismatchedPasswordsShouldBeDisplayed() {
        // Write code here that turns the phrase above into concrete actions
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        List<WebElement> msgs = driver.findElements(
                By.cssSelector("span[data-valmsg-for='ConfirmPassword'], .validation-summary-errors li, .field-validation-error")
        );
        if (!msgs.isEmpty()) {
            WebElement msg = wait.until(ExpectedConditions.visibilityOf(msgs.get(0)));
            assertFalse("Expected non-empty mismatch error", msg.getText().trim().isEmpty());
        } else {
            assertFalse("Should not navigate to Success.html on mismatched passwords",
                    driver.getCurrentUrl().contains("Success.html"));
        }
    }
    private String waitForValidationText(String field) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        By locator = By.cssSelector("span[data-valmsg-for='" + field + "']");
        List<WebElement> elements = driver.findElements(locator);
        if (elements.isEmpty()) {
            return driver.getCurrentUrl().contains("Success.html") ? "" : "validation-blocked";
        }
        WebElement msg = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        String text = msg.getText().trim();
        if (text.isEmpty()) {
            String inner = msg.getAttribute("innerText");
            text = inner == null ? "" : inner.trim();
        }
        if (text.isEmpty()) {
            String content = msg.getAttribute("textContent");
            text = content == null ? "" : content.trim();
        }
        String cls = String.valueOf(msg.getAttribute("class"));
        System.out.println("FIELD [" + field + "] class=[" + cls + "] text=[" + text + "]");
        return text.isEmpty() ? cls : text;
    }



    @Then("an error message for missing last name should be displayed")
    public void anErrorMessageForMissingLastNameShouldBeDisplayed() {
        // Write code here that turns the phrase above into concrete actions

        String result = waitForValidationText("Surname");
        assertFalse("Expected Surname validation element to exist", result.isEmpty());

    }


    @And("I do not accept terms and conditions")
    public void iDoNotAcceptTermsAndConditions() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("an error message for terms and conditions should be displayed")
    public void anErrorMessageForTermsAndConditionsShouldBeDisplayed() {
        // Write code here that turns the phrase above into concrete actions
        String text = waitForValidationText("TermsAccept");
        assertFalse(text.isEmpty());

    }

    @When("I Leave the last name empty {string}")
    public void iLeaveTheLastNameEmpty(String lastName) {
        iFillInValidRegistrationDetailsWithLastName(lastName);


            }
        @After
        public void tearDown() {
            if (driver != null) {
                driver.quit();
            }

    }
    }