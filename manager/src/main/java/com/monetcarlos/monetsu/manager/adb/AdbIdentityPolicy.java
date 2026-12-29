package com.monetcarlos.monetsu.manager.adb;

/** Recovery of an installed ADB identity always requires an explicit pairing action. */
final class AdbIdentityPolicy {
    private AdbIdentityPolicy() {}

    @FunctionalInterface
    interface KeyOperation<T> {
        T run() throws Exception;
    }

    static final class UnusableIdentityException extends Exception {
        UnusableIdentityException(String message) { super(message); }
        UnusableIdentityException(String message, Throwable cause) { super(message, cause); }
    }

    static <T> T loadOrCreate(boolean explicitPairing,
                              KeyOperation<T> loadExisting,
                              KeyOperation<T> createAndPersist) throws Exception {
        try {
            T existing = loadExisting.run();
            if (existing != null) return existing;
        } catch (UnusableIdentityException error) {
            if (!explicitPairing) throw error;
            // Only proven unusability is recoverable. All other failures propagate.
        }
        if (!explicitPairing) throw new UnusableIdentityException("No saved ADB identity");
        T created = createAndPersist.run();
        if (created == null) throw new IllegalStateException("ADB identity was not persisted");
        return created;
    }
}
