package pages;

import org.openqa.selenium.WebDriver;
import utilities.Evidence;
import utilities.Strings;

public class CheckoutPage extends BasePage {
    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public String advanceWithoutPayment() {
        StringBuilder observed = new StringBuilder();
        if (paymentFieldsVisible()) {
            observed.append("Payment fields were already visible. No card, UPI, CVV, or banking data was entered.");
            Evidence.step(observed.toString());
            return observed.toString();
        }
        boolean placed = clickLabel("Place Order", true);
        observed.append(placed ? "Clicked Place Order from the cart. " : "Place-order control was absent. ");
        useLatestWindow();
        dismissOverlays();
        for (int step = 0; step < 2; step++) {
            if (paymentFieldsVisible()) {
                observed.append("Stopped at payment entry. No payment data was entered.");
                break;
            }
            if (loginWall()) {
                observed.append("Stopped at the login or OTP wall. OTP was not entered and no account was created. URL: ")
                        .append(driver.getCurrentUrl());
                break;
            }
            observed.append("Stage text: ").append(Strings.clip(bodyText(), 350)).append(" ");
            boolean moved = clickLabel("Deliver Here", true) || clickLabel("CONTINUE", true) || clickLabel("Continue", true);
            if (!moved) {
                observed.append("No further Continue or Deliver Here control was used.");
                break;
            }
            observed.append("Moved forward without a payment action. ");
            useLatestWindow();
            dismissOverlays();
        }
        if (paymentFieldsVisible()) {
            observed.append("Payment boundary reached. No payment data was entered.");
        }
        Evidence.step(Strings.clip(observed.toString(), 500));
        return observed.toString();
    }

    public String summary() {
        return Strings.clip(bodyText(), 700);
    }
}
