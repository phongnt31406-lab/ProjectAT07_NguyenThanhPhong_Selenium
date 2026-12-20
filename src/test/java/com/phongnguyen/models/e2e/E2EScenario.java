package com.phongnguyen.models.e2e;

import java.util.Map;

import com.phongnguyen.models.common.ExcelValues;

/** 1 dòng sheet "Scenario" của file E2E: định danh và mức độ của 1 luồng E2E. */
public record E2EScenario(String tcId, String name, String severity) {

    public static E2EScenario fromExcel(Map<String, String> row) {
        return new E2EScenario(ExcelValues.text(row, "TC_ID"), ExcelValues.text(row, "SCENARIO_NAME"),
                ExcelValues.text(row, "SEVERITY"));
    }

    @Override
    public String toString() {
        return tcId + " - " + name;
    }
}
