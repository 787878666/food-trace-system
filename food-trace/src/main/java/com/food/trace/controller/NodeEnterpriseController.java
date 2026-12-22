package com.food.trace.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.food.trace.common.PageResult;
import com.food.trace.common.R;
import com.food.trace.common.UserContext;
import com.food.trace.domain.entity.NodeEnterprise;
import com.food.trace.service.NodeEnterpriseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.UUID;

@RestController
@RequestMapping("/api/enterprise")
public class NodeEnterpriseController {

    @Autowired
    private NodeEnterpriseService enterpriseService;

    private static final String UPLOAD_BASE = "d:\\vue-space\\upload\\traceCode\\";

    @GetMapping("/page")
    public PageResult<NodeEnterprise> page(@RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int limit,
                                           @RequestParam(required = false) String name,
                                           @RequestParam(required = false) String enterpriseType) {
        LambdaQueryWrapper<NodeEnterprise> wrapper = new LambdaQueryWrapper<>();
        if (UserContext.isEnterprise()) {
            Integer enterpriseId = UserContext.getCurrentUser().getEnterpriseId();
            if (enterpriseId != null) {
                wrapper.eq(NodeEnterprise::getId, enterpriseId);
            }
        }
        if (name != null && !name.isEmpty()) {
            wrapper.like(NodeEnterprise::getName, name);
        }
        if (enterpriseType != null && !enterpriseType.isEmpty()) {
            wrapper.eq(NodeEnterprise::getEnterpriseType, enterpriseType);
        }
        wrapper.orderByDesc(NodeEnterprise::getId);
        Page<NodeEnterprise> p = enterpriseService.page(new Page<>(page, limit), wrapper);
        return new PageResult<>(p);
    }

    @GetMapping("/{id}")
    public R getById(@PathVariable Integer id) {
        if (UserContext.isEnterprise()) {
            Integer enterpriseId = UserContext.getCurrentUser().getEnterpriseId();
            if (enterpriseId != null && !enterpriseId.equals(id)) {
                return R.error("无权限");
            }
        }
        NodeEnterprise ent = enterpriseService.getById(id);
        if (ent != null) {
            return R.ok().put("data", ent);
        }
        return R.error("企业不存在");
    }

    @PostMapping("/add")
    public R add(@RequestBody NodeEnterprise enterprise) {
        if (!UserContext.isSuperAuditor()) return R.error("无权限");
        enterpriseService.save(enterprise);
        return R.ok("添加成功");
    }

    @PostMapping("/update-status")
    public R updateStatus(@RequestBody NodeEnterprise enterprise) {
        if (UserContext.isEnterprise()) {
            Integer eid = UserContext.getCurrentUser().getEnterpriseId();
            if (eid == null || !eid.equals(enterprise.getId())) return R.error("无权限");
            enterpriseService.lambdaUpdate()
                .eq(NodeEnterprise::getId, enterprise.getId())
                .set(NodeEnterprise::getStatus, enterprise.getStatus())
                .update();
            return R.ok("状态已更新");
        }
        if (UserContext.isSuperAuditor()) {
            enterpriseService.updateById(enterprise);
            return R.ok("更新成功");
        }
        return R.error("无权限");
    }

    @PostMapping("/update")
    public R update(@RequestBody NodeEnterprise enterprise) {
        if (!UserContext.isSuperAuditor()) return R.error("无权限");
        enterpriseService.updateById(enterprise);
        return R.ok("更新成功");
    }

    @PostMapping("/delete")
    public R delete(@RequestParam Integer id) {
        if (!UserContext.isSuperAuditor()) return R.error("无权限");
        enterpriseService.removeById(id);
        return R.ok("删除成功");
    }

    @GetMapping("/all")
    public R all() {
        return R.ok().put("data", enterpriseService.list());
    }

    @GetMapping("/list")
    public R list() {
        if (UserContext.isSuperAuditor()) {
            return R.ok().put("data", enterpriseService.list());
        }
        if (UserContext.isEnterprise()) {
            Integer enterpriseId = UserContext.getCurrentUser().getEnterpriseId();
            if (enterpriseId != null) {
                return R.ok().put("data", enterpriseService.lambdaQuery().eq(NodeEnterprise::getId, enterpriseId).list());
            }
            return R.ok().put("data", java.util.Collections.emptyList());
        }
        return R.ok().put("data", enterpriseService.list());
    }

    @GetMapping("/list-by-type")
    public R listByType(@RequestParam String enterpriseType) {
        return R.ok().put("data", enterpriseService.lambdaQuery()
            .eq(NodeEnterprise::getEnterpriseType, enterpriseType)
            .list());
    }

    @PostMapping("/upload-license")
    public R uploadLicense(@RequestParam("file") MultipartFile file) {
        if (!UserContext.isEnterprise()) {
            return R.error("无权限");
        }
        Integer enterpriseId = UserContext.getCurrentUser().getEnterpriseId();
        if (enterpriseId == null) {
            return R.error("未关联企业");
        }
        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.toLowerCase().endsWith(".png")) {
            return R.error("仅支持PNG格式");
        }
        String randomName = UUID.randomUUID().toString().replace("-", "").substring(0, 16) + ".png";
        File dest = new File(UPLOAD_BASE + randomName);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            return R.error("文件上传失败");
        }
        enterpriseService.lambdaUpdate()
            .eq(NodeEnterprise::getId, enterpriseId)
            .set(NodeEnterprise::getLicenseImg, randomName)
            .update();
        return R.ok().put("imgName", randomName);
    }

    @GetMapping("/get-license-img")
    public void getLicenseImg(@RequestParam String imgName, HttpServletResponse response) throws IOException {
        File file = new File(UPLOAD_BASE + imgName);
        if (!file.exists()) {
            response.setStatus(404);
            return;
        }
        byte[] buff = Files.readAllBytes(file.toPath());
        response.setContentType("image/png");
        response.getOutputStream().write(buff);
    }
}