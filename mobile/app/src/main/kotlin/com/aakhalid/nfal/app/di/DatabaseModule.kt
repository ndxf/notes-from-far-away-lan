package com.aakhalid.nfal.app.di

import android.content.Context
import androidx.room.Room
import com.aakhalid.nfal.app.data.local.NfalDatabase
import com.aakhalid.nfal.app.data.local.NoteDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NfalDatabase =
        Room.databaseBuilder(context, NfalDatabase::class.java, "nfal.db")
            .fallbackToDestructiveMigration()   // dev convenience; add migrations for production
            .build()

    @Provides
    fun provideNoteDao(db: NfalDatabase): NoteDao = db.noteDao()
}
