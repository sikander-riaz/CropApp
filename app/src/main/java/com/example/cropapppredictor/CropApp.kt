package com.example.cropapppredictor
import PredictionDao
import com.example.cropapppredictor.PredictionResponse
import android.app.Application


import androidx.room.Room



class PredictionRepository(predictionDao: PredictionDao) {

}

//class CropApp : Application() {
//    lateinit var repository: PredictionRepository
//        private set
//
//    override fun onCreate() {
//        super.onCreate()
//
//        val db = Room.databaseBuilder(
//            applicationContext,
//            PredictionDatabase::class.java,
//            "prediction_database"
//        ).build()
//
//        repository = PredictionRepository(db.predictionDao())
//    }
//}
class CropApp : Application() {
    lateinit var repository: PredictionRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val db = Room.databaseBuilder(
            applicationContext,
            PredictionDatabase::class.java,
            "prediction_database"
        ).build()
        repository = PredictionRepository(db.predictionDao())
    }
}
