package com.example.unveildoctor.di

import android.content.Context
import androidx.room.Room
import com.example.unveildoctor.data.local.dao.DoctorDao
import com.example.unveildoctor.data.local.database.DoctorDatabase
import com.example.unveildoctor.data.security.SecurityManager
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
    fun provideDoctorDatabase(@ApplicationContext context: Context): DoctorDatabase {
        return Room.databaseBuilder(
            context,
            DoctorDatabase::class.java,
            DoctorDatabase.DATABASE_NAME
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideDoctorDao(database: DoctorDatabase): DoctorDao {
        return database.doctorDao()
    }

    @Provides
    @Singleton
    fun provideSecurityManager(): SecurityManager {
        return SecurityManager()
    }
}
