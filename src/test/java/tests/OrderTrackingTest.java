package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;
import pages.OrdersPage;
import utilities.ConfigReader;
import utilities.Evidence;

public class OrderTrackingTest extends BaseTest {
    @Test(description = "Read My Orders without placing a new order")
    public void existingOrdersOrEmptyAccount() {
        Evidence.id("TC-OR-01");
        Evidence.expected("My Orders opens for an authorized session and shows existing order status, delivery dates, or an empty-account message. No new order is placed. Login OTP and CAPTCHA are not bypassed.");
        OrdersPage orders = new OrdersPage(driver());
        String text = orders.open();
        boolean login = orders.loginWall() || driver().getCurrentUrl().toLowerCase().contains("login");
        Evidence.actual("URL: " + driver().getCurrentUrl() + " | Login wall: " + login + " | Page: " + text);
        if (login) {
            String reason = ConfigReader.get("session.cookie").isBlank()
                    ? "My Orders requires an authorized session. session.cookie is blank, so login was not attempted and OTP was not bypassed."
                    : "The supplied session cookie still landed on a login or OTP wall. OTP was not bypassed.";
            throw new SkipException(reason + " URL: " + driver().getCurrentUrl());
        }
        String lower = text.toLowerCase();
        boolean empty = lower.contains("no orders") || lower.contains("haven't placed") || lower.contains("no order");
        boolean hasOrder = lower.contains("order") && (lower.contains("delivered") || lower.contains("shipped")
                || lower.contains("delivery") || lower.contains("cancelled") || lower.contains("processing") || lower.contains("ordered"));
        Assert.assertTrue(empty || hasOrder, "Orders page did not show an order or an empty state. " + text);
    }
}
