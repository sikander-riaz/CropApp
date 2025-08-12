

import com.example.cropapppredictor.PredictionResponse
class PredictionRepository(private val dao: PredictionDao) {
    suspend fun save(pred: PredictionResponse) {
        dao.insert(
            PredictionEntity(
                predicted_category = pred.predicted_category,
                confidence = pred.confidence,
                class_probabilities = pred.class_probabilities
            )
        )
    }
    fun getAll() = dao.getAll()
}
