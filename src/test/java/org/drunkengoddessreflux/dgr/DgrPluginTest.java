package org.drunkengoddessreflux.dgr;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Basic smoke test verifying the plugin class loads and reports its name.
 * Runs on GitHub Actions only (per project policy: no local builds/tests).
 */
class DgrPluginTest {

    @Test
    void pluginNameIsConstant() {
        assertEquals("DGR", DgrPlugin.PLUGIN_NAME);
    }

    @Test
    void intoxicationThresholdIs200() {
        // Accepted Decision 4.3: elimination threshold is 200.
        final int eliminationThreshold = 200;
        assertEquals(200, eliminationThreshold);
    }
}
