package jnpf.portal.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jnpf.base.MyBatisPrimaryBase;
import jnpf.base.UserInfo;
import jnpf.base.entity.ModuleEntity;
import jnpf.base.entity.PortalManageEntity;
import jnpf.base.entity.SystemEntity;
import jnpf.base.model.module.ModuleModel;
import jnpf.base.model.online.VisualMenuModel;
import jnpf.base.model.portalManage.PortalManagePrimary;
import jnpf.base.model.portalManage.PortalManageVO;
import jnpf.base.service.ModuleService;
import jnpf.base.service.PortalManageService;
import jnpf.base.service.SuperServiceImpl;
import jnpf.base.service.SystemService;
import jnpf.base.util.visualUtil.PubulishUtil;
import jnpf.constant.JnpfConst;
import jnpf.constant.MsgCode;
import jnpf.exception.WorkFlowException;
import jnpf.permission.entity.AuthorizeEntity;
import jnpf.permission.entity.PermissionGroupEntity;
import jnpf.permission.entity.UserEntity;
import jnpf.permission.model.authorize.AuthorizeVO;
import jnpf.permission.service.AuthorizeService;
import jnpf.permission.service.PermissionGroupService;
import jnpf.permission.service.RoleService;
import jnpf.permission.service.UserService;
import jnpf.portal.constant.PortalConst;
import jnpf.portal.entity.PortalDataEntity;
import jnpf.portal.entity.PortalEntity;
import jnpf.portal.mapper.PortalDataMapper;
import jnpf.portal.model.*;
import jnpf.portal.service.PortalDataService;
import jnpf.portal.service.PortalService;
import jnpf.util.*;
import jnpf.util.context.RequestContext;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author YanYu
 * @since 2023-04-19
 */
@Service
public class PortalDataServiceImpl extends SuperServiceImpl<PortalDataMapper, PortalDataEntity> implements PortalDataService {

    @Autowired
    private UserService userService;

    @Autowired
    private PortalService portalService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private AuthorizeService authorizeService;
    @Autowired
    private PortalManageService portalManageApi;
    @Autowired
    private PermissionGroupService permissionGroupApi;
    @Autowired
    private ModuleService moduleService;
    @Autowired
    private PubulishUtil pubulishUtil;
    @Autowired
    private SystemService systemService;

    @Override
    public String getCustomDataForm(PortalCustomPrimary primary) throws Exception {
        PortalDataEntity one = getOne(primary.getQuery());
        if (one != null) {
            return one.getFormData();
        } else {
            save(primary.getEntity());
        }
        return "";
    }

    @Override
    public String getModelDataForm(PortalModPrimary primary) throws Exception {
        PortalDataEntity one = getOne(primary.getQuery());
        if (one != null) {
            return one.getFormData();
        } else {
            save(primary.getEntity());
        }
        return "";
    }

    @Override
    public void release(String platform, String portalId, List<String> systemIdList, String releasePlatform, PortalReleaseForm form) throws Exception {
        if (CollectionUtils.isNotEmpty(systemIdList)) {
            // 系统管理对应添加绑定
            portalManageApi.createBatch(systemIdList.stream().map(systemId ->
                    new PortalManagePrimary(releasePlatform, portalId, systemId)).collect(Collectors.toList()));
        } else {
            List<PortalManageVO> voList = portalManageApi.getList(new PortalManagePrimary(platform, portalId, null));
            List<String> list = systemService.getList().stream().map(SystemEntity::getId).collect(Collectors.toList());
            boolean hasSys = false;//剩下的门户对象-应用都被删除。
            for (PortalManageVO item : voList) {
                if (list.contains(item.getSystemId())) {
                    hasSys = true;
                }
            }
            if (voList.size() == 0 || !hasSys) {
                throw new WorkFlowException(MsgCode.VS413.get());
            }
            systemIdList = voList.stream().map(PortalManageVO::getSystemId).collect(Collectors.toList());
        }
        String formData = "";
        try {
            formData = getModelDataForm(new PortalModPrimary(portalId));
            createOrUpdate(new PortalReleasePrimary(portalId, platform), formData);
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 查询所有相关的自定义数据
        for (String systemId : systemIdList) {
            List<PortalDataEntity> list = list(new PortalCustomPrimary(platform, portalId, systemId, null).getQuery());
            final String finalFormData = formData;
            if (list.size() > 0) {
                // 把所有数据进行重置formData
                list.forEach(entity -> entity.setFormData(finalFormData));
                updateBatchById(list);
            }
        }
        PortalEntity info = portalService.getInfo(portalId);
        if (info != null) {
            info.setState(1);
            info.setEnabledMark(1);
            info.setPlatformRelease(form.getPlatformRelease());
            portalService.update(portalId, info);
        }
    }

    @Override
    public void releaseModule(ReleaseModel releaseModel, String portalId) throws Exception {
        PortalEntity info = portalService.getInfo(portalId);
        if (info != null) {
            VisualMenuModel visual = new VisualMenuModel();
            visual.setApp(releaseModel.getApp());
            visual.setPc(releaseModel.getPc());
            visual.setPcModuleParentId(releaseModel.getPcModuleParentId());
            visual.setAppModuleParentId(releaseModel.getAppModuleParentId());
            String formData = getModelDataForm(new PortalModPrimary(portalId));
            if (releaseModel.getPc() == 1) {
                createOrUpdate(new PortalReleasePrimary(portalId, JnpfConst.WEB), formData);
                // 查询所有相关的自定义数据
                List<PortalDataEntity> list = list(new PortalCustomPrimary(JnpfConst.WEB, portalId).getQuery());
                final String finalFormData = formData;
                if (list.size() > 0) {
                    // 把所有数据进行重置formData
                    list.forEach(entity -> entity.setFormData(finalFormData));
                    updateBatchById(list);
                }
            }
            if (releaseModel.getApp() == 1) {
                createOrUpdate(new PortalReleasePrimary(portalId, JnpfConst.APP), formData);
                // 查询所有相关的自定义数据
                List<PortalDataEntity> list = list(new PortalCustomPrimary(JnpfConst.WEB, portalId).getQuery());
                final String finalFormData = formData;
                if (list.size() > 0) {
                    // 把所有数据进行重置formData
                    list.forEach(entity -> entity.setFormData(finalFormData));
                    updateBatchById(list);
                }
            }

            visual.setType(8);
            visual.setFullName(info.getFullName());
            visual.setEnCode(info.getEnCode());
            visual.setId(info.getId());
            pubulishUtil.publishMenu(visual);
            info.setState(1);
            info.setEnabledMark(1);
            info.setPlatformRelease(releaseModel.getPlatformRelease());
            portalService.update(portalId, info);
        }
    }

    @Override
    public Boolean isReleaseFlag(PortalReleasePrimary primary) {
        return count(primary.getQuery()) > 0;
    }

    @Override
    public Boolean deleteAll(String portalId) {
        QueryWrapper<PortalDataEntity> query = new QueryWrapper<>();
        query.lambda().eq(PortalDataEntity::getPortalId, portalId);
        return remove(query);
    }

    /**
     * 创建或更新
     * <p>
     * 门户ID ->（平台、系统ID、用户ID）-> 排版信息
     * 基础：门户ID绑定排版信息（一对多）、 条件：平台、系统ID、用户ID
     */
    @Override
    public void createOrUpdate(PortalCustomPrimary primary, String formData) throws Exception {
        creUpCom(primary, formData);
    }

    @Override
    public void createOrUpdate(PortalModPrimary primary, String formData) throws Exception {
        creUpCom(primary, formData);
    }

    @Override
    public void createOrUpdate(PortalReleasePrimary primary, String formData) throws Exception {
        creUpCom(primary, formData);
    }

    private void creUpCom(MyBatisPrimaryBase<PortalDataEntity> primary, String formData) throws Exception {
        // 自定义数据变量条件：0、门户 1、用户 2、系统 3、平台
        List<PortalDataEntity> list = list(primary.getQuery());
        if (list.size() < 1) {
            PortalDataEntity creEntity = primary.getEntity();
            creEntity.setFormData(formData);
            save(creEntity);
        } else if (list.size() == 1) {
            PortalDataEntity upEntity = list.get(0);
            upEntity.setFormData(formData);
            upEntity.setLastModifyTime(DateUtil.getNowDate());
            updateById(upEntity);
        } else {
            throw new Exception(MsgCode.VS414.get());
        }
    }

    /**
     * 根据id返回门户信息
     */
    @Override
    public PortalInfoAuthVO getDataFormView(String menuId, String platform) throws Exception {
//        portalId当前版本这个是菜单id
        PortalEntity entity;
        PortalEntity pEnt = portalService.getInfo(menuId);
        if (pEnt != null) {
            entity = pEnt;
        } else {
            ModuleEntity info = moduleService.getInfo(menuId);
            if (info == null) throw new Exception(MsgCode.FA001.get());
            entity = portalService.getInfo(info.getModuleId());
            if (entity == null) throw new Exception(MsgCode.VS415.get());
        }
        String portalId = entity.getId();
//        if (entity.getEnabledMark() == 0) throw new Exception("门户被禁止");
        PortalInfoAuthVO infoVo = JsonUtil.getJsonToBean(JsonUtilEx.getObjectToStringDateFormat
                (entity, "yyyy-MM-dd HH:mm:ss"), PortalInfoAuthVO.class);
        // 查询自定义设计的门户信息
        infoVo.setFormData(getDataForm(platform, portalId));
        return infoVo;
    }

    private String getDataForm(String platform, String portalId) throws Exception {
        List<PortalDataEntity> dataList = list(new PortalCustomPrimary(platform, portalId).getQuery());
        if (CollectionUtil.isEmpty(dataList)) {
            dataList = list(new PortalReleasePrimary(portalId, platform).getQuery());
        }
        // 当没有自定义的排版信息时，使用已发布模板排版信息
        if (CollectionUtil.isNotEmpty(dataList)) {
            PortalDataEntity entity = dataList.get(0);
            if (dataList.size() != 1) {
                List<String> ids = dataList.stream().map(PortalDataEntity::getId).collect(Collectors.toList());
                removeBatchByIds(ids.stream().filter(id -> !id.equals(entity.getId())).collect(Collectors.toList()));
            }
            return entity.getFormData();
        }
        return null;
    }

    /**
     * 设置门户默认主页
     * <p>
     * 用户ID -> (平台、系统ID) -> 门户ID
     * 基础：用户ID绑定门户ID（多对多）、条件：平台、系统ID
     * Map格式：Map <platform:systemId, portalId>
     *
     * @param portalId 门户ID
     * @param platform 平台
     */
    @Override
    public void setCurrentDefault(SystemEntity systemEntity, UserEntity userEntity, String platform, String portalId) {
        if (systemEntity == null) {
            String appCode = RequestContext.getAppCode();
            systemEntity = systemService.getInfoByEnCode(appCode);
        }
        if (userEntity == null) {
            userEntity = userService.getInfo(UserProvider.getUser().getUserId());
        }
        Map<String, Object> map = new HashMap<>();
        try {
            map = JSONObject.parseObject(userEntity.getPortalId()).getInnerMap();
        } catch (Exception ignore) {
        }
        if (JnpfConst.APP.equalsIgnoreCase(platform)) {
            map.put(platform + ":" + systemEntity.getId(), portalId);
        } else {
            map.put(platform + ":" + systemEntity.getId(), portalId);
        }
        //移除null和空字符串
        map.entrySet().removeIf(entry -> entry.getValue() == null || "".equals(entry.getValue().toString()));

        UserEntity update = new UserEntity();
        update.setId(userEntity.getId());
        update.setPortalId(JSONObject.toJSONString(map));
        userService.updateById(update);
    }

    @Override
    public String getCurrentDefault(List<String> authPortalIds, String systemId, String userId, String platform) {
        SystemEntity systemEntity = systemService.getInfo(systemId);
        UserEntity userEntity = userService.getInfo(userId);
        //应用设置的门户首页资源(存储的是菜单id)
        List<String> sysPortalMenuIdList = new ArrayList<>();
        if (JnpfConst.WEB.equalsIgnoreCase(platform)) {
            if (StringUtil.isNotBlank(systemEntity.getPortalId())) {
                sysPortalMenuIdList.addAll(Arrays.asList(systemEntity.getPortalId().split(",")));
            }
        } else {
            if (StringUtil.isNotBlank(systemEntity.getAppPortalId())) {
                sysPortalMenuIdList.addAll(Arrays.asList(systemEntity.getAppPortalId().split(",")));
            }
        }

        String menuId = "";
        try {
            Map<String, Object> map = JSONObject.parseObject(userEntity.getPortalId()).getInnerMap();
            menuId = map.get(platform + ":" + systemId).toString();
        } catch (Exception ignore) {
        }

        //获取有权限的门户菜单集合
        authPortalIds = authPortalIds.stream().filter(t -> sysPortalMenuIdList.contains(t)).collect(Collectors.toList());

        ModuleEntity info = moduleService.getInfo(menuId);
        PortalEntity mainPortal = info != null ? portalService.getById(info.getModuleId()) : null;
        // 校验门户有效性
        if (mainPortal != null && mainPortal.getEnabledMark().equals(1)) {
            if (CollectionUtil.isNotEmpty(authPortalIds) && authPortalIds.contains(menuId)) {
                return menuId;
            }
        }
        // 当前存储的门户不在权限范围内，重新设置第一个有权限的门户首页为默认门户
        if (CollectionUtil.isNotEmpty(authPortalIds)) {
            String updatePortalId = authPortalIds.get(0);
            setCurrentDefault(systemEntity, userEntity, platform, updatePortalId);
            return updatePortalId;
        }
        return null;
    }

    /**
     * 获取当下所有带权限PortalId集合
     */
    public List<String> getCurrentAuthPortalIds(PortalViewPrimary primary) {
        UserInfo userInfo = UserProvider.getUser();
        String systemId = primary.getSystemId();

        // 获取用户底下所有权限portalManage
        Supplier<List<String>> authPortalManageIds = () -> {
            List<String> roleIds = permissionGroupApi.getPermissionGroupByUserId(userInfo.getUserId(), userInfo.getOrganizeId(), false, null).stream().map(PermissionGroupEntity::getId).collect(Collectors.toList());
            List<String> portalManageIds = new ArrayList<>();
            for (String roleId : roleIds) {
            /* authorize存储 portalManage->item、role->object，本质：门户管理条目与角色关系
            根据用户Id查询出对应所有的门户管理条目(distinct()进行去重) */
                List<AuthorizeEntity> authorizePortalManage = authorizeService.getListByObjectId(roleId, PortalConst.AUTHORIZE_PORTAL_MANAGE);
                portalManageIds.addAll(authorizePortalManage.stream()
                        .map(AuthorizeEntity::getItemId).distinct().collect(Collectors.toList()));
            }
            return portalManageIds;
        };

        List<String> portalManageIds = authPortalManageIds.get();

        Map<String, List<String>> map = new HashMap<>();
        // 获取具有权限的所有门户
        if (portalManageIds.size() > 0) {
            QueryWrapper<PortalManageEntity> query = new QueryWrapper<>();
            query.lambda().eq(PortalManageEntity::getEnabledMark, 1)
                    .eq(PortalManageEntity::getPlatform, primary.getPlatForm())
                    .in(PortalManageEntity::getId, portalManageIds);
            List<PortalManageEntity> portalManageList = portalManageApi.list(query);
            Map<String, List<PortalManageEntity>> collect = portalManageList.stream().collect(Collectors.groupingBy(PortalManageEntity::getSystemId));
            // key:systemId 、 value:portalIdList
            collect.forEach((key, description) -> map.put(key, description.stream().map(PortalManageEntity::getPortalId).collect(Collectors.toList())));
            return map.get(systemId);
        } else {
            return new ArrayList<>();
        }
    }


    @Override
    public List<PortalListVO> selectorMenu() {
        List<PortalListVO> list = new ArrayList<>();
        String appCode = RequestContext.getAppCode();
        SystemEntity systemEntity = systemService.getInfoByEnCode(appCode);
        AuthorizeVO authorize = authorizeService.getAuthorize(false, appCode, null);
        String category = RequestContext.isOrignPc() ? JnpfConst.WEB : JnpfConst.APP;
        //门户菜单
        List<ModuleModel> portalMenu = authorize.getModuleList().stream().filter(t -> Objects.equals(t.getType(), 8) && category.equals(t.getCategory())).collect(Collectors.toList());
        String portalId = RequestContext.isOrignPc() ? systemEntity.getPortalId() : systemEntity.getAppPortalId();
        List<String> portalIds = new ArrayList<>();
        if (StringUtil.isNotEmpty(portalId)) {
            portalIds.addAll(Arrays.asList(portalId.split(",")));
        }
        for (String id : portalIds) {
            ModuleModel moduleModel = portalMenu.stream().filter(t -> Objects.equals(t.getId(), id)).findFirst().orElse(null);
            if (moduleModel != null) {
                PortalListVO vo = new PortalListVO();
                vo.setId(moduleModel.getId());
                vo.setFullName(moduleModel.getFullName());
                list.add(vo);
            }
        }
        return list;
    }
}
