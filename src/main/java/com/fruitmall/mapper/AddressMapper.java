package com.fruitmall.mapper;

import com.fruitmall.entity.Address;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AddressMapper {

    @Select("SELECT * FROM t_address WHERE user_id = #{userId} ORDER BY is_default DESC, id DESC")
    List<Address> listByUser(Long userId);

    @Select("SELECT * FROM t_address WHERE id = #{id}")
    Address findById(Long id);
}
