package com.example.unveildoctor.di

import android.content.Context
import androidx.room.Room
import com.example.unveildoctor.data.local.dao.DoctorDao
import com.example.unveildoctor.data.local.database.DoctorDatabase
import com.example.unveildoctor.data.security.DoctorDatabaseKeyManager
import com.example.unveildoctor.data.security.SecurityManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDoctorDatabase(@ApplicationContext context: Context): DoctorDatabase {
        System.loadLibrary("sqlcipher")
        val passphrase = DoctorDatabaseKeyManager.getOrCreatePassphrase(context)
        val factory = SupportOpenHelperFactory(passphrase)

        return Room.databaseBuilder(
            context,
            DoctorDatabase::class.java,
            "unveil_doctor_encrypted.db"
        )
            .openHelperFactory(factory)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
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
