package com.food.trace.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.food.trace.common.PageResult;
import com.food.trace.common.R;
import com.food.trace.common.UserContext;
import com.food.trace.domain.entity.EnterpriseSupplyChain;
import com.food.trace.domain.entity.NodeEnterprise;
import com.food.trace.service.EnterpriseSupplyChainService;
import com.food.trace.service.NodeEnterpriseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/supply-chain")
public class SupplyChainController {

    private static final Map<String, Integer> TYPE_ORDER = new HashMap<>();
    static {
        TYPE_ORDER.put("breeding", 1);
        TYPE_ORDER.put("slaughter", 2);
        TYPE_ORDER.put("wholesale", 3);
        TYPE_ORDER.put("retail", 4);
    }

    @Autowired
    private EnterpriseSupplyChainService supplyChainService;

    @Autowired
    private NodeEnterpriseService enterpriseService;

    @GetMapping("/page")
    public PageResult<EnterpriseSupplyChain> page(@RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "10") int limit,
                                                   @RequestParam(required = false) String enterpriseType,
                                                   @RequestParam(required = false) Integer batchId) {
        Page<EnterpriseSupplyChain> p = new Page<>(page, limit);
        if (enterpriseType != null && !enterpriseType.isEmpty()) {
            p = supplyChainService.pageByEnterpriseType(p, enterpriseType);
        }

        if (UserContext.isEnterprise()) {
            Integer eid = UserContext.getCurrentUser().getEnterpriseId();
            if (eid != null) {
                p = supplyChainService.lambdaQuery()
                    .and(w -> w.eq(EnterpriseSupplyChain::getUpstreamEnterpriseId, eid)
                               .or().eq(EnterpriseSupplyChain::getDownstreamEnterpriseId, eid))
                    .orderByDesc(EnterpriseSupplyChain::getId)
                    .page(p);
            }
        } else if (enterpriseType == null || enterpriseType.isEmpty()) {
            p = supplyChainService.page(p);
        }
        if (batchId != null) {
            List<EnterpriseSupplyChain> records = p.getRecords();
            records = records.stream()
                .filter(r -> batchId.equals(r.getBatchId()))
                .collect(java.util.stream.Collectors.toList());
            p.setRecords(records);
            p.setTotal(records.size());
        }
        return new PageResult<>(p);
    }

    @GetMapping("/upstream")
    public R getUpstream(@RequestParam(required = false) Integer enterpriseId) {
        Integer eid = enterpriseId;
        if (eid == null && UserContext.isEnterprise()) {
            eid = UserContext.getCurrentUser().getEnterpriseId();
        }
        if (eid == null) return R.error("请指定企业ID");
        List<EnterpriseSupplyChain> list = supplyChainService.getByUpstreamEnterprise(eid);
        return R.ok().put("data", list);
    }

    @GetMapping("/downstream")
    public R getDownstream(@RequestParam(required = false) Integer enterpriseId) {
        Integer eid = enterpriseId;
        if (eid == null && UserContext.isEnterprise()) {
            eid = UserContext.getCurrentUser().getEnterpriseId();
        }
        if (eid == null) return R.error("请指定企业ID");
        List<EnterpriseSupplyChain> list = supplyChainService.getByDownstreamEnterprise(eid);
        return R.ok().put("data", list);
    }

    @GetMapping("/{id}")
    public R getById(@PathVariable Integer id) {
        EnterpriseSupplyChain sc = supplyChainService.getById(id);
        if (sc != null) return R.ok().put("data", sc);
        return R.error("上下游关系不存在");
    }

    @PostMapping("/add")
    public R add(@RequestBody EnterpriseSupplyChain sc) {
        Integer upstream = sc.getUpstreamEnterpriseId();
        Integer downstream = sc.getDownstreamEnterpriseId();
        if (upstream == null || downstream == null) return R.error("上下游企业不能为空");
        if (upstream.equals(downstream)) return R.error("上下游不能是同一家企业");

        NodeEnterprise upEnt = enterpriseService.getById(upstream);
        NodeEnterprise downEnt = enterpriseService.getById(downstream);
        if (upEnt == null || downEnt == null) return R.error("企业不存在");

        Integer upOrder = TYPE_ORDER.get(upEnt.getEnterpriseType());
        Integer downOrder = TYPE_ORDER.get(downEnt.getEnterpriseType());
        if (upOrder == null || downOrder == null) return R.error("企业类型无效");
        if (upOrder >= downOrder) return R.error("上游企业的供应链位置必须在下游企业之前");

        if (UserContext.isEnterprise()) {
            Integer eid = UserContext.getCurrentUser().getEnterpriseId();
            if (!eid.equals(upstream) && !eid.equals(downstream)) return R.error("只能为自己企业建立上下游关系");
            supplyChainService.save(sc);
            return R.ok("添加成功");
        }
        if (!UserContext.isSuperAuditor() && !UserContext.isAuditor()) return R.error("无权限");
        supplyChainService.save(sc);
        return R.ok("添加成功");
    }

    @PostMapping("/update")
    public R update(@RequestBody EnterpriseSupplyChain sc) {
        EnterpriseSupplyChain old = supplyChainService.getById(sc.getId());
        if (old == null) return R.error("关系不存在");

        if (UserContext.isEnterprise()) {
            Integer eid = UserContext.getCurrentUser().getEnterpriseId();
            if (!eid.equals(old.getUpstreamEnterpriseId()) && !eid.equals(old.getDownstreamEnterpriseId()))
                return R.error("无权限");
            supplyChainService.updateById(sc);
            return R.ok("更新成功");
        }
        if (!UserContext.isSuperAuditor() && !UserContext.isAuditor()) return R.error("无权限");
        supplyChainService.updateById(sc);
        return R.ok("更新成功");
    }

    @PostMapping("/delete")
    public R delete(@RequestParam Integer id) {
        if (!UserContext.isSuperAuditor()) return R.error("无权限");
        supplyChainService.removeById(id);
        return R.ok("删除成功");
    }
}