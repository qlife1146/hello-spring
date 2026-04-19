package com.ktdsuniversity.edu.security.user;

import java.util.Collection;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.ktdsuniversity.edu.members.vo.MembersVO;

public class SecurityUser implements UserDetails {

  private static final long serialVersionUID = -3676137872L;

  private final MembersVO membersVO;

  public SecurityUser(MembersVO membersVO) {
    // 전달받은 회원 정보를 멤버변수에 저장
    this.membersVO = membersVO;
  }

  public MembersVO getMembersVO() {
    return this.membersVO;
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    if (this.membersVO.getRoles() == null) {
      return List.of();
    }

    return this.membersVO.getRoles().stream()
        .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
        .toList();
  }

  @Override
  public @Nullable String getPassword() {
    // 저장된 비밀번호 반환
    return this.membersVO.getPassword();
  }

  @Override
  public String getUsername() {
    // 시큐리티가 사용할 사용자 식별자(이메일)
    return this.membersVO.getEmail();
  }

  @Override
  public boolean isAccountNonLocked() {
    // BLOCK_YN 이 N 이면 잠기지 않은 계정
    return "N".equals(this.membersVO.getBlockYn());
  }
}
