package com.phongnguyen.dataproviders;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

import org.testng.SkipException;
import org.testng.annotations.DataProvider;

import com.phongnguyen.frameworks.constants.ConfigData;
import com.phongnguyen.frameworks.helpers.ExcelHelper;
import com.phongnguyen.models.customers.CustomerData;
import com.phongnguyen.models.e2e.E2EScenario;
import com.phongnguyen.models.projects.ProjectData;
import com.phongnguyen.models.tasks.TaskData;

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

    /**
     * Sheet "Customers": dòng có TEST_CASE_NAME trùng tên method test, trả về dạng model CustomerData
     * (Company / Group đã được sinh duy nhất cho lần chạy này).
     */
    @DataProvider(name = "data_customers")
    public Object[][] dataCustomers(Method method) {
        return new Object[][] { { CustomerData.fromExcel(findRowByTestCaseName("Customers", method)) } };
    }

    /**
     * Sheet "Projects": dòng có TEST_CASE_NAME trùng tên method test, trả về dạng model ProjectData
     * (tên project đã được sinh duy nhất cho lần chạy này).
     */
    @DataProvider(name = "data_projects")
    public Object[][] dataProjects(Method method) {
        return new Object[][] { { ProjectData.fromExcel(findRowByTestCaseName("Projects", method)) } };
    }

    /**
     * Sheet "Tasks": dòng có TEST_CASE_NAME trùng tên method test, trả về dạng model TaskData
     * (subject đã được sinh duy nhất, ngày tương đối đã quy ra ngày thật cho lần chạy này).
     */
    @DataProvider(name = "data_tasks")
    public Object[][] dataTasks(Method method) {
        return new Object[][] { { TaskData.fromExcel(findRowByTestCaseName("Tasks", method)) } };
    }

    // ===== E2E: Customer > Project > Task =====

    /**
     * Mỗi dòng RUN = Y của sheet "Scenario" là 1 luồng E2E độc lập. Dữ liệu từng đối tượng nằm ở sheet riêng
     * (Customer / Project / Task) của file EXCEL_PATH_E2E_DATA, nối với nhau qua cột TC_ID.
     * parallel = true: các luồng E2E chạy song song (số luồng = DATAPROVIDER_THREAD_COUNT, số trình duyệt
     * bị chặn bởi MAX_BROWSERS). Dữ liệu cần duy nhất (tên customer/project/task) được sinh mới cho từng luồng.
     *
     * @return mỗi phần tử: { E2EScenario, CustomerData, ProjectData, TaskData }
     */
    @DataProvider(name = "data_e2e", parallel = true)
    public Object[][] dataE2E() {
        String file = ConfigData.EXCEL_PATH_E2E_DATA;
        Map<String, Map<String, String>> customers = indexByTcId(ExcelHelper.readSheetAsMaps(file, "Customer"));
        Map<String, Map<String, String>> projects = indexByTcId(ExcelHelper.readSheetAsMaps(file, "Project"));
        Map<String, Map<String, String>> tasks = indexByTcId(ExcelHelper.readSheetAsMaps(file, "Task"));

        List<Object[]> data = new ArrayList<>();
        for (Map<String, String> scenarioRow : ExcelHelper.readSheetAsMaps(file, "Scenario")) {
            if (!"Y".equalsIgnoreCase(scenarioRow.get("RUN"))) {
                continue;
            }
            String tcId = scenarioRow.get("TC_ID");
            data.add(new Object[] {
                    E2EScenario.fromExcel(scenarioRow),
                    CustomerData.fromExcel(requireRow(customers, tcId, "Customer")),
                    ProjectData.fromExcel(requireRow(projects, tcId, "Project")),
                    TaskData.fromExcel(requireRow(tasks, tcId, "Task")) });
        }
        if (data.isEmpty()) {
            throw new SkipException("Không có scenario nào RUN = Y trong sheet 'Scenario' của file " + file);
        }
        return data.toArray(new Object[0][]);
    }

    private static Map<String, Map<String, String>> indexByTcId(List<Map<String, String>> rows) {
        Map<String, Map<String, String>> index = new HashMap<>();
        rows.forEach(row -> index.put(row.get("TC_ID"), row));
        return index;
    }

    private static Map<String, String> requireRow(Map<String, Map<String, String>> index, String tcId,
            String sheetName) {
        Map<String, String> row = index.get(tcId);
        if (row == null) {
            throw new IllegalStateException("Sheet '" + sheetName + "' thiếu dữ liệu cho TC_ID = " + tcId);
        }
        return row;
    }

    /**
     * Dòng có TEST_CASE_NAME trùng tên method test trong sheet của file EXCEL_PATH_CRM_DATA, dạng Map
     * tên cột -> giá trị, để chuyển thành model. Đọc bằng ExcelHelper.readSheetAsMaps (static, không giữ
     * trạng thái) nên an toàn khi chạy song song.
     */
    private static Map<String, String> findRowByTestCaseName(String sheetName, Method method) {
        String testCaseName = method.getName();
        return ExcelHelper.readSheetAsMaps(ConfigData.EXCEL_PATH_CRM_DATA, sheetName).stream()
                .filter(row -> testCaseName.equals(row.get("TEST_CASE_NAME")))
                .findFirst()
                .orElseThrow(() -> new SkipException(
                        "Không tìm thấy data trong sheet '" + sheetName + "' cho test case: " + testCaseName));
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
