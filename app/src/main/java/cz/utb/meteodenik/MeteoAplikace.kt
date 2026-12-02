package cz.utb.meteodenik

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Kořen Hilt grafu závislostí; v manifestu android:name=".MeteoAplikace".
@HiltAndroidApp
class MeteoAplikace : Application()
