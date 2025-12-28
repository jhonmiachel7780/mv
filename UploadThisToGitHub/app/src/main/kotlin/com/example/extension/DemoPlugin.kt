package com.example.extension

import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin
import android.content.Context

@CloudstreamPlugin
class DemoPlugin: Plugin() {
    override fun load(context: Context) {
        // Register the provider
        registerMainAPI(DemoProvider())
    }
}
