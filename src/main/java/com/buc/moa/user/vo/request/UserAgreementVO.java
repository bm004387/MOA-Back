package com.buc.moa.user.vo.request;

import com.buc.moa.common.vo.CommonVO;
import lombok.Getter;
import lombok.Setter;

/** 사용자의 필수 약관 동의 이력과 시스템 등록 컬럼을 담는 VO입니다. */
@Getter
@Setter
public class UserAgreementVO extends CommonVO {

    private String usrId;
    private String agrTyp;
    private String agrVer;
    private String agrYn;
}
