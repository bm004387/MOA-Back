package com.buc.moa.mealplan.vo;

import lombok.Getter;
import lombok.Setter;

/** 식단 삭제의 소유권 조건을 담습니다. */
@Getter
@Setter
public class MealPlanDeleteVO {

    private Long planSeq;
    private String usrId;
}
