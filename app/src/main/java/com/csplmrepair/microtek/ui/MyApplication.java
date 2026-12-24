package com.csplmrepair.microtek.ui;

import android.app.Application;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import com.csplmrepair.microtek.data.local.SharedPere;


public class MyApplication extends Application {

    private static MyApplication instance;

    private ConnectivityManager connectivityManager;
    private ConnectivityManager.NetworkCallback networkCallback;

    private boolean isConnected = false;

    // 🔥 Listener
    public interface NetworkListener {
        void onNetworkAvailable();
        void onNetworkLost();
    }

    private NetworkListener networkListener;

    public static MyApplication getInstance() {
        return instance;
    }

    public void setNetworkListener(NetworkListener listener) {
        this.networkListener = listener;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;

        SharedPere.Companion.getInstance(this);

        registerNetworkCallback();
    }

    private void registerNetworkCallback() {

        connectivityManager =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        // Get current state immediately
        Network activeNetwork = connectivityManager.getActiveNetwork();
        NetworkCapabilities caps =
                connectivityManager.getNetworkCapabilities(activeNetwork);

        isConnected = caps != null &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);

        networkCallback = new ConnectivityManager.NetworkCallback() {

            @Override
            public void onAvailable(Network network) {
                isConnected = true;

                if (networkListener != null) {
                    networkListener.onNetworkAvailable(); //  notify
                }
            }

            @Override
            public void onLost(Network network) {
                isConnected = false;

                if (networkListener != null) {
                    networkListener.onNetworkLost();
                }
            }
        };

        connectivityManager.registerDefaultNetworkCallback(networkCallback);
    }

    public boolean isInternetAvailable() {
        return isConnected;
    }

    @Override
    public void onTerminate() {
        super.onTerminate();

        if (connectivityManager != null && networkCallback != null) {
            connectivityManager.unregisterNetworkCallback(networkCallback);
        }
    }
}