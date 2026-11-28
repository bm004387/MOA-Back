package com.buc.moa.mealplan.vo;

import lombok.Getter;
import lombok.Setter;

/** 주간 식단 조회 조건을 담습니다. */
@Getter
@Setter
public class MealPlanQueryVO {

    private String usrId;
    private String weekStart;
    private String weekEnd;
}
