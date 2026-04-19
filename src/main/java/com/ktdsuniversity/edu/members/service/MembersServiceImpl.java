package com.ktdsuniversity.edu.members.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ktdsuniversity.edu.common.utils.AuthUtils;
import com.ktdsuniversity.edu.exceptions.HelloSpringException;
import com.ktdsuniversity.edu.members.dao.MembersDao;
import com.ktdsuniversity.edu.members.helpers.SHA256Util;
import com.ktdsuniversity.edu.members.vo.LoginVO;
import com.ktdsuniversity.edu.members.vo.MembersVO;
import com.ktdsuniversity.edu.members.vo.request.RegistVO;
import com.ktdsuniversity.edu.members.vo.request.UpdateVO;
import com.ktdsuniversity.edu.members.vo.response.SearchResultVO;

@Service
public class MembersServiceImpl implements MembersService {

  @Autowired
  private MembersDao membersDao;

  @Override
  public boolean createNewMember(RegistVO registVO) {

    MembersVO membersVO = this.membersDao.selectMemberByEmail(registVO.getEmail());
    if (membersVO != null) {
      throw new HelloSpringException(
          "이미 사용 중인 이메일입니다.",
          "members/regist",
          registVO);
    }

    String salt = SHA256Util.generateSalt();
    String encryptedPassword = SHA256Util.getEncrypt(registVO.getPassword(), salt);

    registVO.setSalt(salt);
    registVO.setPassword(encryptedPassword);

    int insertCount = this.membersDao.insertNewMember(registVO);
    return insertCount == 1;
  }

  @Override
  public MembersVO findMemberByEmail(String email) {
    MembersVO searchResult = this.membersDao.selectMemberByEmail(email);
    return searchResult;
  }

  @Override
  public boolean updateMemberByEmail(UpdateVO updateVO) {
    String loginUserEmail = AuthUtils.getUsername();
    if (!updateVO.getEmail().equals(loginUserEmail)) {
      throw new HelloSpringException("잘못된 접근입니다.", "errors/403");
    }

    int updateCount = this.membersDao.updateMemberByEmail(updateVO);

    return updateCount == 1;
  }

  @Override
  public boolean deleteMemberByEmail(String email) {
    int deleteCount = this.membersDao.deleteMemberByEmail(email);
    return deleteCount == 1;
  }

  @Override
  public SearchResultVO findMembersList() {
    SearchResultVO result = new SearchResultVO();
    int searchCount = this.membersDao.selectMembersCount();
    result.setCount(searchCount);

    if (searchCount == 0) {
      return result;
    }

    List<MembersVO> searchResult = this.membersDao.selectMembersList();
    result.setResult(searchResult);

    return result;
  }

  @Override
  public MembersVO findMemberByEmailAndPassword(LoginVO loginVO) {
    // 1. 이메일 이용해 회원 정보 조회(selectMemberByEmail)
    MembersVO searchResult = this.membersDao.selectMemberByEmail(loginVO.getEmail());

    // 2. 결과가 없다면 "이메일 또는 비밀번호가 잘못됐습니다" 예외 보내기 (IllegalArgumentsException)
    if (searchResult == null) {
      throw new HelloSpringException(
          "이메일 또는 비밀번호가 잘못됐습니다.",
          "members/login",
          loginVO);

    }

    String inputPassword = loginVO.getPassword();
    String storedSalt = searchResult.getSalt();
    String encryptedPassword = SHA256Util.getEncrypt(inputPassword, storedSalt);

    // 3. 결과가 있다면 사용자가 전송한 비밀번호와 조회된 회원의 salt를 이용해 SHA 암호화
    // 4. 3에서 암호화한 비밀번호와 1에서 조회한 비밀번호가 일치하는지 확인
    // 5. 일치하지 않으면 "이메일 또는 비밀번호가 잘못됐습니다" 예외 보내기 (IllegalArgumentsException)
    if (!encryptedPassword.equals(searchResult.getPassword())) {
      // 로그인 실패 회수 1 증가
      // 최근 로그인 실패를 현재 날짜 시간으로 변경
      this.membersDao.updateIncreaseLoginFailCount(loginVO.getEmail());

      // 최근 로그인 실패 회수가 5 이상이라면 block-yn을 y로 변경
      this.membersDao.updateBlock(loginVO.getEmail());

      throw new HelloSpringException("이메일 또는 비밀번호가 잘못됐습니다.", "/");
    }

    if (searchResult.getBlockYn().equals("Y")) {
      // Y로 바뀐 시간으로부터 120분이 지나면 다시 N으로 변경
      // 이때 예외 표시 x
      String latestLoginFailDate = searchResult.getLatestLoginFailDate();
      DateTimeFormatter dateTimePattern = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
      LocalDateTime lastestBlockDateTime = LocalDateTime.parse(latestLoginFailDate, dateTimePattern);

      // 차단 시간이 현재 시간 - 120분보다 큰가?
      // (14:00 > 15:00-2:00 ?) -> '<' 지난 것으로 판단
      if (lastestBlockDateTime.isAfter(LocalDateTime.now().minusMinutes(120))) {
        throw new HelloSpringException("이메일 또는 비밀번호가 잘못됐습니다.", "members/login", loginVO);
      }
    }

    // 성공 처리
    // 1. login_fail_count를 0으로 초기화
    // 2. latest_login_ip를 현재 아이피로 변경
    // 3. login_date를 현재 시간으로 변경
    // 4. block_yn을 'N'으로 변경
    this.membersDao.updateSuccessLogin(loginVO);
    // 6. 일치하면 1에서 조회한 결과 반환

    return searchResult;
  }

}
