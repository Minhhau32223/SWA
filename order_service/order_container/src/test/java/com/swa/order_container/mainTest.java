package com.swa.order_container;

import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

public class mainTest {

    public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();

        LauncherDiscoveryRequest request = org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder.request()
                .selectors(
                        selectClass(OrderApiE2ETest.class),
                        selectClass(OrderApplicationServiceIntegrationTest.class)
                )
                .build();

        Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);

        TestExecutionSummary summary = listener.getSummary();
        summary.printTo(new java.io.PrintWriter(System.out, true));

        if (summary.getFailures().isEmpty()) {
            System.out.println("\n✅ Tất cả các bài test đều PASSED!");
        } else {
            System.out.println("\n❌ Có lỗi xảy ra trong quá trình test:");
            summary.getFailures().forEach(failure -> {
                System.out.println(" - " + failure.getTestIdentifier().getDisplayName());
                System.out.println("   → " + failure.getException().getMessage());
            });
        }
    }
}
