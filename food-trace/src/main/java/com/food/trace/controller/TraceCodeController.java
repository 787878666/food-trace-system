package com.food.trace.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.food.trace.common.PageResult;
import com.food.trace.common.R;
import com.food.trace.common.UserContext;
import com.food.trace.domain.entity.TraceCode;
import com.food.trace.domain.vo.TraceChainVO;
import com.food.trace.service.TraceCodeService;
import com.food.trace.service.TraceRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/trace/code")
public class TraceCodeController {

    @Autowired
    private TraceCodeService traceCodeService;

    @Autowired
    private TraceRecordService traceRecordService;

    @PostMapping("/generate")
    public R generate(@RequestParam String productName) {
        if (!UserContext.isSuperAuditor() && !UserContext.isEnterprise()) return R.error("无权限");
        String code = traceCodeService.generateTraceCode(productName);
        return R.ok("生成成功").put("data", code);
    }

    @GetMapping("/query/{code}")
    public R queryByCode(@PathVariable String code) {
        LambdaQueryWrapper<TraceCode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TraceCode::getCode, code);
        TraceCode tc = traceCodeService.getOne(wrapper);
        if (tc != null) {
            List<TraceChainVO> chain = traceRecordService.getChainByTraceCode(code);
            return R.ok().put("traceCode", tc).put("chain", chain);
        }
        return R.error("溯源码不存在");
    }

    @GetMapping("/page")
    public PageResult<TraceCode> page(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "10") int limit,
                                      @RequestParam(required = false) String productName) {
        LambdaQueryWrapper<TraceCode> wrapper = new LambdaQueryWrapper<>();
        if (productName != null && !productName.isEmpty()) {
            wrapper.like(TraceCode::getProductName, productName);
        }
        wrapper.orderByDesc(TraceCode::getId);
        Page<TraceCode> p = traceCodeService.page(new Page<>(page, limit), wrapper);
        return new PageResult<>(p);
    }
}
