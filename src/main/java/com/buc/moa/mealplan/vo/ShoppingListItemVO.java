package com.buc.moa.mealplan.vo;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

/** 주간 레시피 재료를 합산한 장보기 항목을 담습니다. */
@Getter
@Setter
public class ShoppingListItemVO {

    private String ingredientGroupCode;
    private String ingredientCode;
    private String ingredientName;
    private BigDecimal amount;
    private String unitCode;
    private String unitName;
    private Integer recipeCount;
    private boolean checked;
}
