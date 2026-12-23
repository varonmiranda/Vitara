package com.example.domain.usecase

import com.example.core.util.ScheduleTimeUtils
import com.example.domain.model.RamadanInputMode
import com.example.domain.model.RamadanSettings

class ValidateRamadanUseCase {
    operator fun invoke(settings: RamadanSettings): String? {
        return when (settings.inputMode) {
            RamadanInputMode.METHOD -> {
                if (settings.calculationMethod == null) {
                    "Choose a Ramadan calculation method."
                } else {
                    null
                }
            }
            RamadanInputMode.TIMETABLE -> {
                val fajr = settings.fajrAtIso.trim()
                val iftar = settings.iftarAtIso.trim()
                val nextFajr = settings.nextFajrAtIso.trim()
                when {
                    fajr.isEmpty() || iftar.isEmpty() || nextFajr.isEmpty() ->
                        "Enter Fajr, Iftar, and next Fajr ISO timestamps."
                    !ScheduleTimeUtils.isValidIsoDateTime(fajr) ->
                        "Fajr must be an ISO timestamp with offset (e.g. 2026-03-01T05:12:00-05:00)."
                    !ScheduleTimeUtils.isValidIsoDateTime(iftar) ->
                        "Iftar must be an ISO timestamp with offset."
                    !ScheduleTimeUtils.isValidIsoDateTime(nextFajr) ->
                        "Next Fajr must be an ISO timestamp with offset."
                    else -> {
                        val f = ScheduleTimeUtils.parseIsoToEpochMillis(fajr)
                        val i = ScheduleTimeUtils.parseIsoToEpochMillis(iftar)
                        val nf = ScheduleTimeUtils.parseIsoToEpochMillis(nextFajr)
                        if (f == null || i == null || nf == null) {
                            "Could not parse one of the Ramadan timestamps."
                        } else if (i <= f) {
                            "Iftar must be after Fajr."
                        } else if (nf <= i) {
                            "Next Fajr must be after Iftar."
                        } else {
                            val fastHours = (i - f) / (1000.0 * 60.0 * 60.0)
                            if (fastHours < 4.0 || fastHours > 22.0) {
                                "Fasting window must be between 4 and 22 hours."
                            } else {
                                null
                            }
                        }
                    }
                }
            }
        }
    }
}
