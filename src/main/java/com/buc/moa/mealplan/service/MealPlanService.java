package com.buc.moa.mealplan.service;

import com.buc.moa.mealplan.vo.MealPlanRequestVO;
import com.buc.moa.mealplan.vo.MealPlanVO;
import com.buc.moa.mealplan.vo.ShoppingListCheckVO;
import com.buc.moa.mealplan.vo.ShoppingListItemVO;
import java.util.List;

/** 주간 식단과 자동 장보기 목록 업무를 정의합니다. */
public interface MealPlanService {

    /** 인증 사용자 소유의 지정한 주간 식단을 조회합니다. */
    List<MealPlanVO> mealPlans(String authorizationHeader, String weekStart);

    /** 인증 사용자 식단 슬롯을 저장하고 식단 일련번호를 반환합니다. */
    Long saveMealPlan(String authorizationHeader, MealPlanRequestVO request);

    /** 인증 사용자의 식단 한 건을 삭제합니다. */
    void deleteMealPlan(String authorizationHeader, Long planSeq);

    /** 지정 주간 식단의 재료를 단위별로 합산해 장보기 목록을 반환합니다. */
    List<ShoppingListItemVO> shoppingList(String authorizationHeader, String weekStart);

    /** 해당 주 장보기 목록 항목의 체크 상태를 저장합니다. */
    void setShoppingItemChecked(String authorizationHeader, ShoppingListCheckVO request);
}
