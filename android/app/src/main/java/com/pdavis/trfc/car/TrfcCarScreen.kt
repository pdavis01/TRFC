package com.pdavis.trfc.car

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.Pane
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template

class TrfcCarScreen(carContext: CarContext) : Screen(carContext) {
    private var navStarted = false

    override fun onGetTemplate(): Template {
        val paneBuilder = Pane.Builder()

        if (!navStarted) {
            paneBuilder
                .addRow(
                    Row.Builder()
                        .setTitle("Navigation Ready")
                        .addText("Tap Start to load a stub route")
                        .build()
                )
                .addRow(
                    Row.Builder()
                        .setTitle("Destination")
                        .addText("West Point, NY (stub)")
                        .build()
                )
        } else {
            paneBuilder
                .addRow(
                    Row.Builder()
                        .setTitle("Guidance Active")
                        .addText("Head north on Main St (stub)")
                        .build()
                )
                .addRow(
                    Row.Builder()
                        .setTitle("ETA")
                        .addText("18 min (stub)")
                        .build()
                )
        }

        val actionStrip = ActionStrip.Builder()
            .addAction(
                Action.Builder()
                    .setTitle(if (navStarted) "Stop" else "Start")
                    .setOnClickListener {
                        navStarted = !navStarted
                        invalidate()
                    }
                    .build()
            )
            .addAction(
                Action.Builder()
                    .setTitle("Refresh")
                    .setOnClickListener { invalidate() }
                    .build()
            )
            .build()

        return PaneTemplate.Builder(paneBuilder.build())
            .setTitle("TRFC")
            .setActionStrip(actionStrip)
            .build()
    }
}
