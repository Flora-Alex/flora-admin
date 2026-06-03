package com.flora.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flora.system.entity.Customer;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客户表 Mapper
 * 
 * @author Flora
 * @date 2026-02-02
 */
@Mapper
public interface CustomerMapper extends BaseMapper<Customer> {

}
