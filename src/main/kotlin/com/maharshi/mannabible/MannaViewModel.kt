package com.maharshi.mannabible

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.maharshi.mannabible.manna.AppStateController
import com.maharshi.mannabible.manna.SharedPreferencesLocalStorage
import com.maharshi.mannabible.manna.SqliteBibleTextSource
import kotlinx.coroutines.launch

class MannaViewModel(application: Application) : AndroidViewModel(application) {
    val controller = AppStateController(
        bibleTextSource = SqliteBibleTextSource(application),
        localStorage = SharedPreferencesLocalStorage(application),
    )

    init {
        viewModelScope.launch { controller.start() }
    }
}
