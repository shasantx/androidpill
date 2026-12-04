package com.aura.island

import android.app.Application
import com.aura.island.state.IslandStateManager

class AuraApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        IslandStateManager.getInstance(this)
    }
}
