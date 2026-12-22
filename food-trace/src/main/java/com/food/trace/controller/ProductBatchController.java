package com.food.trace.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.food.trace.common.PageResult;
import com.food.trace.common.R;
import com.food.trace.common.UserContext;
import com.food.trace.domain.entity.ProductBatch;
import com.food.trace.domain.entity.NodeEnterprise;
import com.food.trace.service.NodeEnterpriseService;
import com.food.trace.service.ProductBatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/product-batch")
public class ProductBatchController {

    @Autowired
    private ProductBatchService productBatchService;

    @Autowired
    private NodeEnterpriseService enterpriseService;

    @GetMapping("/page")
    public PageResult<ProductBatch> page(@RequestParam(defaultValue = "1") int page,
                                         @RequestParam(defaultValue = "10") int limit,
                                         @RequestParam(required = false) String enterpriseType) {
        LambdaQueryWrapper<ProductBatch> wrapper = new LambdaQueryWrapper<>();
        if (enterpriseType != null && !enterpriseType.isEmpty()) {
            List<NodeEnterprise> enterprises = enterpriseService.lambdaQuery()
                .eq(NodeEnterprise::getEnterpriseType, enterpriseType)
                .list();
            List<Integer> eids = enterprises.stream().map(NodeEnterprise::getId).collect(Collectors.toList());
            if (eids.isEmpty()) {
                return new PageResult<>(new Page<>(page, limit));
            }
            wrapper.in(ProductBatch::getEnterpriseId, eids);
        }
        // 企业用户只看自己企业的批次
        if (UserContext.isEnterprise()) {
            Integer eid = UserContext.getCurrentUser().getEnterpriseId();
            if (eid != null) {
                wrapper.eq(ProductBatch::getEnterpriseId, eid);
            }
        }
        wrapper.orderByDesc(ProductBatch::getId);
        Page<ProductBatch> p = productBatchService.page(new Page<>(page, limit), wrapper);
        return new PageResult<>(p);
    }

    @GetMapping("/detail/{id}")
    public R detail(@PathVariable Integer id) {
        ProductBatch batch = productBatchService.getById(id);
        if (batch != null) {
            return R.ok().put("data", batch);
        }
        return R.error("批次不存在");
    }
    @GetMapping("/list-by-enterprise")
    public R listByEnterprise(@RequestParam(required = false) Integer enterpriseId) {
        LambdaQueryWrapper<ProductBatch> wrapper = new LambdaQueryWrapper<>();
        if (UserContext.isEnterprise()) {
            Integer eid = UserContext.getCurrentUser().getEnterpriseId();
            if (eid != null) {
                wrapper.eq(ProductBatch::getEnterpriseId, eid);
            } else {
                return R.ok().put("data", java.util.Collections.emptyList());
            }
        } else if (enterpriseId != null) {
            wrapper.eq(ProductBatch::getEnterpriseId, enterpriseId);
        } else {
            return R.ok().put("data", java.util.Collections.emptyList());
        }
        // 只返回已审核通过的批次
        wrapper.eq(ProductBatch::getStatus, 1);
        wrapper.orderByDesc(ProductBatch::getId);
        return R.ok().put("data", productBatchService.list(wrapper));
    }

    @PostMapping("/direct-update")
    public R directUpdate(@RequestBody ProductBatch batch) {
        if (!UserContext.isSuperAuditor()) return R.error("无权限");
        ProductBatch existing = productBatchService.getById(batch.getId());
        if (existing == null) return R.error("批次不存在");
        if (batch.getProductName() != null) existing.setProductName(batch.getProductName());
        if (batch.getProductType() != null) existing.setProductType(batch.getProductType());
        if (batch.getQuantity() != null) existing.setQuantity(batch.getQuantity());
        if (batch.getProductionDate() != null) existing.setProductionDate(batch.getProductionDate());
        if (batch.getOrigin() != null) existing.setOrigin(batch.getOrigin());
        if (batch.getDescription() != null) existing.setDescription(batch.getDescription());
        if (batch.getQualityReport() != null) existing.setQualityReport(batch.getQualityReport());
        productBatchService.updateById(existing);
        return R.ok("批次已更新");
    }
}
