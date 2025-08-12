import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.example.cropapppredictor.PredictionResponse

class PredictionViewModel(private val repo: PredictionRepository) : ViewModel() {
    fun savePrediction(pred: PredictionResponse) {
        viewModelScope.launch { repo.save(pred) }
    }
    val predictions = repo.getAll()
}
