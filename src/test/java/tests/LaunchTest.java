package tests;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import base.BaseClass;
import pages.CartPage;
import pages.CheckoutCompletePage;
import pages.CheckoutOverviewPage;
import pages.CheckoutPage;
import pages.HomePage;
import pages.LoginPage;
import utils.ExtentReportUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Optional;
import org.testng.annotations.Listeners;
import listeners.TestListener;
import retry.RetryAnalyzer;
import utils.ConfigReader;
import utils.TestDataUtils;

@Listeners(TestListener.class)
public class LaunchTest {

	private static final Logger logger = LogManager.getLogger(LaunchTest.class);
	private HomePage homePage;
	private CartPage cartPage;
	private CheckoutPage checkoutPage;
	private CheckoutOverviewPage overviewPage;
	private CheckoutCompletePage completePage;

	@BeforeMethod(alwaysRun = true)
	@Parameters("browser")
	public void browserSetUp(@Optional("") String browser) {
		String selectedBrowser = browser;
		if (selectedBrowser == null || selectedBrowser.trim().isEmpty()) {
			selectedBrowser = ConfigReader.getBrowser();
		}
		if (selectedBrowser == null || selectedBrowser.trim().isEmpty()) {
			selectedBrowser = "chrome";
		}
		BaseClass.setUp(selectedBrowser.trim());
	}

	@DataProvider(name = "loginData")
	public Object[][] getLoginData() {
		return TestDataUtils.getLoginData();
	}

	@Test(groups = { "Smoke", "Regression" }, dataProvider = "loginData", retryAnalyzer = RetryAnalyzer.class)
	public void loginWithValidCredentials(String username, String password, String productName, String firstName,
			String lastName, String zipCode) {

		logger.info("Running test on thread: {}", Thread.currentThread().getName());
		logger.info("Active browser session: {}", BaseClass.getDriver());
		logger.info("Starting Login Test");
		LoginPage loginPage = new LoginPage(BaseClass.getDriver());
		loginPage.enterUserName(username);
		loginPage.enterPassword(password);
		homePage = loginPage.clickLogin();
		SoftAssert softAssert = new SoftAssert();
		softAssert.assertTrue(homePage.isTitleDisplayed(), "Products page was not displayed after login.");
		logger.info("User logged in successfully.");
		softAssert.assertTrue(homePage.isShoppingCartDisplayed(), "Shopping cart was not displayed on the Products page.");
		homePage.addProductToCart(productName);
		cartPage = homePage.clickShoppingCart();
		softAssert.assertTrue(cartPage.isCartPageDisplayed(), "Cart page was not displayed after opening the shopping cart.");
		softAssert.assertTrue(cartPage.isProductDisplayed(productName),
				"Selected product was not displayed in the cart: " + productName);
		checkoutPage = cartPage.clickCheckout();
		softAssert.assertTrue(checkoutPage.isCheckoutPageDisplayed(), "Checkout information page was not displayed.");
		checkoutPage.enterFirstName(firstName);
		checkoutPage.enterLastName(lastName);
		checkoutPage.enterZipCode(zipCode);
		softAssert.assertEquals(checkoutPage.getFirstName(), firstName, "First Name was not entered correctly");
		softAssert.assertEquals(checkoutPage.getLastName(), lastName, "Last Name was not entered correctly");
		softAssert.assertEquals(checkoutPage.getZipCode(), zipCode, "ZIP Code was not entered correctly");
		overviewPage = checkoutPage.clickContinue();
		softAssert.assertTrue(overviewPage.isCheckoutOverviewPageDisplayed(), "Checkout overview page was not displayed.");
		softAssert.assertTrue(overviewPage.isProductDisplayed(productName),
				"Selected product was not displayed in checkout overview: " + productName);
		completePage = overviewPage.clickFinish();
		softAssert.assertTrue(completePage.isCheckoutCompletePageDisplayed(), "Checkout completion page was not displayed.");
		softAssert.assertTrue(completePage.isThankYouMessageDisplayed(), "Order confirmation thank-you message was not displayed.");
		homePage = completePage.clickBackHome();
		softAssert.assertTrue(homePage.isTitleDisplayed(), "Products page was not displayed after returning from order completion.");
		homePage.clickHamburgerMenu();
		loginPage = homePage.clickLogout();
		softAssert.assertTrue(loginPage.isLoginPageDisplayed(), "Login page was not displayed after logout");
		softAssert.assertAll();
	}

	@AfterMethod(alwaysRun = true)
	public void closeBrowser() {
		BaseClass.tearDown();
	}

	@BeforeSuite(alwaysRun = true)
	public void beforeSuite() {
		ExtentReportUtils.createReport();
	}

	@AfterSuite(alwaysRun = true)
	public void afterSuite() {
		ExtentReportUtils.flushReport();
	}
}
