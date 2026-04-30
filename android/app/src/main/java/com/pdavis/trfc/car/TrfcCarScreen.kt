package com.pdavis.trfc.car

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Pane
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template

class TrfcCarScreen(carContext: CarContext) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        val pane = Pane.Builder()
            .addRow(
                Row.Builder()
                    .setTitle("TRFC Android Auto Shell")
                    .addText("Starter car screen is active")
                    .build()
            )
            .build()

        return PaneTemplate.Builder(pane)
            .setTitle("TRFC")
            .build()
    }
}
