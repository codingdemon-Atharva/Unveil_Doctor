package com.example.unveildoctor.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.unveildoctor.data.local.dao.DoctorDao
import com.example.unveildoctor.data.local.entity.DoctorEntity

@Database(entities = [DoctorEntity::class], version = 1, exportSchema = false)
abstract class DoctorDatabase : RoomDatabase() {
    abstract fun doctorDao(): DoctorDao

    companion object {
        const val DATABASE_NAME = "unveil_doctor_database"
    }
}
