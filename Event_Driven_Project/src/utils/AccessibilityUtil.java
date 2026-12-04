package utils;

import javax.swing.JComponent;
import javax.accessibility.AccessibleContext;

/** Small helper for readable names and descriptions in assistive technology. */
public final class AccessibilityUtil {
    private AccessibilityUtil() {
    }

    public static void describe(JComponent component, String name, String description) {
        AccessibleContext context = component.getAccessibleContext();
        if (context != null) {
            context.setAccessibleName(name);
            context.setAccessibleDescription(description);
        }
        if (description != null && !description.trim().isEmpty()) {
            component.setToolTipText(description);
        }
    }
}
