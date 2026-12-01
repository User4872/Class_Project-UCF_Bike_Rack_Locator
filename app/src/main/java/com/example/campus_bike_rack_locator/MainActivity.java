package com.example.campus_bike_rack_locator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback
{
    private static final LatLng CAMPUS = new LatLng(28.6024, -81.2001);

    private GoogleMap map;
    private RackMarkers rackMarkers;
    private QuerySnapshot lastSnapshot;
    private boolean firstLaunch;
    private ListenerRegistration racksListener;
    private final MinuteTicker ticker = new MinuteTicker(this::redraw);

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        firstLaunch = savedInstanceState == null;

        findViewById(R.id.btnProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
        findViewById(R.id.btnSearch).setOnClickListener(v ->
                startActivity(new Intent(this, SearchActivity.class)));

        FragmentManager fm = getSupportFragmentManager();
        SupportMapFragment mapFragment = (SupportMapFragment) fm.findFragmentById(R.id.map);
        if (mapFragment != null)
        {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap)
    {
        map = googleMap;
        rackMarkers = new RackMarkers(this, map);
        if (firstLaunch)
        {
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(CAMPUS, 16f));
        }
        map.getUiSettings().setMapToolbarEnabled(false);

        map.setOnMarkerClickListener(marker ->
        {
            Object id = marker.getTag();
            if (id instanceof String) {
                Intent intent = new Intent(this, OccupancyActivity.class);
                intent.putExtra(OccupancyActivity.EXTRA_RACK_ID, (String) id);
                intent.putExtra(OccupancyActivity.EXTRA_RACK_NAME, marker.getTitle());
                startActivity(intent);
            }
            return true;
        });

        startListening();
    }

    @Override
    protected void onStart()
    {
        super.onStart();
        if (map != null) startListening();
        ticker.start();
    }

    @Override
    protected void onStop()
    {
        super.onStop();
        stopListening();
        ticker.stop();
    }

    private void startListening()
    {
        if (racksListener != null) return;
        racksListener = FirebaseFirestore.getInstance()
                .collection("racks")
                .addSnapshotListener((snapshot, error) ->
                {
                    if (error != null)
                    {
                        Toast.makeText(this, "Could not load bike racks.",
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (snapshot != null)
                    {
                        lastSnapshot = snapshot;
                        redraw();
                    }
                });
    }

    private void stopListening()
    {
        if (racksListener != null)
        {
            racksListener.remove();
            racksListener = null;
        }
    }

    private void redraw()
    {
        if (rackMarkers != null && lastSnapshot != null) rackMarkers.sync(lastSnapshot);
    }
}