package com.chatroom.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码生成工具类
 * 用于生成BCrypt加密的密码
 */
public class PasswordGenerator {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // 测试用户的明文密码
        String plainPassword = "123456";

        // 生成加密后的密码
        String encodedPassword = encoder.encode(plainPassword);

        System.out.println("明文密码: " + plainPassword);
        System.out.println("加密后的密码: " + encodedPassword);
        System.out.println("验证密码: " + encoder.matches(plainPassword, encodedPassword));
    }
}
