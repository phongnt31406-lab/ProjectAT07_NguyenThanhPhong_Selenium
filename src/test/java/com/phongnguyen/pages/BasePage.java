package com.phongnguyen.pages;

import org.openqa.selenium.By;

import com.phongnguyen.frameworks.keywords.WebUI;

import io.qameta.allure.Step;

/**
 * Phần dùng chung của mọi page trong CRM (menu điều hướng bên trái).
 * Chỉ chứa thứ RIÊNG của hệ thống đang test. Hàm thao tác UI dùng được cho mọi web
 * (selectpicker, xpathLiteral...) nằm ở framework: WebUI.
 */
public class BasePage {
    By dashboardMenu = By.xpath("//span[normalize-space()='Dashboard']");
    By customersMenu = By.xpath("//span[normalize-space()='Customers']");
    By projectsMenu = By.xpath("//span[normalize-space()='Projects']");
    By tasksMenu = By.xpath("//span[normalize-space()='Tasks']");

    @Step("Click menu Dashboard")
    public DashboardPage clickDashboardMenu() {
        WebUI.clickElement(dashboardMenu);

        return new DashboardPage();
    }

    @Step("Click menu Customers")
    public CustomersPage clickCustomersMenu() {
        WebUI.clickElement(customersMenu);

        return new CustomersPage();
    }

    @Step("Click menu Projects")
    public ProjectsPage clickProjectsMenu() {
        WebUI.clickElement(projectsMenu);

        return new ProjectsPage();
    }

    // @Step("Click menu Tasks")
    // public TasksPage clickTasksMenu() {
    // WebUI.clickElement(tasksMenu);

    // return new TasksPage();
    // }
}
