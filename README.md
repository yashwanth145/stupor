# Flipkart live automation

Selenium 4 tests that drive the real site at [https://www.flipkart.com/](https://www.flipkart.com/). There is no local shop, mock site, or cloned catalog.

Payment entry, order placement, CAPTCHA solving, and OTP bypass are out of scope. Exchange flows stop before confirmation.

## Stack

- Java 17 or newer
- Selenium WebDriver 4
- TestNG
- Maven
- Page Object Model
- Extent Reports
- Log4j2
- Apache POI
- Google Chrome

## Layout

```
src/main/java/base          browser startup and TestNG base
src/main/java/pages         page objects
src/main/java/utilities     waits, Excel, prices, screenshots, evidence
src/main/java/listeners     Extent Reports and the execution summary
src/test/java/tests         integration, regression, and usability tests
src/test/resources          config.properties, testdata.xlsx, TestNG suites
reports/                    Extent HTML and execution-summary.md (after a run)
screenshots/                PNG captures from the run
logs/                       automation.log
```

## Setup

1. Install JDK 17+ and Maven.
2. Install Google Chrome, or download [Chrome for Testing](https://googlechromelabs.github.io/chrome-for-testing/) and set `chrome.binary` and `chromedriver.path` in `src/test/resources/config.properties`.
3. The project also looks for a local Chrome for Testing build under `tools/`.
4. Leave `session.cookie` empty unless you are using your own authorized Flipkart session. Do not store card, UPI, or banking data in the config file.

Headless Chrome is the default so `mvn clean test` can run unattended. Set `headless=false` in `config.properties`, or pass `-Dheadless=false`, to watch the browser.

## Run

From `flipkart-automation`:

```bash
mvn clean test
```

That runs the shortened live suite: five search checks, one comparison, two delivery PINs, one exchange check, two discount checks, five cart checks, checkout without payment, and order tracking. Regression and usability stay available as separate commands and are also capped at five cases each.

Individual suites:

```bash
mvn test -DsuiteXmlFile=src/test/resources/suites/product-search.xml
mvn test -DsuiteXmlFile=src/test/resources/suites/product-comparison.xml
mvn test -DsuiteXmlFile=src/test/resources/suites/product-availability.xml
mvn test -DsuiteXmlFile=src/test/resources/suites/exchange.xml
mvn test -DsuiteXmlFile=src/test/resources/suites/discount.xml
mvn test -DsuiteXmlFile=src/test/resources/suites/cart.xml
mvn test -DsuiteXmlFile=src/test/resources/suites/checkout.xml
mvn test -DsuiteXmlFile=src/test/resources/suites/orders.xml
mvn test -DsuiteXmlFile=src/test/resources/suites/integration.xml
mvn test -DsuiteXmlFile=src/test/resources/suites/regression.xml
mvn test -DsuiteXmlFile=src/test/resources/suites/usability.xml
```

Visible browser:

```bash
mvn test -DsuiteXmlFile=src/test/resources/suites/product-search.xml -Dheadless=false
```

## What the tests cover

| Area | Class |
| --- | --- |
| Product search | `tests.ProductSearchTest` |
| Product comparison | `tests.ProductComparisonTest` |
| Delivery availability | `tests.ProductAvailabilityTest` |
| Exchange eligibility | `tests.ExchangeEligibilityTest` |
| Discounts and offers | `tests.DiscountValidationTest` |
| Cart | `tests.CartIntegrationTest` |
| Checkout, no payment | `tests.CheckoutNavigationTest` |
| Order tracking | `tests.OrderTrackingTest` |
| Regression | `tests.RegressionTest` |
| Usability, including 1440 and 390 viewports | `tests.UsabilityTest` |

Search terms come from `src/test/resources/testdata.xlsx`. Catalog titles change, so assertions use category tokens such as `samsung` or `iphone` rather than a fixed SKU.

Regenerate the workbook with:

```bash
python3 scripts/generate_testdata.py
```

## Reports

After a run:

- `reports/Flipkart-Automation-Report.html` — Extent report with test id, module, expected result, actual result, status, timestamp, failure reason, and screenshots
- `reports/execution-summary.md` — totals, pass percentage, and module counts taken from that run
- `reports/comparison-*.html` — product comparison tables
- `screenshots/` — page captures
- `logs/automation.log`

Pass, fail, and skip counts in the summary are written by the listener. They are not filled in by hand.

## Safety limits

- PIN checks use Indian PIN codes against Flipkart's location box. They do not create an address.
- Exchange tests may select a brand or model that Flipkart itself lists. They do not confirm an exchange or type an IMEI.
- Cart tests click **Add to cart** only. If the live page shows **Buy now** and no Add to cart control, the cart and checkout tests record that and do not continue into purchase.
- Checkout may click **Place Order**, **Continue**, or **Deliver Here**, then stops at login, OTP, or payment fields.
- My Orders is skipped when Flipkart asks for login or OTP and `session.cookie` is empty.
