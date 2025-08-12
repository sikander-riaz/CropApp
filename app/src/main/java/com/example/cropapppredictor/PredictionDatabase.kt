import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.cropapppredictor.Converters



@Database(entities = [PredictionEntity::class], version = 1)
@TypeConverters(Converters::class)
abstract class PredictionDatabase : RoomDatabase() {
    abstract fun predictionDao(): PredictionDao
}
