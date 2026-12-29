package com.monetcarlos.monetsu.server;

import android.os.IBinder;
import android.os.Process;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * app_process children can outlive a framework (soft) reboot. Activity and
 * package manager proxies, registered observers and cached clients from the
 * previous system_server generation cannot be reused by those children.
 */
final class SystemServiceLifetime {
    private static final String TAG = "MonetSUSystemLifetime";
    private static final AtomicBoolean EXITING = new AtomicBoolean();
    // Keep the exact registered binder objects alive for this child's lifetime.
    private static final List<IBinder> WATCHED = new ArrayList<>();

    private SystemServiceLifetime() {}

    static boolean watch(String... names) {
        for (String name : names) {
            try {
                IBinder binder = ServiceManager.getService(name);
                if (binder == null || !binder.isBinderAlive()) {
                    exit(name);
                    return false;
                }
                binder.linkToDeath(() -> exit(name), 0);
                WATCHED.add(binder);
                if (!binder.isBinderAlive()) {
                    exit(name);
                    return false;
                }
            } catch (RemoteException | RuntimeException e) {
                Log.w(TAG, "Cannot register framework lifetime watcher: " + name, e);
                exit(name);
                return false;
            }
        }
        return true;
    }

    private static void exit(String name) {
        if (EXITING.compareAndSet(false, true)) {
            Log.w(TAG, "Framework service unavailable: " + name + "; retiring this process");
            // End only this app_process. The kernel releases its own lock and
            // descriptors. Do not delete a shared lock file, restart adbd, kill
            // other processes, or change user authorization.
            Process.killProcess(Process.myPid());
        }
    }
}
