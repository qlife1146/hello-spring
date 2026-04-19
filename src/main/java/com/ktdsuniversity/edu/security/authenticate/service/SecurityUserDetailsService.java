package com.ktdsuniversity.edu.security.authenticate.service;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.ktdsuniversity.edu.members.dao.MembersDao;
import com.ktdsuniversity.edu.members.vo.MembersVO;
import com.ktdsuniversity.edu.security.user.SecurityUser;

public class SecurityUserDetailsService implements UserDetailsService {

  // 회원 정보 조회 DAO
  private final MembersDao membersDao;

  // 생성자로 DAO 주입받음
  public SecurityUserDetailsService(MembersDao membersDao) {
    // 전달받은 DAO를 멤버변수에 보관
    this.membersDao = membersDao;
  }

  /**
   * 아이디로 데이터베이스의 회원 정보 조회
   * 
   * @param username: 아이디(이메일)
   * @return DB에서 조회한 회원 정보(SecurityUser)
   * @throws UsernameNotFoundException: DB에 회원의 정보가 없을 때 던지는 예외
   */
  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    // 이메일로 회원 정보 조회
    MembersVO loadedUser = this.membersDao.selectMemberByEmail(username);

    // 조회된 회원이 없으면
    if (loadedUser == null) {
      // 로그인 실패 예외 던짐
      throw new UsernameNotFoundException("아이디 또는 비밀번호가 일치하지 않습니다.");
    }

    // 회원 권한 목록 조회
    List<String> userRole = this.membersDao.selectMemberRolesByEmail(username);

    // 조회한 권한 목록을 회원 정보에 넣음
    loadedUser.setRoles(userRole);

    // 시큐리티에서 사용할 사용자 객체로 감싸서 반환
    return new SecurityUser(loadedUser);
  }
}
