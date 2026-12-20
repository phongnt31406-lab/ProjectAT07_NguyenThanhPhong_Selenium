# CRM AT07 – Selenium Automation

Bộ test tự động UI cho hệ thống **Perfex CRM demo** (`https://crm.anhtester.com`), viết bằng Java + Selenium + TestNG theo mô hình **Page Object Model**, test chia **Arrange / Act / Assert**.

Phạm vi hiện tại:

| Module | Test class | Số test | Nội dung |
|---|---|---|---|
| Login | `LoginTest` | 8 | Đăng nhập thành công và các trường hợp sai / bỏ trống email, password |
| Customers | `CustomersTest` | 5 | Thêm, sửa, xoá, search customer; copy địa chỉ sang Billing / Shipping |
| Projects | `ProjectsTest` | 4 | Thêm, sửa, xoá, search project |
| Tasks | `TasksTest` | 3 | Thêm, sửa, xoá task |
| E2E | `E2ECustomerProjectTaskTest` | 1 × số scenario | Login Admin → Add Customer → Add Project cho customer đó → Add Task cho project đó |

---

## 1. Công nghệ

| Thành phần | Phiên bản |
|---|---|
| Java | 17 |
| Maven | 3.9+ |
| Selenium | 4.49 (Selenium Manager tự tải driver) |
| TestNG | 7.12 |
| Allure (allure-testng + aspectj) | 2.35 |
| ExtentReports | 5.1 |
| Log4j2 | 2.26 |
| Apache POI (đọc Excel) | 5.5 |
| Monte Media (ghi video AVI) | 0.7.7 |

## 2. Cài đặt

Cần có sẵn: **JDK 17**, **Maven 3.9+**, **Google Chrome** (hoặc Edge / Firefox). Không cần cài Allure CLI hay ChromeDriver.

```bash
git clone <repo-url>
cd crm-at07-selenium-automation
mvn clean test-compile      # tải dependency và kiểm tra code biên dịch được
```

## 3. Chạy test

```bash
# Toàn bộ project (Suite_CRM.xml), chạy song song
mvn clean test

# Chỉ luồng E2E
mvn clean test -DsuiteXmlFile=src/test/resources/suites/Suite_E2E.xml

# Ghi đè cấu hình khi chạy (không sửa file)
mvn clean test -DHEADLESS=true -DMAX_BROWSERS=2 -DVIDEO_RECORD_ACTIVE=false

# Chạy tuần tự từng trình duyệt một (tiện khi debug)
mvn clean test -DMAX_BROWSERS=1
```

Chạy từ IDE: mở file suite trong `src/test/resources/suites/` → Run as TestNG. Lưu ý chạy từ IDE có thể không dùng `-javaagent` của Maven nên Allure thiếu các step con của Page Object.

## 4. Xem kết quả

```bash
mvn allure:serve      # dựng report vào thư mục tạm và tự mở trình duyệt (khuyên dùng)
mvn allure:report     # dựng report ra exports/reports/allure-report/
```

> Không mở `index.html` của Allure bằng double-click: trình duyệt chặn đọc file JSON cục bộ nên report trắng. Dùng `allure:serve`.

| Đầu ra | Vị trí | Ghi chú |
|---|---|---|
| Allure (kết quả thô) | `target/allure-results/` | Bị xoá khi `mvn clean` |
| Allure (HTML) | `exports/reports/allure-report/` | Sau `mvn allure:report` |
| Extent report | `exports/reports/extentreport/extentreport.html` | Mở trực tiếp được |
| Log chung | `exports/logs/applog.log` | Có tên luồng và tên test ở mỗi dòng |
| Log riêng từng test | `exports/logs/tests/<Class.method_thời-gian_n>.log` | Được đính kèm vào Allure |
| Screenshot | `exports/screenshots/` | Theo `SCREENSHOT_PASSED_STEP` / `SCREENSHOT_FAILED_STEP` |
| Video | `exports/videorecords/*.avi` | Mặc định chỉ giữ video của test FAIL |

Trong Allure, mỗi test có:

- Tên tiếng Việt, Description, Severity, Tag, TC ID (`testId`), Epic / Feature / Story.
- Test body chia step `Arrange:` / `Act:` / `Assert:`, bên trong là step con từ `@Step` của Page Object.
- Attachment cuối test: `trang_thai_cuoi_cua_test` (PASS) hoặc `trang_thai_khi_that_bai` (FAIL), `log_cua_test`, và `video_cua_test` khi FAIL.

## 5. Cấu trúc thư mục

```text
crm-at07-selenium-automation/
├── pom.xml
├── src/main/java/com/phongnguyen/frameworks/     ← FRAMEWORK CORE (không phụ thuộc CRM, mang sang project khác được)
│   ├── constants/ConfigData.java                 hằng số cấu hình (đọc từ properties)
│   ├── drivers/
│   │   ├── DriverManager.java                    WebDriver theo ThreadLocal
│   │   ├── ParameterManager.java                 nguồn cấu hình: -D > biến môi trường > properties > XML > default
│   │   └── BrowserSlots.java                     giới hạn cứng số trình duyệt mở cùng lúc
│   ├── helpers/                                  Excel, properties, screenshot, video, sinh dữ liệu...
│   ├── keywords/WebUI.java                       hàm thao tác UI dùng chung (wait, click, setText, select...)
│   ├── reports/                                  AllureManager, ExtentReportManager, ExtentTestManager
│   └── utils/LogUtils.java                       bọc Log4j2 + log riêng từng test
├── src/main/resources/log4j2.properties
│
├── src/test/java/com/phongnguyen/                ← PROJECT LAYER (riêng cho CRM)
│   ├── common/                                   BaseTest (vòng đời test, gắn @Listeners(TestListener)), BaseAuthenticatedTest (đã đăng nhập sẵn)
│   ├── listeners/                                SuiteListener (parallel, flush report), TestListener (ảnh/video/log)
│   ├── dataproviders/DataProviderFactory.java    mọi @DataProvider
│   ├── models/                                   record dữ liệu test, chia theo page
│   │   ├── common/  customers/  projects/  tasks/  e2e/
│   ├── pages/                                    Page Object: locator + thao tác, KHÔNG assertion
│   └── testcases/                                test class: chỉ AAA + assertion
│
└── src/test/resources/
    ├── configs/          config.properties (chung), dev.properties (môi trường)
    ├── suites/           Suite_CRM.xml (mặc định), Suite_E2E.xml
    ├── testdata/         crm_data.xlsx, e2e/E2E_CustomerProjectTask.xlsx
    ├── META-INF/services/org.testng.ITestNGListener   tự đăng ký SuiteListener cho mọi suite
    └── allure.properties
```

## 6. Cấu hình

Thứ tự ưu tiên khi đọc một key (trên đè dưới):

```text
-DKEY=...  →  biến môi trường KEY  →  {ENV}.properties  →  config.properties  →  default trong code
```

Các key hay dùng trong `src/test/resources/configs/config.properties`:

| Nhóm | Key | Mặc định | Ý nghĩa |
|---|---|---|---|
| Môi trường | `ENV` | `dev` | Nạp thêm `dev.properties` (chứa `BASE_URL`, `LOGIN_PATH`) |
| Browser | `BROWSER` | `chrome` | `chrome` / `edge` / `firefox` |
| | `HEADLESS` | `false` | Debug luôn để `false` (headed, 1920×1080) |
| Tài khoản | `EMAIL_ADMIN`, `PASSWORD_ADMIN` | tài khoản demo | Nên truyền bằng `-D` hoặc biến môi trường khi dùng hệ thống thật |
| Timeout (giây) | `EXPLICIT_WAIT_TIMEOUT` | `20` | Chờ element |
| | `PAGE_LOAD_TIMEOUT` | `30` | Chờ tải trang |
| | `AJAX_SEARCH_TIMEOUT` | `10` | Chờ kết quả mỗi lần gõ vào ô search ajax |
| Parallel | `PARALLEL_MODE` | `tests` | `none` / `methods` / `classes` / `tests` |
| | `THREAD_COUNT` | `3` | Số luồng của mỗi pool (suite và từng `<test>`) |
| | `DATAPROVIDER_THREAD_COUNT` | `3` | Số luồng cho `@DataProvider(parallel = true)` |
| | `MAX_BROWSERS` | `3` | **Giới hạn cứng** tổng số trình duyệt mở cùng lúc |
| Bằng chứng | `SCREENSHOT_FAILED_STEP` | `true` | Lưu ảnh test FAIL ra đĩa (Allure luôn có ảnh cuối, không phụ thuộc key này) |
| Video | `VIDEO_RECORD_ACTIVE` | `true` | Bật / tắt quay video |
| | `VIDEO_KEEP_PASSED` | `false` | `false` = chỉ giữ video test FAIL |
| | `VIDEO_FPS`, `VIDEO_SCALE` | `2`, `0.5` | Số khung / giây, tỉ lệ thu nhỏ |

Thêm môi trường mới: tạo `configs/staging.properties` với `BASE_URL` khác, rồi chạy `-DENV=staging`.

## 7. Chạy song song

- `SuiteListener` áp `PARALLEL_MODE`, `THREAD_COUNT`, `DATAPROVIDER_THREAD_COUNT` cho **mọi** suite; giá trị trong file XML chỉ là mặc định.
- `Suite_CRM.xml`: các module (`<test>`) chạy song song, bên trong mỗi module các test chạy song song (`parallel="methods"`).
- TestNG có nhiều pool luồng lồng nhau nên tổng số luồng có thể lớn hơn `THREAD_COUNT`. `BrowserSlots` đảm bảo **số trình duyệt mở cùng lúc không vượt `MAX_BROWSERS`**: luồng hết slot sẽ chờ trong `@BeforeMethod`.
- Mọi thứ theo luồng đều dùng `ThreadLocal`: driver, Extent test, recorder video, log riêng. Dữ liệu cần duy nhất (tên customer, project, task) được sinh mới mỗi lần chạy.

## 8. Dữ liệu test (Excel)

| File | Sheet | Cách đọc |
|---|---|---|
| `testdata/crm_data.xlsx` | `Login`, `Customers`, `Projects`, `Tasks` | Mỗi test case 1 dòng, tìm theo cột `TEST_CASE_NAME` = tên method test |
| `testdata/e2e/E2E_CustomerProjectTask.xlsx` | `Scenario`, `Customer`, `Project`, `Task` | Mỗi dòng `RUN = Y` của `Scenario` là 1 luồng E2E; các sheet còn lại nối qua cột `TC_ID` |

- Cột tên thật được **tạo** trên hệ thống (Company, Group, Project name, Task subject) chỉ chứa **tiền tố**; khi chạy được ghép thêm `_<uuid8>_<timestamp>` để chạy lại / chạy song song không trùng và truy được test nào tạo ra.
- Thêm scenario E2E: thêm 1 dòng cùng `TC_ID` mới vào cả 4 sheet. Tắt scenario: đặt `RUN = N`.
- Dữ liệu được chuyển thành model (`models/...`, Java `record`), ví dụ `CustomersTest` nhận `CustomerData customer` thay vì `Hashtable`. `LoginTest`, `ProjectsTest`, `TasksTest` hiện vẫn nhận `Hashtable<String, String>`.

## 9. Viết test mới

1. **Page Object** (`pages/`): khai báo locator `By` và hàm thao tác gọi `WebUI`, đánh dấu `@Step("...")` tiếng Việt. Không đặt assertion trong Page. Locator phải được inspect trên DOM thật trước khi dùng.
2. **Dữ liệu**: thêm dòng vào sheet Excel; nếu cần, thêm model trong `models/<page>/` và `@DataProvider` trong `DataProviderFactory`.
3. **Test** (`testcases/`): kế thừa `BaseAuthenticatedTest` (đã đăng nhập sẵn) hoặc `BaseTest` (test tự đăng nhập trong phần Act). **Bắt buộc kế thừa một trong hai**: `TestListener` (ảnh, video, log vào report) được gắn bằng `@Listeners` trên `BaseTest`, class không kế thừa sẽ không có bằng chứng trong report. Viết theo khung:

```java
@Test(description = "Mô tả hành vi bằng tiếng Việt",
      dataProvider = "data_customers", dataProviderClass = DataProviderFactory.class)
public void verifySomething(CustomerData customer) {
    // ===== Arrange =====
    ...
    // ===== Act =====
    ...
    // ===== Assert =====
    Assert.assertEquals(actual, expected, "Message rõ ràng khi fail");
}
```

4. Thêm class vào file suite, chạy và đảm bảo **PASS ít nhất 2 lần liên tiếp** ở chế độ headed.

Quy ước bắt buộc:

- Không `Thread.sleep`, chỉ dùng wait của `WebUI` (`WebDriverWait`).
- Không `System.out.println`, dùng `LogUtils`.
- Không hardcode dữ liệu cần duy nhất, dùng `DataHelper.uniqueName`.
- Không tự chụp ảnh cuối test hay quay video trong test: `BaseTest` và `TestListener` đã làm.

## 10. Xử lý sự cố

| Hiện tượng | Nguyên nhân thường gặp | Cách xử lý |
|---|---|---|
| Timeout ở dropdown customer / modal task | Server demo dùng chung phản hồi chậm khi chạy song song | Tăng `EXPLICIT_WAIT_TIMEOUT` / `AJAX_SEARCH_TIMEOUT`, giảm `MAX_BROWSERS` |
| Allure trắng / "Loading..." | Mở `index.html` bằng double-click | Dùng `mvn allure:serve` |
| Allure thiếu step con của Page | Chạy không có `-javaagent` aspectj (thường do chạy từ IDE) | Chạy bằng `mvn test` |
| `NoSuchWindowException`, test còn lại bị bỏ | Cửa sổ trình duyệt bị đóng tay khi đang chạy | Không đóng trình duyệt khi test đang chạy |
| Tiếng Việt trong log thành `?` | File log không ghi UTF-8 | Giữ `layout.charset=UTF-8` trong `log4j2.properties` |
| Không xem được video trong Allure | Trình duyệt không phát AVI | Tải về, mở bằng VLC / Windows Media Player |

## 11. Giới hạn đã biết

- Output đang ở `exports/` và `target/allure-results/`, chưa gom về một thư mục `reports/`.
- `TasksTest.verifyEditTask` / `verifyDeleteTask` dùng dữ liệu cố định (`task phongN`), dễ va chạm khi chạy song song.
- Chưa có bước dọn dữ liệu (Customer / Project / Task do test tạo) trên server demo dùng chung.
- Video quay bằng cách chụp ảnh liên tục từ driver nên test chậm hơn một chút; tắt bằng `-DVIDEO_RECORD_ACTIVE=false` khi cần chạy nhanh.
