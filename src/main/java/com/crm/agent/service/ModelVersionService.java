package com.crm.agent.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crm.agent.common.BusinessException;
import com.crm.agent.entity.db.ModelVersion;
import com.crm.agent.mapper.ModelVersionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 模型版本管理服务
 * 提供模型版本的查询与上下线管理
 */
@Service
@RequiredArgsConstructor
public class ModelVersionService {

    private final ModelVersionMapper modelVersionMapper;

    /**
     * 分页查询模型版本
     */
    public Page<ModelVersion> page(int pageNum, int pageSize) {
        return modelVersionMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<ModelVersion>()
                        .orderByDesc(ModelVersion::getCreateTime));
    }

    /**
     * 获取已上线模型版本
     */
    public List<ModelVersion> listEnabled() {
        return modelVersionMapper.selectList(
                new LambdaQueryWrapper<ModelVersion>().eq(ModelVersion::getStatus, 1));
    }

    /**
     * 上线模型版本
     */
    public ModelVersion online(Long id) {
        ModelVersion version = getById(id);
        version.setStatus(1);
        modelVersionMapper.updateById(version);
        return version;
    }

    /**
     * 下线模型版本
     */
    public ModelVersion offline(Long id) {
        ModelVersion version = getById(id);
        version.setStatus(2);
        modelVersionMapper.updateById(version);
        return version;
    }

    private ModelVersion getById(Long id) {
        ModelVersion version = modelVersionMapper.selectById(id);
        if (version == null) {
            throw new BusinessException("模型版本不存在: " + id);
        }
        return version;
    }
}
