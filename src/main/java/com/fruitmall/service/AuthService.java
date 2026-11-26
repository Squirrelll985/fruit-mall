package com.fruitmall.service;

import com.fruitmall.common.BizException;
import com.fruitmall.common.Constants;
import com.fruitmall.dto.RegisterForm;
import com.fruitmall.entity.Shop;
import com.fruitmall.entity.User;
import com.fruitmall.mapper.ShopMapper;
import com.fruitmall.mapper.UserMapper;
import com.fruitmall.util.PasswordUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserMapper userMapper;
    private final ShopMapper shopMapper;

    public AuthService(UserMapper userMapper, ShopMapper shopMapper) {
        this.userMapper = userMapper;
        this.shopMapper = shopMapper;
    }

    /**
     * 三种角色共用一套登录逻辑。密码错误和账号不存在返回同一句提示，
     * 免得被人拿着用户名去试。
     */
    public User login(String username, String password) {
        if (username == null || password == null) {
            throw new BizException(400, "请输入用户名和密码");
        }
        User user = userMapper.findByUsername(username.trim());
        if (user == null || !PasswordUtil.matches(password, user.getSalt(), user.getPassword())) {
            throw new BizException(401, "用户名或密码不正确");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(403, "该账号已被禁用，请联系平台管理员");
        }
        if (Constants.ROLE_MERCHANT.equals(user.getRole())) {
            Shop shop = shopMapper.findByMerchantId(user.getId());
            if (shop != null) {
                user.setShopName(shop.getShopName());
            }
        }
        user.setPassword(null);
        user.setSalt(null);
        return user;
    }

    @Transactional(rollbackFor = Exception.class)
    public User register(RegisterForm form) {
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new BizException(400, "两次输入的密码不一致");
        }
        if (userMapper.findByUsername(form.getUsername()) != null) {
            throw new BizException(400, "该用户名已被注册");
        }
        String salt = PasswordUtil.newSalt();
        User user = new User();
        user.setUsername(form.getUsername());
        user.setSalt(salt);
        user.setPassword(PasswordUtil.encode(form.getPassword(), salt));
        user.setRealName(form.getRealName() == null || form.getRealName().isBlank()
                ? form.getUsername() : form.getRealName().trim());
        user.setPhone(form.getPhone());
        user.setRole(Constants.ROLE_CUSTOMER);
        user.setStatus(1);
        userMapper.insert(user);

        User saved = userMapper.findById(user.getId());
        saved.setPassword(null);
        saved.setSalt(null);
        return saved;
    }
}
