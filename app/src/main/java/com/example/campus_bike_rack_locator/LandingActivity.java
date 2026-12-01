package com.example.campus_bike_rack_locator;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.GoogleMapOptions;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;

/**
 * Landing Page: the app title and Log In / Sign Up buttons over a live preview of the campus map
 */
public class LandingActivity extends AppCompatActivity implements OnMapReadyCallback
{
    private static final LatLng CAMPUS = new LatLng(28.6024, -81.2001);
    private static final String MAP_TAG = "landing_map";

    private RackMarkers rackMarkers;
    private QuerySnapshot lastSnapshot;
    private ListenerRegistration racksListener;
    private boolean mapReady;
    private final MinuteTicker ticker = new MinuteTicker(this::redraw);

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        //If they are sign in keep them sign in.
        if (new BikeRackRepository().isLoggedIn())
        {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        findViewById(R.id.to_login_button).setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));
        findViewById(R.id.to_signup_button).setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class)));

        FragmentManager fm = getSupportFragmentManager();
        SupportMapFragment mapFragment = (SupportMapFragment) fm.findFragmentByTag(MAP_TAG);
        if (mapFragment == null)
        {
            GoogleMapOptions options = new GoogleMapOptions()
                    .liteMode(false)
                    .mapToolbarEnabled(false)
                    .camera(CameraPosition.fromLatLngZoom(CAMPUS, 15.5f));
            mapFragment = SupportMapFragment.newInstance(options);
            fm.beginTransaction().replace(R.id.landingMapContainer, mapFragment, MAP_TAG).commit();
        }
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap)
    {
        rackMarkers = new RackMarkers(this, googleMap);
        googleMap.getUiSettings().setMapToolbarEnabled(false);
        googleMap.setOnMapClickListener(latLng -> { });
        googleMap.setOnMarkerClickListener(marker -> true);
        mapReady = true;
        startListening();
    }

    @Override
    protected void onStart()
    {
        super.onStart();
        if (mapReady) startListening();
        ticker.start();
    }

    @Override
    protected void onStop()
    {
        super.onStop();
        if (racksListener != null)
        {
            racksListener.remove();
            racksListener = null;
        }
        ticker.stop();
    }

    private void startListening()
    {
        if (racksListener != null) return;
        // Racks are readable without signing in
        racksListener = FirebaseFirestore.getInstance().collection("racks")
                .addSnapshotListener((snapshot, error) ->
                {
                    if (error != null || snapshot == null)
                    {
                        return;
                    }
                    lastSnapshot = snapshot;
                    redraw();
                });
    }

    private void redraw()
    {
        if (rackMarkers != null && lastSnapshot != null) rackMarkers.sync(lastSnapshot);
    }
}