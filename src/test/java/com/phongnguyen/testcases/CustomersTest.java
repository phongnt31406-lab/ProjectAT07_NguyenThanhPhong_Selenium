package com.phongnguyen.testcases;

import java.util.Hashtable;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.phongnguyen.common.BaseAuthenticatedTest;
import com.phongnguyen.dataproviders.DataProviderFactory;
import com.phongnguyen.frameworks.helpers.DataHelper;
import com.phongnguyen.pages.CustomersPage;

/**
 * Kế thừa BaseAuthenticatedTest: mỗi test đã được đăng nhập admin và đứng ở
 * Dashboard
 * trước khi chạy (biến dashboardPage có sẵn từ class cha).
 * <p>
 * Data test lấy từ sheet "Customers" trong crm_data.xlsx, mỗi test case một
 * dòng theo cột TEST_CASE_NAME
 * (xem DataProviderFactory.dataCustomers). Giá trị nào thật sự được TẠO trên hệ
 * thống (Group, Company khi Save)
 * thì Excel chỉ chứa phần tên cố định, test ghép thêm UUID + timestamp bằng
 * DataHelper.uniqueName()
 * để chạy lại nhiều lần hoặc chạy parallel không bị trùng.
 */
public class CustomersTest extends BaseAuthenticatedTest {
        private CustomersPage customersPage;

        @BeforeMethod
        public void beforeMethod() {
                customersPage = new CustomersPage();
        }

        /** Precondition dùng chung: mở trang Add New Customer (đã đăng nhập sẵn). */
        private void openAddNewCustomerPage() {
                customersPage.openCustomerPage()
                                .clickNewCustomerButton()
                                .verifyNavigateToAddNewCustomer();
        }

        @Test(description = "Copy địa chỉ Customer sang Billing bằng 'Same as Customer Info', rồi Billing sang Shipping bằng 'Copy Billing Address'", dataProvider = "data_customers", dataProviderClass = DataProviderFactory.class)
        public void copyAddressToBillingAndShipping(Hashtable<String, String> data) {
                // ===== Arrange =====
                String address = data.get("ADDRESS");
                String city = data.get("CITY");
                String state = data.get("STATE");
                String zipCode = data.get("ZIP");
                String country = data.get("COUNTRY");
                openAddNewCustomerPage();

                // ===== Act =====
                customersPage.fillCustomerAddress(address, city, state, zipCode)
                                .selectCountry(country)
                                .clickBillingSameAsCustomerInfo()
                                .clickCopyBillingAddress();

                // ===== Assert =====
                // Cả Billing và Shipping đều phải giống địa chỉ ở Customer Details
                SoftAssert softAssert = new SoftAssert();
                softAssert.assertEquals(customersPage.getBillingStreet(), address, "Billing Street không đúng.");
                softAssert.assertEquals(customersPage.getBillingCity(), city, "Billing City không đúng.");
                softAssert.assertEquals(customersPage.getBillingState(), state, "Billing State không đúng.");
                softAssert.assertEquals(customersPage.getBillingZipCode(), zipCode, "Billing Zip Code không đúng.");
                softAssert.assertEquals(customersPage.getSelectedBillingCountry(), country,
                                "Billing Country không đúng.");
                softAssert.assertEquals(customersPage.getShippingStreet(), address, "Shipping Street không đúng.");
                softAssert.assertEquals(customersPage.getShippingCity(), city, "Shipping City không đúng.");
                softAssert.assertEquals(customersPage.getShippingState(), state, "Shipping State không đúng.");
                softAssert.assertEquals(customersPage.getShippingZipCode(), zipCode, "Shipping Zip Code không đúng.");
                softAssert.assertEquals(customersPage.getSelectedShippingCountry(), country,
                                "Shipping Country không đúng.");
                softAssert.assertAll();
        }

        @Test(description = "Thêm mới Customer với đầy đủ thông tin (gồm tạo mới Customer Group bằng nút + và chọn group đó)"
                        + " và kiểm tra dữ liệu đã được lưu", dataProvider = "data_customers", dataProviderClass = DataProviderFactory.class)
        public void verifyAddNewCustomer(Hashtable<String, String> data) {
                // ===== Arrange =====
                // Company và Group được tạo thật trên hệ thống nên phải duy nhất
                String company = DataHelper.uniqueName(data.get("COMPANY"));
                String groupName = DataHelper.uniqueName(data.get("GROUP"));
                String vatNumber = data.get("VAT");
                String phone = data.get("PHONE");
                String website = data.get("WEBSITE");
                String currency = data.get("CURRENCY");
                String language = data.get("LANGUAGE");
                String address = data.get("ADDRESS");
                String city = data.get("CITY");
                String state = data.get("STATE");
                String zipCode = data.get("ZIP");
                String country = data.get("COUNTRY");

                String billingStreet = data.get("BILLING_STREET");
                String billingCity = data.get("BILLING_CITY");
                String billingState = data.get("BILLING_STATE");
                String billingZipCode = data.get("BILLING_ZIP");
                String billingCountry = data.get("BILLING_COUNTRY");

                String shippingStreet = data.get("SHIPPING_STREET");
                String shippingCity = data.get("SHIPPING_CITY");
                String shippingState = data.get("SHIPPING_STATE");
                String shippingZipCode = data.get("SHIPPING_ZIP");
                String shippingCountry = data.get("SHIPPING_COUNTRY");
                openAddNewCustomerPage();

                // ===== Act =====
                customersPage
                                // Tab Customer Details
                                .fillCustomerDetails(company, vatNumber, phone, website)
                                // Tạo group mới bằng nút + rồi chọn ở field Groups.
                                // Được kiểm tra ở phần Assert qua getSelectedGroups() trên trang Profile sau
                                // khi Save:
                                // pass nghĩa là group đã được tạo thật, được chọn và được lưu gắn với customer.
                                .addNewCustomerGroup(groupName)
                                .selectCustomerGroup(groupName)
                                .selectDefaultCurrency(currency)
                                .selectDefaultLanguage(language)
                                .fillCustomerAddress(address, city, state, zipCode)
                                .selectCountry(country)
                                // Tab Billing & Shipping
                                .fillBillingAddress(billingStreet, billingCity, billingState, billingZipCode)
                                .selectBillingCountry(billingCountry)
                                .fillShippingAddress(shippingStreet, shippingCity, shippingState, shippingZipCode)
                                .selectShippingCountry(shippingCountry)
                                .clickSaveButton()
                                .waitForCustomerProfilePage();

                // ===== Assert =====
                // Hard assert: chưa lưu được thì các kiểm tra phía sau không còn ý nghĩa
                Assert.assertTrue(customersPage.isCustomerProfileDisplayed(),
                                "Fail. Không chuyển sang trang Profile, customer chưa được lưu.");

                // Soft assert: kiểm tra hết mọi field rồi mới báo, để thấy đủ các field sai
                // trong một lần chạy.
                // Trang Profile hiển thị lại form với dữ liệu đã lưu trong database.
                SoftAssert softAssert = new SoftAssert();

                customersPage.clickCustomerDetailsTab();
                softAssert.assertEquals(customersPage.getCompany(), company, "Company không đúng.");
                softAssert.assertEquals(customersPage.getVatNumber(), vatNumber, "VAT Number không đúng.");
                softAssert.assertEquals(customersPage.getPhone(), phone, "Phone không đúng.");
                softAssert.assertEquals(customersPage.getWebsite(), website, "Website không đúng.");
                softAssert.assertEquals(customersPage.getSelectedGroups(), groupName, "Groups không đúng.");
                softAssert.assertEquals(customersPage.getSelectedCurrency(), currency, "Currency không đúng.");
                softAssert.assertEquals(customersPage.getSelectedLanguage(), language, "Language không đúng.");
                softAssert.assertEquals(customersPage.getAddress(), address, "Address không đúng.");
                softAssert.assertEquals(customersPage.getCity(), city, "City không đúng.");
                softAssert.assertEquals(customersPage.getState(), state, "State không đúng.");
                softAssert.assertEquals(customersPage.getZipCode(), zipCode, "Zip Code không đúng.");
                softAssert.assertEquals(customersPage.getSelectedCountry(), country, "Country không đúng.");

                customersPage.clickBillingAndShippingTab();
                softAssert.assertEquals(customersPage.getBillingStreet(), billingStreet, "Billing Street không đúng.");
                softAssert.assertEquals(customersPage.getBillingCity(), billingCity, "Billing City không đúng.");
                softAssert.assertEquals(customersPage.getBillingState(), billingState, "Billing State không đúng.");
                softAssert.assertEquals(customersPage.getBillingZipCode(), billingZipCode,
                                "Billing Zip Code không đúng.");
                softAssert.assertEquals(customersPage.getSelectedBillingCountry(), billingCountry,
                                "Billing Country không đúng.");
                softAssert.assertEquals(customersPage.getShippingStreet(), shippingStreet,
                                "Shipping Street không đúng.");
                softAssert.assertEquals(customersPage.getShippingCity(), shippingCity, "Shipping City không đúng.");
                softAssert.assertEquals(customersPage.getShippingState(), shippingState, "Shipping State không đúng.");
                softAssert.assertEquals(customersPage.getShippingZipCode(), shippingZipCode,
                                "Shipping Zip Code không đúng.");
                softAssert.assertEquals(customersPage.getSelectedShippingCountry(), shippingCountry,
                                "Shipping Country không đúng.");

                softAssert.assertAll();
        }

        @Test(dataProvider = "data_customers", dataProviderClass = DataProviderFactory.class)
        public void verifyDeleteCustomer(Hashtable<String, String> data) {

                // ===== Arrange =====
                String company = DataHelper.uniqueName(data.get("COMPANY"));

                openAddNewCustomerPage();
                customersPage.fillCustomerDetails(company)
                                .clickSaveButton()
                                .waitForCustomerProfilePage();

                // ===== Act =====
                customersPage
                                // Click Delete ở menu mũi tên trên header Profile, bấm OK trên alert xác nhận
                                .clickDeleteCustomerByArrowButton()
                                // Chờ web chuyển về trang danh sách: request xoá đã xử lý xong
                                .waitForCustomerListPage()
                                // Search lại đúng tên customer vừa xoá
                                .searchCustomer(company);

                // ===== Assert =====
                Assert.assertFalse(customersPage.isCustomerInList(company),
                                "Fail. Customer '" + company + "' vẫn còn trong danh sách sau khi xoá.");
                Assert.assertTrue(customersPage.isCustomerTableEmpty(),
                                "Fail. Search tên customer vừa xoá nhưng bảng không báo 'No matching records found'.");
        }

        @Test(description = "Sửa thông tin Customer (đổi tên Company, Customer Details, Billing & Shipping)"
                        + " và kiểm tra dữ liệu đã được lưu",
                        dataProvider = "data_customers", dataProviderClass = DataProviderFactory.class)
        public void verifyEditCustomer(Hashtable<String, String> data) {
                // ===== Arrange =====
                // Tên cũ và tên mới đều sinh từ cùng prefix trong Excel nhưng là 2 giá trị duy nhất khác nhau
                String originalCompany = DataHelper.uniqueName(data.get("COMPANY"));
                String editedCompany = DataHelper.uniqueName(data.get("COMPANY"));
                String vatNumber = data.get("VAT");
                String phone = data.get("PHONE");
                String website = data.get("WEBSITE");
                String currency = data.get("CURRENCY");
                String language = data.get("LANGUAGE");
                String address = data.get("ADDRESS");
                String city = data.get("CITY");
                String state = data.get("STATE");
                String zipCode = data.get("ZIP");
                String country = data.get("COUNTRY");

                String billingStreet = data.get("BILLING_STREET");
                String billingCity = data.get("BILLING_CITY");
                String billingState = data.get("BILLING_STATE");
                String billingZipCode = data.get("BILLING_ZIP");
                String billingCountry = data.get("BILLING_COUNTRY");

                String shippingStreet = data.get("SHIPPING_STREET");
                String shippingCity = data.get("SHIPPING_CITY");
                String shippingState = data.get("SHIPPING_STATE");
                String shippingZipCode = data.get("SHIPPING_ZIP");
                String shippingCountry = data.get("SHIPPING_COUNTRY");

                // Precondition: tạo customer MỚI để sửa, không đụng vào dữ liệu có sẵn trên hệ thống.
                // Customer mới chưa có giao dịch nên Currency còn sửa được (customer đã có hoá đơn thì Currency bị khoá).
                openAddNewCustomerPage();
                customersPage.fillCustomerDetails(originalCompany)
                                .clickSaveButton()
                                .waitForCustomerProfilePage();

                // ===== Act =====
                customersPage
                                // Tab Customer Details
                                .fillCustomerDetails(editedCompany, vatNumber, phone, website)
                                .selectDefaultCurrency(currency)
                                .selectDefaultLanguage(language)
                                .fillCustomerAddress(address, city, state, zipCode)
                                .selectCountry(country)
                                // Tab Billing & Shipping
                                .fillBillingAddress(billingStreet, billingCity, billingState, billingZipCode)
                                .selectBillingCountry(billingCountry)
                                .fillShippingAddress(shippingStreet, shippingCity, shippingState, shippingZipCode)
                                .selectShippingCountry(shippingCountry)
                                .clickSaveButtonAndWaitForReload();

                // ===== Assert =====
                // Sau khi Save, trang Profile tải lại và hiển thị form với dữ liệu đọc lại từ database
                SoftAssert softAssert = new SoftAssert();

                customersPage.clickCustomerDetailsTab();
                softAssert.assertEquals(customersPage.getCompany(), editedCompany,
                                "Company phải được đổi sang tên mới.");
                softAssert.assertNotEquals(customersPage.getCompany(), originalCompany,
                                "Company vẫn còn tên cũ, chưa được cập nhật.");
                softAssert.assertEquals(customersPage.getVatNumber(), vatNumber, "VAT Number không đúng.");
                softAssert.assertEquals(customersPage.getPhone(), phone, "Phone không đúng.");
                softAssert.assertEquals(customersPage.getWebsite(), website, "Website không đúng.");
                softAssert.assertEquals(customersPage.getSelectedCurrency(), currency, "Currency không đúng.");
                softAssert.assertEquals(customersPage.getSelectedLanguage(), language, "Language không đúng.");
                softAssert.assertEquals(customersPage.getAddress(), address, "Address không đúng.");
                softAssert.assertEquals(customersPage.getCity(), city, "City không đúng.");
                softAssert.assertEquals(customersPage.getState(), state, "State không đúng.");
                softAssert.assertEquals(customersPage.getZipCode(), zipCode, "Zip Code không đúng.");
                softAssert.assertEquals(customersPage.getSelectedCountry(), country, "Country không đúng.");

                customersPage.clickBillingAndShippingTab();
                softAssert.assertEquals(customersPage.getBillingStreet(), billingStreet,
                                "Billing Street không đúng.");
                softAssert.assertEquals(customersPage.getBillingCity(), billingCity, "Billing City không đúng.");
                softAssert.assertEquals(customersPage.getBillingState(), billingState, "Billing State không đúng.");
                softAssert.assertEquals(customersPage.getBillingZipCode(), billingZipCode,
                                "Billing Zip Code không đúng.");
                softAssert.assertEquals(customersPage.getSelectedBillingCountry(), billingCountry,
                                "Billing Country không đúng.");
                softAssert.assertEquals(customersPage.getShippingStreet(), shippingStreet,
                                "Shipping Street không đúng.");
                softAssert.assertEquals(customersPage.getShippingCity(), shippingCity, "Shipping City không đúng.");
                softAssert.assertEquals(customersPage.getShippingState(), shippingState,
                                "Shipping State không đúng.");
                softAssert.assertEquals(customersPage.getShippingZipCode(), shippingZipCode,
                                "Shipping Zip Code không đúng.");
                softAssert.assertEquals(customersPage.getSelectedShippingCountry(), shippingCountry,
                                "Shipping Country không đúng.");

                softAssert.assertAll();
        }

        @Test(description = "Search Customer theo tên ở trang danh sách Customers",
                        dataProvider = "data_customers", dataProviderClass = DataProviderFactory.class)
        public void verifySearchCustomer(Hashtable<String, String> data) {
                // ===== Arrange =====
                // Tên duy nhất: hệ thống demo có hàng nghìn customer, tên duy nhất đảm bảo kết quả search
                // chỉ có đúng customer do test này tạo ra
                String company = DataHelper.uniqueName(data.get("COMPANY"));

                // Precondition: tạo customer để có dữ liệu search, rồi mở trang danh sách
                openAddNewCustomerPage();
                customersPage.fillCustomerDetails(company)
                                .clickSaveButton()
                                .waitForCustomerProfilePage()
                                .openCustomerPage();

                // ===== Act =====
                customersPage.searchCustomer(company);

                // ===== Assert =====
                Assert.assertEquals(customersPage.getCustomerResultCount(), 1,
                                "Search tên duy nhất phải ra đúng 1 customer.");
                Assert.assertTrue(customersPage.isCustomerInList(company),
                                "Customer '" + company + "' phải hiển thị trong kết quả search.");
        }
}
