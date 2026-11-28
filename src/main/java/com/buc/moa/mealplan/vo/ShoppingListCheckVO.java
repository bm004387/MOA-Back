package com.buc.moa.mealplan.vo;

import lombok.Getter;
import lombok.Setter;

/** 장보기 목록 항목의 체크 상태와 식별 코드를 담습니다. */
@Getter
@Setter
public class ShoppingListCheckVO {

    private String usrId;
    private String weekStart;
    private String ingredientGroupCode;
    private String ingredientCode;
    private String unitCode;
    private Boolean checked;
    private String checkedYn;
    private String postActive;
}
