package com.food.trace.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.food.trace.common.PageResult;
import com.food.trace.common.R;
import com.food.trace.common.UserContext;
import com.food.trace.domain.dto.TraceRecordDTO;
import com.food.trace.domain.entity.TraceRecord;
import com.food.trace.domain.entity.SysUser;
import com.food.trace.service.TraceRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trace/record")
public class TraceRecordController {

    @Autowired
    private TraceRecordService traceRecordService;

    @PostMapping("/create")
    public R createRecord(@RequestBody TraceRecordDTO dto) {
        // 企业用户自动填入企业信息和操作人
        if (UserContext.isEnterprise()) {
            SysUser currentUser = UserContext.getCurrentUser();
            Integer enterpriseId = UserContext.getCurrentUser().getEnterpriseId();
            if (enterpriseId != null) {
                dto.setEnterpriseId(enterpriseId);
            }
            if (currentUser != null && currentUser.getRealName() != null && !currentUser.getRealName().isEmpty()) {
                dto.setOperator(currentUser.getRealName());
            }
        }
        TraceRecord record = traceRecordService.createRecord(dto);
        return R.ok("流通信息登记成功").put("data", record);
    }

    @GetMapping("/page")
    public PageResult<TraceRecord> page(@RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "10") int limit,
                                        @RequestParam(required = false) String traceCode,
                                        @RequestParam(required = false) String productName) {
        LambdaQueryWrapper<TraceRecord> wrapper = new LambdaQueryWrapper<>();
        if (UserContext.isEnterprise()) {
            Integer enterpriseId = UserContext.getCurrentUser().getEnterpriseId();
            if (enterpriseId != null) {
                wrapper.eq(TraceRecord::getEnterpriseId, enterpriseId);
            }
        }
        if (traceCode != null && !traceCode.isEmpty()) {
            wrapper.eq(TraceRecord::getTraceCode, traceCode);
        }
        if (productName != null && !productName.isEmpty()) {
            wrapper.like(TraceRecord::getProductName, productName);
        }
        wrapper.orderByDesc(TraceRecord::getId);
        Page<TraceRecord> p = traceRecordService.page(new Page<>(page, limit), wrapper);
        return new PageResult<>(p);
    }

    @GetMapping("/{id}")
    public R getById(@PathVariable Integer id) {
        TraceRecord record = traceRecordService.getById(id);
        if (record != null) {
            return R.ok().put("data", record);
        }
        return R.error("记录不存在");
    }

    @GetMapping("/chain/{traceCode}")
    public R getChain(@PathVariable String traceCode) {
        return R.ok().put("data", traceRecordService.getChainByTraceCode(traceCode));
    }

    @PostMapping("/update")
    public R update(@RequestBody TraceRecord record) {
        if (!UserContext.isSuperAuditor()) return R.error("无权限");
        traceRecordService.updateById(record);
        return R.ok("更新成功");
    }

    @PostMapping("/delete")
    public R delete(@RequestParam Integer id) {
        if (!UserContext.isSuperAuditor()) return R.error("无权限");
        traceRecordService.removeById(id);
        return R.ok("删除成功");
    }

    @PostMapping("/direct-update")
    public R directUpdate(@RequestBody TraceRecord record) {
        if (!UserContext.isSuperAuditor()) return R.error("无权限");
        traceRecordService.updateById(record);
        return R.ok("已更新");
    }
}
