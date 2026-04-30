package com.pdavis.trfc.car

import android.content.Intent
import androidx.car.app.Screen
import androidx.car.app.Session

class TrfcCarSession : Session() {
    override fun onCreateScreen(intent: Intent): Screen {
        return TrfcCarScreen(carContext)
    }
}
