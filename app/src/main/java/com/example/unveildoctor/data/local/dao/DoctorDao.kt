package com.example.unveildoctor.data.local.dao

import androidx.room.*
import com.example.unveildoctor.data.local.entity.DoctorEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DoctorDao {
    @Query("SELECT * FROM doctors WHERE email = :email LIMIT 1")
    suspend fun getDoctorByEmail(email: String): DoctorEntity?

    @Query("SELECT * FROM doctors WHERE id = :id LIMIT 1")
    suspend fun getDoctorById(id: Long): DoctorEntity?

    @Query("SELECT * FROM doctors LIMIT 1")
    fun observeCurrentDoctor(): Flow<DoctorEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoctor(doctor: DoctorEntity): Long

    @Update
    suspend fun updateDoctor(doctor: DoctorEntity)

    @Query("DELETE FROM doctors")
    suspend fun clearAll()
}
