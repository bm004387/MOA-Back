package com.buc.moa.mealplan.mapper;

import com.buc.moa.mealplan.vo.MealPlanDeleteVO;
import com.buc.moa.mealplan.vo.MealPlanQueryVO;
import com.buc.moa.mealplan.vo.MealPlanRequestVO;
import com.buc.moa.mealplan.vo.MealPlanVO;
import com.buc.moa.mealplan.vo.ShoppingListCheckVO;
import com.buc.moa.mealplan.vo.ShoppingListItemVO;
import com.buc.moa.mealplan.vo.ShoppingListQueryVO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

/** 주간 식단과 장보기 상태 SQL 매퍼입니다. */
@Mapper
public interface MealPlanMapper {

    /** 일주일의 식단과 레시피 표시 정보를 조회합니다. */
    List<MealPlanVO> selectMealPlans(MealPlanQueryVO query);

    /** 식단 슬롯을 신규 등록하거나 기존 내용을 교체합니다. */
    int upsertMealPlan(MealPlanRequestVO request);

    /** 사용자·날짜·식사 구분으로 식단 일련번호를 조회합니다. */
    Long selectMealPlanSeq(MealPlanRequestVO request);

    /** 로그인 사용자 소유의 식단을 삭제합니다. */
    int deleteMealPlan(MealPlanDeleteVO request);

    /** 식단에 포함된 재료를 코드와 단위별로 합산합니다. */
    List<ShoppingListItemVO> selectShoppingList(ShoppingListQueryVO query);

    /** 현재 식단에 포함된 재료의 체크 상태를 추가하거나 갱신합니다. */
    int upsertShoppingCheck(ShoppingListCheckVO request);
}
