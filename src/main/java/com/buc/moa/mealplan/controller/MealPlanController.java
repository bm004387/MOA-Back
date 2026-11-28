package com.buc.moa.mealplan.controller;

import com.buc.moa.mealplan.service.MealPlanService;
import com.buc.moa.mealplan.vo.MealPlanRequestVO;
import com.buc.moa.mealplan.vo.MealPlanVO;
import com.buc.moa.mealplan.vo.ShoppingListCheckVO;
import com.buc.moa.mealplan.vo.ShoppingListItemVO;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 주간 식단과 장보기 목록 API를 제공합니다. */
@RestController
@RequestMapping("/api/meal-plans")
public class MealPlanController {

    private final MealPlanService service;

    public MealPlanController(MealPlanService service) {
        this.service = service;
    }

    /** 지정한 주의 식단을 조회합니다. */
    @GetMapping
    public List<MealPlanVO> mealPlans(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @RequestParam("weekStart") String weekStart) {
        return service.mealPlans(authorizationHeader, weekStart);
    }

    /** 식단 슬롯에 레시피를 추가하거나 기존 레시피를 교체합니다. */
    @PostMapping
    public Map<String, Long> saveMealPlan(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @RequestBody MealPlanRequestVO request) {
        return Map.of("planSeq", service.saveMealPlan(authorizationHeader, request));
    }

    /** 식단에서 레시피를 제거합니다. */
    @DeleteMapping("/{planSeq}")
    public Map<String, Boolean> deleteMealPlan(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @PathVariable("planSeq") Long planSeq) {
        service.deleteMealPlan(authorizationHeader, planSeq);
        return Map.of("success", true);
    }

    /** 해당 주 식단의 재료를 합산한 장보기 목록을 조회합니다. */
    @GetMapping("/shopping-list")
    public List<ShoppingListItemVO> shoppingList(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @RequestParam("weekStart") String weekStart) {
        return service.shoppingList(authorizationHeader, weekStart);
    }

    /** 장보기 항목의 체크 상태를 저장합니다. */
    @PutMapping("/shopping-list/check")
    public Map<String, Boolean> setShoppingItemChecked(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @RequestBody ShoppingListCheckVO request) {
        service.setShoppingItemChecked(authorizationHeader, request);
        return Map.of("success", true);
    }
}
