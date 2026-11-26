package com.fruitmall.mapper;

import com.fruitmall.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {

    @Select("SELECT * FROM t_user WHERE username = #{username}")
    User findByUsername(String username);

    @Select("SELECT * FROM t_user WHERE id = #{id}")
    User findById(Long id);

    @Insert("INSERT INTO t_user(username, password, salt, real_name, phone, email, role, status, create_time) " +
            "VALUES(#{username}, #{password}, #{salt}, #{realName}, #{phone}, #{email}, #{role}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("UPDATE t_user SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Update("UPDATE t_user SET real_name = #{realName}, phone = #{phone}, email = #{email} WHERE id = #{id}")
    int updateProfile(User user);

    @Select("""
            <script>
            SELECT * FROM t_user
            <where>
                <if test="keyword != null and keyword != ''">
                    AND (username LIKE CONCAT('%', #{keyword}, '%') OR real_name LIKE CONCAT('%', #{keyword}, '%')
                         OR phone LIKE CONCAT('%', #{keyword}, '%'))
                </if>
                <if test="role != null and role != ''">AND role = #{role}</if>
            </where>
            ORDER BY id ASC
            LIMIT #{offset}, #{limit}
            </script>
            """)
    List<User> pageList(@Param("keyword") String keyword, @Param("role") String role,
                        @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            <script>
            SELECT COUNT(*) FROM t_user
            <where>
                <if test="keyword != null and keyword != ''">
                    AND (username LIKE CONCAT('%', #{keyword}, '%') OR real_name LIKE CONCAT('%', #{keyword}, '%')
                         OR phone LIKE CONCAT('%', #{keyword}, '%'))
                </if>
                <if test="role != null and role != ''">AND role = #{role}</if>
            </where>
            </script>
            """)
    long countList(@Param("keyword") String keyword, @Param("role") String role);

    @Select("SELECT COUNT(*) FROM t_user")
    long countAll();

    @Select("SELECT COUNT(*) FROM t_user WHERE role = #{role}")
    long countByRole(String role);
}
