package com.peluware.licensingfy.schemas;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.concurrent.TimeUnit;

@Getter
@RequiredArgsConstructor
public enum RateVerificationTimeUnit {

    MINUTES(TimeUnit.MINUTES.toMillis(1)),
    HOURS(TimeUnit.HOURS.toMillis(1)),
    DAYS(TimeUnit.DAYS.toMillis(1)),
    WEEKS(TimeUnit.DAYS.toMillis(7)),
    MONTHS(TimeUnit.DAYS.toMillis(30)),
    YEARS(TimeUnit.DAYS.toMillis(365));

    private final long scale;
}