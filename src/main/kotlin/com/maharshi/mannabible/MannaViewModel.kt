package com.maharshi.mannabible

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.maharshi.mannabible.manna.AppStateController
import com.maharshi.mannabible.manna.BundledBibleTextSource
import com.maharshi.mannabible.manna.SharedPreferencesLocalStorage
import kotlinx.coroutines.launch

class MannaViewModel(application: Application) : AndroidViewModel(application) {
    val controller = AppStateController(
        bibleTextSource = BundledBibleTextSource {
            application.assets.open(BundledBibleTextSource.ASSET_PATH)
        },
        localStorage = SharedPreferencesLocalStorage(application),
    )

    init {
        viewModelScope.launch { controller.start() }
    }
}
