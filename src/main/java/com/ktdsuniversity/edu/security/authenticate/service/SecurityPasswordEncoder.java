package com.ktdsuniversity.edu.security.authenticate.service;

import org.jspecify.annotations.Nullable;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ktdsuniversity.edu.members.helpers.SHA256Util;

/**
 * DB에 있는 비밀번호와 로그인 요청 정보의 비밀번호와의 일치 검사
 * 
 * 필요한 데이터
 * 1. DB의 회원 (암호화 된) 비밀번호
 * 2. 로그인 요청 정보 중 (평문인) 비밀번호
 * 3. 로그인 요청 정보 중 비밀번호의 암호화를 위한 salt 정보
 */
public class SecurityPasswordEncoder implements PasswordEncoder {

  /**
   * 로그인 요청 정보 중 비밀번호 암호화 코드
   * 
   * @param rawPassword: 암호화 안 된 평문 비밀번호
   * @return 암호화 된 비밀번호
   */
  @Override
  public @Nullable String encode(@Nullable CharSequence rawPassword) {
    // 기본 PasswordEncoder 규격 메소드
    // 현재 프로젝트는 salt가 필요해서 아래 오버로딩 메소드 사용
    return null;
  }

  /**
   * 로그인 요청 정보 중 평문 비밀번호와 DB에 있는 암호화된 비밀번호 일치 검사
   * 평문 비밀번호 -> 암호화 -> DB의 암호와 비교
   */
  @Override
  public boolean matches(@Nullable CharSequence rawPassword, @Nullable String encodedPassword) {
    // 기본 PasswordEncoder 규격 메소드
    // 현재 프로젝트는 salt가 필요해서 아래 오버로딩 메소드 사용
    return false;
  }

  // salt로 비밀번호 암호화
  public String encode(String rawPassword, String salt) {
    // SHA256 암호화 결과 반환
    return SHA256Util.getEncrypt(rawPassword, salt);
  }

  // 입력 비밀번호와 저장된 비밀번호 비교
  public boolean matches(String rawPassword, String salt, String encodedPassword) {
    // 입력 비밀번호 암호화 결과와 DB 비밀번호 비교
    return this.encode(rawPassword, salt).equals(encodedPassword);
  }
}
