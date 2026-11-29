package com.example.campus_bike_rack_locator;

import android.os.Handler;
import android.os.Looper;

final class MinuteTicker
{

    private static final long INTERVAL_MS = 60_000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable action;
    private final Runnable loop = new Runnable()
    {
        @Override
        public void run()
        {
            action.run();
            handler.postDelayed(this, INTERVAL_MS);
        }
    };

    MinuteTicker(Runnable action)
    {
        this.action = action;
    }

    void start()
    {
        handler.removeCallbacks(loop);
        handler.postDelayed(loop, INTERVAL_MS);
    }

    void stop()
    {
        handler.removeCallbacks(loop);
    }
}