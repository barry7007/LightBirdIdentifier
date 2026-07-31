package org.tensorflow.lite.examples.soundclassifier;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.ProcessLifecycleOwner;
import androidx.preference.PreferenceManager;

import org.tensorflow.lite.examples.soundclassifier.display.GrayscaleFilter;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

public class BaseActivity extends AppCompatActivity {
    // Tracks every open Activity so the process-level observer below can finish the
    // non-home ones when the whole app (not just one Activity) leaves the foreground.
    private static final List<WeakReference<BaseActivity>> openActivities = new ArrayList<>();
    private static boolean backgroundFinisherInstalled = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        applyTheme();
        GrayscaleFilter.recoverIfLeftOff(this);
        openActivities.add(new WeakReference<>(this));
        installBackgroundFinisher();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        openActivities.removeIf(ref -> ref.get() == this || ref.get() == null);
    }

    /**
     * Override to return true on the app's single "home" screen (the Listen screen).
     * Every other Activity gets finished when the app backgrounds, so reopening Chirp from
     * the launcher or Recents always lands back on Listen instead of wherever you left it.
     */
    protected boolean isHomeScreen() {
        return false;
    }

    private static void installBackgroundFinisher() {
        if (backgroundFinisherInstalled) return;
        backgroundFinisherInstalled = true;
        ProcessLifecycleOwner.get().getLifecycle().addObserver((LifecycleEventObserver) (source, event) -> {
            if (event != Lifecycle.Event.ON_STOP) return;
            for (WeakReference<BaseActivity> ref : new ArrayList<>(openActivities)) {
                BaseActivity activity = ref.get();
                if (activity != null && !activity.isHomeScreen() && !activity.isFinishing()) {
                    activity.finish();
                }
            }
        });
    }

    protected void applyTheme() {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        boolean highContrastTheme = sharedPreferences.getBoolean("theme", false);

        if (highContrastTheme) {
            setTheme(R.style.AppThemeHighContrast);
        } else {
            setTheme(R.style.AppTheme);
        }
    }
}
