package com.buc.moa.mealplan.service.impl;

import com.buc.moa.mealplan.mapper.MealPlanMapper;
import com.buc.moa.mealplan.service.MealPlanService;
import com.buc.moa.mealplan.vo.MealPlanDeleteVO;
import com.buc.moa.mealplan.vo.MealPlanQueryVO;
import com.buc.moa.mealplan.vo.MealPlanRequestVO;
import com.buc.moa.mealplan.vo.MealPlanVO;
import com.buc.moa.mealplan.vo.ShoppingListCheckVO;
import com.buc.moa.mealplan.vo.ShoppingListItemVO;
import com.buc.moa.mealplan.vo.ShoppingListQueryVO;
import com.buc.moa.recipe.mapper.RecipeMapper;
import com.buc.moa.security.SessionManager;
import com.buc.moa.security.UserSession;
import com.buc.moa.util.CommonCodeUtil;
import com.buc.moa.util.MsgUtil;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** 로그인 사용자 식단을 관리하고 재료를 주간 단위로 합산합니다. */
@Service
public class MealPlanServiceImpl implements MealPlanService {

    private final MealPlanMapper mapper;
    private final RecipeMapper recipeMapper;
    private final SessionManager sessionManager;
    private final CommonCodeUtil commonCodeUtil;
    private final MsgUtil msgUtil;

    public MealPlanServiceImpl(MealPlanMapper mapper, RecipeMapper recipeMapper, SessionManager sessionManager,
            CommonCodeUtil commonCodeUtil, MsgUtil msgUtil) {
        this.mapper = mapper;
        this.recipeMapper = recipeMapper;
        this.sessionManager = sessionManager;
        this.commonCodeUtil = commonCodeUtil;
        this.msgUtil = msgUtil;
    }

    /** 인증 사용자 소유의 월요일 시작 주간 식단을 조회합니다. */
    @Override
    public List<MealPlanVO> mealPlans(String authorizationHeader, String weekStart) {
        UserSession session = requireSession(authorizationHeader);
        LocalDate start = parseWeekStart(weekStart);
        MealPlanQueryVO query = new MealPlanQueryVO();
        query.setUsrId(session.usrId());
        query.setWeekStart(start.toString());
        query.setWeekEnd(start.plusDays(7).toString());
        return mapper.selectMealPlans(query);
    }

    /** 식단 슬롯을 저장하거나 교체하기 전에 세션과 레시피 공개 권한을 검증합니다. */
    @Override
    @Transactional
    public Long saveMealPlan(String authorizationHeader, MealPlanRequestVO request) {
        UserSession session = requireSession(authorizationHeader);
        if (request == null || request.getPostSeq() == null || request.getPostSeq() < 1) {
            throw badRequest();
        }
        LocalDate mealDate;
        try {
            mealDate = LocalDate.parse(request.getMealDate());
        } catch (RuntimeException exception) {
            throw badRequest();
        }
        String mealType = request.getMealType() == null ? "" : request.getMealType().trim();
        try {
            commonCodeUtil.getCodeDesc("MEAL_TYP", mealType);
        } catch (IllegalArgumentException exception) {
            throw badRequest();
        }
        int servings = request.getServings() == null ? 2 : request.getServings();
        if (servings < 1 || servings > 50) {
            throw badRequest();
        }
        if (recipeMapper.canReadRecipe(request.getPostSeq(), session.usrId(), code("POST_STAT", "ACTIVE"),
                code("VIS_TYP", "PUBLIC"), code("FOLLOW_STAT", "ACCEPTED")) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, msgUtil.getMsg("RECIPE", "002"));
        }

        request.setUsrId(session.usrId());
        request.setMealDate(mealDate.toString());
        request.setMealType(mealType);
        request.setServings(servings);
        request.setSystemUserId(session.usrId());
        if (mapper.upsertMealPlan(request) == 0) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, msgUtil.getMsg("COMMON", "023"));
        }
        Long planSeq = mapper.selectMealPlanSeq(request);
        if (planSeq == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, msgUtil.getMsg("COMMON", "023"));
        }
        return planSeq;
    }

    /** planSeq와 로그인 사용자 ID를 함께 조건으로 사용해 다른 사용자의 계획을 지우지 못하게 합니다. */
    @Override
    @Transactional
    public void deleteMealPlan(String authorizationHeader, Long planSeq) {
        UserSession session = requireSession(authorizationHeader);
        if (planSeq == null || planSeq < 1) {
            throw badRequest();
        }
        MealPlanDeleteVO request = new MealPlanDeleteVO();
        request.setPlanSeq(planSeq);
        request.setUsrId(session.usrId());
        if (mapper.deleteMealPlan(request) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, msgUtil.getMsg("COMMON", "023"));
        }
    }

    /** 지정 주의 계획에서 같은 재료와 단위의 분량을 인분 기준으로 합산합니다. */
    @Override
    public List<ShoppingListItemVO> shoppingList(String authorizationHeader, String weekStart) {
        UserSession session = requireSession(authorizationHeader);
        LocalDate start = parseWeekStart(weekStart);
        ShoppingListQueryVO query = new ShoppingListQueryVO();
        query.setUsrId(session.usrId());
        query.setWeekStart(start.toString());
        query.setPostActive(code("POST_STAT", "ACTIVE"));
        return mapper.selectShoppingList(query);
    }

    /** 장보기 체크 상태는 로그인 사용자의 현재 주간 식단에 포함된 항목만 저장합니다. */
    @Override
    @Transactional
    public void setShoppingItemChecked(String authorizationHeader, ShoppingListCheckVO request) {
        UserSession session = requireSession(authorizationHeader);
        if (request == null || request.getIngredientGroupCode() == null || request.getIngredientCode() == null
                || request.getChecked() == null) {
            throw badRequest();
        }
        LocalDate weekStart = parseWeekStart(request.getWeekStart());
        String groupCode = request.getIngredientGroupCode().trim().toUpperCase();
        String ingredientCode = request.getIngredientCode().trim();
        String unitCode = request.getUnitCode() == null || request.getUnitCode().isBlank()
                ? "000" : request.getUnitCode().trim();
        if (groupCode.isEmpty() || ingredientCode.isEmpty()) {
            throw badRequest();
        }
        request.setUsrId(session.usrId());
        request.setWeekStart(weekStart.toString());
        request.setIngredientGroupCode(groupCode);
        request.setIngredientCode(ingredientCode);
        request.setUnitCode(unitCode);
        request.setCheckedYn(Boolean.TRUE.equals(request.getChecked()) ? "Y" : "N");
        request.setPostActive(code("POST_STAT", "ACTIVE"));
        if (mapper.upsertShoppingCheck(request) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, msgUtil.getMsg("COMMON", "023"));
        }
    }

    /** 날짜를 검사하고 월요일이 아닌 주간 시작 값은 거부합니다. */
    private LocalDate parseWeekStart(String value) {
        try {
            LocalDate date = LocalDate.parse(value);
            if (date.getDayOfWeek() != DayOfWeek.MONDAY) {
                throw badRequest();
            }
            return date;
        } catch (RuntimeException exception) {
            if (exception instanceof ResponseStatusException responseException) {
                throw responseException;
            }
            throw badRequest();
        }
    }

    /** Authorization Bearer 토큰에서 유효한 로그인 세션을 확인합니다. */
    private UserSession requireSession(String authorizationHeader) {
        UserSession session = authorizationHeader != null && authorizationHeader.startsWith("Bearer ")
                ? sessionManager.getSession(authorizationHeader.substring(7))
                : null;
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, msgUtil.getMsg("MYINFO", "009"));
        }
        return session;
    }

    /** 시스템 상태를 공통코드 상세코드로 변환합니다. */
    private String code(String group, String value) {
        return commonCodeUtil.getDetailCode(group, value);
    }

    /** API 입력값 오류에 공통 처리 메시지를 사용합니다. */
    private ResponseStatusException badRequest() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, msgUtil.getMsg("COMMON", "023"));
    }
}
