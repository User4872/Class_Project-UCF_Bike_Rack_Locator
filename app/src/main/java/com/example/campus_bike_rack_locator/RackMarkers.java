package com.example.campus_bike_rack_locator;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

final class RackMarkers
{

    private final Context context;
    private final GoogleMap map;
    private final Map<String, Marker> markers = new HashMap<>();
    private final Map<Integer, BitmapDescriptor> iconCache = new HashMap<>();

    RackMarkers(Context context, GoogleMap map)
    {
        this.context = context;
        this.map = map;
    }

    void sync(QuerySnapshot snapshot)
    {
        long now = System.currentTimeMillis();
        Set<String> seen = new HashSet<>();

        for (DocumentSnapshot doc : snapshot.getDocuments())
        {
            Double lat = doc.getDouble("latitude");
            Double lng = doc.getDouble("longitude");
            if (lat == null || lng == null) {
                continue;
            }

            Timestamp ts = doc.getTimestamp("lastReportAt",
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE);
            long reportedAt = ts == null ? 0 : ts.toDate().getTime();
            RackStatus status = ResetSchedule.effectiveStatus(
                    RackStatus.fromKey(doc.getString("currentStatus")), reportedAt, now);

            String id = doc.getId();
            String name = doc.getString("name");
            LatLng position = new LatLng(lat, lng);
            BitmapDescriptor icon = iconFor(status);

            Marker marker = markers.get(id);
            if (marker == null)
            {
                marker = map.addMarker(new MarkerOptions()
                        .position(position)
                        .title(name)
                        .icon(icon)
                        .anchor(0.5f, 0.5f));
                if (marker != null)
                {
                    marker.setTag(id);
                    markers.put(id, marker);
                }
            }
            else
            {
                marker.setPosition(position);
                marker.setTitle(name);
                marker.setIcon(icon);
            }
            seen.add(id);
        }

        Iterator<Map.Entry<String, Marker>> it = markers.entrySet().iterator();
        while (it.hasNext())
        {
            Map.Entry<String, Marker> entry = it.next();
            if (!seen.contains(entry.getKey()))
            {
                entry.getValue().remove();
                it.remove();
            }
        }
    }

    private BitmapDescriptor iconFor(RackStatus status)
    {
        int color = status == null ? RackStatus.NO_DATA_COLOR : status.color;
        BitmapDescriptor icon = iconCache.get(color);
        if (icon == null)
        {
            icon = BitmapDescriptorFactory.fromBitmap(makeDot(color));
            iconCache.put(color, icon);
        }
        return icon;
    }

    private Bitmap makeDot(int color)
    {
        float density = context.getResources().getDisplayMetrics().density;
        int size = (int) (28 * density);
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float radius = size / 2f;

        paint.setColor(Color.WHITE);
        canvas.drawCircle(radius, radius, radius, paint);
        paint.setColor(color);
        canvas.drawCircle(radius, radius, radius - 3 * density, paint);
        return bitmap;
    }
}