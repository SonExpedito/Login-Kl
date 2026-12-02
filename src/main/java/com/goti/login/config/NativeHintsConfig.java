package com.goti.login.config;
import org.springframework.context.annotation.Configuration;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
@Configuration(proxyBeanMethods=false)
@RegisterReflectionForBinding({com.goti.login.dto.AuthDTOs.RegistroDTO.class, com.goti.login.dto.AuthDTOs.LoginDTO.class})
public class NativeHintsConfig {}
