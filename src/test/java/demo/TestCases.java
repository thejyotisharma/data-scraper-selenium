package demo;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.Assert;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;
    Wrappers wrapper;
    ObjectMapper mapper = new ObjectMapper();


    @Test
    public void testCase01() throws IOException {
        System.out.println("testCase01 start");
        driver.get("https://www.scrapethissite.com/pages/");
        List<HockeyTeam> team = new ArrayList<>();
        wrapper.waitForElement(By.xpath("//a[@href='/pages/forms/']"));
        wrapper.clickElement(By.xpath("//a[@href='/pages/forms/']"));
        // Loop through the first 4 pages
        for (int i = 1; i <= 4; i++) {
            System.out.println("Clicking "+i);
            wrapper.waitandscrollToElement(By.xpath("//a[@href='/pages/forms/?page_num=" + i + "']"));
            wrapper.clickElement(By.xpath("//a[@href='/pages/forms/?page_num=" + i + "']"));
            // Get the team data (name, year, win percentage) from the page
            List<String> name = wrapper.alist(By.xpath("//td[@class='name']"));
            List<String> year = wrapper.alist(By.xpath(" //td[@class='year']"));
            List<String> win = wrapper.alist(By.xpath("//td[contains(@class,'pct text')]"));
            // Iterate through the team data and filter based on win percentage (<= 0.4)
            for (int j = 0; j < name.size(); j++) {
                if (Float.parseFloat(win.get(j)) <= 0.4) {
                    HockeyTeam h = new HockeyTeam(name.get(j), win.get(j), Integer.parseInt(year.get(j)), Instant.now().getEpochSecond());
                    team.add(h);
                }
            }System.out.println("name");
        }
        System.out.println(team);
        try {
            String employeePrettyJson = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(team);
            System.out.println(employeePrettyJson);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }

        String userDir = System.getProperty("user.dir");

        //Writing JSON on a file
        try {
            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(new File(userDir + "\\src\\test\\resources\\hockey-team-data.json"), team);
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("testCase01 end");
    }

    @Test
    public void testCase02() throws InterruptedException, IOException {
        System.out.println("testCase02 start");
        driver.get("https://www.scrapethissite.com/pages/");
        //ObjectMapper mapper = new ObjectMapper();
        List<OscarWin> oscarWinMovie = new ArrayList<>();
        wrapper.waitForElement(By.xpath("//a[text()='Oscar Winning Films: AJAX and Javascript']"));
        wrapper.clickElement(By.xpath("//a[text()='Oscar Winning Films: AJAX and Javascript']"));
        List<String> years = wrapper.alist(By.xpath("//a[@class='year-link']"));
        // Loop through each year
        for (int i = 0; i < years.size(); i++) {
            String year = years.get(i);
            wrapper.waitForElement(By.xpath("//a[normalize-space(text())='" + year + "']"));
            wrapper.clickElement(By.xpath("//a[normalize-space(text())='" + year + "']"));
            Thread.sleep(4000);
            // Loop through the top 5 films for that year
            for (int j = 1; j <= 5; j++) {
                List<String> name = wrapper.alist(By.xpath("(//td[@class='film-title'])[" + j + "]"));
                List<String> nomination = wrapper.alist(By.xpath("(//td[@class='film-nominations'])[" + j + "]"));
                List<String> awards = wrapper.alist(By.xpath("(//td[@class='film-awards'])[" + j + "]"));
                List<WebElement> elements = driver.findElements(By.xpath("(//td[@class='film-best-picture'])[" + j + "]/i"));
                boolean isWinner = !elements.isEmpty();
                String movieTitle = name.get(0);
               String awardA = awards.get(0);
               String nominationN = nomination.get(0);
                OscarWin movie = new OscarWin(movieTitle, isWinner, Integer.parseInt(year.trim()),Instant.now().getEpochSecond(),nominationN,awardA); // Store year too
                oscarWinMovie.add(movie);
                System.out.println("movieTitle");
            }System.out.println("movieName");
        }

        String userDir = System.getProperty("user.dir");

        //Writing JSON on a file
//        try {
//            mapper.writerWithDefaultPrettyPrinter()
//                    .writeValue(new File(userDir + "\\src\\test\\resources\\oscar-winner-data.json"), oscarWinMovie);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//          // Write the OscarWin movie data to a JSON file in the output folder
           String fileName = "oscar-winner-data.json";
           File sourceFile = new File(fileName);
            File destinationDir = new File("output");
            if (!destinationDir.exists()) {
                destinationDir.mkdirs();
            }
            File destinationFile = new File(destinationDir, sourceFile.getName());
        mapper.writeValue(destinationFile, oscarWinMovie);

        Assert.assertTrue(destinationFile.exists(), "JSON file does not exist in output folder!");
        Assert.assertTrue(destinationFile.length() > 0, "JSON file is empty!");

        System.out.println("testCase02 End");
        }







    /*
     * TODO: Write your tests here with testng @Test annotation.
     * Follow `testCase01` `testCase02`... format or what is provided in instructions
     */


    /*
     * Do not change the provided methods unless necessary, they will help in automation and assessment
     */
    @BeforeTest
    public void startBrowser() {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        // NOT NEEDED FOR SELENIUM MANAGER
        // WebDriverManager.chromedriver().timeout(30).setup();

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
        wrapper = new Wrappers(driver);
    }

    @AfterTest
    public void endTest() {
        driver.close();
        driver.quit();

    }


}

class OscarWin {
    public String movieName;
    public boolean isWinner;
    public int year;
    public long scrapeTime;
    public String nomination;
    public String awards;

    public OscarWin(String movieName, boolean isWinner, int year,long scrapeTime, String nomination, String awards) {
        this.movieName = movieName;
        this.isWinner = isWinner;
        this.year = year;
        this.scrapeTime = scrapeTime;
        this.nomination = nomination;
        this.awards= awards;
    }
}

class HockeyTeam {
    public String name;
    public String win;
    public int year;
    public long scrapeTime;

    public HockeyTeam(String name, String win, int year, long scrapeTime) {
        this.name = name;
        this.win = win;
        this.year = year;
        this.scrapeTime = scrapeTime;
    }

}