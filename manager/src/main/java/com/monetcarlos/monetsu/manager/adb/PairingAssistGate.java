package com.monetcarlos.monetsu.manager.adb;

/** One explicit, short-lived assist action. Never holds the code or address. */
public final class PairingAssistGate {
    public static final long WINDOW_MS = 60_000L;
    public static final String SETTINGS_PACKAGE = "com.android.settings";
    public static final String CODE_ID = SETTINGS_PACKAGE + ":id/pairing_code";
    public static final String ADDRESS_ID = SETTINGS_PACKAGE + ":id/ip_addr";

    private long armedAt = -1;

    public void arm(long now) { armedAt = now; }
    public void cancel() { armedAt = -1; }

    public boolean isArmed(long now) {
        return armedAt >= 0 && now >= armedAt && now - armedAt < WINDOW_MS;
    }

    public boolean consume(long now, boolean optedIn, boolean trustedSettings,
                           boolean unlocked, boolean sameVisibleActiveWindow, boolean activeLocalPairing,
                           String packageName, String codeId, CharSequence code,
                           String addressId, CharSequence address, int localPort) {
        if (!isArmed(now) || !optedIn || !trustedSettings || !unlocked ||
                !sameVisibleActiveWindow || !activeLocalPairing ||
                !SETTINGS_PACKAGE.equals(packageName) || !CODE_ID.equals(codeId) ||
                !ADDRESS_ID.equals(addressId) || !isSixDigitCode(code) ||
                !matchesLocalPort(address, localPort)) return false;
        cancel();
        return true;
    }

    static boolean isSixDigitCode(CharSequence code) {
        if (code == null || code.length() != 6) return false;
        for (int i = 0; i < code.length(); i++) {
            char c = code.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    public static boolean matchesLocalPort(CharSequence address, int localPort) {
        return localPort >= 1 && localPort <= 65535 && addressPort(address) == localPort;
    }

    // AOSP Pair Device dialog shows IPv4:port. Unrecognized OEM layouts fall
    // back to manual entry rather than guessing a code or destination.
    static int addressPort(CharSequence address) {
        if (address == null || address.length() < 9 || address.length() > 21) return -1;
        String text = address.toString();
        int colon = text.indexOf(':');
        if (colon < 0 || colon != text.lastIndexOf(':')) return -1;
        String[] octets = text.substring(0, colon).split("\\.", -1);
        if (octets.length != 4) return -1;
        for (String octet : octets) if (decimal(octet, 3, 255) < 0) return -1;
        return decimal(text.substring(colon + 1), 5, 65535);
    }

    private static int decimal(String value, int maxDigits, int max) {
        if (value.isEmpty() || value.length() > maxDigits) return -1;
        int result = 0;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') return -1;
            result = result * 10 + c - '0';
        }
        return result <= max ? result : -1;
    }
}
