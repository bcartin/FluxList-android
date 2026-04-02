package com.garsontech.fluxlist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.garsontech.fluxlist.data.sync.SyncManager
import com.garsontech.fluxlist.ui.navigation.FluxListNavGraph
import com.garsontech.fluxlist.ui.theme.FluxListTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var syncManager: SyncManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        lifecycle.addObserver(LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        syncManager.pullFromFirestore()
                    } catch (_: Exception) {}
                }
            }
        })

        setContent {
            FluxListTheme {
                FluxListNavGraph()
            }
        }
    }
}
