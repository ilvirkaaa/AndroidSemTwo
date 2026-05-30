package com.example.androidsemtwo.di

import android.content.Context
import com.example.androidsemtwo.MainActivity
import com.example.androidsemtwo.messaging.BooksMessagingService
import dagger.BindsInstance
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [AppModule::class])
interface AppComponent {
    fun inject(activity: MainActivity)

    fun inject(service: BooksMessagingService)

    @Component.Factory
    interface Factory {
        fun create(
            @BindsInstance
            @ApplicationContext
            context: Context,
        ): AppComponent
    }
}
