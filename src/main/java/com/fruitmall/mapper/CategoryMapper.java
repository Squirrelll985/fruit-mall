package com.fruitmall.mapper;

import com.fruitmall.entity.Category;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CategoryMapper {

    @Select("SELECT * FROM t_category ORDER BY sort_no ASC, id ASC")
    List<Category> listAll();

    @Select("SELECT * FROM t_category WHERE status = 1 ORDER BY sort_no ASC, id ASC")
    List<Category> listEnabled();

    @Select("""
            SELECT c.*, (SELECT COUNT(*) FROM t_product p WHERE p.category_id = c.id AND p.shelf_status = 1) AS product_count
            FROM t_category c ORDER BY c.sort_no ASC, c.id ASC
            """)
    List<Category> listWithCount();

    @Select("SELECT * FROM t_category WHERE id = #{id}")
    Category findById(Long id);

    @Select("SELECT COUNT(*) FROM t_product WHERE category_id = #{id}")
    long countProducts(Long id);

    @Insert("INSERT INTO t_category(name, sort_no, icon, status, create_time) " +
            "VALUES(#{name}, #{sortNo}, #{icon}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Category category);

    @Update("UPDATE t_category SET name = #{name}, sort_no = #{sortNo}, icon = #{icon}, status = #{status} WHERE id = #{id}")
    int update(Category category);

    @Delete("DELETE FROM t_category WHERE id = #{id}")
    int deleteById(Long id);
}
