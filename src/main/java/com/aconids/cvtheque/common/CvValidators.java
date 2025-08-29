package com.aconids.cvtheque.common;

import java.time.LocalDate;

public final class CvValidators {
    private CvValidators() { }

    public static void checkDateRange(LocalDate start, LocalDate end, String messageKey) {
        if (start != null && end != null && end.isBefore(start)) {
            throw new DomainException(messageKey);
        }
    }
}
