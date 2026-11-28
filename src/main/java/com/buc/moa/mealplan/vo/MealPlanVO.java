package com.buc.moa.mealplan.vo;

import lombok.Getter;
import lombok.Setter;

/** 식단 슬롯과 레시피 요약 응답을 담습니다. */
@Getter
@Setter
public class MealPlanVO {

    private Long planSeq;
    private String mealDate;
    private String mealType;
    private Long postSeq;
    private String title;
    private String categoryName;
    private Integer cookingMinutes;
    private Integer servings;
    private Long finishedPhotoFilSeq;
}
