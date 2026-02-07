package com.ecommerce.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

@Controller
public class GoldDataController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/gold")
    public String goldDashboard(Model model) {
        // Adjust table name to your gold layer output
        String sql = "SELECT date, state, total_sales, avg_rating FROM gold_daily_sales_by_state ORDER BY date DESC LIMIT 50";
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql);
        model.addAttribute("goldData", results);
        return "gold"; // renders src/main/resources/templates/gold.html
    }
}