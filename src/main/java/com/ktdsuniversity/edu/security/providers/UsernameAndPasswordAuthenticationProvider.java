package com.ktdsuniversity.edu.security.providers;

import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ktdsuniversity.edu.members.vo.MembersVO;
import com.ktdsuniversity.edu.security.authenticate.service.SecurityPasswordEncoder;
import com.ktdsuniversity.edu.security.user.SecurityUser;

/**
 * Spring Security의 인증(아이디, 비밀번호 일치 검사) 공급자
 * 사용자의 인증 정보가 일치할 경우 Authentication Token을 발급해 SecurityContext에 저장
 */
public class UsernameAndPasswordAuthenticationProvider implements AuthenticationProvider {

  // 로그인 시 전송한 아이디로 회원 정보 조회
  private final UserDetailsService userDetailsService;

  // 로그인 시 전송한 비밀번호와 회원 비밀번호 비교
  private final PasswordEncoder passwordEncoder;

  // 생성자로 필요한 객체 주입받음
  public UsernameAndPasswordAuthenticationProvider(UserDetailsService userDetailsService,
      PasswordEncoder passwordEncoder) {
    // 사용자 조회 서비스 보관
    this.userDetailsService = userDetailsService;
    // 비밀번호 비교 객체 보관
    this.passwordEncoder = passwordEncoder;
  }

  /**
   * 사용자로부터 Spring Security 로그인 요청이 있을 때마다 실행
   * 
   * 사용자가 보내준 아이디, 비밀번호를 이용해 인증 수행
   * UserDetailsService 인터페이스를 이용해 사용자 정보 조회 ->
   * PasswordEncoder 인터페이스를 이용해 사용자 비밀번호 검증 ->
   * 인증 정보가 일치할 때만 UsernamePasswordAuthenticationToken 발급
   * 
   * @param authentication 사용자가 로그인 요청한 정보(아이디, 비밀번호)
   * @return UsernamePasswordAuthenticationToken
   */
  @Override
  public @Nullable Authentication authenticate(Authentication authentication) throws AuthenticationException {
    // 로그인에 사용된 아이디 꺼냄
    String email = authentication.getName();

    // 이메일로 회원 정보 조회
    UserDetails userDetails = this.userDetailsService.loadUserByUsername(email);

    // 계정이 잠긴 상태면
    if (!userDetails.isAccountNonLocked()) {
      // 잠금 예외 던짐
      throw new LockedException("아이디 또는 비밀번호가 일치하지 않습니다.");
    }

    // 사용자가 입력한 평문 비밀번호 꺼냄
    String rawPassword = authentication.getCredentials().toString();

    // 실제 SHA256 비교용 인코더로 형변환
    SecurityPasswordEncoder passwordComparator = (SecurityPasswordEncoder) this.passwordEncoder;

    // SecurityUser 안의 MembersVO 꺼냄
    MembersVO membersVO = ((SecurityUser) userDetails).getMembersVO();

    // salt로 비밀번호 일치 여부 검사
    boolean isMatch = passwordComparator.matches(rawPassword, membersVO.getSalt(), userDetails.getPassword());

    // 비밀번호가 다르면
    if (!isMatch) {
      // 로그인 실패 예외 던짐
      throw new BadCredentialsException("아이디 또는 비밀번호가 일치하지 않습니다.");
    }

    // 로그인 성공 시 SecurityContext에 저장할 인증 토큰 발급
    return new UsernamePasswordAuthenticationToken(
        membersVO,
        userDetails.getPassword(),
        userDetails.getAuthorities());
  }

  /**
   * 인증 공급자가 발급하는 토큰의 종류 설정
   * 
   * @param authentication: authenticate() 메소드가 발급한 토큰의 클래스
   * @return authenticate()가 발급한 토큰의 클래스가 적절한 지 여부
   */
  @Override
  public boolean supports(Class<?> authentication) {
    // UsernamePasswordAuthenticationToken 타입만 처리
    return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
  }
}
