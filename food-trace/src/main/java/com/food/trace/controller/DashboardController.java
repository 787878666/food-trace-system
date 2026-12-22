package com.food.trace.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.food.trace.common.R;
import com.food.trace.domain.entity.NodeEnterprise;
import com.food.trace.domain.entity.TraceRecord;
import com.food.trace.service.NodeEnterpriseService;
import com.food.trace.service.TraceRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private NodeEnterpriseService enterpriseService;

    @Autowired
    private TraceRecordService traceRecordService;

    @GetMapping("/stats")
    public R stats() {
        long enterpriseCount = enterpriseService.count();
        long traceCodeCount = traceRecordService.count();
        long totalRecords = traceRecordService.count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("enterpriseCount", enterpriseCount);
        stats.put("traceCodeCount", traceCodeCount);
        stats.put("totalRecords", totalRecords);
        return R.ok().put("data", stats);
    }

    @GetMapping("/enterprise-type-chart")
    public R enterpriseTypeChart() {
        List<NodeEnterprise> list = enterpriseService.list();
        Map<String, Integer> typeMap = new LinkedHashMap<>();
        typeMap.put("breeding", 0);
        typeMap.put("slaughter", 0);
        typeMap.put("wholesale", 0);
        typeMap.put("retail", 0);

        for (NodeEnterprise e : list) {
            String type = e.getEnterpriseType();
            typeMap.merge(type, 1, Integer::sum);
        }

        List<String> names = Arrays.asList("养殖企业", "屠宰企业", "批发企业", "零售企业");
        List<String> keys = Arrays.asList("breeding", "slaughter", "wholesale", "retail");
        List<Integer> counts = new ArrayList<>();
        for (String k : keys) {
            counts.add(typeMap.getOrDefault(k, 0));
        }

        return R.ok().put("names", names).put("counts", counts);
    }

    @GetMapping("/trace-trend")
    public R traceTrend() {
        List<TraceRecord> records = traceRecordService.list();
        Map<String, Integer> dayMap = new TreeMap<>();
        for (TraceRecord r : records) {
            if (r.getCreateTime() != null) {
                String day = r.getCreateTime().toLocalDate().toString();
                dayMap.merge(day, 1, Integer::sum);
            }
        }

        List<String> dates = new ArrayList<>(dayMap.keySet());
        List<Integer> counts = new ArrayList<>();
        for (String d : dates) {
            counts.add(dayMap.get(d));
        }

        return R.ok().put("dates", dates).put("counts", counts);
    }
}
