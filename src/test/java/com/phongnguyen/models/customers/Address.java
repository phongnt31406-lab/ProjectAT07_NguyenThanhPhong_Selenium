package com.phongnguyen.models.customers;

import java.util.Map;

import com.phongnguyen.models.common.ExcelValues;

/**
 * 1 bộ địa chỉ của customer. Form Customer có 3 bộ cùng cấu trúc: địa chỉ ở tab Customer Details,
 * Billing Address và Shipping Address.
 */
public record Address(String street, String city, String state, String zip, String country) {

    /** Địa chỉ ở tab Customer Details: cột ADDRESS, CITY, STATE, ZIP, COUNTRY. */
    public static Address customerFromExcel(Map<String, String> row) {
        return new Address(ExcelValues.text(row, "ADDRESS"), ExcelValues.text(row, "CITY"),
                ExcelValues.text(row, "STATE"), ExcelValues.text(row, "ZIP"), ExcelValues.text(row, "COUNTRY"));
    }

    /**
     * Địa chỉ Billing / Shipping: cột &lt;prefix&gt;STREET, &lt;prefix&gt;CITY, &lt;prefix&gt;STATE,
     * &lt;prefix&gt;ZIP, &lt;prefix&gt;COUNTRY.
     *
     * @param prefix "BILLING_" hoặc "SHIPPING_"
     */
    public static Address fromExcel(Map<String, String> row, String prefix) {
        return new Address(ExcelValues.text(row, prefix + "STREET"), ExcelValues.text(row, prefix + "CITY"),
                ExcelValues.text(row, prefix + "STATE"), ExcelValues.text(row, prefix + "ZIP"),
                ExcelValues.text(row, prefix + "COUNTRY"));
    }
}
