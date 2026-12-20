package com.phongnguyen.testcases;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.phongnguyen.common.BaseAuthenticatedTest;
import com.phongnguyen.dataproviders.DataProviderFactory;
import com.phongnguyen.models.customers.Address;
import com.phongnguyen.models.customers.CustomerData;
import com.phongnguyen.pages.CustomersPage;

/**
 * Kế thừa BaseAuthenticatedTest: mỗi test đã được đăng nhập admin và đứng ở Dashboard trước khi chạy
 * (biến dashboardPage có sẵn từ class cha).
 * <p>
 * Data test lấy từ sheet "Customers" trong crm_data.xlsx, mỗi test case một dòng theo cột TEST_CASE_NAME,
 * được DataProviderFactory.dataCustomers chuyển thành model {@link CustomerData}. Company và Group (giá trị
 * được TẠO thật trên hệ thống) đã được sinh duy nhất trong model, nên chạy lại hoặc chạy parallel không bị trùng.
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
        public void copyAddressToBillingAndShipping(CustomerData customer) {
                // ===== Arrange =====
                Address address = customer.address();
                openAddNewCustomerPage();

                // ===== Act =====
                customersPage.fillCustomerAddress(address.street(), address.city(), address.state(), address.zip())
                                .selectCountry(address.country())
                                .clickBillingSameAsCustomerInfo()
                                .clickCopyBillingAddress();

                // ===== Assert =====
                // Cả Billing và Shipping đều phải giống địa chỉ ở Customer Details
                SoftAssert softAssert = new SoftAssert();
                assertBillingAddress(softAssert, address);
                assertShippingAddress(softAssert, address);
                softAssert.assertAll();
        }

        @Test(description = "Thêm mới Customer với đầy đủ thông tin (gồm tạo mới Customer Group bằng nút + và chọn group đó)"
                        + " và kiểm tra dữ liệu đã được lưu", dataProvider = "data_customers", dataProviderClass = DataProviderFactory.class)
        public void verifyAddNewCustomer(CustomerData customer) {
                // ===== Arrange =====
                openAddNewCustomerPage();

                // ===== Act =====
                customersPage
                                // Tab Customer Details
                                .fillCustomerDetails(customer.company(), customer.vat(), customer.phone(),
                                                customer.website())
                                // Tạo group mới bằng nút + rồi chọn ở field Groups.
                                // Được kiểm tra ở phần Assert qua getSelectedGroups() trên trang Profile sau
                                // khi Save:
                                // pass nghĩa là group đã được tạo thật, được chọn và được lưu gắn với customer.
                                .addNewCustomerGroup(customer.group())
                                .selectCustomerGroup(customer.group());
                fillCustomerForm(customer);
                customersPage.clickSaveButton()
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
                softAssert.assertEquals(customersPage.getCompany(), customer.company(), "Company không đúng.");
                softAssert.assertEquals(customersPage.getSelectedGroups(), customer.group(), "Groups không đúng.");
                assertCustomerDetails(softAssert, customer);

                customersPage.clickBillingAndShippingTab();
                assertBillingAddress(softAssert, customer.billing());
                assertShippingAddress(softAssert, customer.shipping());

                softAssert.assertAll();
        }

        @Test(description = "Xoá Customer bằng menu mũi tên trên trang Profile và kiểm tra customer không còn trong danh sách",
                        dataProvider = "data_customers", dataProviderClass = DataProviderFactory.class)
        public void verifyDeleteCustomer(CustomerData customer) {

                // ===== Arrange =====
                String company = customer.company();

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
        public void verifyEditCustomer(CustomerData customer) {
                // ===== Arrange =====
                // Tên cũ và tên mới cùng tiền tố trong Excel nhưng là 2 giá trị duy nhất khác nhau
                String originalCompany = customer.company();
                CustomerData edited = customer.withNewCompany();

                // Precondition: tạo customer MỚI để sửa, không đụng vào dữ liệu có sẵn trên hệ thống.
                // Customer mới chưa có giao dịch nên Currency còn sửa được (customer đã có hoá đơn thì Currency bị khoá).
                openAddNewCustomerPage();
                customersPage.fillCustomerDetails(originalCompany)
                                .clickSaveButton()
                                .waitForCustomerProfilePage();

                // ===== Act =====
                customersPage.fillCustomerDetails(edited.company(), edited.vat(), edited.phone(), edited.website());
                fillCustomerForm(edited);
                customersPage.clickSaveButtonAndWaitForReload();

                // ===== Assert =====
                // Sau khi Save, trang Profile tải lại và hiển thị form với dữ liệu đọc lại từ database
                SoftAssert softAssert = new SoftAssert();

                customersPage.clickCustomerDetailsTab();
                softAssert.assertEquals(customersPage.getCompany(), edited.company(),
                                "Company phải được đổi sang tên mới.");
                softAssert.assertNotEquals(customersPage.getCompany(), originalCompany,
                                "Company vẫn còn tên cũ, chưa được cập nhật.");
                assertCustomerDetails(softAssert, edited);

                customersPage.clickBillingAndShippingTab();
                assertBillingAddress(softAssert, edited.billing());
                assertShippingAddress(softAssert, edited.shipping());

                softAssert.assertAll();
        }

        @Test(description = "Search Customer theo tên ở trang danh sách Customers",
                        dataProvider = "data_customers", dataProviderClass = DataProviderFactory.class)
        public void verifySearchCustomer(CustomerData customer) {
                // ===== Arrange =====
                // Tên duy nhất: hệ thống demo có hàng nghìn customer, tên duy nhất đảm bảo kết quả search
                // chỉ có đúng customer do test này tạo ra
                String company = customer.company();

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

        /**
         * Phần form dùng chung cho Add và Edit (sau khi đã điền Company / VAT / Phone / Website):
         * Currency, Language, địa chỉ Customer Details, Billing và Shipping.
         */
        private void fillCustomerForm(CustomerData customer) {
                Address address = customer.address();
                Address billing = customer.billing();
                Address shipping = customer.shipping();
                customersPage
                                .selectDefaultCurrency(customer.currency())
                                .selectDefaultLanguage(customer.language())
                                .fillCustomerAddress(address.street(), address.city(), address.state(), address.zip())
                                .selectCountry(address.country())
                                // Tab Billing & Shipping
                                .fillBillingAddress(billing.street(), billing.city(), billing.state(), billing.zip())
                                .selectBillingCountry(billing.country())
                                .fillShippingAddress(shipping.street(), shipping.city(), shipping.state(),
                                                shipping.zip())
                                .selectShippingCountry(shipping.country());
        }

        /** Các field tab Customer Details (trừ Company và Groups, mỗi test kiểm tra theo cách riêng). */
        private void assertCustomerDetails(SoftAssert softAssert, CustomerData expected) {
                Address address = expected.address();
                softAssert.assertEquals(customersPage.getVatNumber(), expected.vat(), "VAT Number không đúng.");
                softAssert.assertEquals(customersPage.getPhone(), expected.phone(), "Phone không đúng.");
                softAssert.assertEquals(customersPage.getWebsite(), expected.website(), "Website không đúng.");
                softAssert.assertEquals(customersPage.getSelectedCurrency(), expected.currency(),
                                "Currency không đúng.");
                softAssert.assertEquals(customersPage.getSelectedLanguage(), expected.language(),
                                "Language không đúng.");
                softAssert.assertEquals(customersPage.getAddress(), address.street(), "Address không đúng.");
                softAssert.assertEquals(customersPage.getCity(), address.city(), "City không đúng.");
                softAssert.assertEquals(customersPage.getState(), address.state(), "State không đúng.");
                softAssert.assertEquals(customersPage.getZipCode(), address.zip(), "Zip Code không đúng.");
                softAssert.assertEquals(customersPage.getSelectedCountry(), address.country(), "Country không đúng.");
        }

        private void assertBillingAddress(SoftAssert softAssert, Address expected) {
                softAssert.assertEquals(customersPage.getBillingStreet(), expected.street(),
                                "Billing Street không đúng.");
                softAssert.assertEquals(customersPage.getBillingCity(), expected.city(), "Billing City không đúng.");
                softAssert.assertEquals(customersPage.getBillingState(), expected.state(),
                                "Billing State không đúng.");
                softAssert.assertEquals(customersPage.getBillingZipCode(), expected.zip(),
                                "Billing Zip Code không đúng.");
                softAssert.assertEquals(customersPage.getSelectedBillingCountry(), expected.country(),
                                "Billing Country không đúng.");
        }

        private void assertShippingAddress(SoftAssert softAssert, Address expected) {
                softAssert.assertEquals(customersPage.getShippingStreet(), expected.street(),
                                "Shipping Street không đúng.");
                softAssert.assertEquals(customersPage.getShippingCity(), expected.city(),
                                "Shipping City không đúng.");
                softAssert.assertEquals(customersPage.getShippingState(), expected.state(),
                                "Shipping State không đúng.");
                softAssert.assertEquals(customersPage.getShippingZipCode(), expected.zip(),
                                "Shipping Zip Code không đúng.");
                softAssert.assertEquals(customersPage.getSelectedShippingCountry(), expected.country(),
                                "Shipping Country không đúng.");
        }
}
