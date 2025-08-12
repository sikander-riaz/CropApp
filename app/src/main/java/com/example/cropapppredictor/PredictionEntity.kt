import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.cropapppredictor.Converters
@Entity(tableName = "predictions")
@TypeConverters(Converters::class)
data class PredictionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val predicted_category: String,
    val confidence: Double,
    val class_probabilities: Map<String, Double>
)
