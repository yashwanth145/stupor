# Test cases

Expected results below are the checks the suite performs on https://www.flipkart.com/. Pass, fail, and skip outcomes are produced only by a TestNG run and written to `reports/execution-summary.md`.

Search data lives in `src/test/resources/testdata.xlsx`. Product titles on Flipkart change, so the sheet stores a query and a token, not a fixed SKU.

## Product search

| ID | Steps | Expected result |
| --- | --- | --- |
| TC-HOME-01 | Open the homepage | Title identifies Flipkart and the search box is visible |
| TC001 | Search `Samsung Galaxy` | Results contain `samsung` and a price |
| TC002 | Search `Apple iPhone` | Results contain `iphone` and a price |
| TC003 | Search `HP Laptop` | Results contain `hp` and a price |
| TC004 | Search `Dell Laptop` | Results contain `dell` and a price |
| TC005 | Search `Wireless Headphones` | Results contain `headphone` and a price |
| TC-SG-01 | Type `iph` and do not submit | A suggestion contains `iphone` |
| TC-SR-EMPTY | Submit an empty query | The browser does not open a keyword results URL |
| TC-SR-BAD | Search `zzqqxxnonexistentitem987654` | No result title is that string. The empty state or the corrected results are recorded |
| TC-PDP-01 | Open the first Samsung Galaxy result | Name, price, rating, and highlights or specifications are visible |

## Product comparison

| ID | Steps | Expected result |
| --- | --- | --- |
| TC-CMP-01 | Open two Samsung Galaxy products | Brand, memory, storage, processor, display, battery, camera, rating, and price are compared where the page shows them. Differences are written to `reports/comparison-TC-CMP-01.html`. Flipkart Compare is used when the control exists |
| TC-CMP-02 | Open two HP Laptop products | Same comparison, written to `reports/comparison-TC-CMP-02.html` |

## Availability

| ID | PIN | Expected result |
| --- | --- | --- |
| TC-AV-01 | 560103 | Location suggestion is selected and the delivery section is captured |
| TC-AV-02 | 110001 | Location suggestion is selected and the delivery section is captured |
| TC-AV-03 | 000000 | No location suggestion is accepted |
| TC-AV-04 | 12345 | No location suggestion is accepted |

## Exchange

| ID | Steps | Expected result |
| --- | --- | --- |
| TC-EX-01 | Open a phone, enter PIN 560103, read the exchange block | The page shows an estimated value or an unavailability message. Nothing is confirmed |
| TC-EX-02 | If Flipkart lists a brand and model, select one offered option | Estimated value is recorded when shown. Confirm and payment controls are not used |

## Discounts

| ID | Steps | Expected result |
| --- | --- | --- |
| TC-DC-01 | Open a Samsung Galaxy product | Shown discount percent matches `round((MRP - selling) / MRP * 100)` within 1 point |
| TC-DC-02 | Read offer modules | Bank, coupon, EMI, and exchange text are captured from the live page |
| TC-DC-03 | Compare product offers with the cart | Offers are compared when Add to cart exists. Buy now is not clicked |

## Cart

| ID | Steps | Expected result |
| --- | --- | --- |
| TC-CT-01 | Add a product that exposes Add to cart | Cart shows the name and a price |
| TC-CT-02 | Increase quantity | The increase control works |
| TC-CT-03 | Decrease quantity | The decrease control works |
| TC-CT-04 | Remove the line | The line is gone or the cart is empty |
| TC-CT-05 | Add a headphone result and a laptop result | Both are represented and a rupee amount is visible |

## Checkout and orders

| ID | Steps | Expected result |
| --- | --- | --- |
| TC-CO-01 | From the cart, move into checkout | Summary or login is recorded. The run stops before payment. No order is placed |
| TC-OR-01 | Open My Orders | Existing orders or an empty account are read when a session exists. Otherwise the login wall is skipped and OTP is not bypassed |

## Regression

`tests.RegressionTest` repeats homepage, search, result fields, details, PIN 560103, price math, comparison, exchange text, discount text, cart, checkout-without-payment, and order tracking as `TC-RG-01` through `TC-RG-12`. It does not depend on the other test classes.

## Usability

| ID | Check |
| --- | --- |
| TC-US-01 | Homepage title and search box in the viewport |
| TC-US-02 | Search font size at least 12px |
| TC-US-03 | Cart plus Mobiles or Electronics |
| TC-US-04 | Product name and price |
| TC-US-05 | Product image natural width |
| TC-US-06 | Add to cart, Buy now, or Notify me is visible |
| TC-US-07 | Price and discount text are readable |
| TC-US-08 | Delivery section is visible |
| TC-US-09 | Invalid search does not present the nonsense string as a product title |
| TC-US-10 | Home link leaves the product URL |
| TC-US-11 | Desktop layout at 1440x1000 |
| TC-US-12 | Mobile layout at 390x844 |
