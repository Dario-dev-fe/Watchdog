import org.openqa.selenium.WebDriver;
import org.openqa.selenium.NoSuchWindowException;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

public class DriverService {

    private final AtomicBoolean running = new AtomicBoolean(false);
    private volatile WebDriver driver;
    private volatile Thread watchDogThread;

    private volatile WebDriverException failure;

    public WebDriverException getFailure() {
        return failure;
    }

    public synchronized void startAutomation(String url) {
        stopAutomation();
        failure = null;
        try {
            driver = new ChromeDriver();
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
            driver.get(url);
            driver.manage().window().maximize();
            running.set(true);
            watchDogThread = startWatchDog(driver, running);
        } catch (RuntimeException error) {
            try {
                stopAutomation();
            } catch (RuntimeException cleanup) {
                error.addSuppressed(cleanup);
            }
            throw error;
        }
    }

    public synchronized void stopAutomation() {
        running.set(false);
        if (watchDogThread != null) watchDogThread.interrupt();
        watchDogThread = null;
        WebDriver current = driver;
        driver = null;
        if (current != null) current.quit();
    }

    private Thread startWatchDog(WebDriver localDriver, AtomicBoolean isRunning) {
        String mainWindow = localDriver.getWindowHandle();
        Thread watchDog = new Thread(() -> {
            while (isRunning.get() && !Thread.currentThread().isInterrupted()) {
                try {
                    Set<String> handles = localDriver.getWindowHandles();
                    if (!handles.contains(mainWindow)) throw new NoSuchWindowException("Main window closed");
                    for (String handle : handles) {
                        if (!handle.equals(mainWindow)) {
                            try {
                                localDriver.switchTo().window(handle);
                                localDriver.close();
                            } catch (NoSuchWindowException ignored) {
                                // The popup already closed itself.
                            }
                        }
                    }
                    localDriver.switchTo().window(mainWindow);
                    Thread.sleep(300);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (WebDriverException error) {
                    synchronized (this) {
                        if (driver == localDriver) failure = error;
                    }
                    break;
                }
            }
        }, "watchdog-thread");
        watchDog.setDaemon(true);
        watchDog.start();
        return watchDog;
    }
}