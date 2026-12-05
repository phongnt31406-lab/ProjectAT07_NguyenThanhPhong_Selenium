package com.phongnguyen.dataproviders;

import java.lang.reflect.Method;
import java.util.Hashtable;

import org.testng.SkipException;
import org.testng.annotations.DataProvider;

import com.phongnguyen.frameworks.constants.ConfigData;
import com.phongnguyen.frameworks.helpers.ExcelHelper;

public class DataProviderFactory {
    @DataProvider(name = "data_provider_01")
    public Object[][] dpMethod1() {
        return new Object[][] {
                { "Value1", "Value2", "Value3" },
                { "Value4", "Value5", "Value6" },
                { "Value7", "Value8", "Value9" }
        };
    }

    @DataProvider(name = "data_provider_02")
    public Object[][] dpMethod2() {
        return new Object[][] {
                { 1, 2, "Value3" },
                { 3, 4, "Value6" },
                { 5, 6, "Value9" }
        };
    }

    @DataProvider(name = "data_provider_03", parallel = true)
    public Object[][] dataHRM() {
        return new Object[][] { { "anhtester", "123456", "Admin" }, { "joe.larson", "joe.larson", "Employee" } };
    }

    @DataProvider(name = "data_provider_04", parallel = true)
    public Object[][] dataCRM() {
        return new Object[][] {
                { "admin@example.com", "123456" },
                { "admin@example.com", "123456" },
                { "admin@example.com", "123456" },
                { "admin@example.com", "123456" },
                { "admin@example.com", "123456" },
                { "admin@example.com", "123456" }
        };
    }

    @DataProvider(name = "data_provider_addcustomer_excel")
    public Object[][] dataAddCustomerFromExcel() {
        ExcelHelper excelHelper = new ExcelHelper();
        Object[][] data = excelHelper.getExcelData(ConfigData.EXCEL_PATH_CRM_DATA, "AddCustomer");
        System.out.println("Data from Excel: " + data);
        return data;
    }

    @DataProvider(name = "dp_addcustomer_excel_start_end")
    public Object[][] dp_addcustomer_excel_start_end() {
        ExcelHelper excelHelper = new ExcelHelper();
        Object[][] data = excelHelper.getDataHashTable(ConfigData.EXCEL_PATH_CRM_DATA, "AddCustomer", 3, 5);
        System.out.println("Data from Excel: " + data);
        return data;
    }

    @DataProvider(name = "data_provider_excel_specific_rows", parallel = true)
    public Object[][] data_provider_excel_specific_rows() {
        ExcelHelper excelHelper = new ExcelHelper();
        int[] specificRows = new int[] {
                1,
                3,
                4
        }; // Dòng cụ thể cần lấy
        Object[][] data = excelHelper.getDataFromSpecificRows(ConfigData.EXCEL_PATH_CRM_DATA, "AddCustomer",
                specificRows);
        System.out.println("getDataFromSpecificRows: " + data);
        return data;
    }

    @DataProvider(name = "data_provider_excel_specific_rows_hashtable")
    public Object[][] data_provider_excel_specific_rows_hashtable() {
        ExcelHelper excelHelper = new ExcelHelper();
        int[] specificRows = new int[] {
                1,
                3,
                4
        }; // Dòng cụ thể cần lấy
        Object[][] data = excelHelper.getDataHashTableFromSpecificRows(ConfigData.EXCEL_PATH_CRM_DATA, "AddCustomer",
                specificRows);
        System.out.println("getDataHashTableFromSpecificRows: " + data);
        return data;
    }

    // ===== Data theo TEST_CASE_NAME: mỗi sheet một DataProvider, logic dùng chung ở getDataByTestCaseName =====
    // Thêm module mới (Projects, Tasks...) chỉ cần tạo sheet có cột TEST_CASE_NAME và thêm 1 DataProvider như dưới.

    @DataProvider(name = "data_login")
    public Object[][] dataLogin(Method method) {
        return getDataByTestCaseName("Login", method);
    }

    @DataProvider(name = "data_customers")
    public Object[][] dataCustomers(Method method) {
        return getDataByTestCaseName("Customers", method);
    }

    @DataProvider(name = "data_projects")
    public Object[][] dataProjects(Method method) {
        return getDataByTestCaseName("Projects", method);
    }

    @DataProvider(name = "data_tasks")
    public Object[][] dataTasks(Method method) {
        return getDataByTestCaseName("Tasks", method);
    }

    /**
     * Tìm trong sheet dòng có cột TEST_CASE_NAME trùng tên method test (TestNG tự truyền Method vào),
     * trả về TOÀN BỘ cột của dòng đó dạng Hashtable: key = tên cột ở dòng header, value = giá trị ô.
     * Thêm cột mới vào sheet thì test đọc được luôn, không cần sửa DataProvider.
     *
     * @param sheetName Tên sheet trong file EXCEL_PATH_CRM_DATA
     * @param method    Method test đang chạy, dùng tên của nó để tìm dòng
     */
    private Object[][] getDataByTestCaseName(String sheetName, Method method) {
        String testCaseName = method.getName();

        // Mỗi lần gọi tạo ExcelHelper mới: không dùng chung trạng thái giữa các luồng khi chạy parallel
        ExcelHelper excelHelper = new ExcelHelper();
        excelHelper.setExcelFile(ConfigData.EXCEL_PATH_CRM_DATA, sheetName);
        int columnCount = excelHelper.getColumns();

        for (int i = 1; i <= excelHelper.getLastRowNum(); i++) {
            if (testCaseName.equals(excelHelper.getCellData("TEST_CASE_NAME", i))) {
                Hashtable<String, String> data = new Hashtable<>();
                for (int col = 0; col < columnCount; col++) {
                    String header = excelHelper.getCellData(col, 0);
                    if (header == null || header.isEmpty()) {
                        continue; // bỏ qua cột không có tên header
                    }
                    // Hashtable không nhận null: ô trống/kiểu lạ thì lưu chuỗi rỗng.
                    // Giữ nguyên giá trị, KHÔNG trim: test có thể cố ý dùng khoảng trắng (vd password có dấu cách).
                    String value = excelHelper.getCellData(col, i);
                    data.put(header, value == null ? "" : value);
                }
                return new Object[][] { { data } }; // 1 dòng cho test case này
            }
        }
        throw new SkipException(
                "Không tìm thấy data trong sheet '" + sheetName + "' cho test case: " + testCaseName);
    }

}
