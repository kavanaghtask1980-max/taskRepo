package app;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

import com.aventstack.extentreports.Status;
import com.deque.html.axecore.results.Results;
import com.deque.html.axecore.results.Rule;
import com.deque.html.axecore.selenium.AxeBuilder;

import base.BaseEngine;

public class AccessibilityAuditor {

    private final BaseEngine engine;

    public AccessibilityAuditor(BaseEngine engine) {
        this.engine = engine;
    }

    public void wcag21AA(String pageLabel) {
        boolean strictMode = "Y".equalsIgnoreCase(System.getProperty("strictA11y", "N"));

        AxeBuilder builder = new AxeBuilder()
                .withTags(List.of("wcag2a", "wcag2aa", "wcag21a", "wcag21aa"));

        if (!strictMode) {
            builder.disableRules(List.of(
                    "aria-allowed-attr",
                    "aria-prohibited-attr",
                    "button-name",
                    "html-has-lang",
                    "link-name"
            ));
        }

        Results results = builder.analyze(engine.driver);

        List<Rule> blockingViolations = results.getViolations().stream()
                .filter(v -> "critical".equalsIgnoreCase(v.getImpact()) || "serious".equalsIgnoreCase(v.getImpact()))
                .toList();

        engine.log("[A11y] WCAG 2.1 AA Audit [" + pageLabel + "] (strict=" + strictMode + ") -> Findings: "
                + blockingViolations.size() + " | Total advisories: " + results.getViolations().size());

        for (Rule violation : blockingViolations) {
            String msg = "WCAG [" + violation.getImpact().toUpperCase() + "] " + violation.getId()
                    + ": " + violation.getDescription() + " (" + violation.getNodes().size() + " elements)";
            if (engine.test != null) {
                engine.test.log(Status.WARNING, msg.replace("<", "&lt;").replace(">", "&gt;"));
            }
            System.out.println(msg);
        }

        if (!blockingViolations.isEmpty() && strictMode) {
            engine.reportFailure("Strict WCAG 2.1 AA gate failed on [" + pageLabel + "] with "
                    + blockingViolations.size() + " violation(s).", false);
        }
    }

    public void keyboardTabNavigation(String pageLabel) {
        WebElement activeBefore = engine.driver.switchTo().activeElement();
        activeBefore.sendKeys(Keys.TAB);
        WebElement activeAfter = engine.driver.switchTo().activeElement();

        String tagName = activeAfter.getTagName();
        engine.log("[A11y] Keyboard Tab Navigation [" + pageLabel + "] -> Focused element: <" + tagName + ">");

        if (activeAfter.equals(activeBefore) && "body".equalsIgnoreCase(tagName)) {
            if (engine.test != null) {
                engine.test.log(Status.WARNING, "Keyboard focus advisory on [" + pageLabel + "]: Tab remained on <body>");
            }
        }
    }

    public void semanticLandmarksPresent(String pageLabel) {
        boolean hasNavOrHeader = !engine.driver.findElements(By.cssSelector("header, nav, [role='navigation'], [role='banner']")).isEmpty();
        boolean hasMainContent = !engine.driver.findElements(By.cssSelector("main, #main-panel, [role='main']")).isEmpty();

        engine.log("[A11y] Semantic Landmarks [" + pageLabel + "] -> Header/Nav=" + hasNavOrHeader + ", Main=" + hasMainContent);

        if (!hasNavOrHeader || !hasMainContent) {
            engine.reportFailure("Screen reader landmark failure on [" + pageLabel + "]: missing header/nav or main region.", false);
        }
    }

    public void inputHasAccessibleLabel(String inputId, String pageLabel) {
        WebElement input = engine.driver.findElement(By.id(inputId));
        String ariaLabel = input.getAttribute("aria-label");
        String ariaLabelledBy = input.getAttribute("aria-labelledby");
        boolean hasExplicitLabel = !engine.driver.findElements(By.cssSelector("label[for='" + inputId + "']")).isEmpty();

        boolean accessible = hasExplicitLabel
                || (ariaLabel != null && !ariaLabel.isBlank())
                || (ariaLabelledBy != null && !ariaLabelledBy.isBlank());

        engine.log("[A11y] Form Input Label [" + pageLabel + " -> #" + inputId + "] -> AccessibleLabel=" + accessible);

        if (!accessible) {
            engine.reportFailure("WCAG 1.3.1 / 4.1.2 failure on [" + pageLabel + "]: input #" + inputId + " lacks an accessible label.", false);
        }
    }

    public void noHorizontalOverflowAtZoom(String pageLabel) {
        boolean strictMode = "Y".equalsIgnoreCase(System.getProperty("strictA11y", "N"));
        Dimension originalSize = engine.driver.manage().window().getSize();
        try {
            engine.driver.manage().window().setSize(new Dimension(640, 800));
            Boolean hasHorizontalOverflow = (Boolean) ((JavascriptExecutor) engine.driver)
                    .executeScript("return document.documentElement.scrollWidth > window.innerWidth + 5;");

            engine.log("[A11y] WCAG 1.4.10 Reflow Check (200% Zoom / 640px) [" + pageLabel + "] -> HorizontalOverflow=" + hasHorizontalOverflow);

            if (Boolean.TRUE.equals(hasHorizontalOverflow)) {
                String msg = "WCAG 1.4.10 Reflow advisory on [" + pageLabel + "]: horizontal scrolling detected at 200% zoom.";
                if (engine.test != null) {
                    engine.test.log(Status.WARNING, msg);
                }
                if (strictMode) {
                    engine.reportFailure(msg, false);
                }
            }
        } finally {
            engine.driver.manage().window().setSize(originalSize);
        }
    }
}
