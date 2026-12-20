package com.phongnguyen.models.customers;

import java.util.Map;

import com.phongnguyen.frameworks.helpers.DataHelper;
import com.phongnguyen.models.common.ExcelValues;

/**
 * Dữ liệu form Customer. Dùng chung cho:
 * <ul>
 * <li>sheet "Customers" của crm_data.xlsx (CustomersTest, mỗi dòng 1 test case theo cột TEST_CASE_NAME),</li>
 * <li>sheet "Customer" của file E2E (không có cột GROUP / BILLING_* / SHIPPING_* nên các field đó rỗng).</li>
 * </ul>
 * Company và Group được TẠO thật trên hệ thống nên được sinh duy nhất (xem {@link ExcelValues#uniqueOrBlank}).
 */
public record CustomerData(String company, String vat, String phone, String website, String group,
        String currency, String language, Address address, Address billing, Address shipping) {

    public static CustomerData fromExcel(Map<String, String> row) {
        return new CustomerData(
                ExcelValues.uniqueOrBlank(row, "COMPANY"),
                ExcelValues.text(row, "VAT"),
                ExcelValues.text(row, "PHONE"),
                ExcelValues.text(row, "WEBSITE"),
                ExcelValues.uniqueOrBlank(row, "GROUP"),
                ExcelValues.text(row, "CURRENCY"),
                ExcelValues.text(row, "LANGUAGE"),
                Address.customerFromExcel(row),
                Address.fromExcel(row, "BILLING_"),
                Address.fromExcel(row, "SHIPPING_"));
    }

    /**
     * Bản sao với tên Company duy nhất MỚI cùng tiền tố (vd để test sửa tên: tên cũ dùng tạo customer,
     * tên mới dùng khi sửa). Các field khác giữ nguyên.
     */
    public CustomerData withNewCompany() {
        return new CustomerData(DataHelper.renewUniqueName(company), vat, phone, website, group, currency,
                language, address, billing, shipping);
    }

    @Override
    public String toString() {
        return "Customer[" + (company.isEmpty() ? address.street() : company) + "]";
    }
}
