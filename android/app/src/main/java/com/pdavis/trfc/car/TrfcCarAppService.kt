package com.pdavis.trfc.car

import androidx.car.app.CarAppService
import androidx.car.app.Session
import androidx.car.app.validation.HostValidator

class TrfcCarAppService : CarAppService() {
    override fun onCreateSession(): Session = TrfcCarSession()

    override fun createHostValidator(): HostValidator {
        return HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
    }
}
