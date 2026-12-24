package com.tiffin.app

import android.app.Application
import com.tiffin.app.di.AppContainer

class TiffinApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
