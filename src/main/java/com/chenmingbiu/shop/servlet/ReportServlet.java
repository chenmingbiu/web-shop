package com.chenmingbiu.shop.servlet;

import com.chenmingbiu.shop.model.CategorySales;
import com.chenmingbiu.shop.model.DailySales;
import com.chenmingbiu.shop.model.ProductSales;
import com.chenmingbiu.shop.model.ReportData;
import com.chenmingbiu.shop.service.ReportService;
import com.chenmingbiu.shop.util.Beans;
import com.chenmingbiu.shop.util.JsonUtil;
import com.chenmingbiu.shop.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 管理后台 · 销售统计报表（/admin/reports）。
 */
@WebServlet(name = "ReportServlet", urlPatterns = {"/admin/reports", "/admin/reports/"})
public class ReportServlet extends HttpServlet {

    private ReportService reportService;

    /** 从 Spring 容器取报表业务 Bean */
    @Override
    public void init() {
        reportService = Beans.get(getServletContext(), ReportService.class);
    }

    /** 生成报表数据与图表 JSON，转发到报表页 */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ReportData report = reportService.buildReport();
        req.setAttribute("report", report);

        // 图表数据：拼成 JS 数组字面量交给 Chart.js
        req.setAttribute("dailyLabelsJson", JsonUtil.stringArray(
                report.getDailySales().stream().map(DailySales::getLabel).toList()));
        req.setAttribute("dailyValuesJson", JsonUtil.numberArray(
                report.getDailySales().stream().map(DailySales::getAmount).toList()));
        req.setAttribute("topLabelsJson", JsonUtil.stringArray(
                report.getTopProducts().stream().map(ProductSales::getProductName).toList()));
        req.setAttribute("topValuesJson", JsonUtil.numberArray(
                report.getTopProducts().stream().map(ProductSales::getQuantity).toList()));
        req.setAttribute("catLabelsJson", JsonUtil.stringArray(
                report.getCategorySales().stream().map(CategorySales::getName).toList()));
        req.setAttribute("catValuesJson", JsonUtil.numberArray(
                report.getCategorySales().stream().map(CategorySales::getAmount).toList()));

        WebUtil.forward(req, resp, "admin/report/index.jsp");
    }
}
