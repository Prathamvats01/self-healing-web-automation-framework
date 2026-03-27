package com.qa.core.element;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public final class ElementFactory {

    private ElementFactory() {}

    public static SmartElement create(WebDriver driver, By primary, By... fallbacks) {
        SmartElement el = SmartElement.of(driver, primary);
        for (By fb : fallbacks) el.withFallback(fb);
        return el;
    }

    public static SmartElement button(WebDriver driver, String dataTestId, String css, String text) {
        return SmartElement.of(driver, By.cssSelector("[data-test='" + dataTestId + "']"))
            .withFallback("css",  By.cssSelector(css))
            .withFallback("text", By.xpath("//button[normalize-space()='" + text + "']"))
            .withFallback("id",   By.id(dataTestId));
    }

    public static SmartElement input(WebDriver driver, String id, String name, String placeholder) {
        return SmartElement.of(driver, By.id(id))
            .withFallback("name",        By.name(name))
            .withFallback("placeholder", By.cssSelector("input[placeholder='" + placeholder + "']"))
            .withFallback("data-test",   By.cssSelector("[data-test='" + id + "']"));
    }

    public static SmartElement container(WebDriver driver, String id, String css) {
        return SmartElement.of(driver, By.id(id))
            .withFallback("css",       By.cssSelector(css))
            .withFallback("data-test", By.cssSelector("[data-test='" + id + "']"));
    }
}
