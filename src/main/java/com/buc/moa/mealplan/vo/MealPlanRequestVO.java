package com.buc.moa.mealplan.vo;

import com.buc.moa.common.vo.CommonVO;
import lombok.Getter;
import lombok.Setter;

/** 식단 날짜·식사 구분과 선택한 레시피를 담습니다. */
@Getter
@Setter
public class MealPlanRequestVO extends CommonVO {

    private Long planSeq;
    private String usrId;
    private String mealDate;
    private String mealType;
    private Long postSeq;
    private Integer servings;
}
