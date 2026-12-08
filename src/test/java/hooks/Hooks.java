package hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import utils.ScreenshotUtils;
import base.BaseClass;
import utils.ConfigReader;

public class Hooks {

	private static final Logger logger = LogManager.getLogger(Hooks.class);

	@Before
	public void setUp() {
		String browser = ConfigReader.getBrowser();
		BaseClass.setUp(browser);
	}

	@After
	public void tearDown(Scenario scenario) {
		try {
			if (scenario.isFailed()) {
				try {
					ScreenshotUtils screenshotUtils = new ScreenshotUtils(BaseClass.getDriver());
					byte[] screenshot = screenshotUtils.takeScreenshotAsBytes();
					scenario.attach(screenshot, "image/png", "Failure Screenshot");
				} catch (RuntimeException e) {
					logger.error("Could not capture or attach failure screenshot for scenario '" + scenario.getName() + "'.",
							e);
				}
			}
		} finally {
			BaseClass.tearDown();
		}
	}
}
