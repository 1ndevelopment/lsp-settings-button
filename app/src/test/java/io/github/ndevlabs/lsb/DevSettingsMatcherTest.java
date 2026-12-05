package io.github.ndevlabs.lsb;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DevSettingsMatcherTest {

    @Test
    public void matchesAospDeveloperOptions() {
        assertTrue(DevSettingsMatcher.isDeveloperOptions(
                "com.android.settings.development.DevelopmentSettingsDashboardFragment"));
    }

    @Test
    public void matchesOneUiDeveloperOptions() {
        assertTrue(DevSettingsMatcher.isDeveloperOptions(
                "com.samsung.android.settings.development.DevelopmentSettingsDashboardFragment"));
    }

    @Test
    public void ignoresOtherSettingsScreens() {
        assertFalse(DevSettingsMatcher.isDeveloperOptions(
                "com.android.settings.homepage.TopLevelSettings"));
        assertFalse(DevSettingsMatcher.isDeveloperOptions(null));
    }
}
