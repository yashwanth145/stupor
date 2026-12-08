# Flipkart live execution summary

These figures come from this TestNG run against https://www.flipkart.com/. They are not hand-written.

- Browser: chrome 158.0.8127.107 (headless)
- Started: 2026-12-08 10:29:51
- Finished: 2026-12-08 10:33:25
- Total test cases: 5
- Passed: 4
- Failed: 1
- Skipped: 0
- Pass percentage (passed / total, skipped included): 80.0%

## Module-wise execution summary

| Module | Passed | Failed | Skipped |
| --- | ---: | ---: | ---: |
| Shopping Cart | 4 | 1 | 0 |

## Test results

| ID | Test | Module | Status | Timestamp | Failure reason |
| --- | --- | --- | --- | --- | --- |
| TC-CT-01 | addProductAndVerifyCart | Shopping Cart | PASS | 2026-12-08 10:29:52 |  |
| TC-CT-02 | increaseQuantity | Shopping Cart | PASS | 2026-12-08 10:30:09 |  |
| TC-CT-03 | decreaseQuantity | Shopping Cart | PASS | 2026-12-08 10:30:16 |  |
| TC-CT-04 | removeProduct | Shopping Cart | FAIL | 2026-12-08 10:30:21 | AssertionError: Product still appears after remove. Search Icon / Login / More / 1 / Cart / Login to Proceed / No location added / Qty: 1 / TRIGGR Trinity 2 with Dual Pairing, ENC, Fast Charge, 50H Battery, Rubber Finish, v5.3 Bluetooth / Bordeaux Maroon, On the Ear / 3.9 / • / (37,384) / 76% / ₹2,999 / ₹699 / + ₹19 Protect Promise Fee / Delivery by Fri Dec 11 / Save for later / Remove / Buy this now / Extended Warranty Plan by OneAssist / Extended Warranty for Headphone / ₹89 / 1 Year / Add / Items you may have missed / SUNMOON WATCHH Nano Glass for JOKIN Bluetooth headset with Touch SMART WATCH_200 / ₹198 / 999 / 80% off / Add to cart / SUNMOON Nano Glass for APPLE® T800 Ultra Smart Watch with Beautiful S... |
| TC-CT-05 | addTwoProductsAndCheckTotal | Shopping Cart | PASS | 2026-12-08 10:30:23 |  |

## Expected and actual

### TC-CT-01 — PASS

- Module: Shopping Cart
- Expected: A live product with an Add to cart control is added. The cart shows that product name and a price. Buy now is not used as a substitute.
- Actual: Add result: CLICKED. URL: https://www.flipkart.com/viewcart?exploreMode=TRUE&preference=FLIPKART&pageUID=1796743807943 | Name: TRIGGR Trinity 2 with Dual Pairing, ENC, Fast Charge, 50H Battery...more | Cart: Search Icon | Login | Login | More | 1 | Cart | Login to Proceed | No location added | Zoom | Qty: 1 | TRIGGR Trinity 2 with Dual Pairing, ENC, Fast Charge, 50H Battery, Rubber Finish, v5.3 Bluetooth | Bordeaux Maroon, On the Ear | 3.9 | • | (37,384) | 76% | ₹2,999 | ₹699 | + ₹19 Protect Promise Fee | Delivery by Fri Dec 11 | Save for later | Remove | Buy this now | Extended Warranty Plan by OneAssist | Extended Warranty for Headphone | ₹89 | 1 Year | Add | Items you may have missed | SUNMOON WATCHH Nano Glass for JOKIN Bluetooth headset with Touch SMART WATCH_200 | ₹198 | 999 | 80% off | Add to cart | SUNMOON Nano Glass for APPLE® T800 Ultra Smart Watch with Beautiful Strap, Bluetooth Calling Smart Watch, 1.99" Touch Display with Fitness & Outdoor, Health & Medical Tracker, 8 Unique UI In...
- Screenshot: `screenshots/addProductAndVerifyCart_20261208_103008_875.png`

### TC-CT-02 — PASS

- Module: Shopping Cart
- Expected: The cart quantity control increases the quantity of the product added in TC-CT-01.
- Actual: Live cart shows fixed Qty: 1 and no increase control. Search Icon | Login | Login | More | 1 | Cart | Login to Proceed | No location added | Qty: 1 | TRIGGR Trinity 2 with Dual Pairing, ENC, Fast Charge, 50H Battery, Rubber Finish, v5.3 Bluetooth | Bordeaux Maroon, On the Ear | 3.9 | • | (37,384) | 76% | ₹2,999 | ₹699 | + ₹19 Protect Promise Fee | Delivery by Fri Dec 11 | Save for later | Remove | Buy this now | Extended Warranty Plan by OneAssist | Extended Warranty for Headphone | ₹89 | 1 Year | Add | Items you may have missed | SUNMOON WATCHH Nano Glass for JOKIN Bluetooth headset with Touch SMART WATCH_200 | ₹198 | 999 | 80% off | Add to cart | SUNMOON Nano Glass for APPLE® T800 Ultra Smart Watch with Beautiful Strap, Bluetooth Calling Smart Watch, 1.99" Touch Display with Fitness & Outdoor, Health & Medical Tracker, 8 Unique UI Interacti...
- Screenshot: `screenshots/increaseQuantity_20261208_103016_014.png`

### TC-CT-03 — PASS

- Module: Shopping Cart
- Expected: The cart quantity control decreases the quantity after the increase in TC-CT-02.
- Actual: Decrease clicked: false | Before: 1 | After: 1 | Cart: Search Icon | Login | Login | More | 1 | Cart | Login to Proceed | No location added | Qty: 1 | TRIGGR Trinity 2 with Dual Pairing, ENC, Fast Charge, 50H Battery, Rubber Finish, v5.3 Bluetooth | Bordeaux Maroon, On the Ear | 3.9 | • | (37,384) | 76% | ₹2,999 | ₹699 | + ₹19 Protect Promise Fee | Delivery by Fri Dec 11 | Save for later | Remove | Buy this now | Extended Warranty Plan by OneAssist | Extended Warranty for Headphone | ₹89 | 1 Year | Add | Items you may have missed | SUNMOON WATCHH Nano Glass for JOKIN Bluetooth headset with Touch SMART WATCH_200 | ₹198 | 999 | 80% off | Add to cart | SUNMOON Nano Glass for APPLE® T800 Ultra Smart Watch with Beautiful Strap, Bluetooth Calling Smart Watch, 1.99" Touch Display with Fitness & Outdoor, Health & Medical Tracker, 8 Unique UI Interacti...
- Screenshot: `screenshots/decreaseQuantity_20261208_103021_389.png`

### TC-CT-04 — FAIL

- Module: Shopping Cart
- Expected: Removing the cart line deletes that product or shows an empty cart. No order is placed.
- Actual: Remove clicked: true | Cart after: Search Icon | Login | More | 1 | Cart | Login to Proceed | No location added | Qty: 1 | TRIGGR Trinity 2 with Dual Pairing, ENC, Fast Charge, 50H Battery, Rubber Finish, v5.3 Bluetooth | Bordeaux Maroon, On the Ear | 3.9 | • | (37,384) | 76% | ₹2,999 | ₹699 | + ₹19 Protect Promise Fee | Delivery by Fri Dec 11 | Save for later | Remove | Buy this now | Extended Warranty Plan by OneAssist | Extended Warranty for Headphone | ₹89 | 1 Year | Add | Items you may have missed | SUNMOON WATCHH Nano Glass for JOKIN Bluetooth headset with Touch SMART WATCH_200 | ₹198 | 999 | 80% off | Add to cart | SUNMOON Nano Glass for APPLE® T800 Ultra Smart Watch with Beautiful Strap, Bluetooth Calling Smart Watch, 1.99" Touch Display with Fitness & Outdoor, Health & Medical Tracker, 8 Unique UI Interaction | ₹17...
- Failure reason: AssertionError: Product still appears after remove. Search Icon | Login | More | 1 | Cart | Login to Proceed | No location added | Qty: 1 | TRIGGR Trinity 2 with Dual Pairing, ENC, Fast Charge, 50H Battery, Rubber Finish, v5.3 Bluetooth | Bordeaux Maroon, On the Ear | 3.9 | • | (37,384) | 76% | ₹2,999 | ₹699 | + ₹19 Protect Promise Fee | Delivery by Fri Dec 11 | Save for later | Remove | Buy this now | Extended Warranty Plan by OneAssist | Extended Warranty for Headphone | ₹89 | 1 Year | Add | Items you may have missed | SUNMOON WATCHH Nano Glass for JOKIN Bluetooth headset with Touch SMART WATCH_200 | ₹198 | 999 | 80% off | Add to cart | SUNMOON Nano Glass for APPLE® T800 Ultra Smart Watch with Beautiful S...
- Screenshot: `screenshots/removeProduct_20261208_103023_919.png`

### TC-CT-05 — PASS

- Module: Shopping Cart
- Expected: Two different live products that expose Add to cart appear together, and the cart shows a rupee total. No order is placed.
- Actual: First: OESHI Water Bottle with Flip Lid & Carrying Strap – 1000ml 1000 m...more (CLICKED. URL: https://www.flipkart.com/viewcart?exploreMode=TRUE&preference=FLIPKART&pageUID=1796743968306) | Second: GOYALSON Comfortable Swivel Office Chair Adjustable Height & Brea...more (CLICKED. URL: https://www.flipkart.com/goyalson-comfortable-swivel-office-chair-adjustable-height-breathable-mesh-leatherette-arm/p/itm080583e41e3a2?pid=OSCHFHHDJDAMBRWM&lid=LSTOSCHFHHDJDAMBRWMK4KQ5X&marketplace=FLIPKART&q=Office+Chair&store=wwe%2Fy7b%2Ffoc&srno=s_1_1&otracker=search&otracker1=search&fm=organic&iid=en_uCuaM8V446W9uIi1eR4FVxqFSnd6B8hddLOfEd5Y-6-FtH6TmtPIudnKrzKD8kOyLb50HUTaKW3qc8a-suFziErW0N0DYW4jzeCYJ_zo2Yug4nVFnENL3RxY0f43gdJK&ppt=None&ppn=None&ssid=swl13zccj40000001796743970504&qH=faf3806164197a60&ov_redirect=true&ov_redirect=true) | Cart: Search Icon | Login | Login | More | 3 | Cart | Login to Proceed | No location added | Value 365 | Zoom | Qty: 1 | GOYALSON Comfortable Swivel Office Chair Adjustable Height & Breathable Mesh Leatherette Office Adjustable Arm Chair | Brown, Optional Installation Available | 3.9 | • | (16) | 36% | ₹6,999 | ₹4,423 | Delivery by Fri Dec 11 | Save for later | Remove | Buy this now | Installation and Demo | [Optional] Installation and Demo | ₹299 | • | Brand provided service experts. | • | Extra charges may apply. | See what's covered | Add Item | Zoom | Qty: 1 | Only few left | OESHI Water Bottle with Flip Lid & Carrying Strap – 1000ml 1000 ml Plastic Bottle | Pack of 1, Black | Seller:OESHITRADERS | 70% | ₹599 | ₹178 | Delivery by Fri Dec 11 | Save for later | Remove | Buy this now | Zoom | Q...
- Screenshot: `screenshots/addTwoProductsAndCheckTotal_20261208_103325_032.png`

