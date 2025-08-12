package com.yatra.automation;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class YatraAutomationScript {

	public static void main(String[] args) throws InterruptedException {

		ChromeOptions chromeOptions = new ChromeOptions();
		chromeOptions.addArguments("--disable-notifications");
		WebDriver wd = new ChromeDriver(chromeOptions);
		WebDriverWait wait = new WebDriverWait(wd, Duration.ofSeconds(20));// synchronizing the webdriver!

		wd.get("https://www.yatra.com");
		
		wd.manage().window().maximize();
		
		
		ClosePopUp(wait);

		ClickingOnDepartureDate(wait);

		WebElement currentMonthWebElement = slecetTheMonthCalendar(wait, 0);
		WebElement nextMonthWebElement = slecetTheMonthCalendar(wait, 1);

		Thread.sleep(2000);

		String lowestPriceForCurrentMonth = getMeLowestPrice(currentMonthWebElement);

		String lowestPriceForNextMonth = getMeLowestPrice(nextMonthWebElement);
		System.out.println(lowestPriceForCurrentMonth);
		System.out.println(lowestPriceForNextMonth);
		
		compareTwoMonthsPrices(lowestPriceForCurrentMonth, lowestPriceForNextMonth);

	}

	public static void ClickingOnDepartureDate(WebDriverWait wait) {
		By departureDateButtonLocator = By.xpath("//div[@aria-label='Departure Date inputbox' and @role='button']");

		
		WebElement DepartureDateButton = wait
				.until(ExpectedConditions.elementToBeClickable(departureDateButtonLocator));
		DepartureDateButton.click();
	}

	public static void ClosePopUp(WebDriverWait wait) {
		By popupLocator=By.xpath("//div[contains(@class,\"style_popup\")][1]");
		

		try {
		WebElement popupElement=wait.until(ExpectedConditions.visibilityOfElementLocated(popupLocator));
		WebElement crossButton=popupElement.findElement(By.xpath(".//img[@alt='cross']"));
		crossButton.click();
		}
		catch (Exception e) {
			System.out.println("Popup not shown on the screen");
		}
	}

	public static String getMeLowestPrice(WebElement monthWebElement) {
		By pricelocator = By.xpath(".//span[contains(@class,'custom-day-content')]");
		List<WebElement> PriceList = monthWebElement.findElements(pricelocator);

		int lowestPrice = Integer.MAX_VALUE;
		WebElement priceElement = null;
		for (WebElement price : PriceList) {

			String priceString = price.getText();
			if (priceString.length() > 0) {
				priceString = priceString.replace("₹", "").replace(",", "");
				int priceInt = Integer.parseInt(priceString);
				if (priceInt < lowestPrice) {
					lowestPrice = priceInt;
					priceElement = price;
				}
			}
		}
		
		WebElement dateElement = priceElement.findElement(By.xpath(".//../.."));

		String result = dateElement.getAttribute("aria-label") + "--- Price is Rs" + lowestPrice;
		return result;
	}

	public static WebElement slecetTheMonthCalendar(WebDriverWait wait, int index) {
		By calendarMonthsLocator = By.xpath("//div[@class='react-datepicker__month-container']");
		List<WebElement> calendarMonthsList = wait
				.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(calendarMonthsLocator));
		// System.out.println(calendarMonthsList.size());
		WebElement monthCalendarWebelement = calendarMonthsList.get(index);
		return monthCalendarWebelement;

	}
	
	public static void compareTwoMonthsPrices(String CurrentMonthPrice, String nextMonthPrice) {
		int currentMonthRsIndex=CurrentMonthPrice.indexOf("Rs");
		int nextMonthRsIndex=nextMonthPrice.indexOf("Rs");
		
		String currentPrice=CurrentMonthPrice.substring(currentMonthRsIndex+2);
		String nextPrice=nextMonthPrice.substring(nextMonthRsIndex+2);
		
		int current=Integer.parseInt(currentPrice);
		int next=Integer.parseInt(nextPrice);
		
		if(current<next) {
			System.out.println("Lowest price of two months is: "+current);
		}
		else if(current==next) {
			System.out.println("Price is same for both month: "+current);
		}
		else
		{
			System.out.println("Lowest price of two months is: "+next);
		}
	}
  
}
