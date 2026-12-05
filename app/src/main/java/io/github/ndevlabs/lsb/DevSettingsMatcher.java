package io.github.ndevlabs.lsb;

final class DevSettingsMatcher {

    private DevSettingsMatcher() {
    }

    /**
     * Developer options is hosted by {@code DevelopmentSettingsDashboardFragment} on AOSP and by a
     * class of the same name (or a vendor subclass) on OneUI, so match on the name fragment.
     */
    static boolean isDeveloperOptions(String fragmentClassName) {
        return fragmentClassName != null && fragmentClassName.contains("DevelopmentSettings");
    }
}
