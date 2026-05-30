package com.example.androidsemtwo

import android.app.Application
import com.example.androidsemtwo.di.DaggerAppComponent

class AndroidSemTwoApplication : Application() {
    val appComponent by lazy {
        DaggerAppComponent.factory().create(applicationContext)
    }
}
