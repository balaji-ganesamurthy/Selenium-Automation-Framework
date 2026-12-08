package utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

public class ScreenshotUtils {

	private static final Path SCREENSHOT_DIRECTORY = Paths.get("target", "screenshots");
	private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

	private final WebDriver driver;

	public ScreenshotUtils(WebDriver driver) {
		this.driver = driver;
	}

	public String takeScreenshot(String testName) {
		String safeTestName = sanitizeFileName(testName);
		String fileName = safeTestName + "_" + LocalDateTime.now().format(TIMESTAMP_FORMAT) + ".png";
		Path destination = SCREENSHOT_DIRECTORY.resolve(fileName);

		try {
			Files.createDirectories(SCREENSHOT_DIRECTORY);
			Files.write(destination, captureScreenshot());
			return destination.toAbsolutePath().toString();
		} catch (IOException e) {
			throw new IllegalStateException("Could not save screenshot to '" + destination.toAbsolutePath() + "'.", e);
		}
	}

	public byte[] takeScreenshotAsBytes() {
		return captureScreenshot();
	}

	private byte[] captureScreenshot() {
		if (driver == null) {
			throw new IllegalStateException("Cannot capture screenshot because the WebDriver is null.");
		}
		if (!(driver instanceof TakesScreenshot)) {
			throw new IllegalStateException("The configured WebDriver does not support screenshot capture.");
		}

		try {
			return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
		} catch (WebDriverException e) {
			throw new IllegalStateException("WebDriver failed to capture a screenshot.", e);
		}
	}

	private String sanitizeFileName(String testName) {
		if (testName == null || testName.trim().isEmpty()) {
			return "screenshot";
		}
		return testName.trim().replaceAll("[^a-zA-Z0-9._-]", "_");
	}
}
