package com.buc.moa.mealplan.vo;

import lombok.Getter;
import lombok.Setter;

/** 장보기 목록 조회의 사용자와 주간 범위를 담습니다. */
@Getter
@Setter
public class ShoppingListQueryVO {

    private String usrId;
    private String weekStart;
    private String postActive;
}
