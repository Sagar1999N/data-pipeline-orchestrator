package com.ecommerce.orchestrator.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DateRangeUtil {

    // Kaggle dataset: orders from 2016-09-04 to 2018-08-29
    public static List<String> getAllDates() {
        List<String> dates = new ArrayList<>();
        LocalDate start = LocalDate.of(2016, 9, 4);
        LocalDate end = LocalDate.of(2018, 8, 29);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        while (!start.isAfter(end)) {
            dates.add(start.format(fmt));
            start = start.plusDays(1);
        }
        return dates;
    }
}