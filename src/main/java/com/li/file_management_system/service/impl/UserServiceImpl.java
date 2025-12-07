package com.li.file_management_system.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.li.file_management_system.common.ErrorCode;
import com.li.file_management_system.exception.BusinessException;
import com.li.file_management_system.exception.ThrowUtils;
import com.li.file_management_system.mapper.UserMapper;
import com.li.file_management_system.model.dto.UserRegisterRequest;
import com.li.file_management_system.model.dto.UserLoginRequest;
import com.li.file_management_system.model.dto.VerifyCodeRequest;
import com.li.file_management_system.model.dto.TempUser;
import com.li.file_management_system.model.entity.User;
import com.li.file_management_system.model.vo.UserVO;
import com.li.file_management_system.service.UserService;
import com.li.file_management_system.util.EmailSender;
import com.li.file_management_system.util.PasswordUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.regex.Pattern;

/**
* @author Asus
* @description 针对表【user】的数据库操作Service实现
* @createDate 2025-12-07 12:16:12
*/
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService{
    
    // 临时存储验证码的map（实际项目中应使用Redis等中间件）
    private static final Map<String, String> verificationCodes = new HashMap<>();
    private static final Map<String, TempUser> tempUsers = new HashMap<>();

    @Override
    public boolean sendRegisterCode(UserRegisterRequest userRegisterRequest) {
        // 参数校验
        if (userRegisterRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        
        String email = userRegisterRequest.getEmail();
        String username = userRegisterRequest.getUsername();
        String password = userRegisterRequest.getPassword();
        
        ThrowUtils.throwIf(email == null || email.isEmpty(), ErrorCode.PARAMS_ERROR, "邮箱不能为空");
        ThrowUtils.throwIf(username == null || username.isEmpty(), ErrorCode.PARAMS_ERROR, "用户名不能为空");
        ThrowUtils.throwIf(password == null || password.isEmpty(), ErrorCode.PARAMS_ERROR, "密码不能为空");
        
        // 邮箱格式校验
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        ThrowUtils.throwIf(!Pattern.matches(emailRegex, email), ErrorCode.PARAMS_ERROR, "邮箱格式不正确");
        
        // 检查邮箱是否已被注册
        User existUser = this.getOne(new QueryWrapper<User>().eq("email", email));
        ThrowUtils.throwIf(existUser != null, ErrorCode.PARAMS_ERROR, "该邮箱已被注册");
        
        // 生成6位随机验证码
        String code = String.valueOf(100000 + new Random().nextInt(900000));
        
        // 发送邮件
        try {
            EmailSender.sendEmail(email, "文件管理系统注册验证码", code);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "邮件发送失败");
        }
        
        // 保存验证码和临时用户信息
        verificationCodes.put(email, code);
        tempUsers.put(email, new TempUser(email, username, password));
        
        return true;
    }

    @Override
    public UserVO verifyAndRegister(VerifyCodeRequest verifyCodeRequest) {
        // 参数校验
        if (verifyCodeRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        
        String email = verifyCodeRequest.getEmail();
        String code = verifyCodeRequest.getCode();
        
        ThrowUtils.throwIf(email == null || email.isEmpty(), ErrorCode.PARAMS_ERROR, "邮箱不能为空");
        ThrowUtils.throwIf(code == null || code.isEmpty(), ErrorCode.PARAMS_ERROR, "验证码不能为空");
        
        // 验证验证码
        String storedCode = verificationCodes.get(email);
        ThrowUtils.throwIf(storedCode == null, ErrorCode.PARAMS_ERROR, "请先获取验证码");
        ThrowUtils.throwIf(!storedCode.equals(code), ErrorCode.PARAMS_ERROR, "验证码错误");
        
        // 获取临时用户信息
        TempUser tempUser = tempUsers.get(email);
        ThrowUtils.throwIf(tempUser == null, ErrorCode.PARAMS_ERROR, "注册信息已过期，请重新注册");
        
        // 创建用户
        User user = new User();
        user.setEmail(tempUser.getEmail());
        user.setUsername(tempUser.getUsername());
        // 对密码进行加密处理
        String salt = PasswordUtils.generateSalt();
        String hashedPassword = PasswordUtils.hashPassword(tempUser.getPassword(), salt);
        user.setPassword(hashedPassword + ":" + salt);
        
        boolean saveResult = this.save(user);
        ThrowUtils.throwIf(!saveResult, ErrorCode.OPERATION_ERROR, "注册失败");
        
        // 清除临时数据
        verificationCodes.remove(email);
        tempUsers.remove(email);
        
        // 清除密码后返回
        user.setPassword(null);
        // 转换为UserVO
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }

    @Override
    public String userLogin(UserLoginRequest userLoginRequest) {
        // 参数校验
        if (userLoginRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        
        String email = userLoginRequest.getEmail();
        String password = userLoginRequest.getPassword();
        
        ThrowUtils.throwIf(email == null || email.isEmpty(), ErrorCode.PARAMS_ERROR, "邮箱不能为空");
        ThrowUtils.throwIf(password == null || password.isEmpty(), ErrorCode.PARAMS_ERROR, "密码不能为空");
        
        // 查询用户
        User user = this.getOne(new QueryWrapper<User>().eq("email", email));
        ThrowUtils.throwIf(user == null, ErrorCode.PARAMS_ERROR, "用户不存在");
        
        // 验证密码
        String[] parts = user.getPassword().split(":");
        if (parts.length != 2) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "密码存储格式错误");
        }
        
        String hashedPassword = parts[0];
        String salt = parts[1];
        
        boolean passwordValid = PasswordUtils.verifyPassword(password, hashedPassword, salt);
        ThrowUtils.throwIf(!passwordValid, ErrorCode.PARAMS_ERROR, "密码错误");
        
        // 登录并颁发token
        StpUtil.login(user.getId());
        return StpUtil.getTokenValue();
    }
}