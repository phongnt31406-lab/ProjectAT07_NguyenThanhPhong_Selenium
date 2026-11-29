package com.phongnguyen.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import com.phongnguyen.frameworks.constants.ConfigData;
import com.phongnguyen.frameworks.keywords.WebUI;

import io.qameta.allure.Step;

public class CustomersPage extends BasePage {
    // Locator
    private String customersPageUrl = "/admin/clients";
    private String addNewCustomerPageUrl = "/admin/clients/client";

    private By customersSummaryHeader = By.xpath("//h4[normalize-space()='Customers Summary']");
    private By newCustomerButton = By
            .xpath("//a[contains(@href,'/admin/clients/client') and contains(normalize-space(),'New Customer')]");
    private By customersTable = By.xpath("//table[@id='clients' and contains(@class,'dataTable')]");
    // id của DataTable danh sách Customers. Ô search / dòng / ô rỗng do WebUI.searchDataTable... tự dựng theo id.
    // LƯU Ý: trang có 2 element cùng id="clients" (bảng + 1 element ẩn khác), WebUI đã ghi rõ thẻ "table#clients".
    private String customersTableId = "clients";
    private By customersTableBody = By.cssSelector("table#clients tbody");
    // Lớp phủ "Processing..." của Datatable, hiện lên trong lúc bảng đang chờ dữ
    // liệu ajax về
    private By customersTableProcessing = By.cssSelector("#clients_processing");

    private By customerDetailsTab = By.cssSelector("a[href='#contact_info']");
    private By billingAndShippingTab = By.cssSelector("a[href='#billing_and_shipping']");

    private By showPrimaryContactCheckbox = By.id("show_primary_contact");
    private By showPrimaryContactLabel = By.cssSelector("label[for='show_primary_contact']");
    private By companyInput = By.id("company");
    private By vatNumberInput = By.id("vat");
    private By phoneInput = By.id("phonenumber");
    private By websiteInput = By.id("website");
    private By groupsSelect = By.id("groups_in[]");
    private By groupsDropdownButton = By.cssSelector("button[data-id='groups_in[]']");
    // Ô search nằm trong dropdown của selectpicker Groups (data-live-search="true")
    private By groupsSearchInput = By.xpath(
            "//button[@data-id='groups_in[]']/following-sibling::div[contains(@class,'dropdown-menu')]//div[contains(@class,'bs-searchbox')]/input");
    // Nút "+" bên phải field Groups, mở modal Add New Customer Group
    private By addCustomerGroupButton = By
            .xpath("//div[@app-field-wrapper='groups_in[]']//a[@data-target='#customer_group_modal']");

    // Modal Add New Customer Group
    private By customerGroupModal = By.id("customer_group_modal");
    private By addNewCustomerGroupTitle = By
            .xpath("//div[@id='customer_group_modal']//span[contains(@class,'add-title') and normalize-space()='Add New Customer Group']");
    private By customerGroupNameInput = By.cssSelector("#customer_group_modal input[name='name']");
    private By saveCustomerGroupButton = By.cssSelector("#customer_group_modal .modal-footer button.btn-primary");
    private By closeCustomerGroupButton = By
            .cssSelector("#customer_group_modal .modal-footer button[data-dismiss='modal']");
    private By modalBackdrop = By.cssSelector("div.modal-backdrop");
    private By successAlert = By.cssSelector("div.float-alert.alert-success span.alert-title");
    private By defaultCurrencySelect = By.id("default_currency");
    private By defaultCurrencyDropdownButton = By.cssSelector("button[data-id='default_currency']");
    // Ô search trong dropdown Currency (data-live-search="true")
    private By defaultCurrencySearchInput = By.xpath(
            "//button[@data-id='default_currency']/following-sibling::div[contains(@class,'dropdown-menu')]//div[contains(@class,'bs-searchbox')]/input");
    private By defaultLanguageSelect = By.id("default_language");
    private By defaultLanguageDropdownButton = By.cssSelector("button[data-id='default_language']");
    private By addressTextarea = By.id("address");
    private By cityInput = By.id("city");
    private By stateInput = By.id("state");
    private By zipCodeInput = By.id("zip");
    private By countrySelect = By.id("country");
    private By countryDropdownButton = By.cssSelector("button[data-id='country']");
    // Ô search trong dropdown Country (data-live-search="true")
    private By countrySearchInput = By.xpath(
            "//button[@data-id='country']/following-sibling::div[contains(@class,'dropdown-menu')]//div[contains(@class,'bs-searchbox')]/input");

    private By billingStreetTextarea = By.id("billing_street");
    private By billingCityInput = By.id("billing_city");
    private By billingStateInput = By.id("billing_state");
    private By billingZipCodeInput = By.id("billing_zip");
    private By billingCountrySelect = By.id("billing_country");
    private By billingSameAsCustomerInfoLink = By.cssSelector("a.billing-same-as-customer");

    private By shippingStreetTextarea = By.id("shipping_street");
    private By shippingCityInput = By.id("shipping_city");
    private By shippingStateInput = By.id("shipping_state");
    private By shippingZipCodeInput = By.id("shipping_zip");
    private By shippingCountrySelect = By.id("shipping_country");
    private By copyBillingAddressLink = By.cssSelector("a.customer-copy-billing-address");

    private By saveAndCreateContactButton = By.cssSelector("button.save-and-add-contact.customer-form-submiter");
    private By saveButton = By.cssSelector("button.only-save.customer-form-submiter");
    private By customerProfileHeader = By.xpath("//h4[@class = 'customer-profile-group-heading']");
    // Menu mũi tên cạnh tên customer trên header trang Profile.
    // Giới hạn trong #wrapper.customer_profile h4 để không khớp nhầm btn-group / link "Delete" ở chỗ khác
    // (vd bảng Contacts, Notes... cũng có link Delete).
    private By customerProfileMenuToggle = By
            .cssSelector("#wrapper.customer_profile h4 .btn-group > a.dropdown-toggle");
    // Bám theo href xoá customer thay vì chữ "Delete": không phụ thuộc ngôn ngữ giao diện
    private By deleteCustomerLink = By
            .cssSelector("#wrapper.customer_profile h4 .btn-group .dropdown-menu a[href*='/admin/clients/delete/']");

    // Action
    @Step("Open customer page")
    public CustomersPage openCustomerPage() {
        WebUI.openURL(ConfigData.BASE_URL + customersPageUrl);
        WebUI.waitForPageLoaded();
        WebUI.waitForElementVisible(customersSummaryHeader);
        return this;
    }

    @Step("Verify navigate to customer page")
    public CustomersPage verifyNavigateToCustomerPage() {
        WebUI.waitForPageLoaded();
        WebUI.waitForCurrentURLContains(customersPageUrl);
        return this;
    }

    @Step("Click to Add new customer button ")
    public CustomersPage clickNewCustomerButton() {
        WebUI.waitForElementClickable(newCustomerButton);
        WebUI.clickElement(newCustomerButton);
        WebUI.waitForPageLoaded();
        WebUI.waitForElementVisible(companyInput);
        return this;
    }

    @Step("Verify navigate to add new customer page")
    public CustomersPage verifyNavigateToAddNewCustomer() {
        WebUI.waitForPageLoaded();
        WebUI.waitForElementVisible(companyInput);
        WebUI.waitForCurrentURLContains(addNewCustomerPageUrl);
        return this;
    }

    // Add customer menu
    @Step("Click tab Customer Details")
    public CustomersPage clickCustomerDetailsTab() {
        WebUI.clickElement(customerDetailsTab);
        WebUI.waitForElementVisible(companyInput);

        return this;
    }

    @Step("Click tab Billing & Shipping")
    public CustomersPage clickBillingAndShippingTab() {
        WebUI.clickElement(billingAndShippingTab);
        WebUI.waitForElementVisible(billingStreetTextarea);

        return this;
    }

    @Step("Điền thông tin Customer: Company {0}, VAT {1}, Phone {2}, Website {3}")
    public CustomersPage fillCustomerDetails(String company, String vatNumber, String phone, String website) {
        clickCustomerDetailsTab();
        WebUI.setText(companyInput, company);
        WebUI.setText(vatNumberInput, vatNumber);
        WebUI.setText(phoneInput, phone);
        WebUI.setText(websiteInput, website);

        return this;
    }

    @Step("Điền thông tin Customer: Company {0}, VAT {1}, Phone {2}, Website {3}")
    public CustomersPage fillCustomerDetails(String company) {
        clickCustomerDetailsTab();
        WebUI.setText(companyInput, company);
        return this;
    }

    // Customer Group

    /**
     * Option có text đúng bằng groupName trong dropdown Groups (đã render bởi
     * selectpicker).
     */
    private By groupOptionByName(String groupName) {
        return By.xpath("//button[@data-id='groups_in[]']/following-sibling::div[contains(@class,'dropdown-menu')]"
                + "//li[not(contains(@class,'hidden'))]/a[.//span[@class='text' and normalize-space()='" + groupName
                + "']]");
    }

    @Step("Click nút + để mở modal Add New Customer Group")
    public CustomersPage clickAddCustomerGroupButton() {
        WebUI.waitForElementClickable(addCustomerGroupButton);
        WebUI.clickElement(addCustomerGroupButton);
        WebUI.waitForElementVisible(addNewCustomerGroupTitle);
        WebUI.waitForElementVisible(customerGroupNameInput);

        return this;
    }

    @Step("Nhập tên Customer Group: {0}")
    public CustomersPage fillCustomerGroupName(String groupName) {
        WebUI.setText(customerGroupNameInput, groupName);

        return this;
    }

    @Step("Click Save trên modal Customer Group")
    public CustomersPage clickSaveCustomerGroup() {
        WebUI.clickElement(saveCustomerGroupButton);
        // Lưu bằng ajax: thành công thì hiện alert xanh và modal tự đóng
        WebUI.waitForElementVisible(successAlert);
        WebUI.waitForElementInVisible(customerGroupModal);
        // Chờ lớp nền mờ của modal biến mất, nếu không nó sẽ chặn click tiếp theo
        WebUI.waitForElementInVisible(modalBackdrop);

        return this;
    }

    @Step("Click Close trên modal Customer Group")
    public CustomersPage clickCloseCustomerGroup() {
        WebUI.clickElement(closeCustomerGroupButton);
        WebUI.waitForElementInVisible(customerGroupModal);
        WebUI.waitForElementInVisible(modalBackdrop);

        return this;
    }

    @Step("Thêm mới Customer Group: {0}")
    public CustomersPage addNewCustomerGroup(String groupName) {
        clickCustomerDetailsTab();
        clickAddCustomerGroupButton();
        fillCustomerGroupName(groupName);
        clickSaveCustomerGroup();

        return this;
    }

    @Step("Chọn Customer Group: {0} ở field Groups")
    public CustomersPage selectCustomerGroup(String groupName) {
        By optionGroup = groupOptionByName(groupName);
        // Mở dropdown, gõ tên group vào ô search và chờ option hiện ra (tự gõ lại nếu
        // hụt)
        WebUI.searchSelectPickerOption(groupsDropdownButton, groupsSearchInput, optionGroup, groupName, 3);
        WebUI.clickElement(optionGroup);
        // Groups là multiple select nên dropdown không tự đóng sau khi chọn, bấm lại
        // nút để đóng
        WebUI.clickElement(groupsDropdownButton);
        WebUI.waitForElementInVisible(groupsSearchInput);

        return this;
    }

    @Step("Thêm mới Customer Group: {0} và chọn ở field Groups")
    public CustomersPage addNewCustomerGroupAndSelect(String groupName) {
        addNewCustomerGroup(groupName);
        selectCustomerGroup(groupName);

        return this;
    }

    // Currency & Language
    // Hàm selectpicker dùng chung (selectPickerOptionByText, selectPickerWithSearch...) nằm ở WebUI

    @Step("Nhập '{0}' vào ô search và chọn Currency")
    public CustomersPage selectDefaultCurrency(String currency) {
        By optionCurrency = WebUI.selectPickerOptionByText("default_currency", currency);
        // Mở dropdown, gõ từ khoá vào ô search và chờ option hiện ra (tự gõ lại nếu
        // hụt)
        WebUI.searchSelectPickerOption(defaultCurrencyDropdownButton, defaultCurrencySearchInput, optionCurrency,
                currency, 3);
        WebUI.clickElement(optionCurrency);
        // Currency là single select nên dropdown tự đóng sau khi chọn
        WebUI.waitForElementInVisible(defaultCurrencySearchInput);

        return this;
    }

    @Step("Chọn Default Language: {0}")
    public CustomersPage selectDefaultLanguage(String language) {
        By optionLanguage = WebUI.selectPickerOptionByText("default_language", language);
        // Language không có ô search: mở dropdown rồi click thẳng option
        WebUI.clickElement(defaultLanguageDropdownButton);
        WebUI.waitForElementVisible(optionLanguage);
        WebUI.clickElement(optionLanguage);
        // Single select nên dropdown tự đóng, chờ danh sách biến mất trước khi làm bước
        // tiếp
        WebUI.waitForElementInVisible(optionLanguage);

        return this;
    }

    // Fill address

    @Step("Điền địa chỉ Customer: Address {0}, City {1}, State {2}, Zip {3}")
    public CustomersPage fillCustomerAddress(String address, String city, String state, String zipCode) {
        clickCustomerDetailsTab();
        WebUI.setText(addressTextarea, address);
        WebUI.setText(cityInput, city);
        WebUI.setText(stateInput, state);
        WebUI.setText(zipCodeInput, zipCode);

        return this;
    }

    @Step("Nhập '{0}' vào ô search và chọn Country")
    public CustomersPage selectCountry(String country) {
        By optionCountry = WebUI.selectPickerOptionByText("country", country);
        // Danh sách Country rất dài (~250 nước) nên gõ search để lọc rồi mới click
        WebUI.searchSelectPickerOption(countryDropdownButton, countrySearchInput, optionCountry, country, 3);
        WebUI.clickElement(optionCountry);
        // Single select nên dropdown tự đóng sau khi chọn
        WebUI.waitForElementInVisible(countrySearchInput);

        return this;
    }

    // Billing & Shipping

    @Step("Điền Billing Address: Street {0}, City {1}, State {2}, Zip {3}")
    public CustomersPage fillBillingAddress(String street, String city, String state, String zipCode) {
        clickBillingAndShippingTab();
        WebUI.setText(billingStreetTextarea, street);
        WebUI.setText(billingCityInput, city);
        WebUI.setText(billingStateInput, state);
        WebUI.setText(billingZipCodeInput, zipCode);

        return this;
    }

    @Step("Nhập '{0}' vào ô search và chọn Billing Country")
    public CustomersPage selectBillingCountry(String country) {
        WebUI.selectPickerWithSearch("billing_country", country);

        return this;
    }

    @Step("Điền Shipping Address: Street {0}, City {1}, State {2}, Zip {3}")
    public CustomersPage fillShippingAddress(String street, String city, String state, String zipCode) {
        clickBillingAndShippingTab();
        WebUI.setText(shippingStreetTextarea, street);
        WebUI.setText(shippingCityInput, city);
        WebUI.setText(shippingStateInput, state);
        WebUI.setText(shippingZipCodeInput, zipCode);

        return this;
    }

    @Step("Nhập '{0}' vào ô search và chọn Shipping Country")
    public CustomersPage selectShippingCountry(String country) {
        WebUI.selectPickerWithSearch("shipping_country", country);

        return this;
    }

    @Step("Click link Same as Customer Info (copy địa chỉ Customer Details sang Billing)")
    public CustomersPage clickBillingSameAsCustomerInfo() {
        clickBillingAndShippingTab();
        WebUI.clickElement(billingSameAsCustomerInfoLink);

        return this;
    }

    @Step("Click link Copy Billing Address (copy Billing sang Shipping)")
    public CustomersPage clickCopyBillingAddress() {
        clickBillingAndShippingTab();
        WebUI.clickElement(copyBillingAddressLink);

        return this;
    }

    /**
     * LƯU Ý: Trên trang Add New Customer, checkbox này luôn bị ẩn
     * (div#client-show-primary-contact-wrapper có class "hide" từ server).
     * Chỉ dùng được ở trang Edit customer khi checkbox được hiển thị.
     */
    @Step("Đặt checkbox Show primary contact = {0}")
    public CustomersPage setShowPrimaryContact(boolean checked) {
        // Input thật bị CSS ẩn, chỉ label được vẽ đè lên: đọc trạng thái từ input,
        // click vào label.
        // Không dùng WebUI.setCheckboxState(label) vì label luôn trả isSelected() =
        // false, sẽ click lật liên tục.
        if (WebUI.isElementSelected(showPrimaryContactCheckbox) != checked) {
            WebUI.clickElement(showPrimaryContactLabel);
        }

        return this;
    }

    // Chỉ là hành động: việc kiểm tra đã lưu thành công do test đảm nhận qua
    // isCustomerProfileDisplayed()
    @Step("Click nút Save")
    public CustomersPage clickSaveButton() {
        WebUI.clickElement(saveButton);
        WebUI.waitForPageLoaded();
        return this;
    }

    /**
     * Save trên trang Profile (Edit) và CHỜ trang tải lại xong.
     * Form Edit gửi về đúng URL hiện tại (/admin/clients/client/{id}) nên không chờ được bằng URL như khi thêm mới.
     * Cách chờ: giữ lại ô Company của trang CŨ, Save xong chờ nó bị gỡ khỏi DOM (trang cũ đã bị thay),
     * rồi chờ trang mới hiện form. Lúc đó form hiển thị giá trị đọc lại từ database.
     */
    @Step("Click nút Save trên trang Profile và chờ trang tải lại")
    public CustomersPage clickSaveButtonAndWaitForReload() {
        WebElement oldCompanyInput = WebUI.getWebElement(companyInput);
        WebUI.clickElement(saveButton);
        WebUI.waitForStalenessOf(oldCompanyInput);
        waitForCustomerProfilePage();
        return this;
    }

    @Step("Click Delete button by arrow on header customer")
    public CustomersPage clickDeleteCustomerByArrowButton() {
        // clickElement() đã tự chờ element clickable trước khi click
        WebUI.clickElement(customerProfileMenuToggle);
        WebUI.clickElement(deleteCustomerLink);
        WebUI.acceptAlert();
        return this;
    }
    /**
     * Chờ về tới trang DANH SÁCH Customers (vd sau khi xoá, web tự chuyển về đây).
     * Không dùng verifyNavigateToCustomerPage() cho việc này: nó chỉ chờ URL chứa "/admin/clients",
     * mà URL trang Profile "/admin/clients/client/123" đã chứa sẵn chuỗi đó nên qua ngay khi trang chưa chuyển.
     * Header "Customers Summary" thì chỉ có ở trang danh sách.
     */
    @Step("Chờ trang danh sách Customers hiển thị")
    public CustomersPage waitForCustomerListPage() {
        WebUI.waitForElementVisible(customersSummaryHeader);
        WebUI.waitForPageLoaded();
        return this;
    }

    /** Gõ từ khoá vào ô Search của bảng Customers và CHỜ bảng lọc xong (xem WebUI.searchDataTable). */
    @Step("Search customer: {0}")
    public CustomersPage searchCustomer(String keyword) {
        WebUI.searchDataTable(customersTableId, keyword);
        return this;
    }

    // ===== Getter data for test assert =====
    // Chỉ đọc dữ liệu, KHÔNG assert. Element phải đang hiển thị nên test cần đứng
    // đúng tab trước khi gọi:
    // Customer Details -> clickCustomerDetailsTab(), Billing/Shipping ->
    // clickBillingAndShippingTab().
    // Riêng giá trị đang chọn của selectpicker được đọc từ thẻ select gốc nên không
    // phụ thuộc tab.

    /**
     * Có customer nào tên ĐÚNG BẰNG company trong bảng Customers đang hiển thị không.
     * Gọi sau searchCustomer() để bảng đã lọc xong. So khớp tuyệt đối với link tên company,
     * nên customer khác có tên chứa company bên trong (vd "ABC" và "ABC 2") không bị tính nhầm.
     */
    public boolean isCustomerInList(String company) {
        return WebUI.isLinkInDataTable(customersTableId, company);
    }

    /**
     * Số customer đang hiển thị trong bảng (trang hiện tại). Trả về 0 khi bảng hiện "No matching records found".
     * Gọi sau searchCustomer() để bảng đã lọc xong.
     */
    public int getCustomerResultCount() {
        return WebUI.getDataTableRowCount(customersTableId);
    }

    /** Bảng Customers đang hiện ô "No matching records found" (không có kết quả). */
    public boolean isCustomerTableEmpty() {
        return WebUI.isDataTableEmpty(customersTableId);
    }

    public boolean isCustomerProfileDisplayed() {
        return WebUI.isElementVisible(customerProfileHeader);
    }

    public boolean isShowPrimaryContactChecked() {
        return WebUI.isElementSelected(showPrimaryContactCheckbox);
    }

    public String getCompany() {
        return WebUI.getElementValue(companyInput);
    }

    public String getVatNumber() {
        return WebUI.getElementValue(vatNumberInput);
    }

    public String getPhone() {
        return WebUI.getElementValue(phoneInput);
    }

    public String getWebsite() {
        return WebUI.getElementValue(websiteInput);
    }

    public String getSelectedGroups() {
        return WebUI.getSelectedOptionsText(groupsSelect);
    }

    public String getSelectedCurrency() {
        return WebUI.getSelectedOptionsText(defaultCurrencySelect);
    }

    public String getSelectedLanguage() {
        return WebUI.getSelectedOptionsText(defaultLanguageSelect);
    }

    public String getAddress() {
        return WebUI.getElementValue(addressTextarea);
    }

    public String getCity() {
        return WebUI.getElementValue(cityInput);
    }

    public String getState() {
        return WebUI.getElementValue(stateInput);
    }

    public String getZipCode() {
        return WebUI.getElementValue(zipCodeInput);
    }

    public String getSelectedCountry() {
        return WebUI.getSelectedOptionsText(countrySelect);
    }

    public String getBillingStreet() {
        return WebUI.getElementValue(billingStreetTextarea);
    }

    public String getBillingCity() {
        return WebUI.getElementValue(billingCityInput);
    }

    public String getBillingState() {
        return WebUI.getElementValue(billingStateInput);
    }

    public String getBillingZipCode() {
        return WebUI.getElementValue(billingZipCodeInput);
    }

    public String getSelectedBillingCountry() {
        return WebUI.getSelectedOptionsText(billingCountrySelect);
    }

    public String getShippingStreet() {
        return WebUI.getElementValue(shippingStreetTextarea);
    }

    public String getShippingCity() {
        return WebUI.getElementValue(shippingCityInput);
    }

    public String getShippingState() {
        return WebUI.getElementValue(shippingStateInput);
    }

    public String getShippingZipCode() {
        return WebUI.getElementValue(shippingZipCodeInput);
    }

    public String getSelectedShippingCountry() {
        return WebUI.getSelectedOptionsText(shippingCountrySelect);
    }

    @Step("Chờ trang Profile của Customer hiển thị")
    public CustomersPage waitForCustomerProfilePage() {
        WebUI.waitForPageLoaded();
        WebUI.waitForCurrentURLMatches(".*/admin/clients/client/\\d+$");
        WebUI.waitForElementVisible(companyInput);

        return this;
    }

}
