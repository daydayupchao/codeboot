package jnpf.engine.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jnpf.base.ActionResult;
import jnpf.base.controller.SuperController;
import jnpf.base.vo.ListVO;
import jnpf.base.vo.PageListVO;
import jnpf.base.vo.PaginationVO;
import jnpf.constant.MsgCode;
import jnpf.engine.entity.FlowDelegateEntity;
import jnpf.engine.model.flowcandidate.FlowCandidateUserModel;
import jnpf.engine.model.flowdelegate.*;
import jnpf.engine.model.flowengine.FlowPagination;
import jnpf.engine.model.flowtemplate.FlowPageListVO;
import jnpf.engine.service.FlowDelegateService;
import jnpf.exception.DataException;
import jnpf.exception.WorkFlowException;
import jnpf.util.JsonUtil;
import jnpf.util.JsonUtilEx;
import jnpf.util.StringUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 流程委托
 *
 * @author JNPF开发平台组
 * @version V3.1.0
 * @copyright 引迈信息技术有限公司
 * @date 2019年9月27日 上午9:18
 */
@Tag(name = "流程委托", description = "FlowDelegate")
@RestController
@RequestMapping("/api/workflow1/Engine/FlowDelegate")
public class FlowDelegateController extends SuperController<FlowDelegateService, FlowDelegateEntity> {

    @Autowired
    private FlowDelegateService flowDelegateService;

    /**
     * 获取流程委托列表
     *
     * @param pagination 分页模型
     * @return
     */
    @Operation(summary = "获取流程委托列表")
    @GetMapping
    public ActionResult<PageListVO<FlowDelegatListVO>> list(FlowDelegatePagination pagination) {
        List<FlowDelegateEntity> list = flowDelegateService.getList(pagination);
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        List<FlowDelegatListVO> listVO = JsonUtil.getJsonToList(list, FlowDelegatListVO.class);
        return ActionResult.page(listVO, paginationVO);
    }

    /**
     * 获取流程委托信息
     *
     * @param id 主键
     * @return
     */
    @Operation(summary = "获取流程委托信息")
    @GetMapping("/{id}")
    @Parameters({
            @Parameter(name = "id", description = "主键", required = true),
    })
    public ActionResult<FlowDelegateInfoVO> info(@PathVariable("id") String id) throws DataException {
        FlowDelegateEntity entity = flowDelegateService.getInfo(id);
        FlowDelegateInfoVO vo = JsonUtilEx.getJsonToBeanEx(entity, FlowDelegateInfoVO.class);
        return ActionResult.success(vo);
    }

    /**
     * 新建流程委托
     *
     * @param flowDelegateCrForm 委托模型
     * @return
     */
    @Operation(summary = "新建流程委托")
    @PostMapping
    @Parameters({
            @Parameter(name = "flowDelegateCrForm", description = "委托模型", required = true),
    })
    public ActionResult create(@RequestBody @Valid FlowDelegateCrForm flowDelegateCrForm) {
        FlowDelegateEntity entity = JsonUtil.getJsonToBean(flowDelegateCrForm, FlowDelegateEntity.class);
        if (entity.getUserId().equals(entity.getToUserId())) {
            return ActionResult.fail(MsgCode.WF017.get());
        }
        if (alreadyDelegate(flowDelegateCrForm, null)) {
            return ActionResult.fail(MsgCode.WF018.get());
        }
        FlowDelegateCrForm flowReverse = new FlowDelegateCrForm();
        BeanUtils.copyProperties(flowDelegateCrForm, flowReverse);
        flowReverse.setUserId(flowDelegateCrForm.getToUserId());
        flowReverse.setToUserId(flowDelegateCrForm.getUserId());
        if (alreadyDelegate(flowReverse, null)) {
            return ActionResult.fail(MsgCode.WF019.get());
        }
        flowDelegateService.create(entity);
        return ActionResult.success(MsgCode.SU001.get());
    }

    /**
     * 判断是否已有委托
     *
     * @param
     * @return
     * @copyright 引迈信息技术有限公司
     * @date 2022/10/28
     */
    private boolean alreadyDelegate(FlowDelegateCrForm flowDelegateCrForm, String id) {
        List<FlowDelegateEntity> flowDelegateEntities = flowDelegateService.selectSameParamAboutDelaget(flowDelegateCrForm);
        for (FlowDelegateEntity delegate : flowDelegateEntities) {
            if (delegate.getId().equals(id)) {
                continue;
            }
            //时间交叉
            if ((flowDelegateCrForm.getStartTime() <= delegate.getStartTime().getTime() && flowDelegateCrForm.getEndTime() >= delegate.getStartTime().getTime()) ||
                    (flowDelegateCrForm.getStartTime() >= delegate.getStartTime().getTime() && flowDelegateCrForm.getStartTime() <= delegate.getEndTime().getTime())) {
                if (StringUtil.isEmpty(flowDelegateCrForm.getFlowId())) {
                    return true;
                } else {
                    if (StringUtil.isEmpty(delegate.getFlowId())) {
                        return true;
                    } else {
                        List<String> split = Arrays.asList(delegate.getFlowId().split(","));
                        List<String> split1 = Arrays.asList(flowDelegateCrForm.getFlowId().split(","));
                        for (String srt : split) {
                            if (split1.contains(srt)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * 更新流程委托
     *
     * @param id                 主键值
     * @param flowDelegateUpForm 委托模型
     * @return
     */
    @Operation(summary = "更新流程委托")
    @PutMapping("/{id}")
    @Parameters({
            @Parameter(name = "id", description = "主键", required = true),
            @Parameter(name = "flowDelegateUpForm", description = "委托模型", required = true),
    })
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid FlowDelegateUpForm flowDelegateUpForm) {
        FlowDelegateEntity entity = JsonUtil.getJsonToBean(flowDelegateUpForm, FlowDelegateEntity.class);
        if (entity.getUserId().equals(entity.getToUserId())) {
            return ActionResult.fail(MsgCode.WF017.get());
        }

        if (alreadyDelegate(flowDelegateUpForm, id)) {
            return ActionResult.fail(MsgCode.WF018.get());
        }
        FlowDelegateCrForm flowReverse = new FlowDelegateCrForm();
        BeanUtils.copyProperties(flowDelegateUpForm, flowReverse);
        flowReverse.setUserId(flowDelegateUpForm.getToUserId());
        flowReverse.setToUserId(flowDelegateUpForm.getUserId());
        if (alreadyDelegate(flowReverse, id)) {
            return ActionResult.fail(MsgCode.WF019.get());
        }
        boolean flag = flowDelegateService.update(id, entity);
        if (flag == false) {
            return ActionResult.success(MsgCode.FA002.get());
        }
        return ActionResult.success(MsgCode.SU004.get());
    }

    /**
     * 停止流程引擎
     *
     * @param id 主键
     * @return
     */
    @Operation(summary = "结束委托")
    @PutMapping("/Stop/{id}")
    @Parameters({
            @Parameter(name = "id", description = "主键", required = true),
    })
    public ActionResult stop(@PathVariable("id") String id) {
        FlowDelegateEntity entity = flowDelegateService.getInfo(id);
        if (entity != null) {
            Date date = new Date();
            entity.setStartTime(date);
            entity.setEndTime(date);
            flowDelegateService.updateStop(id, entity);
            return ActionResult.success(MsgCode.SU008.get());
        }
        return ActionResult.fail(MsgCode.FA002.get());
    }

    /**
     * 删除流程委托
     *
     * @param id 主键
     * @return
     */
    @Operation(summary = "删除流程委托")
    @DeleteMapping("/{id}")
    @Parameters({
            @Parameter(name = "id", description = "主键", required = true),
    })
    public ActionResult delete(@PathVariable("id") String id) {
        FlowDelegateEntity entity = flowDelegateService.getInfo(id);
        if (entity != null) {
            flowDelegateService.delete(entity);
            return ActionResult.success(MsgCode.SU003.get());
        }
        return ActionResult.fail(MsgCode.FA003.get());
    }


    /**
     * 被委托审核
     * 根据流程id和委托人id=查询被委托人
     *
     * @param flowId   流程主键
     * @param userId   用户主键
     * @param touserId 用户主键
     * @return
     */
    @Operation(summary = "被委托审核")
    @GetMapping("/getuser")
    @Parameters({
            @Parameter(name = "flowId", description = "流程主键", required = true),
            @Parameter(name = "userId", description = "用户主键"),
            @Parameter(name = "touserId", description = "用户主键"),
    })
    public ActionResult getuser(@RequestParam("flowId") String flowId, @RequestParam("userId") String userId, @RequestParam("touserId") String touserId) {
        flowDelegateService.getUser(userId, flowId, touserId);
        return ActionResult.success();
    }

    /**
     * 被委托发起
     * 根据被委托人查询可发起的流程列表
     *
     * @param pagination 分页模型
     * @return
     */
    @Operation(summary = "被委托发起")
    @GetMapping("/getflow")
    public ActionResult<PageListVO<FlowPageListVO>> getflow(FlowPagination pagination) {
        List<FlowPageListVO> getflow = flowDelegateService.getflow(pagination);
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        List<FlowPageListVO> listVO = JsonUtil.getJsonToList(getflow, FlowPageListVO.class);
        return ActionResult.page(listVO, paginationVO);
    }


    /**
     * 获取委托人
     * 根据被委托人查询可发起的流程列表
     *
     * @Param flowId 流程主键
     */
    @Operation(summary = "获取委托人")
    @GetMapping("/userList")
    @Parameters({
            @Parameter(name = "flowId", description = "流程主键", required = true),
    })
    public ActionResult<ListVO<FlowCandidateUserModel>> getUserListByFlowId(@RequestParam("flowId") String flowId) throws WorkFlowException {
        ListVO<FlowCandidateUserModel> userListByFlowId = flowDelegateService.getUserListByFlowId(flowId);
        return ActionResult.success(userListByFlowId);
    }
}
